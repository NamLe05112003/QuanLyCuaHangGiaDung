package dao;

import database.dbconnect;
import model.ChiTietNhapKhoModel;
import model.QuanLyKhoModel;
import model.SanPhamModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuanLyKhoDao {

    public Map<String, Integer> layDanhSachNCC() {
        Map<String, Integer> map = new HashMap<>();
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT MaNCC, TenNCC FROM NhaCungCap");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) map.put(rs.getString("TenNCC"), rs.getInt("MaNCC"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    public Map<String, Integer> layDanhSachSP() {
        Map<String, Integer> map = new HashMap<>();
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT MaSP, TenSP FROM SanPham");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) map.put(rs.getString("TenSP"), rs.getInt("MaSP"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    public Map<String, Integer> layDanhSachDanhMuc() {
        Map<String, Integer> map = new HashMap<>();
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT MaDM, TenDM FROM DanhMuc");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) map.put(rs.getString("TenDM"), rs.getInt("MaDM"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    public int themSanPhamNhanh(SanPhamModel sp) {
        String sql = "INSERT INTO SanPham (TenSP, MaDM, HinhAnh, GiaBan, ThoiGianBaoHanh, SoLuongTon, TrangThai) VALUES (?, ?, ?, ?, ?, 0, ?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, sp.getTenSP());
            pstmt.setInt(2, sp.getMaDM());
            pstmt.setString(3, sp.getHinhAnh());
            pstmt.setDouble(4, sp.getGiaBan());
            pstmt.setInt(5, sp.getThoiGianBaoHanh());
            pstmt.setString(6, sp.getTrangThai());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean taoPhieuNhapKho(QuanLyKhoModel phieu, List<ChiTietNhapKhoModel> danhSachChiTiet) {
        String sqlPhieu = "INSERT INTO QuanLyKho (MaNV, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
        String sqlChiTiet = "INSERT INTO ChiTietNhapKho (MaNhapKho, MaSP, SoLuongNhap, DonGiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?)";
        String sqlCongTonKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";

        Connection conn = null;
        try {
            conn = dbconnect.getConnection();
            conn.setAutoCommit(false);

            int maPhieuMoi = 0;
            try (PreparedStatement pstmtPhieu = conn.prepareStatement(sqlPhieu, Statement.RETURN_GENERATED_KEYS)) {
                pstmtPhieu.setInt(1, 1);
                pstmtPhieu.setInt(2, phieu.getMaNCC());
                pstmtPhieu.setDouble(3, phieu.getTongTien());
                pstmtPhieu.executeUpdate();

                ResultSet rs = pstmtPhieu.getGeneratedKeys();
                if (rs.next()) maPhieuMoi = rs.getInt(1);
            }

            if (maPhieuMoi > 0) {
                try (PreparedStatement pstmtChiTiet = conn.prepareStatement(sqlChiTiet);
                     PreparedStatement pstmtTonKho = conn.prepareStatement(sqlCongTonKho)) {

                    for (ChiTietNhapKhoModel ct : danhSachChiTiet) {
                        pstmtChiTiet.setInt(1, maPhieuMoi);
                        pstmtChiTiet.setInt(2, ct.getMaSP());
                        pstmtChiTiet.setInt(3, ct.getSoLuongNhap());
                        pstmtChiTiet.setDouble(4, ct.getDonGiaNhap());
                        pstmtChiTiet.setDouble(5, ct.getThanhTien());
                        pstmtChiTiet.addBatch();

                        pstmtTonKho.setInt(1, ct.getSoLuongNhap());
                        pstmtTonKho.setInt(2, ct.getMaSP());
                        pstmtTonKho.addBatch();
                    }
                    pstmtChiTiet.executeBatch();
                    pstmtTonKho.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // ============================================================
    // HÀM CẬP NHẬT PHIẾU NHẬP KHO (THÊM MỚI)
    // Chiến lược: Hoàn tồn kho cũ → Xóa chi tiết cũ → Ghi chi tiết mới → Cộng tồn kho mới
    // ============================================================
    public boolean capNhatPhieuNhapKho(QuanLyKhoModel phieu, List<ChiTietNhapKhoModel> danhSachChiTietMoi) {
        // Lấy chi tiết CŨ để hoàn lại tồn kho trước
        List<ChiTietNhapKhoModel> chiTietCu = layChiTietTheoMaPhieu(phieu.getMaNhapKho());

        String sqlHoanTonCu   = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";
        String sqlXoaChiTietCu = "DELETE FROM ChiTietNhapKho WHERE MaNhapKho = ?";
        String sqlCapNhatPhieu = "UPDATE QuanLyKho SET MaNCC = ?, TongTien = ? WHERE MaNhapKho = ?";
        String sqlThemChiTietMoi = "INSERT INTO ChiTietNhapKho (MaNhapKho, MaSP, SoLuongNhap, DonGiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?)";
        String sqlCongTonMoi  = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";

        Connection conn = null;
        try {
            conn = dbconnect.getConnection();
            conn.setAutoCommit(false);

            // Bước 1: Hoàn lại tồn kho của chi tiết CŨ
            try (PreparedStatement pstmt = conn.prepareStatement(sqlHoanTonCu)) {
                for (ChiTietNhapKhoModel ct : chiTietCu) {
                    pstmt.setInt(1, ct.getSoLuongNhap());
                    pstmt.setInt(2, ct.getMaSP());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            // Bước 2: Xóa toàn bộ chi tiết cũ của phiếu
            try (PreparedStatement pstmt = conn.prepareStatement(sqlXoaChiTietCu)) {
                pstmt.setInt(1, phieu.getMaNhapKho());
                pstmt.executeUpdate();
            }

            // Bước 3: Cập nhật thông tin đầu phiếu (NCC, TongTien)
            try (PreparedStatement pstmt = conn.prepareStatement(sqlCapNhatPhieu)) {
                pstmt.setInt(1, phieu.getMaNCC());
                pstmt.setDouble(2, phieu.getTongTien());
                pstmt.setInt(3, phieu.getMaNhapKho());
                pstmt.executeUpdate();
            }

            // Bước 4: Ghi chi tiết MỚI và cộng tồn kho mới
            try (PreparedStatement pstmtCT = conn.prepareStatement(sqlThemChiTietMoi);
                 PreparedStatement pstmtTon = conn.prepareStatement(sqlCongTonMoi)) {

                for (ChiTietNhapKhoModel ct : danhSachChiTietMoi) {
                    pstmtCT.setInt(1, phieu.getMaNhapKho());
                    pstmtCT.setInt(2, ct.getMaSP());
                    pstmtCT.setInt(3, ct.getSoLuongNhap());
                    pstmtCT.setDouble(4, ct.getDonGiaNhap());
                    pstmtCT.setDouble(5, ct.getThanhTien());
                    pstmtCT.addBatch();

                    pstmtTon.setInt(1, ct.getSoLuongNhap());
                    pstmtTon.setInt(2, ct.getMaSP());
                    pstmtTon.addBatch();
                }
                pstmtCT.executeBatch();
                pstmtTon.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public List<QuanLyKhoModel> layLichSuNhapKho() {
        List<QuanLyKhoModel> list = new ArrayList<>();
        String sql = "SELECT k.MaNhapKho, k.NgayNhap, k.TongTien, ncc.TenNCC " +
                "FROM QuanLyKho k LEFT JOIN NhaCungCap ncc ON k.MaNCC = ncc.MaNCC " +
                "ORDER BY k.NgayNhap DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                QuanLyKhoModel phieu = new QuanLyKhoModel();
                phieu.setMaNhapKho(rs.getInt("MaNhapKho"));
                phieu.setTenNCC(rs.getString("TenNCC"));
                if (rs.getTimestamp("NgayNhap") != null) phieu.setNgayNhap(rs.getTimestamp("NgayNhap").toString());
                phieu.setTongTien(rs.getDouble("TongTien"));
                list.add(phieu);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean xoaPhieuNhap(int maPhieu) {
        List<ChiTietNhapKhoModel> chiTiets = layChiTietTheoMaPhieu(maPhieu);
        String sqlXoaPhieu = "DELETE FROM QuanLyKho WHERE MaNhapKho = ?";
        String sqlTruTonKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";

        Connection conn = null;
        try {
            conn = database.dbconnect.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtTon = conn.prepareStatement(sqlTruTonKho)) {
                for (ChiTietNhapKhoModel ct : chiTiets) {
                    pstmtTon.setInt(1, ct.getSoLuongNhap());
                    pstmtTon.setInt(2, ct.getMaSP());
                    pstmtTon.addBatch();
                }
                pstmtTon.executeBatch();
            }

            try (PreparedStatement pstmtPhieu = conn.prepareStatement(sqlXoaPhieu)) {
                pstmtPhieu.setInt(1, maPhieu);
                pstmtPhieu.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public List<ChiTietNhapKhoModel> layChiTietTheoMaPhieu(int maNhapKho) {
        List<ChiTietNhapKhoModel> list = new ArrayList<>();
        String sql = "SELECT ct.*, sp.TenSP FROM ChiTietNhapKho ct JOIN SanPham sp ON ct.MaSP = sp.MaSP WHERE ct.MaNhapKho = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNhapKho);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ChiTietNhapKhoModel ct = new ChiTietNhapKhoModel();
                ct.setMaCTNK(rs.getInt("MaCTNK"));
                ct.setMaNhapKho(rs.getInt("MaNhapKho"));
                ct.setMaSP(rs.getInt("MaSP"));
                ct.setTenSP(rs.getString("TenSP"));
                ct.setSoLuongNhap(rs.getInt("SoLuongNhap"));
                ct.setDonGiaNhap(rs.getDouble("DonGiaNhap"));
                ct.setThanhTien(rs.getDouble("ThanhTien"));
                list.add(ct);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}