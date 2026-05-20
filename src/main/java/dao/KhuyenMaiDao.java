package dao;

import database.dbconnect;
import model.KhuyenMaiModel;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KhuyenMaiDao {

    // 1. LẤY DANH SÁCH KHUYẾN MẠI
    public List<KhuyenMaiModel> layDanhSachKhuyenMai() {
        List<KhuyenMaiModel> list = new ArrayList<>();
        String sql = "SELECT * FROM KhuyenMai";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                KhuyenMaiModel km = new KhuyenMaiModel();
                km.setMaKM(rs.getInt("MaKM"));

                // Đã bổ sung lấy TenKM từ CSDL
                km.setTenKM(rs.getString("TenKM"));

                km.setLoaiGiam(rs.getString("LoaiGiam"));
                km.setGiaTri(rs.getDouble("GiaTri"));
                km.setGiamToiDa(rs.getDouble("GiamToiDa"));
                km.setDonHangToiThieu(rs.getDouble("DonHangToiThieu"));

                if (rs.getDate("NgayBatDau") != null) {
                    km.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
                }
                if (rs.getDate("NgayKetThuc") != null) {
                    km.setNgayKetThuc(rs.getDate("NgayKetThuc").toLocalDate());
                }

                km.setTrangThai(rs.getString("TrangThai"));
                list.add(km);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. THÊM KHUYẾN MẠI (Có thêm TenKM)
    public boolean themKhuyenMai(KhuyenMaiModel km) {
        String sql = "INSERT INTO KhuyenMai (TenKM, LoaiGiam, GiaTri, GiamToiDa, DonHangToiThieu, NgayBatDau, NgayKetThuc, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, km.getTenKM()); // Bổ sung TenKM ở vị trí số 1
            pstmt.setString(2, km.getLoaiGiam());
            pstmt.setDouble(3, km.getGiaTri());
            pstmt.setDouble(4, km.getGiamToiDa());
            pstmt.setDouble(5, km.getDonHangToiThieu());
            pstmt.setDate(6, Date.valueOf(km.getNgayBatDau()));
            pstmt.setDate(7, Date.valueOf(km.getNgayKetThuc()));
            pstmt.setString(8, km.getTrangThai());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. SỬA KHUYẾN MẠI (Có cập nhật TenKM)
    public boolean suaKhuyenMai(KhuyenMaiModel km) {
        String sql = "UPDATE KhuyenMai SET TenKM=?, LoaiGiam=?, GiaTri=?, GiamToiDa=?, DonHangToiThieu=?, NgayBatDau=?, NgayKetThuc=?, TrangThai=? WHERE MaKM=?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, km.getTenKM()); // Bổ sung TenKM
            pstmt.setString(2, km.getLoaiGiam());
            pstmt.setDouble(3, km.getGiaTri());
            pstmt.setDouble(4, km.getGiamToiDa());
            pstmt.setDouble(5, km.getDonHangToiThieu());
            pstmt.setDate(6, Date.valueOf(km.getNgayBatDau()));
            pstmt.setDate(7, Date.valueOf(km.getNgayKetThuc()));
            pstmt.setString(8, km.getTrangThai());
            pstmt.setInt(9, km.getMaKM()); // Vị trí MaKM bị đẩy xuống số 9

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. XÓA KHUYẾN MẠI (Giữ nguyên vì chỉ cần xóa theo MaKM)
    public boolean xoaKhuyenMai(int maKM) {
        String sql = "DELETE FROM KhuyenMai WHERE MaKM = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maKM);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}