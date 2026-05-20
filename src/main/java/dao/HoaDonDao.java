package dao;

import database.dbconnect;
import model.HoaDonModel;
import model.ChiTietHoaDonModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDao {

    public List<HoaDonModel> layDanhSachHoaDon() {
        List<HoaDonModel> list = new ArrayList<>();
        // Xóa hoàn toàn km.TenKM, không cần JOIN với KhuyenMai nữa
        String sql = "SELECT h.*, nv.TenNV, kh.TenKH FROM HoaDon h " +
                "LEFT JOIN NhanVien nv ON h.MaNV = nv.MaNV " +
                "LEFT JOIN KhachHang kh ON h.MaKH = kh.MaKH ORDER BY h.MaHD DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                HoaDonModel h = new HoaDonModel();
                h.setMaHD(rs.getInt("MaHD"));
                h.setTenNV(rs.getString("TenNV"));
                h.setTenKH(rs.getString("TenKH") != null ? rs.getString("TenKH") : "Khách vãng lai");

                // Lấy MaKM làm chuỗi hiển thị
                int maKM = rs.getInt("MaKM");
                h.setTenKM(maKM > 0 ? String.valueOf(maKM) : "");

                h.setNgayLap(rs.getTimestamp("NgayLap").toString());
                h.setTongTienGoc(rs.getDouble("TongTienGoc"));
                h.setSoTienGiam(rs.getDouble("SoTienGiam"));
                h.setSoTienTuDiem(rs.getDouble("SoTienTuDiem"));
                h.setTongThanhToan(rs.getDouble("TongThanhToan"));
                h.setPhuongThucTT(rs.getString("PhuongThucTT"));
                h.setTrangThai(rs.getString("TrangThai"));
                h.setTienKhachDua(rs.getDouble("TienKhachDua"));
                h.setTienThua(rs.getDouble("TienThua"));
                h.setMaKH(rs.getInt("MaKH"));
                h.setMaKM(maKM);
                h.setDiemSuDung(rs.getInt("DiemSuDung"));
                list.add(h);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<ChiTietHoaDonModel> layChiTietHoaDon(int maHD) {
        List<ChiTietHoaDonModel> list = new ArrayList<>();
        String sql = "SELECT ct.*, sp.TenSP FROM ChiTietHoaDon ct JOIN SanPham sp ON ct.MaSP = sp.MaSP WHERE ct.MaHD = ?";
        try (Connection conn = dbconnect.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maHD);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new ChiTietHoaDonModel(rs.getInt("MaCTHD"), rs.getInt("MaHD"), rs.getInt("MaSP"),
                        rs.getString("TenSP"), rs.getInt("SoLuong"), rs.getDouble("DonGia"), rs.getDouble("ThanhTien")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean luuHoaDonFull(HoaDonModel hd, List<ChiTietHoaDonModel> dsCT) {
        Connection conn = null;
        try {
            conn = dbconnect.getConnection(); conn.setAutoCommit(false);
            String sqlHD = "INSERT INTO HoaDon (MaNV, MaKH, MaKM, TongTienGoc, SoTienGiam, DiemSuDung, SoTienTuDiem, TongThanhToan, PhuongThucTT, TienKhachDua, TienThua, TrangThai) VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Đang xử lý')";
            PreparedStatement psHD = conn.prepareStatement(sqlHD, Statement.RETURN_GENERATED_KEYS);
            if(hd.getMaKH() > 0) psHD.setInt(1, hd.getMaKH()); else psHD.setNull(1, Types.INTEGER);
            if(hd.getMaKM() > 0) psHD.setInt(2, hd.getMaKM()); else psHD.setNull(2, Types.INTEGER);
            psHD.setDouble(3, hd.getTongTienGoc()); psHD.setDouble(4, hd.getSoTienGiam()); psHD.setInt(5, hd.getDiemSuDung());
            psHD.setDouble(6, hd.getSoTienTuDiem()); psHD.setDouble(7, hd.getTongThanhToan()); psHD.setString(8, hd.getPhuongThucTT());
            psHD.setDouble(9, hd.getTienKhachDua()); psHD.setDouble(10, hd.getTienThua()); psHD.executeUpdate();

            ResultSet rs = psHD.getGeneratedKeys(); int maHDMoi = rs.next() ? rs.getInt(1) : 0;

            String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            String sqlKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";
            PreparedStatement psCT = conn.prepareStatement(sqlCT); PreparedStatement psK = conn.prepareStatement(sqlKho);
            for (ChiTietHoaDonModel ct : dsCT) {
                psCT.setInt(1, maHDMoi); psCT.setInt(2, ct.getMaSP()); psCT.setInt(3, ct.getSoLuong());
                psCT.setDouble(4, ct.getDonGia()); psCT.setDouble(5, ct.getThanhTien()); psCT.addBatch();
                psK.setInt(1, ct.getSoLuong()); psK.setInt(2, ct.getMaSP()); psK.addBatch();
            }
            psCT.executeBatch(); psK.executeBatch();

            xuLyDiemTichLuy(conn, hd, maHDMoi, false);
            conn.commit(); return true;
        } catch (Exception e) { try { if(conn != null) conn.rollback(); } catch(SQLException ex) {} e.printStackTrace(); return false;
        } finally { try { if(conn != null) conn.setAutoCommit(true); } catch(SQLException ex) {} }
    }

    public boolean capNhatHoaDonFull(HoaDonModel hdMoi, List<ChiTietHoaDonModel> dsCTMoi) {
        Connection conn = null;
        try {
            conn = dbconnect.getConnection();
            conn.setAutoCommit(false);

            List<ChiTietHoaDonModel> dsCTCu = layChiTietHoaDon(hdMoi.getMaHD());
            PreparedStatement psHoanKho = conn.prepareStatement("UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?");
            for (ChiTietHoaDonModel ct : dsCTCu) {
                psHoanKho.setInt(1, ct.getSoLuong());
                psHoanKho.setInt(2, ct.getMaSP());
                psHoanKho.addBatch();
            }
            psHoanKho.executeBatch();

            conn.prepareStatement("DELETE FROM ChiTietHoaDon WHERE MaHD = " + hdMoi.getMaHD()).executeUpdate();

            String sqlUpdateHD = "UPDATE HoaDon SET MaKH=?, MaKM=?, TongTienGoc=?, SoTienGiam=?, DiemSuDung=?, SoTienTuDiem=?, TongThanhToan=?, PhuongThucTT=?, TienKhachDua=?, TienThua=? WHERE MaHD=?";
            PreparedStatement psHD = conn.prepareStatement(sqlUpdateHD);
            if(hdMoi.getMaKH() > 0) psHD.setInt(1, hdMoi.getMaKH()); else psHD.setNull(1, Types.INTEGER);
            if(hdMoi.getMaKM() > 0) psHD.setInt(2, hdMoi.getMaKM()); else psHD.setNull(2, Types.INTEGER);
            psHD.setDouble(3, hdMoi.getTongTienGoc()); psHD.setDouble(4, hdMoi.getSoTienGiam());
            psHD.setInt(5, hdMoi.getDiemSuDung()); psHD.setDouble(6, hdMoi.getSoTienTuDiem());
            psHD.setDouble(7, hdMoi.getTongThanhToan()); psHD.setString(8, hdMoi.getPhuongThucTT());
            psHD.setDouble(9, hdMoi.getTienKhachDua()); psHD.setDouble(10, hdMoi.getTienThua());
            psHD.setInt(11, hdMoi.getMaHD());
            psHD.executeUpdate();

            String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            String sqlKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";
            PreparedStatement psCT = conn.prepareStatement(sqlCT);
            PreparedStatement psK = conn.prepareStatement(sqlKho);

            for (ChiTietHoaDonModel ct : dsCTMoi) {
                psCT.setInt(1, hdMoi.getMaHD()); psCT.setInt(2, ct.getMaSP());
                psCT.setInt(3, ct.getSoLuong()); psCT.setDouble(4, ct.getDonGia());
                psCT.setDouble(5, ct.getThanhTien()); psCT.addBatch();
                psK.setInt(1, ct.getSoLuong()); psK.setInt(2, ct.getMaSP()); psK.addBatch();
            }
            psCT.executeBatch(); psK.executeBatch();

            conn.commit(); return true;
        } catch (Exception e) {
            try { if(conn != null) conn.rollback(); } catch(SQLException ex) {} e.printStackTrace(); return false;
        } finally { try { if(conn != null) conn.setAutoCommit(true); } catch(SQLException ex) {} }
    }

    public boolean huyHoaDon(HoaDonModel hd) {
        Connection conn = null;
        try {
            conn = dbconnect.getConnection(); conn.setAutoCommit(false);
            PreparedStatement psUpdate = conn.prepareStatement("UPDATE HoaDon SET TrangThai = 'Đã hủy' WHERE MaHD = ?");
            psUpdate.setInt(1, hd.getMaHD()); psUpdate.executeUpdate();

            List<ChiTietHoaDonModel> chiTiets = layChiTietHoaDon(hd.getMaHD());
            PreparedStatement psK = conn.prepareStatement("UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?");
            for (ChiTietHoaDonModel ct : chiTiets) {
                psK.setInt(1, ct.getSoLuong()); psK.setInt(2, ct.getMaSP()); psK.addBatch();
            }
            psK.executeBatch();

            xuLyDiemTichLuy(conn, hd, hd.getMaHD(), true);
            conn.commit(); return true;
        } catch (Exception e) { try { if(conn != null) conn.rollback(); } catch(SQLException ex) {} return false;
        } finally { try { if(conn != null) conn.setAutoCommit(true); } catch(SQLException ex) {} }
    }

    public boolean xacNhanThanhToan(int maHD) {
        try (Connection conn = dbconnect.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE HoaDon SET TrangThai = 'Hoàn thành' WHERE MaHD = ?")) {
            ps.setInt(1, maHD); return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean xoaHoaDonVinhVien(int maHD) {
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM HoaDon WHERE MaHD = ?")) {
            ps.setInt(1, maHD);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void xuLyDiemTichLuy(Connection conn, HoaDonModel hd, int maHD, boolean laHoanTac) throws SQLException {
        if (hd.getMaKH() <= 0) return;
        int diemDung = hd.getDiemSuDung();
        int diemMoi = (int) (hd.getTongThanhToan() / 10000);

        if (laHoanTac) {
            if (diemDung > 0) {
                conn.prepareStatement("UPDATE KhachHang SET DiemTichLuy = DiemTichLuy + " + diemDung + " WHERE MaKH = " + hd.getMaKH()).executeUpdate();
                conn.prepareStatement("INSERT INTO LichSuDiem (MaKH, MaHD, LoaiGiaoDich, SoDiem, DiemConLai, GhiChu) VALUES ("+hd.getMaKH()+", "+maHD+", 'Cộng điểm', "+diemDung+", (SELECT DiemTichLuy FROM KhachHang WHERE MaKH = "+hd.getMaKH()+"), 'Hoàn điểm do hủy đơn')").executeUpdate();
            }
            if (diemMoi > 0) {
                conn.prepareStatement("UPDATE KhachHang SET DiemTichLuy = DiemTichLuy - " + diemMoi + " WHERE MaKH = " + hd.getMaKH()).executeUpdate();
                conn.prepareStatement("INSERT INTO LichSuDiem (MaKH, MaHD, LoaiGiaoDich, SoDiem, DiemConLai, GhiChu) VALUES ("+hd.getMaKH()+", "+maHD+", 'Trừ điểm', "+diemMoi+", (SELECT DiemTichLuy FROM KhachHang WHERE MaKH = "+hd.getMaKH()+"), 'Thu hồi điểm do hủy đơn')").executeUpdate();
            }
        } else {
            if (diemDung > 0) {
                conn.prepareStatement("UPDATE KhachHang SET DiemTichLuy = DiemTichLuy - " + diemDung + " WHERE MaKH = " + hd.getMaKH()).executeUpdate();
                conn.prepareStatement("INSERT INTO LichSuDiem (MaKH, MaHD, LoaiGiaoDich, SoDiem, DiemConLai, GhiChu) VALUES ("+hd.getMaKH()+", "+maHD+", 'Trừ điểm', "+diemDung+", (SELECT DiemTichLuy FROM KhachHang WHERE MaKH = "+hd.getMaKH()+"), 'Sử dụng điểm mua hàng')").executeUpdate();
            }
            if (diemMoi > 0) {
                conn.prepareStatement("UPDATE KhachHang SET DiemTichLuy = DiemTichLuy + " + diemMoi + " WHERE MaKH = " + hd.getMaKH()).executeUpdate();
                conn.prepareStatement("INSERT INTO LichSuDiem (MaKH, MaHD, LoaiGiaoDich, SoDiem, DiemConLai, GhiChu) VALUES ("+hd.getMaKH()+", "+maHD+", 'Cộng điểm', "+diemMoi+", (SELECT DiemTichLuy FROM KhachHang WHERE MaKH = "+hd.getMaKH()+"), 'Tích điểm hóa đơn mới')").executeUpdate();
            }
        }
    }
}