package dao;

import database.dbconnect;
import model.SanPhamModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SanPhamDao {

    // LẤY DANH SÁCH DANH MỤC CHO COMBOBOX
    public Map<String, Integer> layDanhSachDanhMuc() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT MaDM, TenDM FROM DanhMuc";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("TenDM"), rs.getInt("MaDM"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // 1. LẤY DANH SÁCH (JOIN với bảng DanhMuc để lấy Tên DM)
    public List<SanPhamModel> layDanhSachSanPham() {
        List<SanPhamModel> list = new ArrayList<>();
        String sql = "SELECT sp.*, dm.TenDM FROM SanPham sp LEFT JOIN DanhMuc dm ON sp.MaDM = dm.MaDM";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                SanPhamModel sp = new SanPhamModel();
                sp.setMaSP(rs.getInt("MaSP"));
                sp.setTenSP(rs.getString("TenSP"));
                sp.setMaDM(rs.getInt("MaDM"));
                sp.setTenDM(rs.getString("TenDM")); // Lấy tên DM
                sp.setGiaBan(rs.getDouble("GiaBan"));
                sp.setThoiGianBaoHanh(rs.getInt("ThoiGianBaoHanh"));
                sp.setSoLuongTon(rs.getInt("SoLuongTon"));
                sp.setTrangThai(rs.getString("TrangThai"));
                sp.setHinhAnh(rs.getString("HinhAnh"));
                list.add(sp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. THÊM SẢN PHẨM (Không có GiaNhap, thêm MaDM và ThoiGianBaoHanh)
    public boolean themSanPham(SanPhamModel sp) {
        String sql = "INSERT INTO SanPham (TenSP, MaDM, HinhAnh, GiaBan, ThoiGianBaoHanh, SoLuongTon, TrangThai) VALUES (?, ?, ?, ?, ?, 0, ?)";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sp.getTenSP());
            pstmt.setInt(2, sp.getMaDM());
            pstmt.setString(3, sp.getHinhAnh());
            pstmt.setDouble(4, sp.getGiaBan());
            pstmt.setInt(5, sp.getThoiGianBaoHanh());
            // Số lượng tồn mặc định là 0 khi mới tạo, sẽ được cộng vào khi Nhập Kho
            pstmt.setString(6, sp.getTrangThai());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. CẬP NHẬT
    public boolean suaSanPham(SanPhamModel sp) {
        String sql = "UPDATE SanPham SET TenSP = ?, MaDM = ?, HinhAnh = ?, GiaBan = ?, ThoiGianBaoHanh = ?, TrangThai = ? WHERE MaSP = ?";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sp.getTenSP());
            pstmt.setInt(2, sp.getMaDM());
            pstmt.setString(3, sp.getHinhAnh());
            pstmt.setDouble(4, sp.getGiaBan());
            pstmt.setInt(5, sp.getThoiGianBaoHanh());
            pstmt.setString(6, sp.getTrangThai());
            pstmt.setInt(7, sp.getMaSP());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. XÓA SẢN PHẨM
    public boolean xoaSanPham(int maSP) {
        String sql = "DELETE FROM SanPham WHERE MaSP = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maSP);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}