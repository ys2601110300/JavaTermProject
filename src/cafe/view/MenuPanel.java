package cafe.view;

import cafe.domain.Menu;
import cafe.domain.MenuCategory;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MenuPanel extends JPanel {
    public JTextField search=new JTextField(23),id=new JTextField(),name=new JTextField(),price=new JTextField();
    public JComboBox<MenuCategory> category=new JComboBox<MenuCategory>();
    public JComboBox<String> status=new JComboBox<String>(new String[]{"판매 중","판매 중단"});
    public JButton btnSearch=new JButton("검색 / 새로고침"),btnInsert=new JButton("메뉴 등록"),btnUpdate=new JButton("메뉴 수정");
    public JButton btnDelete=new JButton("메뉴 삭제"),btnClear=new JButton("새 입력");
    public DefaultTableModel model=ViewUtil.model(new String[]{"메뉴 ID","메뉴명","분류 ID","분류명","가격 (원)","판매상태"});
    public JTable table=ViewUtil.table(model);
    public MenuPanel() {
        setLayout(new BorderLayout());setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(ViewUtil.search(search,btnSearch),BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.add(ViewUtil.form(new String[]{"메뉴 ID","메뉴명","분류","가격 (원)","판매상태"},
                new JComponent[]{id,name,category,price,status}),BorderLayout.CENTER);
        bottom.add(ViewUtil.buttons(new JButton[]{btnClear,btnInsert,btnUpdate,btnDelete}),BorderLayout.SOUTH);add(bottom,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row=table.getSelectedRow();
            if(!e.getValueIsAdjusting() && row>=0) {
                id.setText(model.getValueAt(row,0).toString());id.setEditable(false);
                name.setText(model.getValueAt(row,1).toString());price.setText(model.getValueAt(row,4).toString());
                status.setSelectedItem(model.getValueAt(row,5).toString());
                long categoryId=Long.parseLong(model.getValueAt(row,2).toString());
                for(int i=0;i<category.getItemCount();i++) {
                    if(category.getItemAt(i).getCategoryId()==categoryId)category.setSelectedIndex(i);
                }
            }
        });
        btnClear.addActionListener(e -> clear());
    }
    public void setCategories(ArrayList<MenuCategory> list) {
        category.removeAllItems();for(int i=0;i<list.size();i++)category.addItem(list.get(i));
    }
    public void showList(ArrayList<Menu> list) {
        model.setRowCount(0);
        for(int i=0;i<list.size();i++) {
            Menu m=list.get(i);model.addRow(new Object[]{m.getMenuId(),m.getMenuName(),m.getCategoryId(),m.getCategoryName(),m.getPrice(),m.getSaleStatus()});
        }
        clear();
    }
    public Menu getMenu() {
        Menu m=new Menu();m.setMenuId(ViewUtil.number(id,"메뉴 ID",1));m.setMenuName(ViewUtil.required(name,"메뉴명",50));
        m.setPrice(ViewUtil.number(price,"가격",0));
        MenuCategory c=(MenuCategory)category.getSelectedItem();
        if(c==null)throw new IllegalArgumentException("분류를 먼저 등록하고 선택하세요.");
        m.setCategoryId(c.getCategoryId());m.setSaleStatus((String)status.getSelectedItem());return m;
    }
    public void requireSelection(){if(table.getSelectedRow()<0)throw new IllegalArgumentException("목록에서 메뉴를 선택하세요.");}
    public void clear(){table.clearSelection();id.setText("");id.setEditable(true);name.setText("");price.setText("");status.setSelectedIndex(0);}
}
