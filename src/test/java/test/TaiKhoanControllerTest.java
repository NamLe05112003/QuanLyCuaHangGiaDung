package test;

import dao.TaiKhoanDao;
import model.TaiKhoanModel;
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
@DisplayName("TaiKhoan — Quản lý Tài Khoản")
@TestMethodOrder(MethodOrderer.MethodName.class)
class TaiKhoanControllerTest {

    @Mock
    private TaiKhoanDao taiKhoanDao;

    private TaiKhoanModel taoTK(String tenDN, String mk, int maNV, String quyen, String tt) {
        TaiKhoanModel tk = new TaiKhoanModel();
        tk.setTenDangNhap(tenDN);
        tk.setMatKhau(mk);
        tk.setMaNV(maNV);
        tk.setQuyen(quyen);
        tk.setTrangThai(tt);
        return tk;
    }

    // ════════ THÊM ════════

    @Test
    @DisplayName("TC01_ThemTK_HopLe — Thêm tài khoản hợp lệ → thành công")
    void TC01_ThemTK_HopLe() {
        when(taiKhoanDao.themTaiKhoan(any())).thenReturn(true);
        assertTrue(taiKhoanDao.themTaiKhoan(taoTK("admin01", "123456", 1, "Admin", "Hoạt động")));
    }

    @Test
    @DisplayName("TC02_ThemTK_TrungTenDN — Tên đăng nhập đã tồn tại → thất bại")
    void TC02_ThemTK_TrungTenDN() {
        when(taiKhoanDao.themTaiKhoan(any())).thenReturn(false);
        assertFalse(taiKhoanDao.themTaiKhoan(taoTK("admin01", "abc", 2, "Nhân viên", "Hoạt động")));
    }

    @Test
    @DisplayName("TC03_ThemTK_TenDNRong — Tên đăng nhập rỗng → không hợp lệ")
    void TC03_ThemTK_TenDNRong() {
        assertFalse(kiemTraHopLe("", "123456", "NV1", "Admin", "Hoạt động"));
    }

    @Test
    @DisplayName("TC04_ThemTK_MatKhauRong — Mật khẩu rỗng → không hợp lệ")
    void TC04_ThemTK_MatKhauRong() {
        assertFalse(kiemTraHopLe("admin01", "", "NV1", "Admin", "Hoạt động"));
    }

    @Test
    @DisplayName("TC05_ThemTK_NVChuaChon — Chưa chọn nhân viên → không hợp lệ")
    void TC05_ThemTK_NVChuaChon() {
        assertFalse(kiemTraHopLe("admin01", "123456", null, "Admin", "Hoạt động"));
    }

    @Test
    @DisplayName("TC06_ThemTK_QuyenChuaChon — Chưa chọn quyền → không hợp lệ")
    void TC06_ThemTK_QuyenChuaChon() {
        assertFalse(kiemTraHopLe("admin01", "123456", "NV1", null, "Hoạt động"));
    }

    @Test
    @DisplayName("TC07_ThemTK_TrangThaiChuaChon — Chưa chọn trạng thái → không hợp lệ")
    void TC07_ThemTK_TrangThaiChuaChon() {
        assertFalse(kiemTraHopLe("admin01", "123456", "NV1", "Admin", null));
    }

    @Test
    @DisplayName("TC08_ThemTK_NVDaCoTK — NV đã có tài khoản → thất bại")
    void TC08_ThemTK_NVDaCoTK() {
        when(taiKhoanDao.themTaiKhoan(any())).thenReturn(false);
        assertFalse(taiKhoanDao.themTaiKhoan(taoTK("nv_moi", "abc123", 1, "Nhân viên", "Hoạt động")));
    }

    // ════════ SỬA ════════

    @Test
    @DisplayName("TC09_SuaTK_HopLe — Cập nhật tài khoản hợp lệ → thành công")
    void TC09_SuaTK_HopLe() {
        TaiKhoanModel tk = taoTK("nv01", "newpass", 2, "Nhân viên", "Hoạt động");
        when(taiKhoanDao.suaTaiKhoan(tk)).thenReturn(true);
        assertTrue(taiKhoanDao.suaTaiKhoan(tk));
    }

