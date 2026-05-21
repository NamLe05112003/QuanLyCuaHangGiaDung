package test;

import dao.QuanLyKhoDao;
import model.ChiTietNhapKhoModel;
import model.QuanLyKhoModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuanLyKho — Quản lý Kho")
@TestMethodOrder(MethodOrderer.MethodName.class)
class QuanLyKhoControllerTest {

    @Mock
    private QuanLyKhoDao khoDao;

    // ── Helper tạo phiếu nhập kho ────────────────────────────────
    private QuanLyKhoModel taoPhieu(int ma, int maNCC, String tenNCC, double tong) {
        QuanLyKhoModel p = new QuanLyKhoModel();
        p.setMaNhapKho(ma);
        p.setMaNCC(maNCC);
        p.setTenNCC(tenNCC);
        p.setTongTien(tong);
        p.setNgayNhap("2025-01-15");
        return p;
    }

    private ChiTietNhapKhoModel taoChiTiet(int maSP, String tenSP, int soLuong, double donGia) {
        ChiTietNhapKhoModel ct = new ChiTietNhapKhoModel();
        ct.setMaSP(maSP);
        ct.setTenSP(tenSP);
        ct.setSoLuongNhap(soLuong);
        ct.setDonGiaNhap(donGia);
        ct.setThanhTien(soLuong * donGia);
        return ct;
    }

    // ════════════════════════════════════════
    //  TẠO PHIẾU NHẬP KHO MỚI
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC01_TaoPhieu_HopLe — Tạo phiếu nhập kho hợp lệ → thành công")
    void TC01_TaoPhieu_HopLe() {
        QuanLyKhoModel phieu = taoPhieu(0, 1, "Cong Ty ABC", 5000000);
        List<ChiTietNhapKhoModel> chiTiets = Arrays.asList(
                taoChiTiet(1, "Sản phẩm A", 10, 100000),
                taoChiTiet(2, "Sản phẩm B", 5,  200000)
        );
        when(khoDao.taoPhieuNhapKho(phieu, chiTiets)).thenReturn(true);

        boolean result = khoDao.taoPhieuNhapKho(phieu, chiTiets);
        assertTrue(result, "Tạo phiếu hợp lệ phải thành công");
        verify(khoDao, times(1)).taoPhieuNhapKho(phieu, chiTiets);
    }

    @Test
    @DisplayName("TC02_TaoPhieu_ChuaChonNCC — Chưa chọn NCC → từ chối")
    void TC02_TaoPhieu_ChuaChonNCC() {
        String nccValue = null;
        boolean hopLe = nccValue != null && !nccValue.isEmpty();
        assertFalse(hopLe, "Chưa chọn NCC phải bị từ chối");
    }

    @Test
    @DisplayName("TC03_TaoPhieu_DanhSachRong — Chưa thêm sản phẩm → từ chối")
    void TC03_TaoPhieu_DanhSachRong() {
        List<ChiTietNhapKhoModel> danhSachTam = Collections.emptyList();
        boolean hopLe = !danhSachTam.isEmpty();
        assertFalse(hopLe, "Danh sách chi tiết trống phải bị từ chối");
    }

    @Test
    @DisplayName("TC04_TaoPhieu_LuuThatBai — DAO lỗi → thất bại")
    void TC04_TaoPhieu_LuuThatBai() {
        QuanLyKhoModel p = taoPhieu(0, 1, "NCC X", 1000000);
        List<ChiTietNhapKhoModel> cts = List.of(taoChiTiet(1, "SP A", 5, 200000));
        when(khoDao.taoPhieuNhapKho(any(), anyList())).thenReturn(false);

        assertFalse(khoDao.taoPhieuNhapKho(p, cts), "DAO lỗi phải trả false");
    }

    // ════════════════════════════════════════
    //  THÊM SẢN PHẨM VÀO DANH SÁCH TẠM
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC05_ThemSP_HopLe — Thêm SP hợp lệ vào danh sách tạm → đúng số lượng")
    void TC05_ThemSP_HopLe() {
        List<ChiTietNhapKhoModel> danhSachTam = new java.util.ArrayList<>();
        ChiTietNhapKhoModel ct = taoChiTiet(1, "SP A", 10, 50000);
        danhSachTam.add(ct);

        assertEquals(1, danhSachTam.size());
        assertEquals(500000, danhSachTam.get(0).getThanhTien(), 0.01);
    }

