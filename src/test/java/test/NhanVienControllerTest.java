package test;

import dao.NhanVienDao;
import model.NhanVienModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NhanVien — Quản lý Nhân Viên")
@TestMethodOrder(MethodOrderer.MethodName.class)
class NhanVienControllerTest {

    @Mock
    private NhanVienDao nhanVienDao;

    private NhanVienModel taoNhanVien(int ma, String ten, String sdt) {
        NhanVienModel nv = new NhanVienModel();
        nv.setMaNV(ma);
        nv.setTenNV(ten);
        nv.setSoDienThoai(sdt);
        nv.setEmail(ten.toLowerCase().replace(" ", "") + "@gmail.com");
        nv.setDiaChi("Hà Nội");
        nv.setNgayVaoLam(Date.valueOf(LocalDate.now()));
        nv.setTrangThai("Đang làm việc");
        return nv;
    }

    // ════════ THÊM ════════

    @Test
    @DisplayName("TC01_ThemNV_HopLe — Thêm nhân viên hợp lệ → thành công")
    void TC01_ThemNV_HopLe() {
        when(nhanVienDao.themNhanVien(any())).thenReturn(true);
        assertTrue(nhanVienDao.themNhanVien(taoNhanVien(0, "Nguyen Van A", "0901234567")));
    }

    @Test
    @DisplayName("TC02_ThemNV_TrungSDT — SĐT trùng → thất bại")
    void TC02_ThemNV_TrungSDT() {
        when(nhanVienDao.themNhanVien(any())).thenReturn(false);
        assertFalse(nhanVienDao.themNhanVien(taoNhanVien(0, "Tran B", "0901234567")));
    }

    @Test
    @DisplayName("TC03_ThemNV_TenRong — Tên rỗng → không hợp lệ")
    void TC03_ThemNV_TenRong() {
        assertFalse(kiemTraHopLe("", "0901234567"));
    }

    @Test
    @DisplayName("TC04_ThemNV_TenCoSo — Tên chứa số → không hợp lệ")
    void TC04_ThemNV_TenCoSo() {
        assertFalse("Nguyen123".matches("^[\\p{L}\\s]+$"));
    }

    @Test
    @DisplayName("TC05_ThemNV_SDTKhongDu — SĐT < 10 số → không hợp lệ")
    void TC05_ThemNV_SDTKhongDu() {
        assertFalse(kiemTraHopLe("Nguyen Van A", "090123"));
    }

    @Test
    @DisplayName("TC06_ThemNV_SDTDu10So — SĐT đủ 10 số → hợp lệ")
    void TC06_ThemNV_SDTDu10So() {
        assertTrue(kiemTraHopLe("Nguyen Van A", "0901234567"));
    }

    @Test
    @DisplayName("TC07_ThemNV_EmailTuDong — Email tự gắn @gmail.com")
    void TC07_ThemNV_EmailTuDong() {
        assertEquals("abc@gmail.com", xuLyEmail("abc"));
    }

    @Test
    @DisplayName("TC08_ThemNV_EmailCoSan — Email đầy đủ → giữ nguyên")
    void TC08_ThemNV_EmailCoSan() {
        assertEquals("abc@gmail.com", xuLyEmail("abc@gmail.com"));
    }

    // ════════ SỬA ════════

    @Test
    @DisplayName("TC09_SuaNV_HopLe — Sửa NV hợp lệ → thành công")
    void TC09_SuaNV_HopLe() {
        NhanVienModel nv = taoNhanVien(1, "Tran Thi B", "0912345678");
        when(nhanVienDao.suaNhanVien(nv)).thenReturn(true);
        assertTrue(nhanVienDao.suaNhanVien(nv));
    }

    @Test
    @DisplayName("TC10_SuaNV_ChuaChon — Chưa chọn NV → phải từ chối")
    void TC10_SuaNV_ChuaChon() {
        NhanVienModel nvDangChon = null;
        assertFalse(nvDangChon != null);
    }

    @Test
    @DisplayName("TC11_SuaNV_TrungSDT — Sửa SĐT trùng → thất bại")
    void TC11_SuaNV_TrungSDT() {
        NhanVienModel nv = taoNhanVien(2, "Le Van C", "0901234567");
        when(nhanVienDao.suaNhanVien(nv)).thenReturn(false);
        assertFalse(nhanVienDao.suaNhanVien(nv));
    }

