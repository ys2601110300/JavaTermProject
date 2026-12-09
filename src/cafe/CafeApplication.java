package cafe;

import cafe.controller.CafeController;
import cafe.repository.JDBCConnector;
import cafe.view.ConnectionDialog;
import javax.swing.*;
import java.awt.Font;

public class CafeApplication {
    public static void main(String[] args) {
        // 수업과 같은 Swing 실행 방식. 한글 글꼴을 통일한다.
        java.util.Enumeration<Object> keys=UIManager.getDefaults().keys();
        while(keys.hasMoreElements()) {
            Object key=keys.nextElement();
            if(UIManager.get(key) instanceof Font)UIManager.put(key,new Font("맑은 고딕",Font.PLAIN,14));
        }
        JDBCConnector.loadSettings();
        SwingUtilities.invokeLater(() -> {
            boolean connected=false;
            if(!JDBCConnector.getPassword().isEmpty()) {
                try{JDBCConnector.checkTables();connected=true;}catch(java.sql.SQLException e){/* 접속 창에서 다시 입력 */}
            }
            if(connected || ConnectionDialog.connect(null))new CafeController();
        });
    }
}
