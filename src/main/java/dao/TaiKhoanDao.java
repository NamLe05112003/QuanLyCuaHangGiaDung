package dao;

import database.dbconnect;
import model.TaiKhoanModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaiKhoanDao {

    // 1. LẤY DANH SÁCH NHÂN VIÊN ĐỂ ĐỔ VÀO COMBOBOX
    public Map<String, Integer> layDanhSachNhanVien() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT MaNV, TenNV FROM NhanVien";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                // Hiển thị dạng: "Nguyễn Văn A - 1"
                map.put(rs.getString("TenNV") + " - " + rs.getInt("MaNV"), rs.getInt("MaNV"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // 2. LẤY DANH SÁCH TÀI KHOẢN (Sử dụng JOIN để lấy TenNV)
    public List<TaiKhoanModel> layDanhSachTaiKhoan() {
        List<TaiKhoanModel> list = new ArrayList<>();
        String sql = "SELECT tk.*, nv.TenNV FROM TaiKhoan tk LEFT JOIN NhanVien nv ON tk.MaNV = nv.MaNV";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                TaiKhoanModel tk = new TaiKhoanModel();
                tk.setTenDangNhap(rs.getString("TenDangNhap"));
                tk.setMatKhau(rs.getString("MatKhau"));
                tk.setMaNV(rs.getInt("MaNV"));
                tk.setTenNV(rs.getString("TenNV")); // Lấy tên từ bảng NhanVien
                tk.setQuyen(rs.getString("Quyen"));
                tk.setTrangThai(rs.getString("TrangThai"));
                list.add(tk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 3. THÊM TÀI KHOẢN MỚI
    public boolean themTaiKhoan(TaiKhoanModel tk) {
        String sql = "INSERT INTO TaiKhoan (TenDangNhap, MatKhau, MaNV, Quyen, TrangThai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tk.getTenDangNhap());
            pstmt.setString(2, tk.getMatKhau());
            pstmt.setInt(3, tk.getMaNV());
            pstmt.setString(4, tk.getQuyen());
            pstmt.setString(5, tk.getTrangThai());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. CẬP NHẬT TÀI KHOẢN
    public boolean suaTaiKhoan(TaiKhoanModel tk) {
        String sql = "UPDATE TaiKhoan SET MatKhau = ?, MaNV = ?, Quyen = ?, TrangThai = ? WHERE TenDangNhap = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tk.getMatKhau());
            pstmt.setInt(2, tk.getMaNV());
            pstmt.setString(3, tk.getQuyen());
            pstmt.setString(4, tk.getTrangThai());
            pstmt.setString(5, tk.getTenDangNhap());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. NÚT ĐỔI TRẠNG THÁI NHANH (Bật/Tắt khóa tài khoản)
    public boolean capNhatTrangThai(String tenDangNhap, String trangThaiMoi) {
        String sql = "UPDATE TaiKhoan SET TrangThai = ? WHERE TenDangNhap = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trangThaiMoi);
            pstmt.setString(2, tenDangNhap);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. XÓA TÀI KHOẢN
    public boolean xoaTaiKhoan(String tenDangNhap) {
        String sql = "DELETE FROM TaiKhoan WHERE TenDangNhap = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tenDangNhap);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}