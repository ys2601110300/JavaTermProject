package cafe.view;

import cafe.domain.Customer;
import cafe.domain.Menu;
import cafe.domain.OrderItem;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigInteger;
import java.util.ArrayList;

public class OrderPanel extends JPanel {
    public JTextField orderId=new JTextField(),quantity=new JTextField("1");
    public JComboBox<Customer> customer=new JComboBox<Customer>();
    public JComboBox<Menu> menu=new JComboBox<Menu>();
    public JButton btnRefresh=new JButton("회원 / 메뉴 새로고침"),btnAdd=new JButton("장바구니 담기");
    public JButton btnRemove=new JButton("선택 메뉴 빼기"),btnClear=new JButton("장바구니 비우기"),btnSave=new JButton("주문 등록");
    public DefaultTableModel model=ViewUtil.model(new String[]{"메뉴 ID","메뉴명","수량","예상 단가 (원)","예상 금액 (원)"});
    public JTable table=ViewUtil.table(model);
    public JLabel total=new JLabel("예상 총액: 0원",SwingConstants.RIGHT);
    private ArrayList<OrderItem> cart=new ArrayList<OrderItem>();
    public OrderPanel() {
        setLayout(new BorderLayout(0,8));setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JPanel top=new JPanel(new BorderLayout());
        top.add(ViewUtil.form(new String[]{"주문 ID","회원","판매 중인 메뉴","수량"},
                new JComponent[]{orderId,customer,menu,quantity}),BorderLayout.CENTER);
        top.add(ViewUtil.buttons(new JButton[]{btnRefresh,btnAdd}),BorderLayout.SOUTH);add(top,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout(0,8));
        JPanel notes=new JPanel(new GridLayout(3,1,0,5));
        total.setFont(total.getFont().deriveFont(Font.BOLD,18f));notes.add(total);
        notes.add(new JLabel("같은 메뉴를 다시 담으면 수량을 합칩니다. 주문 ID는 직접 입력합니다."));
        notes.add(new JLabel("등록할 때 DB의 현재 메뉴 가격을 주문단가로 저장합니다."));
        bottom.add(notes,BorderLayout.CENTER);bottom.add(ViewUtil.buttons(new JButton[]{btnRemove,btnClear,btnSave}),BorderLayout.SOUTH);add(bottom,BorderLayout.SOUTH);
        btnAdd.addActionListener(e -> {
            try{addMenu();}catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"입력 확인",JOptionPane.WARNING_MESSAGE);}
        });
        btnRemove.addActionListener(e -> {int row=table.getSelectedRow();if(row>=0){cart.remove(row);showCart();}});
        btnClear.addActionListener(e -> clearCart());
    }
    public void setOptions(ArrayList<Customer> users,ArrayList<Menu> menus) {
        Customer previous=(Customer)customer.getSelectedItem();
        customer.removeAllItems();
        for(int i=0;i<users.size();i++) {
            Customer c=users.get(i);customer.addItem(c);
            if(previous!=null && previous.getUserId()==c.getUserId())customer.setSelectedItem(c);
        }
        menu.removeAllItems();for(int i=0;i<menus.size();i++)menu.addItem(menus.get(i));
    }
    public void addMenu() {
        Menu m=(Menu)menu.getSelectedItem();
        if(m==null)throw new IllegalArgumentException("판매 중인 메뉴를 먼저 등록해 주세요.");
        long count=ViewUtil.number(quantity,"수량",1);
        for(int i=0;i<cart.size();i++) {
            if(cart.get(i).getMenuId()==m.getMenuId()) {
                long sum=cart.get(i).getQuantity()+count;
                if(sum>9999999999L)throw new IllegalArgumentException("합산한 수량이 허용 범위를 넘습니다.");
                cart.get(i).setQuantity(sum);showCart();return;
            }
        }
        OrderItem item=new OrderItem();item.setMenuId(m.getMenuId());item.setMenuName(m.getMenuName());
        item.setQuantity(count);item.setUnitPrice(m.getPrice());cart.add(item);showCart();
    }
    private void showCart() {
        model.setRowCount(0);BigInteger sum=BigInteger.ZERO;
        for(int i=0;i<cart.size();i++) {
            OrderItem item=cart.get(i);String amount=ViewUtil.amount(item.getQuantity(),item.getUnitPrice());
            model.addRow(new Object[]{item.getMenuId(),item.getMenuName(),item.getQuantity(),item.getUnitPrice(),amount});
            sum=sum.add(new BigInteger(amount));
        }
        total.setText("예상 총액: "+sum+"원");
    }
    public long getOrderId(){return ViewUtil.number(orderId,"주문 ID",1);}
    public long getUserId(){Customer c=(Customer)customer.getSelectedItem();if(c==null)throw new IllegalArgumentException("회원을 먼저 등록하고 선택하세요.");return c.getUserId();}
    public ArrayList<OrderItem> getItems(){return cart;}
    public void clearCart(){cart.clear();showCart();quantity.setText("1");}
    public void clearAfterSave(){clearCart();orderId.setText("");}
}