    @Test
    @DisplayName("TC06_ThemSP_ChuaChonSP — Chưa chọn sản phẩm → từ chối")
    void TC06_ThemSP_ChuaChonSP() {
        String spValue = null;
        boolean hopLe = spValue != null;
        assertFalse(hopLe, "Chưa chọn SP phải bị từ chối");
    }

    @Test
    @DisplayName("TC07_ThemSP_SoLuongRong — Số lượng rỗng → từ chối")
    void TC07_ThemSP_SoLuongRong() {
        String soLuong = "";
        boolean hopLe = !soLuong.isEmpty();
        assertFalse(hopLe, "Số lượng rỗng phải bị từ chối");
    }

    @Test
    @DisplayName("TC08_ThemSP_DonGiaRong — Đơn giá rỗng → từ chối")
    void TC08_ThemSP_DonGiaRong() {
        String donGia = "";
        boolean hopLe = !donGia.isEmpty();
        assertFalse(hopLe, "Đơn giá rỗng phải bị từ chối");
    }

    @Test
    @DisplayName("TC09_ThemSP_TinhThanhTien — Thành tiền = SL x Đơn giá")
    void TC09_ThemSP_TinhThanhTien() {
        int soLuong = 10;
        double donGia = 150000;
        double thanhTien = soLuong * donGia;
        assertEquals(1500000, thanhTien, 0.01);
    }

    @Test
    @DisplayName("TC10_XoaSPKhoiDanhSach — Xóa SP khỏi danh sách tạm → còn đúng số")
    void TC10_XoaSPKhoiDanhSach() {
        java.util.ArrayList<ChiTietNhapKhoModel> ds = new java.util.ArrayList<>();
        ChiTietNhapKhoModel ct1 = taoChiTiet(1, "SP A", 5, 100000);
        ChiTietNhapKhoModel ct2 = taoChiTiet(2, "SP B", 3, 200000);
        ds.add(ct1);
        ds.add(ct2);

        ds.remove(ct1); // Nhấn nút ✕ trên dòng ct1

        assertEquals(1, ds.size());
        assertEquals("SP B", ds.get(0).getTenSP());
    }

    // ════════════════════════════════════════
    //  TÍNH TỔNG TIỀN PHIẾU
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC11_TinhTong_NhieuSP — Tổng tiền = tổng thành tiền các dòng")
    void TC11_TinhTong_NhieuSP() {
        List<ChiTietNhapKhoModel> ds = Arrays.asList(
                taoChiTiet(1, "SP A", 10, 100000),  // 1,000,000
                taoChiTiet(2, "SP B",  5, 200000)   // 1,000,000
        );
        double tong = ds.stream().mapToDouble(ChiTietNhapKhoModel::getThanhTien).sum();
        assertEquals(2000000, tong, 0.01);
    }

    @Test
    @DisplayName("TC12_TinhTong_DanhSachRong — Danh sách trống → tổng = 0")
    void TC12_TinhTong_DanhSachRong() {
        double tong = Collections.<ChiTietNhapKhoModel>emptyList()
                .stream().mapToDouble(ChiTietNhapKhoModel::getThanhTien).sum();
        assertEquals(0, tong, 0.01);
    }

    // ════════════════════════════════════════
    //  SỬA PHIẾU NHẬP KHO
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC13_SuaPhieu_HopLe — Cập nhật phiếu hợp lệ → thành công")
    void TC13_SuaPhieu_HopLe() {
        QuanLyKhoModel phieu = taoPhieu(5, 1, "NCC A", 3000000);
        List<ChiTietNhapKhoModel> chiTiets = List.of(taoChiTiet(1, "SP A", 15, 200000));
        when(khoDao.capNhatPhieuNhapKho(phieu, chiTiets)).thenReturn(true);

        assertTrue(khoDao.capNhatPhieuNhapKho(phieu, chiTiets));
    }

    @Test
    @DisplayName("TC14_SuaPhieu_ChuaChon — Chưa chọn phiếu → từ chối")
    void TC14_SuaPhieu_ChuaChon() {
        QuanLyKhoModel chon = null;
        assertFalse(chon != null, "Chưa chọn phiếu phải bị từ chối");
    }