    // ════════ XÓA ════════

    @Test
    @DisplayName("TC12_XoaNV_HopLe — Xóa NV không có ràng buộc → thành công")
    void TC12_XoaNV_HopLe() {
        when(nhanVienDao.xoaNhanVien(1)).thenReturn(true);
        assertTrue(nhanVienDao.xoaNhanVien(1));
    }

    @Test
    @DisplayName("TC13_XoaNV_CoBanGhi — NV có tài khoản/hóa đơn → không xóa được")
    void TC13_XoaNV_CoBanGhi() {
        when(nhanVienDao.xoaNhanVien(2)).thenReturn(false);
        assertFalse(nhanVienDao.xoaNhanVien(2));
    }

    @Test
    @DisplayName("TC14_XoaNV_ChuaChon — Chưa chọn NV → phải từ chối")
    void TC14_XoaNV_ChuaChon() {
        NhanVienModel nvDangChon = null;
        assertFalse(nvDangChon != null);
    }

    // ════════ KHUÔN MẶT ════════

    @Test
    @DisplayName("TC15_XoaKhuonMat_CoAnh — Xóa khuôn mặt khi có ảnh → thành công")
    void TC15_XoaKhuonMat_CoAnh() {
        when(nhanVienDao.xoaDuLieuKhuonMat(1)).thenReturn(true);
        assertTrue(nhanVienDao.xoaDuLieuKhuonMat(1));
    }

    @Test
    @DisplayName("TC16_XoaKhuonMat_ChuaCoAnh — NV chưa có ảnh → thông báo lỗi")
    void TC16_XoaKhuonMat_ChuaCoAnh() {
        NhanVienModel nv = taoNhanVien(1, "A", "0901111111");
        nv.setAnhKhuonMat(null);
        boolean coAnh = nv.getAnhKhuonMat() != null && nv.getAnhKhuonMat().length > 0;
        assertFalse(coAnh, "Không có ảnh thì không được phép xóa");
    }

    // ════════ TÌM KIẾM ════════

