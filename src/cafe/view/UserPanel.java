package cafe.view;

import cafe.domain.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class UserPanel extends JPanel {
    public JTextField search=new JTextField(23);
    public JButton btnSearch=new JButton("검색 / 새로고침");
    public JButton btnInsert=new JButton("회원 등록"),btnUpdate=new JButton("회원 수정");
    public JButton btnDelete=new JButton("회원 삭제"),btnClear=new JButton("새 입력");
    public JTextField id=new JTextField(),name=new JTextField(),phone=new JTextField();
    public DefaultTableModel model=ViewUtil.model(new String[]{"회원 ID","회원 이름","연락처","가입일"});
    public JTable table=ViewUtil.table(model);
    public UserPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(ViewUtil.search(search,btnSearch),BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.add(ViewUtil.form(new String[]{"회원 ID","회원 이름","연락처"},new JComponent[]{id,name,phone}),BorderLayout.CENTER);
        bottom.add(ViewUtil.buttons(new JButton[]{btnClear,btnInsert,btnUpdate,btnDelete}),BorderLayout.SOUTH);
        add(bottom,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row=table.getSelectedRow();
            if(!e.getValueIsAdjusting() && row>=0) {
                id.setText(model.getValueAt(row,0).toString());id.setEditable(false);
                name.setText(model.getValueAt(row,1).toString());phone.setText(model.getValueAt(row,2).toString());
            }
        });
        btnClear.addActionListener(e -> clear());
    }
    public void showList(ArrayList<Customer> list) {
        model.setRowCount(0);
        for(int i=0;i<list.size();i++) {
            Customer c=list.get(i);model.addRow(new Object[]{c.getUserId(),c.getUserName(),c.getPhoneNumber(),c.getJoinDate()});
        }
        clear();
    }
    public Customer getCustomer() {
        Customer c=new Customer();c.setUserId(ViewUtil.number(id,"회원 ID",1));
        c.setUserName(ViewUtil.required(name,"회원 이름",30));c.setPhoneNumber(ViewUtil.required(phone,"연락처",20));return c;
    }
    public void requireSelection() { if(table.getSelectedRow()<0) throw new IllegalArgumentException("목록에서 회원을 선택하세요."); }
    public void clear() { table.clearSelection();id.setText("");id.setEditable(true);name.setText("");phone.setText(""); }
}
