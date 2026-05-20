package dao;

import database.dbconnect;
import model.Loginmodel;

import java.sql.*;

public class LoginDao {
    public Loginmodel kiemTraDangNhap(String tenDangNhap, String matKhau) {
        Loginmodel taiKhoan = null;
        String sql = "SELECT * FROM TaiKhoan WHERE TenDangNhap = ? AND MatKhau = ?";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tenDangNhap);
            pstmt.setString(2, matKhau);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                taiKhoan = new Loginmodel();
                taiKhoan.setTenDangNhap(rs.getString("TenDangNhap"));
                taiKhoan.setMatKhau(rs.getString("MatKhau"));
                taiKhoan.setMaNV(rs.getInt("MaNV"));
                taiKhoan.setQuyen(rs.getString("Quyen"));
                taiKhoan.setTrangThai(rs.getString("TrangThai"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return taiKhoan;
    }
}