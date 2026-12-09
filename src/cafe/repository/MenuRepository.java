package cafe.repository;

import cafe.domain.Menu;
import java.sql.*;
import java.util.ArrayList;

public class MenuRepository {
    public ArrayList<Menu> select(String word, boolean sellingOnly) throws SQLException {
        ArrayList<Menu> list = new ArrayList<Menu>();
        String sql = "SELECT M.MENU_ID, M.CATEGORY_ID, C.CATEGORY_NAME, M.MENU_NAME, M.PRICE, M.SALE_STATUS "
                + "FROM MENU M JOIN MENU_CATEGORY C ON M.CATEGORY_ID=C.CATEGORY_ID "
                + "WHERE (M.MENU_NAME LIKE ? OR C.CATEGORY_NAME LIKE ? OR TO_CHAR(M.MENU_ID) LIKE ?) ";
        if (sellingOnly) sql += "AND M.SALE_STATUS='판매 중' ";
        sql += "ORDER BY M.MENU_ID";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i=1; i<=3; i++) ps.setString(i, "%" + word + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu m = new Menu();
                    m.setMenuId(rs.getLong(1)); m.setCategoryId(rs.getLong(2)); m.setCategoryName(rs.getString(3));
                    m.setMenuName(rs.getString(4)); m.setPrice(rs.getLong(5)); m.setSaleStatus(rs.getString(6)); list.add(m);
                }
            }
        }
        return list;
    }
    public void insert(Menu m) throws SQLException {
        String sql = "INSERT INTO MENU (MENU_ID, CATEGORY_ID, MENU_NAME, PRICE, SALE_STATUS) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1,m.getMenuId()); ps.setLong(2,m.getCategoryId()); ps.setString(3,m.getMenuName());
            ps.setLong(4,m.getPrice()); ps.setString(5,m.getSaleStatus()); ps.executeUpdate();
        }
    }
    public boolean update(Menu m) throws SQLException {
        String sql = "UPDATE MENU SET CATEGORY_ID=?, MENU_NAME=?, PRICE=?, SALE_STATUS=? WHERE MENU_ID=?";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1,m.getCategoryId()); ps.setString(2,m.getMenuName()); ps.setLong(3,m.getPrice());
            ps.setString(4,m.getSaleStatus()); ps.setLong(5,m.getMenuId()); return ps.executeUpdate()==1;
        }
    }
    public boolean delete(long id) throws SQLException {
        try (Connection con = JDBCConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM MENU WHERE MENU_ID=?")) {
            ps.setLong(1,id); return ps.executeUpdate()==1;
        }
    }
}
