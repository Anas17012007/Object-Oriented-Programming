import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.SimpleTimeZone;
import java.util.TimeZone;

public class BarangDAO {
    private static final String URL =
            "jdbc:mysql://localhost:3306/toko_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "";

    static {
        try {
            ZoneId.systemDefault();
        } catch (Throwable ignored) {
            TimeZone.setDefault(new SimpleTimeZone(7 * 3600 * 1000, "+07:00"));
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public List<Barang> getAll() throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga FROM barang ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Barang(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("harga")
                ));
            }
        }
        return list;
    }

    public void insert(Barang b) throws SQLException {
        String sql = "INSERT INTO barang (nama, harga) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.getNama());
                ps.setInt(2, b.getHarga());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void update(Barang b) throws SQLException {
        String sql = "UPDATE barang SET nama = ?, harga = ? WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.getNama());
                ps.setInt(2, b.getHarga());
                ps.setInt(3, b.getId());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM barang WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Barang> searchSafe(String keyword) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga FROM barang WHERE nama LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Barang(
                            rs.getInt("id"),
                            rs.getString("nama"),
                            rs.getInt("harga")
                    ));
                }
            }
        }
        return list;
    }

    public List<Barang> searchVulnerable(String keyword) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga FROM barang WHERE nama = '" + keyword + "'";

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Barang(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("harga")
                ));
            }
        }
        return list;
    }
}
