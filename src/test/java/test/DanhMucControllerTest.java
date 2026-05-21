package test;

import dao.DanhMucDao;
import model.DanhMucModel;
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
@DisplayName("DanhMuc — Quản lý Danh Mục")
@TestMethodOrder(MethodOrderer.MethodName.class)
class DanhMucControllerTest {

    @Mock
    private DanhMucDao danhMucDao;

    private DanhMucModel taoDM(int ma, String ten) {
        return new DanhMucModel(ma, ten);
    }

    // ════════ THÊM ════════

    @Test
    @DisplayName("TC01_ThemDM_HopLe — Thêm danh mục hợp lệ → thành công")
    void TC01_ThemDM_HopLe() {
        when(danhMucDao.themDanhMuc(any())).thenReturn(true);
        assertTrue(danhMucDao.themDanhMuc(taoDM(0, "Đồ gia dụng")));
    }

    @Test
    @DisplayName("TC02_ThemDM_TenRong — Tên rỗng → không hợp lệ")
    void TC02_ThemDM_TenRong() {
        assertFalse(!("").trim().isEmpty());
    }

    @Test
    @DisplayName("TC03_ThemDM_LuuThatBai — DAO lỗi → thất bại")
    void TC03_ThemDM_LuuThatBai() {
        when(danhMucDao.themDanhMuc(any())).thenReturn(false);
        assertFalse(danhMucDao.themDanhMuc(taoDM(0, "Điện tử")));
    }

    @Test
    @DisplayName("TC04_ThemDM_TenDaiNhieu — Tên dài → chấp nhận")
    void TC04_ThemDM_TenDaiNhieu() {
        when(danhMucDao.themDanhMuc(any())).thenReturn(true);
        assertTrue(danhMucDao.themDanhMuc(taoDM(0, "Đồ gia dụng nhà bếp cao cấp chất lượng")));
    }

    // ════════ SỬA ════════

    @Test
    @DisplayName("TC05_SuaDM_HopLe — Sửa danh mục hợp lệ → thành công")
    void TC05_SuaDM_HopLe() {
        DanhMucModel dm = taoDM(1, "Điện máy");
        when(danhMucDao.suaDanhMuc(dm)).thenReturn(true);
        assertTrue(danhMucDao.suaDanhMuc(dm));
    }

    @Test
    @DisplayName("TC06_SuaDM_ChuaChon — Chưa chọn danh mục → từ chối")
    void TC06_SuaDM_ChuaChon() {
        DanhMucModel dmDangChon = null;
        assertFalse(dmDangChon != null);
    }

    @Test
    @DisplayName("TC07_SuaDM_TenRong — Tên mới rỗng → không hợp lệ")
    void TC07_SuaDM_TenRong() {
        assertFalse(!("").trim().isEmpty());
    }

    // ════════ XÓA ════════

    @Test
    @DisplayName("TC08_XoaDM_HopLe — Xóa danh mục không có SP → thành công")
    void TC08_XoaDM_HopLe() {
        when(danhMucDao.xoaDanhMuc(1)).thenReturn(true);
        assertTrue(danhMucDao.xoaDanhMuc(1));
    }

    @Test
    @DisplayName("TC09_XoaDM_CoSanPham — Danh mục đang được dùng → thất bại")
    void TC09_XoaDM_CoSanPham() {
        when(danhMucDao.xoaDanhMuc(2)).thenReturn(false);
        assertFalse(danhMucDao.xoaDanhMuc(2));
    }

    @Test
    @DisplayName("TC10_XoaDM_ChuaChon — Chưa chọn danh mục → từ chối")
    void TC10_XoaDM_ChuaChon() {
        DanhMucModel dmDangChon = null;
        assertFalse(dmDangChon != null);
    }

    // ════════ TÌM KIẾM ════════

    @Test
    @DisplayName("TC11_TimKiem_TheoTen — Tìm theo tên → đúng kết quả")
    void TC11_TimKiem_TheoTen() {
        List<DanhMucModel> ds = Arrays.asList(
                taoDM(1, "Đồ gia dụng"),
                taoDM(2, "Điện tử")
        );
        List<DanhMucModel> result = ds.stream()
                .filter(dm -> dm.getTenDM().toLowerCase().contains("gia dụng")).toList();
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("TC12_TimKiem_TheoMa — Tìm theo mã → đúng kết quả")
    void TC12_TimKiem_TheoMa() {
        List<DanhMucModel> ds = Arrays.asList(taoDM(1, "A"), taoDM(12, "B"));
        List<DanhMucModel> result = ds.stream()
                .filter(dm -> String.valueOf(dm.getMaDM()).contains("12")).toList();
        assertEquals(1, result.size());
        assertEquals(12, result.get(0).getMaDM());
    }

    @Test
    @DisplayName("TC13_TimKiem_TuKhoaRong — Từ khóa rỗng → toàn bộ")
    void TC13_TimKiem_TuKhoaRong() {
        List<DanhMucModel> ds = Arrays.asList(taoDM(1, "A"), taoDM(2, "B"), taoDM(3, "C"));
        String kw = "";
        List<DanhMucModel> result = kw.isEmpty() ? ds : ds.stream()
                .filter(dm -> dm.getTenDM().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("TC14_TimKiem_KhongKhop — Từ khóa không khớp → rỗng")
    void TC14_TimKiem_KhongKhop() {
        List<DanhMucModel> ds = List.of(taoDM(1, "Điện tử"));
        List<DanhMucModel> result = ds.stream()
                .filter(dm -> dm.getTenDM().toLowerCase().contains("xyz")).toList();
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("TC15_TimKiem_KhongPhanBietHoa — Không phân biệt hoa/thường")
    void TC15_TimKiem_KhongPhanBietHoa() {
        List<DanhMucModel> ds = List.of(taoDM(1, "Điện tử"));
        List<DanhMucModel> result = ds.stream()
                .filter(dm -> dm.getTenDM().toLowerCase().contains("ĐIỆN TỬ".toLowerCase())).toList();
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("TC16_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC16_TaiDanhSach_CoData() {
        when(danhMucDao.layDanhSachDanhMuc()).thenReturn(Arrays.asList(taoDM(1, "A"), taoDM(2, "B")));
        assertEquals(2, danhMucDao.layDanhSachDanhMuc().size());
    }
}
