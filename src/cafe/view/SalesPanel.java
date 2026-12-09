package cafe.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SalesPanel extends JPanel {
    public JButton btnRefresh=new JButton("판매 통계 새로고침");
    public DefaultTableModel dailyModel=ViewUtil.model(new String[]{"주문 날짜","매출액 (원)"});
    public DefaultTableModel menuModel=ViewUtil.model(new String[]{"메뉴 ID","메뉴명","판매 수량","매출액 (원)"});
    public SalesPanel(){
        setLayout(new BorderLayout(0,10));setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel top=new JPanel(new BorderLayout());top.add(new JLabel("완료된 주문만 집계합니다. 날짜는 주문일시 기준입니다."),BorderLayout.WEST);
        top.add(btnRefresh,BorderLayout.EAST);add(top,BorderLayout.NORTH);
        JPanel tables=new JPanel(new GridLayout(2,1,0,14));
        JPanel daily=new JPanel(new BorderLayout());daily.add(new JLabel("날짜별 매출"),BorderLayout.NORTH);daily.add(new JScrollPane(ViewUtil.table(dailyModel)),BorderLayout.CENTER);
        JPanel menus=new JPanel(new BorderLayout());menus.add(new JLabel("메뉴별 판매 수량과 매출"),BorderLayout.NORTH);menus.add(new JScrollPane(ViewUtil.table(menuModel)),BorderLayout.CENTER);
        tables.add(daily);tables.add(menus);add(tables,BorderLayout.CENTER);
    }
    public void showDaily(ArrayList<String[]> rows){dailyModel.setRowCount(0);for(int i=0;i<rows.size();i++)dailyModel.addRow(rows.get(i));}
    public void showMenu(ArrayList<String[]> rows){menuModel.setRowCount(0);for(int i=0;i<rows.size();i++)menuModel.addRow(rows.get(i));}
}
