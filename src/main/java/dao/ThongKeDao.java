package dao;

import controller.ThongKeController.*;
import database.dbconnect;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class ThongKeDao {

    // =========================================================
    // CÁC HÀM CŨ (GIỮ NGUYÊN)
    // =========================================================

    public double getDoanhThuHomNay() {
        String sql = "SELECT SUM(TongThanhToan) FROM HoaDon WHERE DATE(NgayLap) = CURDATE() AND TrangThai = 'Hoàn thành'";
        return getSingleDoubleValue(sql);
    }

    public double getDoanhThuThangNay() {
        String sql = "SELECT SUM(TongThanhToan) FROM HoaDon WHERE MONTH(NgayLap) = MONTH(CURDATE()) AND YEAR(NgayLap) = YEAR(CURDATE()) AND TrangThai = 'Hoàn thành'";
        return getSingleDoubleValue(sql);
    }

    public double getTongChiPhiNhapHang() {
        String sql = "SELECT SUM(TongTien) FROM QuanLyKho";
        return getSingleDoubleValue(sql);
    }

    public Map<String, Integer> getTyLePhuongThucThanhToan() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT PhuongThucTT, COUNT(MaHD) as SoLuong FROM HoaDon WHERE TrangThai = 'Hoàn thành' GROUP BY PhuongThucTT";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) map.put(rs.getString("PhuongThucTT"), rs.getInt("SoLuong"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Map<String, Integer> getTop5SanPhamBanChay() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT sp.TenSP, SUM(ct.SoLuong) AS TongBan " +
                "FROM ChiTietHoaDon ct JOIN HoaDon hd ON ct.MaHD = hd.MaHD " +
                "JOIN SanPham sp ON ct.MaSP = sp.MaSP " +
                "WHERE hd.TrangThai = 'Hoàn thành' " +
                "GROUP BY ct.MaSP ORDER BY TongBan DESC LIMIT 5";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) map.put(rs.getString("TenSP"), rs.getInt("TongBan"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public double getDoanhThuTheoKhoang(java.time.LocalDate tuNgay, java.time.LocalDate denNgay) {
        String sql = "SELECT SUM(TongThanhToan) FROM HoaDon WHERE DATE(NgayLap) >= ? AND DATE(NgayLap) <= ? AND TrangThai = 'Hoàn thành'";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(tuNgay));
            pstmt.setDate(2, java.sql.Date.valueOf(denNgay));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Thống kê theo tháng — 12 tháng gần nhất
     */
    public List<ThongKeThangModel> getThongKeTheoThang() {
        List<ThongKeThangModel> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(NgayLap, '%m/%Y') AS ThoiGian, COUNT(MaHD) AS TongDon, SUM(TongThanhToan) AS DoanhThu " +
                "FROM HoaDon WHERE TrangThai = 'Hoàn thành' " +
                "GROUP BY ThoiGian ORDER BY MAX(NgayLap) ASC LIMIT 12";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                ThongKeThangModel tk = new ThongKeThangModel();
                tk.setThoiGian(rs.getString("ThoiGian"));
                tk.setTongDon(rs.getInt("TongDon"));
                tk.setDoanhThu(rs.getDouble("DoanhThu"));
                tk.setChiPhi(tk.getDoanhThu() * 0.6);
                tk.setLoiNhuan(tk.getDoanhThu() - tk.getChiPhi());
                list.add(tk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================
    // HÀM MỚI: THỐNG KÊ THEO TỪNG NGÀY TRONG KHOẢNG
    // =========================================================

    /**
     * Lấy doanh thu theo từng ngày trong khoảng [tuNgay, denNgay].
     * Dùng cho chế độ "Theo ngày" và "Khoảng ngày" ở Tab Báo cáo Doanh thu.
     */
    public List<ThongKeThangModel> getThongKeTheoNgay(java.time.LocalDate tuNgay,
                                                      java.time.LocalDate denNgay) {
        List<ThongKeThangModel> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(NgayLap, '%d/%m/%Y') AS ThoiGian, " +
                "COUNT(MaHD) AS TongDon, " +
                "SUM(TongThanhToan) AS DoanhThu " +
                "FROM HoaDon " +
                "WHERE TrangThai = 'Hoàn thành' " +
                "  AND DATE(NgayLap) >= ? " +
                "  AND DATE(NgayLap) <= ? " +
                "GROUP BY DATE(NgayLap), DATE_FORMAT(NgayLap, '%d/%m/%Y') " +
                "ORDER BY DATE(NgayLap) ASC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(tuNgay));
            pstmt.setDate(2, java.sql.Date.valueOf(denNgay));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ThongKeThangModel tk = new ThongKeThangModel();
                tk.setThoiGian(rs.getString("ThoiGian"));
                tk.setTongDon(rs.getInt("TongDon"));
                tk.setDoanhThu(rs.getDouble("DoanhThu"));
                tk.setChiPhi(tk.getDoanhThu() * 0.6);
                tk.setLoiNhuan(tk.getDoanhThu() - tk.getChiPhi());
                list.add(tk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================
    // CÁC HÀM MỚI BỔ SUNG
    // =========================================================

    public List<BaoCaoSanPhamModel> getBaoCaoSanPhamBanChay(int top) {
        List<BaoCaoSanPhamModel> list = new ArrayList<>();
        String sql = "SELECT sp.MaSP, sp.TenSP, dm.TenDM, " +
                "COALESCE(SUM(ct.SoLuong), 0) AS SoLuongBan, " +
                "COALESCE(SUM(ct.ThanhTien), 0) AS DoanhThu, " +
                "sp.SoLuongTon " +
                "FROM SanPham sp " +
                "LEFT JOIN DanhMuc dm ON sp.MaDM = dm.MaDM " +
                "LEFT JOIN ChiTietHoaDon ct ON sp.MaSP = ct.MaSP " +
                "LEFT JOIN HoaDon hd ON ct.MaHD = hd.MaHD AND hd.TrangThai = 'Hoàn thành' " +
                "GROUP BY sp.MaSP, sp.TenSP, dm.TenDM, sp.SoLuongTon " +
                "ORDER BY SoLuongBan DESC " +
                "LIMIT ?";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, top);
            ResultSet rs = pstmt.executeQuery();
            int stt = 1;
            while (rs.next()) {
                list.add(new BaoCaoSanPhamModel(
                        stt++,
                        rs.getString("TenSP"),
                        rs.getString("TenDM") != null ? rs.getString("TenDM") : "---",
                        rs.getInt("SoLuongBan"),
                        rs.getDouble("DoanhThu"),
                        rs.getInt("SoLuongTon")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BaoCaoChamCongModel> getBaoCaoChamCong() {
        List<BaoCaoChamCongModel> list = new ArrayList<>();
        String sql = "SELECT nv.MaNV, nv.TenNV, " +
                "COUNT(cc.MaChamCong) AS TongNgay, " +
                "SUM(CASE WHEN cc.TrangThai = 'Đúng giờ' THEN 1 ELSE 0 END) AS DungGio, " +
                "SUM(CASE WHEN cc.TrangThai = 'Đi trễ' THEN 1 ELSE 0 END) AS DiTre, " +
                "SUM(CASE WHEN cc.TrangThai = 'Vắng mặt' THEN 1 ELSE 0 END) AS VangMat, " +
                "ROUND(COALESCE(SUM(" +
                "    CASE WHEN cc.GioVao IS NOT NULL AND cc.GioRa IS NOT NULL " +
                "    THEN TIMESTAMPDIFF(MINUTE, cc.GioVao, cc.GioRa) / 60.0 " +
                "    ELSE 0 END" +
                "), 0), 1) AS SoGioLam " +
                "FROM NhanVien nv " +
                "LEFT JOIN ChamCong cc ON nv.MaNV = cc.MaNV " +
                "GROUP BY nv.MaNV, nv.TenNV " +
                "ORDER BY TongNgay DESC, nv.TenNV ASC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new BaoCaoChamCongModel(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getInt("TongNgay"),
                        rs.getInt("DungGio"),
                        rs.getInt("DiTre"),
                        rs.getInt("VangMat"),
                        rs.getDouble("SoGioLam")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BaoCaoChamCongModel> getBaoCaoChamCong(int thang, int nam) {
        List<BaoCaoChamCongModel> list = new ArrayList<>();
        String sql = "SELECT nv.MaNV, nv.TenNV, " +
                "COUNT(cc.MaChamCong) AS TongNgay, " +
                "SUM(CASE WHEN cc.TrangThai = 'Đúng giờ' THEN 1 ELSE 0 END) AS DungGio, " +
                "SUM(CASE WHEN cc.TrangThai = 'Đi trễ' THEN 1 ELSE 0 END) AS DiTre, " +
                "SUM(CASE WHEN cc.TrangThai = 'Vắng mặt' THEN 1 ELSE 0 END) AS VangMat, " +
                "ROUND(COALESCE(SUM(" +
                "    CASE WHEN cc.GioVao IS NOT NULL AND cc.GioRa IS NOT NULL " +
                "    THEN TIMESTAMPDIFF(MINUTE, cc.GioVao, cc.GioRa) / 60.0 " +
                "    ELSE 0 END" +
                "), 0), 1) AS SoGioLam " +
                "FROM NhanVien nv " +
                "LEFT JOIN ChamCong cc ON nv.MaNV = cc.MaNV " +
                "    AND MONTH(cc.NgayChamCong) = ? " +
                "    AND YEAR(cc.NgayChamCong) = ? " +
                "GROUP BY nv.MaNV, nv.TenNV " +
                "ORDER BY TongNgay DESC, nv.TenNV ASC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, thang);
            pstmt.setInt(2, nam);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new BaoCaoChamCongModel(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getInt("TongNgay"),
                        rs.getInt("DungGio"),
                        rs.getInt("DiTre"),
                        rs.getInt("VangMat"),
                        rs.getDouble("SoGioLam")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BaoCaoKhachHangModel> getBaoCaoKhachHang() {
        List<BaoCaoKhachHangModel> list = new ArrayList<>();
        String sql = "SELECT kh.MaKH, kh.TenKH, kh.SoDienThoai, kh.Email, kh.DiemTichLuy, " +
                "COUNT(hd.MaHD) AS TongHoaDon, " +
                "COALESCE(SUM(hd.TongThanhToan), 0) AS TongChiTieu " +
                "FROM KhachHang kh " +
                "LEFT JOIN HoaDon hd ON kh.MaKH = hd.MaKH AND hd.TrangThai = 'Hoàn thành' " +
                "GROUP BY kh.MaKH, kh.TenKH, kh.SoDienThoai, kh.Email, kh.DiemTichLuy " +
                "ORDER BY kh.DiemTichLuy DESC, TongChiTieu DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new BaoCaoKhachHangModel(
                        rs.getInt("MaKH"),
                        rs.getString("TenKH"),
                        rs.getString("SoDienThoai"),
                        rs.getString("Email") != null ? rs.getString("Email") : "",
                        rs.getInt("DiemTichLuy"),
                        rs.getInt("TongHoaDon"),
                        rs.getDouble("TongChiTieu")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================================================
    // DOANH THU THEO DANH MỤC — THÁNG NÀY
    // =========================================================

    /**
     * Lấy doanh thu theo từng danh mục sản phẩm trong tháng hiện tại.
     * Dùng cho biểu đồ tròn khi chế độ "Theo tháng".
     */
    public Map<String, Double> getDoanhThuTheoDanhMucThangNay() {
        Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT dm.TenDM, COALESCE(SUM(ct.ThanhTien), 0) AS DoanhThu " +
                "FROM DanhMuc dm " +
                "LEFT JOIN SanPham sp ON sp.MaDM = dm.MaDM " +
                "LEFT JOIN ChiTietHoaDon ct ON ct.MaSP = sp.MaSP " +
                "LEFT JOIN HoaDon hd ON ct.MaHD = hd.MaHD " +
                "    AND hd.TrangThai = 'Hoàn thành' " +
                "    AND MONTH(hd.NgayLap) = MONTH(CURDATE()) " +
                "    AND YEAR(hd.NgayLap) = YEAR(CURDATE()) " +
                "GROUP BY dm.MaDM, dm.TenDM " +
                "HAVING DoanhThu > 0 " +
                "ORDER BY DoanhThu DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("TenDM"), rs.getDouble("DoanhThu"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // =========================================================
    // HÀM MỚI: DOANH THU THEO DANH MỤC — KHOẢNG NGÀY TUỲ CHỌN
    // =========================================================

    /**
     * Lấy doanh thu theo từng danh mục sản phẩm trong khoảng [tuNgay, denNgay].
     * Dùng cho biểu đồ tròn khi chế độ "Theo ngày" hoặc "Khoảng ngày".
     */
    public Map<String, Double> getDoanhThuTheoDanhMucTheoKhoang(java.time.LocalDate tuNgay,
                                                                java.time.LocalDate denNgay) {
        Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT dm.TenDM, COALESCE(SUM(ct.ThanhTien), 0) AS DoanhThu " +
                "FROM DanhMuc dm " +
                "LEFT JOIN SanPham sp ON sp.MaDM = dm.MaDM " +
                "LEFT JOIN ChiTietHoaDon ct ON ct.MaSP = sp.MaSP " +
                "LEFT JOIN HoaDon hd ON ct.MaHD = hd.MaHD " +
                "    AND hd.TrangThai = 'Hoàn thành' " +
                "    AND DATE(hd.NgayLap) >= ? " +
                "    AND DATE(hd.NgayLap) <= ? " +
                "GROUP BY dm.MaDM, dm.TenDM " +
                "HAVING DoanhThu > 0 " +
                "ORDER BY DoanhThu DESC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(tuNgay));
            pstmt.setDate(2, java.sql.Date.valueOf(denNgay));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("TenDM"), rs.getDouble("DoanhThu"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // =========================================================
    // HELPER
    // =========================================================
    private double getSingleDoubleValue(String sql) {
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy thống kê theo tháng trong khoảng [tuNgay, denNgay].
     * Group by tháng/năm, dùng cho TC27/TC28 trong unit test.
     */
    public List<ThongKeThangModel> layThongKeTheoThang(LocalDate tuNgay, LocalDate denNgay) {
        List<ThongKeThangModel> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(NgayLap, '%m/%Y') AS ThoiGian, " +
                "COUNT(MaHD) AS TongDon, " +
                "SUM(TongThanhToan) AS DoanhThu " +
                "FROM HoaDon " +
                "WHERE TrangThai = 'Hoàn thành' " +
                "  AND DATE(NgayLap) >= ? " +
                "  AND DATE(NgayLap) <= ? " +
                "GROUP BY DATE_FORMAT(NgayLap, '%m/%Y') " +
                "ORDER BY MIN(NgayLap) ASC";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(tuNgay));
            pstmt.setDate(2, java.sql.Date.valueOf(denNgay));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ThongKeThangModel tk = new ThongKeThangModel();
                tk.setThoiGian(rs.getString("ThoiGian"));
                tk.setTongDon(rs.getInt("TongDon"));
                tk.setDoanhThu(rs.getDouble("DoanhThu"));
                tk.setChiPhi(tk.getDoanhThu() * 0.6);
                tk.setLoiNhuan(tk.getDoanhThu() - tk.getChiPhi());
                list.add(tk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

}