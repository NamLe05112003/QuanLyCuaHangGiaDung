package dao;

import database.dbconnect;
import model.DanhMucModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DanhMucDao {

    public List<DanhMucModel> layDanhSachDanhMuc() {
        List<DanhMucModel> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhMuc";

        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new DanhMucModel(rs.getInt("MaDM"), rs.getString("TenDM")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean themDanhMuc(DanhMucModel dm) {
        String sql = "INSERT INTO DanhMuc (TenDM) VALUES (?)";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dm.getTenDM());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaDanhMuc(DanhMucModel dm) {
        String sql = "UPDATE DanhMuc SET TenDM = ? WHERE MaDM = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dm.getTenDM());
            pstmt.setInt(2, dm.getMaDM());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaDanhMuc(int maDM) {
        String sql = "DELETE FROM DanhMuc WHERE MaDM = ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maDM);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}