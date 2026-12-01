package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.UserProfile;
import util.PasswordUtil;

public class ProfileDAO {

    public UserProfile getByUserId(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, nama_lengkap, "
                + "email, no_hp, foto_profil FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserProfile(
                            rs.getInt("id_user"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("aktif"),
                            rs.getString("nama_lengkap"),
                            rs.getString("email"),
                            rs.getString("no_hp"),
                            rs.getString("foto_profil"));
                }
            }
        }
        return null;
    }

    public boolean updateProfile(int idUser, String nama, String email,
            String noHp, String foto) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, "
                + "foto_profil=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, noHp);
            ps.setString(4, foto);
            ps.setInt(5, idUser);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean changePassword(int idUser, char[] oldPassword,
            char[] newPassword) throws SQLException {
        String select = "SELECT password_hash FROM users WHERE id_user=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(
                        oldPassword, rs.getString("password_hash"))) {
                    return false;
                }
            }
        }

        String update = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(update)) {
            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setInt(2, idUser);
            return ps.executeUpdate() == 1;
        }
    }
}
