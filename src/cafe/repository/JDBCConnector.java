package cafe.repository;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// 수업의 JDBCConnector와 같은 연결 방식이다. 비밀번호는 소스에 적지 않는다.
public class JDBCConnector {
    private static String url = "jdbc:oracle:thin:@localhost:1522:xe";
    private static String user = "C##DBSOFT";
    private static String password = "";

    public static void configure(String newUrl, String newUser, String newPassword) {
        url = newUrl.trim();
        user = newUser.trim();
        password = newPassword;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC 드라이버가 없습니다. lib/ojdbc17.jar를 확인하세요.", e);
        }
        Properties options = new Properties();
        options.setProperty("user", user);
        options.setProperty("password", password);
        options.setProperty("oracle.net.CONNECT_TIMEOUT", "5000");
        options.setProperty("oracle.jdbc.ReadTimeout", "15000");
        return DriverManager.getConnection(url, options);
    }

    public static void loadSettings() {
        Properties settings = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            settings.load(in);
            configure(settings.getProperty("db.url", url), settings.getProperty("db.user", user),
                    settings.getProperty("db.password", ""));
        } catch (IOException e) {
            // 첫 실행에는 설정 파일이 없으므로 접속 창에서 입력한다.
        }
    }

    public static void saveSettings() throws IOException {
        Properties settings = new Properties();
        settings.setProperty("db.url", url);
        settings.setProperty("db.user", user);
        settings.setProperty("db.password", password);
        try (FileOutputStream out = new FileOutputStream("db.properties")) {
            settings.store(out, "Local Oracle settings - excluded from Git");
        }
    }

    public static String getUrl() { return url; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }

    public static void checkTables() throws SQLException {
        String sql = "SELECT COUNT(*) FROM USER_TABLES WHERE TABLE_NAME IN "
                + "('USER', 'MENU_CATEGORY', 'MENU', 'ORDER', 'ORDER_ITEM')";
        try (Connection con = getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) != 5) {
                throw new SQLException("접속한 계정에 카페 테이블 5개가 필요합니다.\n"
                        + "SQL Developer에서 sql/01_create_tables.sql을 먼저 실행하세요.");
            }
        }
    }
}
