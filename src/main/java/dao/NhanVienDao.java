package dao;

import database.dbconnect;
import model.NhanVienModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDao {

    // ============================================================
    // LẤY DANH SÁCH NHÂN VIÊN (bao gồm trạng thái khuôn mặt)
    // ============================================================
    public List<NhanVienModel> layDanhSachNhanVien() {
        List<NhanVienModel> list = new ArrayList<>();
        // Chỉ lấy AnhKhuonMat để hiển thị preview, không lấy DuLieuKhuonMat (nặng)
        String sql = "SELECT MaNV, TenNV, SoDienThoai, Email, DiaChi, NgayVaoLam, TrangThai, AnhKhuonMat FROM NhanVien";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new NhanVienModel(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getString("SoDienThoai"),
                        rs.getString("Email"),
                        rs.getString("DiaChi"),
                        rs.getDate("NgayVaoLam"),
                        rs.getString("TrangThai"),
                        rs.getBytes("AnhKhuonMat"),
                        null  // Không load DuLieuKhuonMat ở đây để tránh nặng bộ nhớ
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ============================================================
    // THÊM NHÂN VIÊN (chưa có khuôn mặt, đăng ký sau)
    // ============================================================
    public boolean themNhanVien(NhanVienModel nv) {
        String sql = "INSERT INTO NhanVien (TenNV, SoDienThoai, Email, DiaChi, NgayVaoLam, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nv.getTenNV());
            pstmt.setString(2, nv.getSoDienThoai());
            pstmt.setString(3, nv.getEmail());
            pstmt.setString(4, nv.getDiaChi());
            pstmt.setDate(5, nv.getNgayVaoLam());
            pstmt.setString(6, nv.getTrangThai());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // SỬA THÔNG TIN NHÂN VIÊN (không đụng dữ liệu khuôn mặt)
    // ============================================================
    public boolean suaNhanVien(NhanVienModel nv) {
        String sql = "UPDATE NhanVien SET TenNV = ?, SoDienThoai = ?, Email = ?, DiaChi = ?, NgayVaoLam = ?, TrangThai = ? WHERE MaNV = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nv.getTenNV());
            pstmt.setString(2, nv.getSoDienThoai());
            pstmt.setString(3, nv.getEmail());
            pstmt.setString(4, nv.getDiaChi());
            pstmt.setDate(5, nv.getNgayVaoLam());
            pstmt.setString(6, nv.getTrangThai());
            pstmt.setInt(7, nv.getMaNV());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // XÓA NHÂN VIÊN
    // ============================================================
    public boolean xoaNhanVien(int maNV) {
        String sql = "DELETE FROM NhanVien WHERE MaNV = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNV);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // LƯU DỮ LIỆU KHUÔN MẶT (ảnh + vector đặc trưng)
    // Gọi sau khi chụp ảnh từ webcam và trích xuất đặc trưng
    // ============================================================
    public boolean luuDuLieuKhuonMat(int maNV, byte[] anhKhuonMat, String duLieuKhuonMat) {
        String sql = "UPDATE NhanVien SET AnhKhuonMat = ?, DuLieuKhuonMat = ? WHERE MaNV = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBytes(1, anhKhuonMat);
            pstmt.setString(2, duLieuKhuonMat);
            pstmt.setInt(3, maNV);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // XÓA DỮ LIỆU KHUÔN MẶT CỦA MỘT NHÂN VIÊN
    // ============================================================
    public boolean xoaDuLieuKhuonMat(int maNV) {
        String sql = "UPDATE NhanVien SET AnhKhuonMat = NULL, DuLieuKhuonMat = NULL, FaceEncoding = NULL WHERE MaNV = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNV);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // LẤY DỮ LIỆU KHUÔN MẶT TẤT CẢ NHÂN VIÊN (dùng cho module chấm công)
    // Trả về danh sách chỉ gồm MaNV + DuLieuKhuonMat để so khớp
    // ============================================================
    public List<NhanVienModel> layDuLieuKhuonMatTatCa() {
        List<NhanVienModel> list = new ArrayList<>();
        String sql = "SELECT MaNV, TenNV, DuLieuKhuonMat FROM NhanVien WHERE DuLieuKhuonMat IS NOT NULL";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                NhanVienModel nv = new NhanVienModel();
                nv.setMaNV(rs.getInt("MaNV"));
                nv.setTenNV(rs.getString("TenNV"));
                nv.setDuLieuKhuonMat(rs.getString("DuLieuKhuonMat"));
                list.add(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}