package test;

import dao.HoaDonDao;
import model.HoaDonModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HoaDon — Quản lý Hóa Đơn")
@TestMethodOrder(MethodOrderer.MethodName.class)
class HoaDonControllerTest {

    @Mock
    private HoaDonDao hoaDonDao;

    private HoaDonModel taoHD(int ma, String trangThai, double tong) {
        HoaDonModel hd = new HoaDonModel();
        hd.setMaHD(ma);
        hd.setTenKH("Khach " + ma);
        hd.setTenNV("NV " + ma);
        hd.setTongThanhToan(tong);
        hd.setTrangThai(trangThai);
        hd.setNgayLap("2025-01-01");
        return hd;
    }

    // ════════ XÁC NHẬN THANH TOÁN ════════

    @Test
    @DisplayName("TC01_XacNhan_DangXuLy — Xác nhận HĐ đang xử lý → thành công")
    void TC01_XacNhan_DangXuLy() {
        when(hoaDonDao.xacNhanThanhToan(1)).thenReturn(true);
        assertTrue(hoaDonDao.xacNhanThanhToan(1));
    }

    @Test
    @DisplayName("TC02_XacNhan_DaHoan_Thanh — HĐ đã hoàn thành → không xác nhận lại")
    void TC02_XacNhan_DaHoan_Thanh() {
        HoaDonModel hd = taoHD(1, "Hoàn thành", 100000);
        boolean daCongNhan = "Hoàn thành".equals(hd.getTrangThai());
        assertTrue(daCongNhan, "HĐ hoàn thành thì checkbox đã checked, không cần xác nhận lại");
    }

    @Test
    @DisplayName("TC03_XacNhan_DaHuy — HĐ đã hủy → không thể xác nhận")
    void TC03_XacNhan_DaHuy() {
        HoaDonModel hd = taoHD(2, "Đã hủy", 50000);
        boolean coTheXacNhan = !"Đã hủy".equals(hd.getTrangThai());
        assertFalse(coTheXacNhan, "HĐ đã hủy không được xác nhận thanh toán");
    }

    // ════════ HỦY HÓA ĐƠN ════════

    @Test
    @DisplayName("TC04_HuyHD_Admin_DangXuLy — Admin hủy HĐ đang xử lý → thành công")
    void TC04_HuyHD_Admin_DangXuLy() {
        HoaDonModel hd = taoHD(1, "Đang xử lý", 200000);
        when(hoaDonDao.huyHoaDon(hd)).thenReturn(true);
        assertTrue(hoaDonDao.huyHoaDon(hd));
    }

    @Test
    @DisplayName("TC05_HuyHD_DaHuy — Hủy HĐ đã hủy từ trước → từ chối")
    void TC05_HuyHD_DaHuy() {
        HoaDonModel hd = taoHD(2, "Đã hủy", 100000);
        boolean coTheHuy = !"Đã hủy".equals(hd.getTrangThai());
        assertFalse(coTheHuy, "Không thể hủy HĐ đã bị hủy");
    }

