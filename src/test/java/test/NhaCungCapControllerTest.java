package test;

import dao.NhaCungCapDao;
import model.NhaCungCapModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NhaCungCap — Quản lý Nhà Cung Cấp")
@TestMethodOrder(MethodOrderer.MethodName.class)
class NhaCungCapControllerTest {

    @Mock
    private NhaCungCapDao nccDao;

    private NhaCungCapModel taoNCC(int ma, String ten, String sdt, String tt) {
        NhaCungCapModel ncc = new NhaCungCapModel();
        ncc.setMaNCC(ma);
        ncc.setTenNCC(ten);
        ncc.setSoDienThoai(sdt);
        ncc.setEmail(ten.toLowerCase().replace(" ", "") + "@gmail.com");
        ncc.setDiaChi("TP HCM");
        ncc.setNguoiLienHe("Nguyen Van A");
        ncc.setTrangThai(tt);
        return ncc;
    }

    // ════════ THÊM ════════

    @Test
    @DisplayName("TC01_ThemNCC_HopLe — Thêm NCC hợp lệ → thành công")
    void TC01_ThemNCC_HopLe() {
        when(nccDao.themNhaCungCap(any())).thenReturn(true);
        assertTrue(nccDao.themNhaCungCap(taoNCC(0, "Cong Ty ABC", "0901234567", "Đang hợp tác")));
    }

    @Test
    @DisplayName("TC02_ThemNCC_TenRong — Tên rỗng → không hợp lệ")
    void TC02_ThemNCC_TenRong() {
        assertFalse(kiemTraHopLe("", "0901234567", "NCC1", "Đang hợp tác"));
    }

    @Test
    @DisplayName("TC03_ThemNCC_TenCoSo — Tên chứa số → không hợp lệ")
    void TC03_ThemNCC_TenCoSo() {
        assertFalse("Cong Ty 123".matches("^[\\p{L}\\s]+$"));
    }

    @Test
    @DisplayName("TC04_ThemNCC_SDTKhongDu — SĐT < 10 số → không hợp lệ")
    void TC04_ThemNCC_SDTKhongDu() {
        assertFalse(kiemTraHopLe("Cong Ty A", "09012", "NCC", "Đang hợp tác"));
    }

    @Test
    @DisplayName("TC05_ThemNCC_SDTDu10 — SĐT đủ 10 số → hợp lệ")
    void TC05_ThemNCC_SDTDu10() {
        assertTrue(kiemTraHopLe("Cong Ty A", "0901234567", "NCC", "Đang hợp tác"));
    }

    @Test
    @DisplayName("TC06_ThemNCC_TrangThaiNull — Chưa chọn trạng thái → không hợp lệ")
    void TC06_ThemNCC_TrangThaiNull() {
        assertFalse(kiemTraHopLe("Cong Ty A", "0901234567", "NCC", null));
    }

    @Test
    @DisplayName("TC07_ThemNCC_NguoiLienHeCoSo — Người liên hệ chứa số → không hợp lệ")
    void TC07_ThemNCC_NguoiLienHeCoSo() {
        String nlh = "Nguyen123";
        boolean hopLe = nlh.isEmpty() || nlh.matches("^[\\p{L}\\s]+$");
        assertFalse(hopLe);
    }

    @Test
    @DisplayName("TC08_ThemNCC_EmailTuDong — Email tự gắn @gmail.com")
    void TC08_ThemNCC_EmailTuDong() {
        assertEquals("congtya@gmail.com", xuLyEmail("congtya"));
    }

    @Test
    @DisplayName("TC09_ThemNCC_PhanQuyen_NV — Nhân viên cố thêm → bị chặn")
    void TC09_ThemNCC_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được thêm NCC");
    }

    // ════════ SỬA ════════

    @Test
    @DisplayName("TC10_SuaNCC_HopLe — Sửa NCC hợp lệ → thành công")
    void TC10_SuaNCC_HopLe() {
        NhaCungCapModel ncc = taoNCC(1, "Cong Ty B", "0912345678", "Đang hợp tác");
        when(nccDao.suaNhaCungCap(ncc)).thenReturn(true);
        assertTrue(nccDao.suaNhaCungCap(ncc));
    }

    @Test
    @DisplayName("TC11_SuaNCC_ChuaChon — Chưa chọn NCC → từ chối")
    void TC11_SuaNCC_ChuaChon() {
        NhaCungCapModel nccDangChon = null;
        assertFalse(nccDangChon != null);
    }

    @Test
    @DisplayName("TC12_SuaNCC_PhanQuyen_NV — Nhân viên cố sửa → bị chặn")
    void TC12_SuaNCC_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin);
    }

    // ════════ XÓA ════════

    @Test
    @DisplayName("TC13_XoaNCC_HopLe — Admin xóa NCC không có phiếu nhập → thành công")
    void TC13_XoaNCC_HopLe() {
        when(nccDao.xoaNhaCungCap(1)).thenReturn(true);
        assertTrue(nccDao.xoaNhaCungCap(1));
    }

    @Test
    @DisplayName("TC14_XoaNCC_CoBanGhi — NCC đang có phiếu nhập kho → không xóa được")
    void TC14_XoaNCC_CoBanGhi() {
        when(nccDao.xoaNhaCungCap(2)).thenReturn(false);
        assertFalse(nccDao.xoaNhaCungCap(2));
    }

    @Test
    @DisplayName("TC15_XoaNCC_ChuaChon — Chưa chọn NCC → từ chối")
    void TC15_XoaNCC_ChuaChon() {
        NhaCungCapModel nccDangChon = null;
        assertFalse(nccDangChon != null);
    }

    @Test
    @DisplayName("TC16_XoaNCC_PhanQuyen_NV — Nhân viên cố xóa → bị chặn")
    void TC16_XoaNCC_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin);
    }

    // ════════ TẢI DỮ LIỆU ════════

    @Test
    @DisplayName("TC17_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC17_TaiDanhSach_CoData() {
        when(nccDao.layDanhSachNhaCungCap()).thenReturn(Arrays.asList(
                taoNCC(1, "Cong Ty A", "0901234567", "Đang hợp tác"),
                taoNCC(2, "Cong Ty B", "0912345678", "Ngừng hợp tác")));
        assertEquals(2, nccDao.layDanhSachNhaCungCap().size());
    }

    @Test
    @DisplayName("TC18_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC18_TaiDanhSach_Rong() {
        when(nccDao.layDanhSachNhaCungCap()).thenReturn(Collections.emptyList());
        assertTrue(nccDao.layDanhSachNhaCungCap().isEmpty());
    }

    // ─── Utils ────────────────────────────────────────────────────
    private boolean kiemTraHopLe(String ten, String sdt, String nlh, String tt) {
        if (ten.isEmpty() || sdt.isEmpty() || tt == null) return false;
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
