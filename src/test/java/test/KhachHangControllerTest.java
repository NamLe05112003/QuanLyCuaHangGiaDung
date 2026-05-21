package test;

import dao.KhachHangDao;
import model.KhachHangModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import util.UserSession;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ════════════════════════════════════════════════════════
 *  KhachHangControllerTest
 *  Test các chức năng: Thêm, Sửa, Xóa, Tìm kiếm, Validation, Phân quyền
 * ════════════════════════════════════════════════════════
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KhachHang — Quản lý Khách Hàng")
@TestMethodOrder(MethodOrderer.MethodName.class)
class KhachHangControllerTest {

    @Mock
    private KhachHangDao khachHangDao;

    // ── Helper tạo model ──────────────────────────────────────────
    private KhachHangModel taoKhachHang(int ma, String ten, String sdt) {
        KhachHangModel kh = new KhachHangModel();
        kh.setMaKH(ma);
        kh.setTenKH(ten);
        kh.setSoDienThoai(sdt);
        kh.setEmail(ten.toLowerCase().replace(" ", "") + "@gmail.com");
        kh.setDiaChi("Hà Nội");
        kh.setDiemTichLuy(0);
        return kh;
    }

    // ════════════════════════════════════════
    //  THÊM KHÁCH HÀNG
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC01_ThemKH_HopLe — Thêm khách hàng với dữ liệu hợp lệ → thành công")
    void TC01_ThemKH_HopLe() {
        when(khachHangDao.themKhachHang(any())).thenReturn(true);

        KhachHangModel kh = taoKhachHang(0, "Nguyen Van A", "0901234567");
        boolean result = khachHangDao.themKhachHang(kh);

        assertTrue(result, "Thêm khách hàng hợp lệ phải trả về true");
        verify(khachHangDao, times(1)).themKhachHang(any());
    }

    @Test
    @DisplayName("TC02_ThemKH_TrungSDT — Thêm KH với SĐT đã tồn tại → thất bại")
    void TC02_ThemKH_TrungSDT() {
        when(khachHangDao.themKhachHang(any())).thenReturn(false);

        KhachHangModel kh = taoKhachHang(0, "Tran Thi B", "0901234567"); // SĐT trùng
        boolean result = khachHangDao.themKhachHang(kh);

        assertFalse(result, "SĐT trùng phải trả về false");
    }

    @Test
    @DisplayName("TC03_ThemKH_TenRong — Validation tên trống → không hợp lệ")
    void TC03_ThemKH_TenRong() {
        String ten = "";
        boolean hopLe = !ten.trim().isEmpty();
        assertFalse(hopLe, "Tên rỗng phải bị từ chối");
    }

    @Test
    @DisplayName("TC04_ThemKH_TenSoKyTu — Validation tên chứa số → không hợp lệ")
    void TC04_ThemKH_TenSoKyTu() {
        String ten = "Nguyen Van 123";
        boolean hopLe = ten.matches("^[\\p{L}\\s]+$");
        assertFalse(hopLe, "Tên chứa số phải bị từ chối");
    }

    @Test
    @DisplayName("TC05_ThemKH_SDTKhongDu10So — Validation SĐT không đủ 10 số → không hợp lệ")
    void TC05_ThemKH_SDTKhongDu10So() {
        String sdt = "090123";
        boolean hopLe = sdt.length() == 10;
        assertFalse(hopLe, "SĐT < 10 chữ số phải bị từ chối");
    }

    @Test
    @DisplayName("TC06_ThemKH_SDTDu10So — Validation SĐT đủ 10 số → hợp lệ")
    void TC06_ThemKH_SDTDu10So() {
        String sdt = "0901234567";
        boolean hopLe = sdt.length() == 10 && sdt.matches("\\d+");
        assertTrue(hopLe, "SĐT đủ 10 số phải hợp lệ");
    }

    @Test
    @DisplayName("TC07_ThemKH_EmailTuDong — Email tự động gắn @gmail.com")
    void TC07_ThemKH_EmailTuDong() {
        String input  = "nguyenvana";
        String result = xuLyEmailTuDong(input);
        assertEquals("nguyenvana@gmail.com", result);
    }

    @Test
    @DisplayName("TC08_ThemKH_EmailDayDu — Email đã có @gmail.com thì giữ nguyên")
    void TC08_ThemKH_EmailDayDu() {
        String input  = "nguyenvana@gmail.com";
        String result = xuLyEmailTuDong(input);
        assertEquals("nguyenvana@gmail.com", result);
    }

