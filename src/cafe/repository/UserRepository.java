package cafe.repository;

import cafe.domain.Customer;
import java.sql.*;
import java.util.ArrayList;

public class UserRepository {
    public ArrayList<Customer> select(String word) throws SQLException {
        ArrayList<Customer> list = new ArrayList<Customer>();
        String sql = "SELECT USER_ID, USER_NAME, PHONE_NUMBER, JOIN_DATE FROM \"USER\" "
                + "WHERE USER_NAME LIKE ? OR PHONE_NUMBER LIKE ? OR TO_CHAR(USER_ID) LIKE ? ORDER BY USER_ID";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + word + "%");
            ps.setString(2, "%" + word + "%");
            ps.setString(3, "%" + word + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer c = new Customer();
                    c.setUserId(rs.getLong("USER_ID"));
                    c.setUserName(rs.getString("USER_NAME"));
                    c.setPhoneNumber(rs.getString("PHONE_NUMBER"));
                    c.setJoinDate(rs.getDate("JOIN_DATE").toString());
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void insert(Customer c) throws SQLException {
        String sql = "INSERT INTO \"USER\" (USER_ID, USER_NAME, PHONE_NUMBER) VALUES (?, ?, ?)";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, c.getUserId()); ps.setString(2, c.getUserName()); ps.setString(3, c.getPhoneNumber());
            ps.executeUpdate();
        }
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE \"USER\" SET USER_NAME=?, PHONE_NUMBER=? WHERE USER_ID=?";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getUserName()); ps.setString(2, c.getPhoneNumber()); ps.setLong(3, c.getUserId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long id) throws SQLException {
        try (Connection con = JDBCConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM \"USER\" WHERE USER_ID=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
