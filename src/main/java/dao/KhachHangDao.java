package dao;

import database.dbconnect;
import model.KhachHangModel;
import model.LichSuDiemModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDao {

    // 1. LẤY DANH SÁCH KHÁCH HÀNG
    public List<KhachHangModel> layDanhSachKhachHang() {
        List<KhachHangModel> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                KhachHangModel kh = new KhachHangModel();
                kh.setMaKH(rs.getInt("MaKH"));
                kh.setTenKH(rs.getString("TenKH"));
                kh.setSoDienThoai(rs.getString("SoDienThoai"));
                kh.setEmail(rs.getString("Email"));
                kh.setDiaChi(rs.getString("DiaChi"));
                kh.setDiemTichLuy(rs.getInt("DiemTichLuy"));
                if (rs.getTimestamp("NgayDangKy") != null) {
                    kh.setNgayDangKy(rs.getTimestamp("NgayDangKy").toLocalDateTime());
                }
                list.add(kh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. THÊM KHÁCH HÀNG (Điểm mặc định = 0)
    public boolean themKhachHang(KhachHangModel kh) {
        String sql = "INSERT INTO KhachHang (TenKH, SoDienThoai, Email, DiaChi, DiemTichLuy) VALUES (?, ?, ?, ?, 0)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, kh.getTenKH());
            pstmt.setString(2, kh.getSoDienThoai());
            pstmt.setString(3, kh.getEmail());
            pstmt.setString(4, kh.getDiaChi());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. SỬA KHÁCH HÀNG (Không cho phép sửa Điểm ở đây)
    public boolean suaKhachHang(KhachHangModel kh) {
        String sql = "UPDATE KhachHang SET TenKH=?, SoDienThoai=?, Email=?, DiaChi=? WHERE MaKH=?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, kh.getTenKH());
            pstmt.setString(2, kh.getSoDienThoai());
            pstmt.setString(3, kh.getEmail());
            pstmt.setString(4, kh.getDiaChi());
            pstmt.setInt(5, kh.getMaKH());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. XÓA KHÁCH HÀNG
    public boolean xoaKhachHang(int maKH) {
        String sql = "DELETE FROM KhachHang WHERE MaKH = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maKH);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. LẤY LỊCH SỬ ĐIỂM CỦA 1 KHÁCH HÀNG
    public List<LichSuDiemModel> layLichSuDiemTheoMaKH(int maKH) {
        List<LichSuDiemModel> list = new ArrayList<>();
        String sql = "SELECT LoaiGiaoDich, SoDiem, DiemConLai, GhiChu, DATE_FORMAT(ThoiGian, '%d/%m/%Y %H:%i') as ThoiGian " +
                "FROM LichSuDiem WHERE MaKH = ? ORDER BY ThoiGian DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maKH);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                LichSuDiemModel ls = new LichSuDiemModel();
                ls.setLoaiGiaoDich(rs.getString("LoaiGiaoDich"));
                ls.setSoDiem(rs.getInt("SoDiem"));
                ls.setDiemConLai(rs.getInt("DiemConLai"));
                ls.setGhiChu(rs.getString("GhiChu"));
                ls.setThoiGian(rs.getString("ThoiGian"));
                list.add(ls);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}