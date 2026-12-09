package cafe.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigInteger;

public class ViewUtil {
    public static DefaultTableModel model(String[] headers) {
        return new DefaultTableModel(headers,0) {
            @Override public boolean isCellEditable(int row,int col) { return false; }
        };
    }
    public static JTable table(DefaultTableModel model) {
        JTable table=new JTable(model);
        table.setRowHeight(29);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return table;
    }
    public static JPanel form(String[] labels,JComponent[] inputs) {
        JPanel p=new JPanel(new GridLayout(labels.length,2,12,8));
        for(int i=0;i<labels.length;i++) { p.add(new JLabel(labels[i])); p.add(inputs[i]); }
        p.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        return p;
    }
    public static JPanel buttons(JButton[] buttons) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.RIGHT,9,8));
        for(int i=0;i<buttons.length;i++) p.add(buttons[i]);
        return p;
    }
    public static JPanel search(JTextField field,JButton button) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));
        p.add(new JLabel("검색어")); p.add(field); p.add(button); return p;
    }
    public static String required(JTextField field,String label,int max) {
        String text=field.getText().trim();
        if(text.isEmpty()) throw new IllegalArgumentException(label+"을(를) 입력해 주세요.");
        if(text.codePointCount(0,text.length())>max) throw new IllegalArgumentException(label+"은(는) "+max+"자 이내로 입력하세요.");
        return text;
    }
    public static long number(JTextField field,String label,long min) {
        try {
            long n=Long.parseLong(field.getText().trim());
            if(n<min || n>9999999999L) throw new NumberFormatException();
            return n;
        } catch(NumberFormatException e) {
            throw new IllegalArgumentException(label+"은(는) "+min+" 이상 9,999,999,999 이하의 정수로 입력하세요.");
        }
    }
    // 금액 계산은 큰 수의 주문도 잘리지 않도록 정수 금액으로 처리한다.
    public static String amount(long quantity,long unitPrice) {
        return BigInteger.valueOf(quantity).multiply(BigInteger.valueOf(unitPrice)).toString();
    }
}
