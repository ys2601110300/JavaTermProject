package cafe.view;

import cafe.domain.MenuCategory;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class CategoryPanel extends JPanel {
    public JTextField search=new JTextField(23),id=new JTextField(),name=new JTextField();
    public JButton btnSearch=new JButton("검색 / 새로고침"),btnInsert=new JButton("분류 등록"),btnUpdate=new JButton("분류 수정");
    public JButton btnDelete=new JButton("분류 삭제"),btnClear=new JButton("새 입력");
    public DefaultTableModel model=ViewUtil.model(new String[]{"분류 ID","분류명"});
    public JTable table=ViewUtil.table(model);
    public CategoryPanel() {
        setLayout(new BorderLayout());setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(ViewUtil.search(search,btnSearch),BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.add(ViewUtil.form(new String[]{"분류 ID","분류명"},new JComponent[]{id,name}),BorderLayout.CENTER);
        bottom.add(ViewUtil.buttons(new JButton[]{btnClear,btnInsert,btnUpdate,btnDelete}),BorderLayout.SOUTH);add(bottom,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row=table.getSelectedRow();
            if(!e.getValueIsAdjusting() && row>=0) {
                id.setText(model.getValueAt(row,0).toString());id.setEditable(false);name.setText(model.getValueAt(row,1).toString());
            }
        });
        btnClear.addActionListener(e -> clear());
    }
    public void showList(ArrayList<MenuCategory> list) {
        model.setRowCount(0);
        for(int i=0;i<list.size();i++)model.addRow(new Object[]{list.get(i).getCategoryId(),list.get(i).getCategoryName()});
        clear();
    }
    public MenuCategory getCategory() {
        MenuCategory c=new MenuCategory();c.setCategoryId(ViewUtil.number(id,"분류 ID",1));c.setCategoryName(ViewUtil.required(name,"분류명",30));return c;
    }
    public void requireSelection() {if(table.getSelectedRow()<0)throw new IllegalArgumentException("목록에서 분류를 선택하세요.");}
    public void clear(){table.clearSelection();id.setText("");id.setEditable(true);name.setText("");}
}
