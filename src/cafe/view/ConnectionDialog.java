package cafe.view;

import cafe.repository.JDBCConnector;
import javax.swing.*;
import java.sql.SQLException;
import java.io.IOException;

public class ConnectionDialog {
    public static boolean connect(JFrame owner) {
        JTextField url=new JTextField(JDBCConnector.getUrl(),32);
        JTextField user=new JTextField(JDBCConnector.getUser());
        JPasswordField password=new JPasswordField(JDBCConnector.getPassword());
        JCheckBox save=new JCheckBox("이 컴퓨터에 접속 설정 저장 (Git 업로드 제외)",true);
        JPanel fields=ViewUtil.form(new String[]{"JDBC URL","계정","비밀번호","설정 저장"},
                new JComponent[]{url,user,password,save});
        while(true) {
            int result=JOptionPane.showConfirmDialog(owner,fields,"카페 주문 관리 시스템 · Oracle 접속",
                    JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(result!=JOptionPane.OK_OPTION)return false;
            if(url.getText().trim().isEmpty() || user.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(owner,"JDBC URL과 계정을 입력하세요.");continue;
            }
            JDBCConnector.configure(url.getText(),user.getText(),new String(password.getPassword()));
            try {
                JDBCConnector.checkTables();
                if(save.isSelected()) {
                    try{JDBCConnector.saveSettings();}
                    catch(IOException e){JOptionPane.showMessageDialog(owner,"접속은 성공했지만 설정 파일은 저장하지 못했습니다.");}
                }
                return true;
            } catch(SQLException e) {
                JOptionPane.showMessageDialog(owner,"접속 또는 테이블 확인에 실패했습니다.\n"+e.getMessage(),"접속 확인",JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
