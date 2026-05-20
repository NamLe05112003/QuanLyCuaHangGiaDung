package dao;

import database.dbconnect;
import model.NhaCungCapModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDao {

    // 1. LẤY DANH SÁCH NHÀ CUNG CẤP
    public List<NhaCungCapModel> layDanhSachNhaCungCap() {
        List<NhaCungCapModel> list = new ArrayList<>();
        String sql = "SELECT * FROM NhaCungCap";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                NhaCungCapModel ncc = new NhaCungCapModel();
                ncc.setMaNCC(rs.getInt("MaNCC"));
                ncc.setTenNCC(rs.getString("TenNCC"));
                ncc.setSoDienThoai(rs.getString("SoDienThoai"));
                ncc.setEmail(rs.getString("Email"));
                ncc.setDiaChi(rs.getString("DiaChi"));
                ncc.setNguoiLienHe(rs.getString("NguoiLienHe"));
                ncc.setTrangThai(rs.getString("TrangThai"));
                list.add(ncc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. THÊM NHÀ CUNG CẤP
    public boolean themNhaCungCap(NhaCungCapModel ncc) {
        String sql = "INSERT INTO NhaCungCap (TenNCC, SoDienThoai, Email, DiaChi, NguoiLienHe, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ncc.getTenNCC());
            pstmt.setString(2, ncc.getSoDienThoai());
            pstmt.setString(3, ncc.getEmail());
            pstmt.setString(4, ncc.getDiaChi());
            pstmt.setString(5, ncc.getNguoiLienHe());
            pstmt.setString(6, ncc.getTrangThai());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. SỬA NHÀ CUNG CẤP
    public boolean suaNhaCungCap(NhaCungCapModel ncc) {
        String sql = "UPDATE NhaCungCap SET TenNCC = ?, SoDienThoai = ?, Email = ?, DiaChi = ?, NguoiLienHe = ?, TrangThai = ? WHERE MaNCC = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ncc.getTenNCC());
            pstmt.setString(2, ncc.getSoDienThoai());
            pstmt.setString(3, ncc.getEmail());
            pstmt.setString(4, ncc.getDiaChi());
            pstmt.setString(5, ncc.getNguoiLienHe());
            pstmt.setString(6, ncc.getTrangThai());
            pstmt.setInt(7, ncc.getMaNCC());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. XÓA NHÀ CUNG CẤP
    public boolean xoaNhaCungCap(int maNCC) {
        String sql = "DELETE FROM NhaCungCap WHERE MaNCC = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maNCC);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
