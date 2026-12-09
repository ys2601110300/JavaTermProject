package cafe.repository;

import cafe.domain.MenuCategory;
import java.sql.*;
import java.util.ArrayList;

public class CategoryRepository {
    public ArrayList<MenuCategory> select(String word) throws SQLException {
        ArrayList<MenuCategory> list = new ArrayList<MenuCategory>();
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME FROM MENU_CATEGORY "
                + "WHERE CATEGORY_NAME LIKE ? OR TO_CHAR(CATEGORY_ID) LIKE ? ORDER BY CATEGORY_ID";
        try (Connection con = JDBCConnector.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + word + "%"); ps.setString(2, "%" + word + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MenuCategory c = new MenuCategory();
                    c.setCategoryId(rs.getLong(1)); c.setCategoryName(rs.getString(2)); list.add(c);
                }
            }
        }
        return list;
    }
    public void insert(MenuCategory c) throws SQLException {
        try (Connection con = JDBCConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO MENU_CATEGORY VALUES (?, ?)")) {
            ps.setLong(1, c.getCategoryId()); ps.setString(2, c.getCategoryName()); ps.executeUpdate();
        }
    }
    public boolean update(MenuCategory c) throws SQLException {
        try (Connection con = JDBCConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE MENU_CATEGORY SET CATEGORY_NAME=? WHERE CATEGORY_ID=?")) {
            ps.setString(1, c.getCategoryName()); ps.setLong(2, c.getCategoryId()); return ps.executeUpdate() == 1;
        }
    }
    public boolean delete(long id) throws SQLException {
        try (Connection con = JDBCConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM MENU_CATEGORY WHERE CATEGORY_ID=?")) {
            ps.setLong(1, id); return ps.executeUpdate() == 1;
        }
    }
}