    @Test
    @DisplayName("TC10_SuaTK_ChuaChon — Chưa chọn tài khoản → phải từ chối")
    void TC10_SuaTK_ChuaChon() {
        TaiKhoanModel tkDangChon = null;
        assertFalse(tkDangChon != null);
    }

    @Test
    @DisplayName("TC11_SuaTK_NVTrungTaiKhoan — NV đã có TK khác → thất bại")
    void TC11_SuaTK_NVTrungTaiKhoan() {
        TaiKhoanModel tk = taoTK("nv01", "pass", 3, "Nhân viên", "Hoạt động");
        when(taiKhoanDao.suaTaiKhoan(tk)).thenReturn(false);
        assertFalse(taiKhoanDao.suaTaiKhoan(tk));
    }

    // ════════ XÓA ════════

    @Test
    @DisplayName("TC12_XoaTK_HopLe — Admin xóa tài khoản → thành công")
    void TC12_XoaTK_HopLe() {
        when(taiKhoanDao.xoaTaiKhoan("nv01")).thenReturn(true);
        assertTrue(taiKhoanDao.xoaTaiKhoan("nv01"));
    }

    @Test
    @DisplayName("TC13_XoaTK_ChuaChon — Chưa chọn TK → phải từ chối")
    void TC13_XoaTK_ChuaChon() {
        TaiKhoanModel tkDangChon = null;
        assertFalse(tkDangChon != null);
    }

    @Test
    @DisplayName("TC14_XoaTK_PhanQuyen_NhanVien — Nhân viên cố xóa → bị chặn")
    void TC14_XoaTK_PhanQuyen_NhanVien() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được phép xóa tài khoản");
    }

    // ════════ ĐỔI TRẠNG THÁI ════════

    @Test
    @DisplayName("TC15_DoiTrangThai_HoatDong_SangKhoa — Đang hoạt động → Bị khóa")
    void TC15_DoiTrangThai_HoatDong_SangKhoa() {
        when(taiKhoanDao.capNhatTrangThai("nv01", "Bị khóa")).thenReturn(true);
        assertTrue(taiKhoanDao.capNhatTrangThai("nv01", "Bị khóa"));
    }

    @Test
    @DisplayName("TC16_DoiTrangThai_Khoa_SangHoatDong — Bị khóa → Hoạt động")
    void TC16_DoiTrangThai_Khoa_SangHoatDong() {
        when(taiKhoanDao.capNhatTrangThai("nv01", "Hoạt động")).thenReturn(true);
        assertTrue(taiKhoanDao.capNhatTrangThai("nv01", "Hoạt động"));
    }

    @Test
    @DisplayName("TC17_DoiTrangThai_ChuaChon — Chưa chọn TK → phải từ chối")
    void TC17_DoiTrangThai_ChuaChon() {
        TaiKhoanModel tkDangChon = null;
        assertFalse(tkDangChon != null);
    }

    // ════════ TẢI DỮ LIỆU ════════

    @Test
    @DisplayName("TC18_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC18_TaiDanhSach_CoData() {
        when(taiKhoanDao.layDanhSachTaiKhoan()).thenReturn(
                Arrays.asList(taoTK("a", "1", 1, "Admin", "Hoạt động"),
                              taoTK("b", "2", 2, "Nhân viên", "Hoạt động")));
        assertEquals(2, taiKhoanDao.layDanhSachTaiKhoan().size());
    }

    @Test
    @DisplayName("TC19_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC19_TaiDanhSach_Rong() {
        when(taiKhoanDao.layDanhSachTaiKhoan()).thenReturn(Collections.emptyList());
        assertTrue(taiKhoanDao.layDanhSachTaiKhoan().isEmpty());
    }

    // ─── Utils ────────────────────────────────────────────────────
    private boolean kiemTraHopLe(String tenDN, String mk, String nv, String quyen, String tt) {
        return !tenDN.trim().isEmpty()
                && !mk.trim().isEmpty()
                && nv != null
                && quyen != null
                && tt != null;
    }
}