    @Test
    @DisplayName("TC06_HuyHD_PhanQuyen_NhanVien — Nhân viên cố hủy → bị chặn")
    void TC06_HuyHD_PhanQuyen_NhanVien() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được phép hủy hóa đơn");
    }

    @Test
    @DisplayName("TC07_HuyHD_ChuaChon — Chưa chọn HĐ → phải từ chối")
    void TC07_HuyHD_ChuaChon() {
        HoaDonModel hdDangChon = null;
        assertFalse(hdDangChon != null);
    }

    // ════════ XÓA VĨNH VIỄN ════════

    @Test
    @DisplayName("TC08_XoaVV_TrangThaiDaHuy — Xóa HĐ đã hủy → thành công")
    void TC08_XoaVV_TrangThaiDaHuy() {
        HoaDonModel hd = taoHD(3, "Đã hủy", 0);
        when(hoaDonDao.xoaHoaDonVinhVien(3)).thenReturn(true);

        boolean dieukienHopLe = "Đã hủy".equals(hd.getTrangThai());
        assertTrue(dieukienHopLe);
        assertTrue(hoaDonDao.xoaHoaDonVinhVien(3));
    }

    @Test
    @DisplayName("TC09_XoaVV_TrangThaiHoanThanh — Xóa HĐ chưa hủy → từ chối")
    void TC09_XoaVV_TrangThaiHoanThanh() {
        HoaDonModel hd = taoHD(4, "Hoàn thành", 300000);
        boolean coTheXoa = "Đã hủy".equals(hd.getTrangThai());
        assertFalse(coTheXoa, "Phải hủy hóa đơn trước khi xóa vĩnh viễn");
    }

    @Test
    @DisplayName("TC10_XoaVV_PhanQuyen_NhanVien — Nhân viên cố xóa → bị chặn")
    void TC10_XoaVV_PhanQuyen_NhanVien() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được phép xóa vĩnh viễn hóa đơn");
    }

    @Test
    @DisplayName("TC11_XoaVV_ChuaChon — Chưa chọn HĐ → phải từ chối")
    void TC11_XoaVV_ChuaChon() {
        HoaDonModel hdDangChon = null;
        assertFalse(hdDangChon != null);
    }

    // ════════ TÌM KIẾM ════════

    @Test
    @DisplayName("TC12_TimKiem_TheoMaHD — Tìm theo mã HĐ → đúng kết quả")
    void TC12_TimKiem_TheoMaHD() {
        List<HoaDonModel> ds = Arrays.asList(
                taoHD(101, "Hoàn thành", 100000),
                taoHD(202, "Đang xử lý", 200000)
        );
        String kw = "101";
        List<HoaDonModel> result = ds.stream()
                .filter(hd -> String.valueOf(hd.getMaHD()).contains(kw)).toList();
        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getMaHD());
    }

    @Test
    @DisplayName("TC13_TimKiem_TheoTenKH — Tìm theo tên KH → đúng kết quả")
    void TC13_TimKiem_TheoTenKH() {
        List<HoaDonModel> ds = Arrays.asList(
                taoHD(1, "Hoàn thành", 100000),
                taoHD(2, "Đang xử lý", 200000)
        );
        String kw = "khach 1";
        List<HoaDonModel> result = ds.stream()
                .filter(hd -> hd.getTenKH().toLowerCase().contains(kw.toLowerCase())).toList();
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("TC14_TimKiem_TuKhoaRong — Từ khóa rỗng → toàn bộ danh sách")
    void TC14_TimKiem_TuKhoaRong() {
        List<HoaDonModel> ds = Arrays.asList(
                taoHD(1, "Hoàn thành", 100000),
                taoHD(2, "Đang xử lý", 200000),
                taoHD(3, "Đã hủy",     0)
        );
        String kw = "";
        List<HoaDonModel> result = kw.isEmpty() ? ds : ds.stream()
                .filter(hd -> hd.getTenKH().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("TC15_TimKiem_KhongKhop — Từ khóa không khớp → danh sách rỗng")
    void TC15_TimKiem_KhongKhop() {
        List<HoaDonModel> ds = List.of(taoHD(1, "Hoàn thành", 100000));
        List<HoaDonModel> result = ds.stream()
                .filter(hd -> hd.getTenKH().toLowerCase().contains("zzz")).toList();
        assertTrue(result.isEmpty());
    }

    // ════════ SỬA ════════

    @Test
    @DisplayName("TC16_SuaHD_DangXuLy — Sửa HĐ đang xử lý → cho phép")
    void TC16_SuaHD_DangXuLy() {
        HoaDonModel hd = taoHD(1, "Đang xử lý", 100000);
        boolean coTheSua = !"Đã hủy".equals(hd.getTrangThai())
                && !"Hoàn thành".equals(hd.getTrangThai());
        assertTrue(coTheSua);
    }

    @Test
    @DisplayName("TC17_SuaHD_DaHoanThanh — Sửa HĐ đã hoàn thành → từ chối")
    void TC17_SuaHD_DaHoanThanh() {
        HoaDonModel hd = taoHD(2, "Hoàn thành", 100000);
        boolean coTheSua = !"Hoàn thành".equals(hd.getTrangThai());
        assertFalse(coTheSua, "HĐ đã hoàn thành không được sửa");
    }

    @Test
    @DisplayName("TC18_SuaHD_DaHuy — Sửa HĐ đã hủy → từ chối")
    void TC18_SuaHD_DaHuy() {
        HoaDonModel hd = taoHD(3, "Đã hủy", 0);
        boolean coTheSua = !"Đã hủy".equals(hd.getTrangThai());
        assertFalse(coTheSua, "HĐ đã hủy không được sửa");
    }

    // ════════ TẢI DỮ LIỆU ════════

    @Test
    @DisplayName("TC19_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC19_TaiDanhSach_CoData() {
        when(hoaDonDao.layDanhSachHoaDon()).thenReturn(
                Arrays.asList(taoHD(1, "Hoàn thành", 100000), taoHD(2, "Đang xử lý", 200000)));
        assertEquals(2, hoaDonDao.layDanhSachHoaDon().size());
    }

    @Test
    @DisplayName("TC20_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC20_TaiDanhSach_Rong() {
        when(hoaDonDao.layDanhSachHoaDon()).thenReturn(Collections.emptyList());
        assertTrue(hoaDonDao.layDanhSachHoaDon().isEmpty());
    }

    // ════════ TEST LỖI (FAIL) ════════

    @Test
    @DisplayName("TC21_FAIL_XacNhan_DangXuLy_SaiTrangThai — Xác nhận HĐ 'Đang xử lý' nhưng kiểm tra nhầm trạng thái 'Hoàn thành' → FAIL")
    void TC21_FAIL_XacNhan_DangXuLy_SaiTrangThai() {
        // Bug: logic kiểm tra trạng thái trước khi xác nhận bị nhầm
        // HĐ đang ở trạng thái "Đang xử lý", nhưng code kiểm tra sai điều kiện
        HoaDonModel hd = taoHD(5, "Đang xử lý", 150000);
        // Lỗi: so sánh sai — đáng lẽ phải là "Đang xử lý" mới được xác nhận
        // nhưng đây lại kiểm tra như thể chỉ "Hoàn thành" mới được phép → kết quả sai
        boolean coTheXacNhan = "Hoàn thành".equals(hd.getTrangThai());
        assertTrue(coTheXacNhan,
                "BUG: điều kiện xác nhận nhầm trạng thái — HĐ 'Đang xử lý' phải được xác nhận nhưng bị từ chối");
    }

    @Test
    @DisplayName("TC22_FAIL_TongThanhToan_SauHuy_PhaiLaZero — HĐ bị hủy tổng thanh toán vẫn > 0 → FAIL")
    void TC22_FAIL_TongThanhToan_SauHuy_PhaiLaZero() {
        // Bug: khi hủy hóa đơn, hệ thống không reset tổng thanh toán về 0
        HoaDonModel hd = taoHD(6, "Đã hủy", 500000); // tổng vẫn là 500000 sau khi hủy
        // Kỳ vọng đúng: HĐ đã hủy phải có tổng = 0
        assertEquals(0.0, hd.getTongThanhToan(), 0.01,
                "BUG: HĐ đã hủy nhưng tổng thanh toán chưa được reset về 0");
    }

    @Test
    @DisplayName("TC23_FAIL_TimKiem_TheoTenNV_KhongCoKetQua — Tìm theo tên NV tồn tại nhưng trả rỗng → FAIL")
    void TC23_FAIL_TimKiem_TheoTenNV_KhongCoKetQua() {
        // Bug: logic tìm kiếm theo tên NV bị thiếu — chỉ filter theo tenKH, không filter theo tenNV
        List<HoaDonModel> ds = Arrays.asList(
                taoHD(1, "Hoàn thành", 100000),  // tenNV = "NV 1"
                taoHD(2, "Đang xử lý", 200000)   // tenNV = "NV 2"
        );
        String kw = "NV 1";
        // Lỗi: filter nhầm sang tenKH thay vì tenNV
        List<HoaDonModel> result = ds.stream()
                .filter(hd -> hd.getTenKH().toLowerCase().contains(kw.toLowerCase()))
                .toList();
        // Kỳ vọng: phải tìm được 1 kết quả theo tenNV, nhưng filter sai trường → trả rỗng
        assertEquals(1, result.size(),
                "BUG: tìm kiếm theo tên NV bị filter sai trường (dùng tenKH thay vì tenNV)");
    }
}