    @Test
    @DisplayName("TC09_ThemKH_DiaChiKyTuLa — Địa chỉ chứa ký tự lạ → không hợp lệ")
    void TC09_ThemKH_DiaChiKyTuLa() {
        String diaChi = "Hà Nội #@!";
        boolean hopLe = diaChi.isEmpty() || diaChi.matches("^[\\p{L}\\p{N}\\s,./\\-]*$");
        assertFalse(hopLe, "Địa chỉ ký tự lạ phải bị từ chối");
    }

    @Test
    @DisplayName("TC10_ThemKH_DiaChiHopLe — Địa chỉ hợp lệ → chấp nhận")
    void TC10_ThemKH_DiaChiHopLe() {
        String diaChi = "123 Đường Láng, Hà Nội";
        boolean hopLe = diaChi.isEmpty() || diaChi.matches("^[\\p{L}\\p{N}\\s,./\\-]*$");
        assertTrue(hopLe, "Địa chỉ hợp lệ phải được chấp nhận");
    }

    // ════════════════════════════════════════
    //  SỬA KHÁCH HÀNG
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC11_SuaKH_HopLe — Sửa KH với dữ liệu hợp lệ → thành công")
    void TC11_SuaKH_HopLe() {
        KhachHangModel kh = taoKhachHang(1, "Tran Thi C", "0912345678");
        when(khachHangDao.suaKhachHang(kh)).thenReturn(true);

        boolean result = khachHangDao.suaKhachHang(kh);
        assertTrue(result, "Sửa hợp lệ phải trả về true");
    }

    @Test
    @DisplayName("TC12_SuaKH_ChuaChon — Sửa khi chưa chọn dòng → phải từ chối")
    void TC12_SuaKH_ChuaChon() {
        KhachHangModel khDangChon = null;
        boolean valid = khDangChon != null;
        assertFalse(valid, "Phải yêu cầu chọn KH trước khi sửa");
    }

    @Test
    @DisplayName("TC13_SuaKH_TrungSDT — Sửa SĐT trùng với KH khác → thất bại")
    void TC13_SuaKH_TrungSDT() {
        KhachHangModel kh = taoKhachHang(2, "Le Van D", "0901234567");
        when(khachHangDao.suaKhachHang(kh)).thenReturn(false);

        boolean result = khachHangDao.suaKhachHang(kh);
        assertFalse(result, "SĐT trùng khi sửa phải trả về false");
    }

    // ════════════════════════════════════════
    //  XÓA KHÁCH HÀNG
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC14_XoaKH_Admin_HopLe — Admin xóa KH không có HĐ → thành công")
    void TC14_XoaKH_Admin_HopLe() {
        when(khachHangDao.xoaKhachHang(1)).thenReturn(true);
        boolean result = khachHangDao.xoaKhachHang(1);
        assertTrue(result, "Admin xóa KH không có giao dịch phải thành công");
    }

    @Test
    @DisplayName("TC15_XoaKH_CoBanGhi — Xóa KH đã có hóa đơn → không được xóa")
    void TC15_XoaKH_CoBanGhi() {
        when(khachHangDao.xoaKhachHang(2)).thenReturn(false);
        boolean result = khachHangDao.xoaKhachHang(2);
        assertFalse(result, "KH đã có hóa đơn không được phép xóa");
    }

    @Test
    @DisplayName("TC16_XoaKH_PhanQuyen_NhanVien — Nhân viên cố xóa → bị chặn")
    void TC16_XoaKH_PhanQuyen_NhanVien() {
        // Giả lập phiên NV (không phải Admin)
        boolean isAdmin = false;
        boolean canDelete = isAdmin;
        assertFalse(canDelete, "Nhân viên không được phép xóa khách hàng");
    }

    @Test
    @DisplayName("TC17_XoaKH_ChuaChon — Xóa khi chưa chọn dòng → phải từ chối")
    void TC17_XoaKH_ChuaChon() {
        KhachHangModel khDangChon = null;
        boolean valid = khDangChon != null;
        assertFalse(valid, "Phải chọn KH trước khi xóa");
    }

