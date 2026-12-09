package cafe.view;

import cafe.domain.CafeOrder;
import cafe.domain.OrderItem;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class OrderHistoryPanel extends JPanel {
    public JTextField search=new JTextField(16);
    public JComboBox<String> status=new JComboBox<String>(new String[]{"전체","접수","제조 중","완료"});
    public JButton btnSearch=new JButton("검색 / 새로고침"),btnNext=new JButton("다음 상태로 변경"),btnDelete=new JButton("접수 주문 삭제");
    public DefaultTableModel model=ViewUtil.model(new String[]{"주문 ID","회원 ID","회원 이름","주문일시","주문상태","총액 (원)"});
    public DefaultTableModel detailModel=ViewUtil.model(new String[]{"메뉴 ID","메뉴명","수량","주문단가 (원)","금액 (원)"});
    public JTable table=ViewUtil.table(model),detailTable=ViewUtil.table(detailModel);
    public JLabel detailLabel=new JLabel("주문을 선택하면 상세 메뉴를 볼 수 있습니다.");
    public OrderHistoryPanel() {
        setLayout(new BorderLayout(0,8));setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("주문 ID / 회원 이름"));top.add(search);top.add(status);top.add(btnSearch);add(top,BorderLayout.NORTH);
        JPanel tables=new JPanel(new GridLayout(2,1,0,10));tables.add(new JScrollPane(table));
        JPanel details=new JPanel(new BorderLayout(0,6));details.add(detailLabel,BorderLayout.NORTH);details.add(new JScrollPane(detailTable),BorderLayout.CENTER);
        tables.add(details);add(tables,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.add(new JLabel("접수 → 제조 중 → 완료 순서로 처리합니다. 저장된 메뉴와 수량은 변경하지 않습니다."),BorderLayout.NORTH);
        bottom.add(ViewUtil.buttons(new JButton[]{btnNext,btnDelete}),BorderLayout.SOUTH);add(bottom,BorderLayout.SOUTH);
        btnNext.setEnabled(false);btnDelete.setEnabled(false);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row=table.getSelectedRow();
            if(row>=0){String s=model.getValueAt(row,4).toString();btnNext.setEnabled(!"완료".equals(s));btnDelete.setEnabled("접수".equals(s));}
            else{btnNext.setEnabled(false);btnDelete.setEnabled(false);detailModel.setRowCount(0);detailLabel.setText("주문을 선택하면 상세 메뉴를 볼 수 있습니다.");}
        });
    }
    public void showList(ArrayList<CafeOrder> list) {
        model.setRowCount(0);detailModel.setRowCount(0);
        for(int i=0;i<list.size();i++) {
            CafeOrder o=list.get(i);model.addRow(new Object[]{o.getOrderId(),o.getUserId(),o.getUserName(),o.getOrderDatetime(),o.getOrderStatus(),o.getTotalAmount()});
        }
    }
    public long getSelectedId(){int row=table.getSelectedRow();if(row<0)throw new IllegalArgumentException("주문을 선택하세요.");return Long.parseLong(model.getValueAt(row,0).toString());}
    public String getSelectedStatus(){getSelectedId();return model.getValueAt(table.getSelectedRow(),4).toString();}
    public void showItems(long id,ArrayList<OrderItem> list){
        detailModel.setRowCount(0);detailLabel.setText("주문 "+id+" 상세");
        for(int i=0;i<list.size();i++) {
            OrderItem item=list.get(i);detailModel.addRow(new Object[]{item.getMenuId(),item.getMenuName(),item.getQuantity(),item.getUnitPrice(),ViewUtil.amount(item.getQuantity(),item.getUnitPrice())});
        }
    }
}
