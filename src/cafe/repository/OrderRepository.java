package cafe.repository;

import cafe.domain.CafeOrder;
import cafe.domain.OrderItem;
import java.sql.*;
import java.util.ArrayList;

public class OrderRepository {
    public ArrayList<CafeOrder> select(String word, String status) throws SQLException {
        ArrayList<CafeOrder> list = new ArrayList<CafeOrder>();
        String sql = "SELECT O.ORDER_ID, O.USER_ID, U.USER_NAME, O.ORDER_DATETIME, O.ORDER_STATUS, "
                + "NVL(SUM(I.QUANTITY*I.UNIT_PRICE),0) TOTAL_AMOUNT "
                + "FROM \"ORDER\" O JOIN \"USER\" U ON O.USER_ID=U.USER_ID "
                + "LEFT JOIN ORDER_ITEM I ON O.ORDER_ID=I.ORDER_ID "
                + "WHERE (U.USER_NAME LIKE ? OR TO_CHAR(O.ORDER_ID) LIKE ?) "
                + "AND (?='전체' OR O.ORDER_STATUS=?) "
                + "GROUP BY O.ORDER_ID, O.USER_ID, U.USER_NAME, O.ORDER_DATETIME, O.ORDER_STATUS "
                + "ORDER BY O.ORDER_DATETIME DESC, O.ORDER_ID DESC";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,"%"+word+"%"); ps.setString(2,"%"+word+"%"); ps.setString(3,status); ps.setString(4,status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CafeOrder o = new CafeOrder();
                    o.setOrderId(rs.getLong(1)); o.setUserId(rs.getLong(2)); o.setUserName(rs.getString(3));
                    o.setOrderDatetime(rs.getTimestamp(4).toString()); o.setOrderStatus(rs.getString(5));
                    o.setTotalAmount(rs.getString(6)); list.add(o);
                }
            }
        }
        return list;
    }

    public ArrayList<OrderItem> selectItems(long orderId) throws SQLException {
        ArrayList<OrderItem> list = new ArrayList<OrderItem>();
        String sql = "SELECT I.MENU_ID, M.MENU_NAME, I.QUANTITY, I.UNIT_PRICE "
                + "FROM ORDER_ITEM I JOIN MENU M ON I.MENU_ID=M.MENU_ID WHERE I.ORDER_ID=? ORDER BY I.MENU_ID";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1,orderId);
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    OrderItem i=new OrderItem();
                    i.setMenuId(rs.getLong(1)); i.setMenuName(rs.getString(2));
                    i.setQuantity(rs.getLong(3)); i.setUnitPrice(rs.getLong(4)); list.add(i);
                }
            }
        }
        return list;
    }

    // 주문과 모든 주문상세가 성공할 때만 함께 저장한다.
    public void insert(long orderId, long userId, ArrayList<OrderItem> items) throws SQLException {
        if(items==null || items.isEmpty()) throw new SQLException("메뉴를 하나 이상 담아 주세요.");
        for(int i=0;i<items.size();i++) {
            if(items.get(i).getQuantity()<1) throw new SQLException("수량은 1 이상이어야 합니다.");
            for(int j=0;j<i;j++) {
                if(items.get(i).getMenuId()==items.get(j).getMenuId()) {
                    throw new SQLException("같은 메뉴는 한 행에 수량을 합산해 주세요.");
                }
            }
        }
        try(Connection con=JDBCConnector.getConnection()) {
            con.setAutoCommit(false);
            try {
                String header="INSERT INTO \"ORDER\" (ORDER_ID,USER_ID) VALUES (?,?)";
                try(PreparedStatement ps=con.prepareStatement(header)) {
                    ps.setLong(1,orderId); ps.setLong(2,userId); ps.executeUpdate();
                }
                String menuSql="SELECT PRICE,SALE_STATUS FROM MENU WHERE MENU_ID=? FOR UPDATE";
                String detail="INSERT INTO ORDER_ITEM (ORDER_ID,MENU_ID,QUANTITY,UNIT_PRICE) VALUES (?,?,?,?)";
                try(PreparedStatement menu=con.prepareStatement(menuSql);
                    PreparedStatement item=con.prepareStatement(detail)) {
                    for(int n=0;n<items.size();n++) {
                        OrderItem row=items.get(n);
                        menu.setLong(1,row.getMenuId());
                        long currentPrice;
                        try(ResultSet rs=menu.executeQuery()) {
                            if(!rs.next()) throw new SQLException("메뉴 "+row.getMenuId()+"가 존재하지 않습니다.");
                            if(!"판매 중".equals(rs.getString("SALE_STATUS"))) {
                                throw new SQLException("판매 중단된 메뉴는 주문할 수 없습니다. 메뉴 목록을 새로고침하세요.");
                            }
                            currentPrice=rs.getLong("PRICE");
                        }
                        // 화면의 가격 대신 DB의 주문 시점 가격을 복사한다.
                        item.setLong(1,orderId); item.setLong(2,row.getMenuId());
                        item.setLong(3,row.getQuantity()); item.setLong(4,currentPrice); item.executeUpdate();
                    }
                }
                con.commit();
            } catch(SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void advanceStatus(long orderId, String currentStatus) throws SQLException {
        String next;
        if("접수".equals(currentStatus)) next="제조 중";
        else if("제조 중".equals(currentStatus)) next="완료";
        else throw new SQLException("완료된 주문은 상태를 변경할 수 없습니다.");
        String sql="UPDATE \"ORDER\" SET ORDER_STATUS=? WHERE ORDER_ID=? AND ORDER_STATUS=?";
        try(Connection con=JDBCConnector.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,next); ps.setLong(2,orderId); ps.setString(3,currentStatus);
            if(ps.executeUpdate()!=1) throw new SQLException("주문이 변경되었거나 존재하지 않습니다. 새로고침 후 다시 선택하세요.");
        }
    }

    // 아직 접수 상태인 주문만 삭제할 수 있다. 자식 행을 먼저 삭제한다.
    public void deleteReceivedOrder(long orderId) throws SQLException {
        try(Connection con=JDBCConnector.getConnection()) {
            con.setAutoCommit(false);
            try {
                try(PreparedStatement ps=con.prepareStatement("SELECT ORDER_STATUS FROM \"ORDER\" WHERE ORDER_ID=? FOR UPDATE")) {
                    ps.setLong(1,orderId);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()) throw new SQLException("삭제할 주문이 없습니다.");
                        if(!"접수".equals(rs.getString(1))) throw new SQLException("접수 상태의 주문만 삭제할 수 있습니다.");
                    }
                }
                try(PreparedStatement ps=con.prepareStatement("DELETE FROM ORDER_ITEM WHERE ORDER_ID=?")) {
                    ps.setLong(1,orderId); ps.executeUpdate();
                }
                try(PreparedStatement ps=con.prepareStatement("DELETE FROM \"ORDER\" WHERE ORDER_ID=?")) {
                    ps.setLong(1,orderId); ps.executeUpdate();
                }
                con.commit();
            } catch(SQLException e) {
                con.rollback(); throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public ArrayList<String[]> selectDailySales() throws SQLException {
        String sql="SELECT TO_CHAR(O.ORDER_DATETIME,'YYYY-MM-DD') SALES_DATE, "
                + "SUM(I.QUANTITY*I.UNIT_PRICE) SALES_AMOUNT FROM \"ORDER\" O "
                + "JOIN ORDER_ITEM I ON O.ORDER_ID=I.ORDER_ID WHERE O.ORDER_STATUS='완료' "
                + "GROUP BY TO_CHAR(O.ORDER_DATETIME,'YYYY-MM-DD') ORDER BY SALES_DATE DESC";
        return statistics(sql,2);
    }
    public ArrayList<String[]> selectMenuSales() throws SQLException {
        String sql="SELECT M.MENU_ID,M.MENU_NAME,SUM(I.QUANTITY),SUM(I.QUANTITY*I.UNIT_PRICE) "
                + "FROM \"ORDER\" O JOIN ORDER_ITEM I ON O.ORDER_ID=I.ORDER_ID "
                + "JOIN MENU M ON I.MENU_ID=M.MENU_ID WHERE O.ORDER_STATUS='완료' "
                + "GROUP BY M.MENU_ID,M.MENU_NAME ORDER BY SUM(I.QUANTITY) DESC,M.MENU_ID";
        return statistics(sql,4);
    }
    private ArrayList<String[]> statistics(String sql,int columns) throws SQLException {
        ArrayList<String[]> list=new ArrayList<String[]>();
        try(Connection con=JDBCConnector.getConnection(); PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()) {
            while(rs.next()) {
                String[] row=new String[columns];
                for(int i=0;i<columns;i++) row[i]=rs.getString(i+1);
                list.add(row);
            }
        }
        return list;
    }
}