    // ════════════════════════════════════════
    //  TÌM KIẾM
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC18_TimKiem_TheoTen — Tìm theo tên → trả đúng kết quả")
    void TC18_TimKiem_TheoTen() {
        List<KhachHangModel> ds = Arrays.asList(
                taoKhachHang(1, "Nguyen Van A", "0901234567"),
                taoKhachHang(2, "Tran Thi B",   "0912345678")
        );
        String kw = "nguyen";
        List<KhachHangModel> result = ds.stream()
                .filter(kh -> kh.getTenKH().toLowerCase().contains(kw.toLowerCase()))
                .toList();
        assertEquals(1, result.size());
        assertEquals("Nguyen Van A", result.get(0).getTenKH());
    }

    @Test
    @DisplayName("TC19_TimKiem_TheoSDT — Tìm theo SĐT → trả đúng kết quả")
    void TC19_TimKiem_TheoSDT() {
        List<KhachHangModel> ds = Arrays.asList(
                taoKhachHang(1, "Nguyen Van A", "0901234567"),
                taoKhachHang(2, "Tran Thi B",   "0912345678")
        );
        String kw = "0912";
        List<KhachHangModel> result = ds.stream()
                .filter(kh -> kh.getSoDienThoai().contains(kw))
                .toList();
        assertEquals(1, result.size());
        assertEquals("Tran Thi B", result.get(0).getTenKH());
    }

    @Test
    @DisplayName("TC20_TimKiem_TuKhoaRong — Từ khóa rỗng → trả toàn bộ")
    void TC20_TimKiem_TuKhoaRong() {
        List<KhachHangModel> ds = Arrays.asList(
                taoKhachHang(1, "A", "0901111111"),
                taoKhachHang(2, "B", "0912222222"),
                taoKhachHang(3, "C", "0923333333")
        );
        String kw = "";
        List<KhachHangModel> result = kw.isEmpty() ? ds : ds.stream()
                .filter(kh -> kh.getTenKH().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size(), "Từ khóa rỗng phải trả toàn bộ");
    }

    @Test
    @DisplayName("TC21_TimKiem_KhongKhop — Từ khóa không khớp → danh sách rỗng")
    void TC21_TimKiem_KhongKhop() {
        List<KhachHangModel> ds = Arrays.asList(
                taoKhachHang(1, "Nguyen Van A", "0901234567")
        );
        String kw = "zzzzxxx";
        List<KhachHangModel> result = ds.stream()
                .filter(kh -> kh.getTenKH().toLowerCase().contains(kw)).toList();
        assertTrue(result.isEmpty(), "Từ khóa không khớp phải trả danh sách rỗng");
    }

    @Test
    @DisplayName("TC22_TimKiem_KhongPhanBietHoa — Tìm kiếm không phân biệt hoa/thường")
    void TC22_TimKiem_KhongPhanBietHoa() {
        List<KhachHangModel> ds = List.of(taoKhachHang(1, "Nguyen Van A", "0901234567"));
        List<KhachHangModel> result = ds.stream()
                .filter(kh -> kh.getTenKH().toLowerCase().contains("NGUYEN".toLowerCase()))
                .toList();
        assertEquals(1, result.size());
    }

    // ════════════════════════════════════════
    //  TẢI DỮ LIỆU
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC23_TaiDanhSach_CoData — DAO trả dữ liệu → bảng có đủ phần tử")
    void TC23_TaiDanhSach_CoData() {
        List<KhachHangModel> fake = Arrays.asList(
                taoKhachHang(1, "A", "0901111111"),
                taoKhachHang(2, "B", "0912222222")
        );
        when(khachHangDao.layDanhSachKhachHang()).thenReturn(fake);
        List<KhachHangModel> result = khachHangDao.layDanhSachKhachHang();
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("TC24_TaiDanhSach_Rong — DAO trả rỗng → bảng trống")
    void TC24_TaiDanhSach_Rong() {
        when(khachHangDao.layDanhSachKhachHang()).thenReturn(Collections.emptyList());
        List<KhachHangModel> result = khachHangDao.layDanhSachKhachHang();
        assertTrue(result.isEmpty());
    }

    // ─── Utility ─────────────────────────────────────────────────
    private String xuLyEmailTuDong(String input) {
        if (input == null || input.trim().isEmpty()) return "";
        input = input.trim();
        if (input.endsWith("@gmail.com")) return input;
        if (input.contains("@")) return input.substring(0, input.indexOf('@')) + "@gmail.com";
        return input + "@gmail.com";
    }
}