    @Test
    @DisplayName("TC15_SuaPhieu_DanhSachTamRong — Xóa hết SP trong phiếu sửa → từ chối lưu")
    void TC15_SuaPhieu_DanhSachTamRong() {
        List<ChiTietNhapKhoModel> danhSachTam = Collections.emptyList();
        assertFalse(!danhSachTam.isEmpty(), "Danh sách rỗng không cho phép lưu phiếu");
    }

    @Test
    @DisplayName("TC16_SuaPhieu_LuuThatBai — DAO lỗi khi cập nhật → thất bại")
    void TC16_SuaPhieu_LuuThatBai() {
        QuanLyKhoModel p = taoPhieu(3, 2, "NCC B", 500000);
        List<ChiTietNhapKhoModel> cts = List.of(taoChiTiet(2, "SP B", 2, 250000));
        when(khoDao.capNhatPhieuNhapKho(any(), anyList())).thenReturn(false);

        assertFalse(khoDao.capNhatPhieuNhapKho(p, cts));
    }

    // ════════════════════════════════════════
    //  XÓA PHIẾU NHẬP KHO
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC17_XoaPhieu_HopLe — Xóa phiếu → thành công, tồn kho được hoàn lại")
    void TC17_XoaPhieu_HopLe() {
        when(khoDao.xoaPhieuNhap(1)).thenReturn(true);
        assertTrue(khoDao.xoaPhieuNhap(1));
        verify(khoDao, times(1)).xoaPhieuNhap(1);
    }

    @Test
    @DisplayName("TC18_XoaPhieu_ChuaChon — Chưa chọn phiếu → từ chối")
    void TC18_XoaPhieu_ChuaChon() {
        QuanLyKhoModel chon = null;
        assertFalse(chon != null);
    }

    @Test
    @DisplayName("TC19_XoaPhieu_ThatBai — DAO lỗi khi xóa → thất bại")
    void TC19_XoaPhieu_ThatBai() {
        when(khoDao.xoaPhieuNhap(99)).thenReturn(false);
        assertFalse(khoDao.xoaPhieuNhap(99));
    }

