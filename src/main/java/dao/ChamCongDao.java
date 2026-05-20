package dao;

import database.dbconnect;
import model.ChamCongModel;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChamCongDao {

    // Lấy danh sách chấm công, có thể lọc theo khoảng thời gian
    public List<ChamCongModel> layDanhSachChamCong(LocalDate tuNgay, LocalDate denNgay) {
        List<ChamCongModel> list = new ArrayList<>();
        String sql = "SELECT c.*, nv.TenNV FROM ChamCong c " +
                "JOIN NhanVien nv ON c.MaNV = nv.MaNV " +
                "WHERE c.NgayChamCong BETWEEN ? AND ? " +
                "ORDER BY c.NgayChamCong DESC, c.GioVao DESC";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(tuNgay != null ? tuNgay : LocalDate.of(2000, 1, 1)));
            pstmt.setDate(2, Date.valueOf(denNgay != null ? denNgay : LocalDate.of(2100, 1, 1)));

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ChamCongModel cc = new ChamCongModel();
                cc.setMaChamCong(rs.getInt("MaChamCong"));
                cc.setMaNV(rs.getInt("MaNV"));
                cc.setTenNV(rs.getString("TenNV"));
                cc.setNgayChamCong(rs.getDate("NgayChamCong").toLocalDate());

                Time vao = rs.getTime("GioVao");
                if (vao != null) cc.setGioVao(vao.toLocalTime());

                Time ra = rs.getTime("GioRa");
                if (ra != null) cc.setGioRa(ra.toLocalTime());

                cc.setTrangThai(rs.getString("TrangThai"));
                list.add(cc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Quản trị viên sửa thủ công (VD: sửa giờ hoặc sửa trạng thái Đi trễ/Vắng mặt)
    public boolean suaChamCong(ChamCongModel cc) {
        String sql = "UPDATE ChamCong SET GioVao=?, GioRa=?, TrangThai=? WHERE MaChamCong=?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (cc.getGioVao() != null) pstmt.setTime(1, Time.valueOf(cc.getGioVao()));
            else pstmt.setNull(1, Types.TIME);

            if (cc.getGioRa() != null) pstmt.setTime(2, Time.valueOf(cc.getGioRa()));
            else pstmt.setNull(2, Types.TIME);

            pstmt.setString(3, cc.getTrangThai());
            pstmt.setInt(4, cc.getMaChamCong());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaChamCong(int maChamCong) {
        String sql = "DELETE FROM ChamCong WHERE MaChamCong = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maChamCong);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