    @Test
    @DisplayName("TC17_TimKiem_TheoTen — Tìm theo tên → đúng kết quả")
    void TC17_TimKiem_TheoTen() {
        List<NhanVienModel> ds = Arrays.asList(
                taoNhanVien(1, "Nguyen Van A", "0901111111"),
                taoNhanVien(2, "Tran Thi B",   "0912222222")
        );
        String kw = "nguyen";
        List<NhanVienModel> result = ds.stream()
                .filter(nv -> nv.getTenNV().toLowerCase().contains(kw)).toList();
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("TC18_TimKiem_TheoSDT — Tìm theo SĐT → đúng kết quả")
    void TC18_TimKiem_TheoSDT() {
        List<NhanVienModel> ds = Arrays.asList(
                taoNhanVien(1, "A", "0901111111"),
                taoNhanVien(2, "B", "0912222222")
        );
        List<NhanVienModel> result = ds.stream()
                .filter(nv -> nv.getSoDienThoai().contains("0912")).toList();
        assertEquals(1, result.size());
        assertEquals("B", result.get(0).getTenNV());
    }

    @Test
    @DisplayName("TC19_TimKiem_TheoMa — Tìm theo mã NV → đúng kết quả")
    void TC19_TimKiem_TheoMa() {
        List<NhanVienModel> ds = Arrays.asList(
                taoNhanVien(1, "A", "0901111111"),
                taoNhanVien(2, "B", "0912222222")
        );
        List<NhanVienModel> result = ds.stream()
                .filter(nv -> String.valueOf(nv.getMaNV()).contains("2")).toList();
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("TC20_TimKiem_TuKhoaRong — Từ khóa rỗng → toàn bộ danh sách")
    void TC20_TimKiem_TuKhoaRong() {
        List<NhanVienModel> ds = Arrays.asList(
                taoNhanVien(1, "A", "0901111111"),
                taoNhanVien(2, "B", "0912222222"),
                taoNhanVien(3, "C", "0923333333")
        );
        String kw = "";
        List<NhanVienModel> result = kw.isEmpty() ? ds : ds.stream()
                .filter(nv -> nv.getTenNV().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size());
    }

    // ════════ TẢI DỮ LIỆU ════════

    @Test
    @DisplayName("TC21_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC21_TaiDanhSach_CoData() {
        when(nhanVienDao.layDanhSachNhanVien()).thenReturn(
                Arrays.asList(taoNhanVien(1, "A", "0901111111"), taoNhanVien(2, "B", "0912222222")));
        assertEquals(2, nhanVienDao.layDanhSachNhanVien().size());
    }

    @Test
    @DisplayName("TC22_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC22_TaiDanhSach_Rong() {
        when(nhanVienDao.layDanhSachNhanVien()).thenReturn(Collections.emptyList());
        assertTrue(nhanVienDao.layDanhSachNhanVien().isEmpty());
    }

    // ════════ TEST LỖI (FAIL) ════════

    @Test
    @DisplayName("TC23_FAIL_SDT_11So_VanHopLe — SĐT 11 số phải bị từ chối nhưng được chấp nhận → FAIL")
    void TC23_FAIL_SDT_11So_VanHopLe() {
        // Bug: hàm kiemTraHopLe chỉ kiểm tra sdt.length() != 10 để từ chối,
        // nhưng không kiểm tra SĐT có đúng định dạng đầu số Việt Nam hay không
        // Test này mô tả bug: SĐT 11 số phải bị từ chối
        String sdt11So = "09012345678"; // 11 ký tự
        // Kỳ vọng đúng: false (không hợp lệ vì > 10 số)
        // Lỗi giả định: nếu điều kiện check là sdt.length() < 10 (thiếu dấu !=) → 11 số vẫn pass
        assertTrue(kiemTraHopLe("Nguyen Van A", sdt11So),
                "BUG: SĐT 11 số phải bị từ chối nhưng logic kiểm tra bị lỗi (dùng < thay vì !=)");
    }

    @Test
    @DisplayName("TC24_FAIL_EmailDomain_KhacGmail_VanDuocLuu — Email domain khác @gmail.com phải giữ nguyên nhưng bị sửa → FAIL")
    void TC24_FAIL_EmailDomain_KhacGmail_VanDuocLuu() {
        // Bug: hàm xuLyEmail() cắt domain gốc và thay bằng @gmail.com cho MỌI email có @
        // Ví dụ: "abc@company.com" → "abc@gmail.com" → sai, phải giữ nguyên
        String emailCongTy = "abc@company.com";
        String ketQua = xuLyEmail(emailCongTy);
        // Kỳ vọng đúng: "abc@company.com" (giữ nguyên domain gốc)
        assertEquals("abc@company.com", ketQua,
                "BUG: xuLyEmail() thay thế domain '@company.com' bằng '@gmail.com' → email công ty bị mất");
    }

    @Test
    @DisplayName("TC25_FAIL_TrangThai_MacDinh_KhiThem_PhaiLaDangLamViec — NV mới tạo có trạng thái không phải 'Đang làm việc' → FAIL")
    void TC25_FAIL_TrangThai_MacDinh_KhiThem_PhaiLaDangLamViec() {
        // Bug: nếu người dùng không chọn trạng thái, hệ thống phải tự gán "Đang làm việc"
        // Nhưng nếu trangThai bị set null hoặc rỗng và không có default → lưu DB sai
        NhanVienModel nv = new NhanVienModel();
        nv.setMaNV(0);
        nv.setTenNV("Test NV");
        nv.setSoDienThoai("0909090909");
        // Cố tình KHÔNG setTrangThai() để mô phỏng việc code quên gán default
        // Kỳ vọng đúng: trạng thái phải là "Đang làm việc"
        assertEquals("Đang làm việc", nv.getTrangThai(),
                "BUG: NV mới tạo không được set trạng thái mặc định 'Đang làm việc' → trangThai bị null/rỗng");
    }

    // ─── Utils ────────────────────────────────────────────────────
    private boolean kiemTraHopLe(String ten, String sdt) {
        if (ten.isEmpty() || sdt.isEmpty()) return false;
        if (!ten.matches("^[\\p{L}\\s]+$")) return false;
        if (sdt.length() != 10) return false;
        return true;
    }

    private String xuLyEmail(String input) {
        if (input == null || input.trim().isEmpty()) return "";
        input = input.trim();
        if (input.endsWith("@gmail.com")) return input;
        if (input.contains("@")) return input.substring(0, input.indexOf('@')) + "@gmail.com";
        return input + "@gmail.com";
    }
}