    // ════════════════════════════════════════
    //  TÌM KIẾM LỊCH SỬ PHIẾU NHẬP KHO
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC20_TimKiem_TheoMaPhieu — Tìm theo mã phiếu → đúng kết quả")
    void TC20_TimKiem_TheoMaPhieu() {
        List<QuanLyKhoModel> ds = Arrays.asList(
                taoPhieu(101, 1, "Cong Ty A", 1000000),
                taoPhieu(202, 2, "Cong Ty B", 2000000)
        );
        String kw = "101";
        List<QuanLyKhoModel> result = ds.stream()
                .filter(p -> String.valueOf(p.getMaNhapKho()).contains(kw))
                .toList();
        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getMaNhapKho());
    }

    @Test
    @DisplayName("TC21_TimKiem_TheoTenNCC — Tìm theo tên NCC → đúng kết quả")
    void TC21_TimKiem_TheoTenNCC() {
        List<QuanLyKhoModel> ds = Arrays.asList(
                taoPhieu(1, 1, "Cong Ty ABC", 500000),
                taoPhieu(2, 2, "Nha Phan Phoi XYZ", 800000)
        );
        String kw = "abc";
        List<QuanLyKhoModel> result = ds.stream()
                .filter(p -> p.getTenNCC().toLowerCase().contains(kw))
                .toList();
        assertEquals(1, result.size());
        assertEquals("Cong Ty ABC", result.get(0).getTenNCC());
    }

    @Test
    @DisplayName("TC22_TimKiem_TheoNgayNhap — Tìm theo ngày nhập → đúng kết quả")
    void TC22_TimKiem_TheoNgayNhap() {
        List<QuanLyKhoModel> ds = Arrays.asList(
                taoPhieu(1, 1, "NCC A", 100000),
                taoPhieu(2, 2, "NCC B", 200000)
        );
        // phieu 1 có ngayNhap = "2025-01-15" (set trong taoPhieu)
        String kw = "2025-01-15";
        List<QuanLyKhoModel> result = ds.stream()
                .filter(p -> p.getNgayNhap().contains(kw))
                .toList();
        assertEquals(2, result.size(), "Cả 2 phiếu đều có ngày 2025-01-15");
    }

    @Test
    @DisplayName("TC23_TimKiem_TuKhoaRong — Từ khóa rỗng → toàn bộ danh sách")
    void TC23_TimKiem_TuKhoaRong() {
        List<QuanLyKhoModel> goc = Arrays.asList(
                taoPhieu(1, 1, "A", 100000),
                taoPhieu(2, 2, "B", 200000),
                taoPhieu(3, 3, "C", 300000)
        );
        String kw = "";
        List<QuanLyKhoModel> result = kw.trim().isEmpty() ? goc : goc.stream()
                .filter(p -> p.getTenNCC().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size(), "Từ khóa rỗng phải trả toàn bộ");
    }

    @Test
    @DisplayName("TC24_TimKiem_KhongKhop — Từ khóa không khớp → danh sách rỗng")
    void TC24_TimKiem_KhongKhop() {
        List<QuanLyKhoModel> ds = List.of(taoPhieu(1, 1, "Cong Ty A", 100000));
        List<QuanLyKhoModel> result = ds.stream()
                .filter(p -> p.getTenNCC().toLowerCase().contains("zzz")).toList();
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("TC25_TimKiem_KhongPhanBietHoa — Tìm không phân biệt hoa thường")
    void TC25_TimKiem_KhongPhanBietHoa() {
        List<QuanLyKhoModel> ds = List.of(taoPhieu(1, 1, "Cong Ty ABC", 100000));
        List<QuanLyKhoModel> result = ds.stream()
                .filter(p -> p.getTenNCC().toLowerCase().contains("CONG TY ABC".toLowerCase()))
                .toList();
        assertEquals(1, result.size());
    }

    // ════════════════════════════════════════
    //  TẢI DỮ LIỆU LỊCH SỬ
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC26_TaiLichSu_CoData — DAO trả data → đủ phần tử")
    void TC26_TaiLichSu_CoData() {
        when(khoDao.layLichSuNhapKho()).thenReturn(Arrays.asList(
                taoPhieu(1, 1, "A", 100000),
                taoPhieu(2, 2, "B", 200000)
        ));
        assertEquals(2, khoDao.layLichSuNhapKho().size());
    }

    @Test
    @DisplayName("TC27_TaiLichSu_Rong — DAO trả rỗng → danh sách trống")
    void TC27_TaiLichSu_Rong() {
        when(khoDao.layLichSuNhapKho()).thenReturn(Collections.emptyList());
        assertTrue(khoDao.layLichSuNhapKho().isEmpty());
    }

    @Test
    @DisplayName("TC28_TaiChiTiet_TheoMaPhieu — DAO trả chi tiết đúng phiếu")
    void TC28_TaiChiTiet_TheoMaPhieu() {
        List<ChiTietNhapKhoModel> cts = Arrays.asList(
                taoChiTiet(1, "SP A", 10, 100000),
                taoChiTiet(2, "SP B",  5, 200000)
        );
        when(khoDao.layChiTietTheoMaPhieu(1)).thenReturn(cts);

        List<ChiTietNhapKhoModel> result = khoDao.layChiTietTheoMaPhieu(1);
        assertEquals(2, result.size());
        assertEquals("SP A", result.get(0).getTenSP());
    }

    // ════════════════════════════════════════
    //  VALIDATION ĐỊNH DẠNG SỐ LIỆU
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC29_DonGia_ChiNhapSo — Đơn giá chỉ chứa số → hợp lệ")
    void TC29_DonGia_ChiNhapSo() {
        String input = "150000";
        assertTrue(input.matches("\\d+"), "Đơn giá chỉ số phải hợp lệ");
    }

    @Test
    @DisplayName("TC30_DonGia_CoKyTuLa — Đơn giá chứa chữ → không hợp lệ")
    void TC30_DonGia_CoKyTuLa() {
        String raw = "150.000".replaceAll("[^\\d]", ""); // sau khi strip dấu chấm
        assertEquals("150000", raw, "Sau khi loại dấu chấm phải ra số thuần");
        assertTrue(raw.matches("\\d+"));
    }

    @Test
    @DisplayName("TC31_SoLuong_ChiNhapSoNguyen — Số lượng phải là số nguyên dương")
    void TC31_SoLuong_ChiNhapSoNguyen() {
        String sl = "10";
        assertTrue(sl.matches("\\d+") && Integer.parseInt(sl) > 0);
    }

    @Test
    @DisplayName("TC32_SoLuong_Am — Số lượng âm → không hợp lệ")
    void TC32_SoLuong_Am() {
        int soLuong = -5;
        assertFalse(soLuong > 0, "Số lượng âm phải bị từ chối");
    }

    // ════════ TEST LỖI (FAIL) ════════

    @Test
    @DisplayName("TC33_FAIL_TongTien_KhacTongThanhTien_ChiTiet — TongTien phiếu không khớp tổng các dòng chi tiết → FAIL")
    void TC33_FAIL_TongTien_KhacTongThanhTien_ChiTiet() {
        // Bug: khi tạo phiếu, taoPhieu() cho phép truyền tongTien tùy ý
        // thay vì tự tính từ danh sách chi tiết → dễ xảy ra sai lệch
        List<ChiTietNhapKhoModel> chiTiets = Arrays.asList(
                taoChiTiet(1, "SP A", 10, 100000),  // 1,000,000
                taoChiTiet(2, "SP B",  5, 200000)   // 1,000,000  → tổng đúng = 2,000,000
        );
        // Nhưng phiếu được tạo với tongTien = 9,999,999 (nhập sai)
        QuanLyKhoModel phieu = taoPhieu(0, 1, "NCC A", 9999999);

        double tongTinhDung = chiTiets.stream()
                .mapToDouble(ChiTietNhapKhoModel::getThanhTien).sum();

        // Kỳ vọng đúng: tongTien của phiếu phải bằng tổng thành tiền chi tiết
        assertEquals(tongTinhDung, phieu.getTongTien(), 0.01,
                "BUG: tongTien trong phiếu không được tự tính lại từ danh sách chi tiết → mismatch");
    }

    @Test
    @DisplayName("TC34_FAIL_ThemSPTrung_VaoDanhSachTam — SP trùng mã được thêm 2 lần thay vì cộng số lượng → FAIL")
    void TC34_FAIL_ThemSPTrung_VaoDanhSachTam() {
        // Bug: khi người dùng thêm cùng một SP vào danh sách tạm lần 2,
        // hệ thống đáng lẽ phải cộng dồn số lượng, không tạo dòng trùng
        java.util.ArrayList<ChiTietNhapKhoModel> danhSachTam = new java.util.ArrayList<>();
        ChiTietNhapKhoModel ct1 = taoChiTiet(1, "SP A", 5, 100000);
        ChiTietNhapKhoModel ct2 = taoChiTiet(1, "SP A", 3, 100000); // cùng maSP = 1

        danhSachTam.add(ct1);
        danhSachTam.add(ct2); // Bug: thêm thẳng vào thay vì merge

        // Kỳ vọng đúng: chỉ có 1 dòng với soLuong = 5 + 3 = 8
        assertEquals(1, danhSachTam.size(),
                "BUG: SP cùng mã được thêm 2 lần tạo dòng trùng thay vì cộng dồn số lượng");
    }

    @Test
    @DisplayName("TC35_FAIL_XoaPhieu_SoLuongTon_KhongDuocHoanLai — Xóa phiếu nhưng soLuongTon SP không giảm lại → FAIL")
    void TC35_FAIL_XoaPhieu_SoLuongTon_KhongDuocHoanLai() {
        // Bug: khi xóa phiếu nhập kho, hệ thống phải giảm soLuongTon của từng SP
        // Nhưng nếu DAO chỉ xóa bản ghi phiếu mà không rollback tồn kho → dữ liệu sai
        // Mô phỏng: soLuongTon ban đầu = 10 (đã được cộng khi nhập phiếu)
        int soLuongTonHienTai = 10;
        int soLuongDaNhap     = 10; // phiếu nhập 10 cái

        // Giả lập xóa phiếu KHÔNG rollback tồn kho
        // soLuongTon vẫn là 10 → SAI, phải về 0
        int soLuongTonSauXoa = soLuongTonHienTai; // Bug: không trừ lại

        // Kỳ vọng đúng: soLuongTon = soLuongTonHienTai - soLuongDaNhap = 0
        assertEquals(soLuongTonHienTai - soLuongDaNhap, soLuongTonSauXoa,
                "BUG: xóa phiếu nhập kho không rollback soLuongTon về trạng thái trước khi nhập");
    }
}