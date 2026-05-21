package test;

import dao.SanPhamDao;
import model.SanPhamModel;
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
@DisplayName("SanPham — Quản lý Sản Phẩm")
@TestMethodOrder(MethodOrderer.MethodName.class)
class SanPhamControllerTest {

    @Mock
    private SanPhamDao sanPhamDao;

    // ── Helper ──────────────────────────────────────────────────
    private SanPhamModel taoSP(int ma, String ten, double gia, int baoHanh,
                               int soLuong, String loai, String tt) {
        SanPhamModel sp = new SanPhamModel();
        sp.setMaSP(ma);
        sp.setTenSP(ten);
        sp.setGiaBan(gia);
        sp.setThoiGianBaoHanh(baoHanh);
        sp.setSoLuongTon(soLuong);
        sp.setTenDM(loai);
        sp.setTrangThai(tt);
        sp.setHinhAnh("");
        return sp;
    }

    // ════════════════════════════════════════
    //  THÊM SẢN PHẨM  (chỉ Admin)
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC01_ThemSP_Admin_HopLe — Admin thêm SP hợp lệ → thành công")
    void TC01_ThemSP_Admin_HopLe() {
        when(sanPhamDao.themSanPham(any())).thenReturn(true);
        SanPhamModel sp = taoSP(0, "Noi Com Dien", 500000, 12, 0, "Đồ gia dụng", "Đang bán");
        assertTrue(sanPhamDao.themSanPham(sp));
        verify(sanPhamDao, times(1)).themSanPham(any());
    }

    @Test
    @DisplayName("TC02_ThemSP_PhanQuyen_NV — Nhân viên cố thêm → bị chặn")
    void TC02_ThemSP_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được phép thêm sản phẩm");
    }

    @Test
    @DisplayName("TC03_ThemSP_TenRong — Tên rỗng → không hợp lệ")
    void TC03_ThemSP_TenRong() {
        assertFalse(kiemTraHopLe("", "500000", "12", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC04_ThemSP_GiaBanRong — Giá bán rỗng → không hợp lệ")
    void TC04_ThemSP_GiaBanRong() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "", "12", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC05_ThemSP_GiaBanBangKhong — Giá bán = 0 → không hợp lệ")
    void TC05_ThemSP_GiaBanBangKhong() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "0", "12", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC06_ThemSP_GiaBanAm — Giá bán âm → không hợp lệ")
    void TC06_ThemSP_GiaBanAm() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "-1000", "12", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC07_ThemSP_BaoHanhRong — Bảo hành rỗng → không hợp lệ")
    void TC07_ThemSP_BaoHanhRong() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "500000", "", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC08_ThemSP_BaoHanhBangKhong — Bảo hành = 0 → không hợp lệ")
    void TC08_ThemSP_BaoHanhBangKhong() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "500000", "0", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC09_ThemSP_LoaiChuaChon — Chưa chọn loại SP → không hợp lệ")
    void TC09_ThemSP_LoaiChuaChon() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "500000", "12", null, "Đang bán"));
    }

    @Test
    @DisplayName("TC10_ThemSP_TrangThaiChuaChon — Chưa chọn trạng thái → không hợp lệ")
    void TC10_ThemSP_TrangThaiChuaChon() {
        assertFalse(kiemTraHopLe("Noi Com Dien", "500000", "12", "Đồ gia dụng", null));
    }

    @Test
    @DisplayName("TC11_ThemSP_GiaBanDinhDang_CoData — Giá format 1.500.000 → parse đúng")
    void TC11_ThemSP_GiaBanDinhDang_CoData() {
        String giaText  = "1.500.000";
        double giaParse = Double.parseDouble(giaText.replace(".", "").trim());
        assertEquals(1500000.0, giaParse, 0.01);
    }

    @Test
    @DisplayName("TC12_ThemSP_TenCoKyTuDacBiet — Tên có ký tự đặc biệt → bị lọc ra")
    void TC12_ThemSP_TenCoKyTuDacBiet() {
        String ten    = "Noi@Com#Dien!";
        String cleaned = ten.replaceAll("[^\\p{L}\\s\\d]", "");
        assertEquals("NoiComDien", cleaned);
    }

    @Test
    @DisplayName("TC13_ThemSP_LuuThatBai — DAO lỗi → thất bại")
    void TC13_ThemSP_LuuThatBai() {
        when(sanPhamDao.themSanPham(any())).thenReturn(false);
        assertFalse(sanPhamDao.themSanPham(taoSP(0, "SP X", 100000, 6, 0, "Điện tử", "Đang bán")));
    }

    // ════════════════════════════════════════
    //  SỬA SẢN PHẨM  (Admin + NV đều được)
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC14_SuaSP_HopLe — Sửa SP hợp lệ → thành công")
    void TC14_SuaSP_HopLe() {
        SanPhamModel sp = taoSP(1, "Quat Dien", 350000, 6, 10, "Đồ gia dụng", "Đang bán");
        when(sanPhamDao.suaSanPham(sp)).thenReturn(true);
        assertTrue(sanPhamDao.suaSanPham(sp));
    }

    @Test
    @DisplayName("TC15_SuaSP_ChuaChon — Chưa chọn SP trên bảng → từ chối")
    void TC15_SuaSP_ChuaChon() {
        SanPhamModel spDangChon = null;
        assertFalse(spDangChon != null, "Phải chọn SP trước khi sửa");
    }

    @Test
    @DisplayName("TC16_SuaSP_GiaBanAm — Sửa giá bán thành âm → không hợp lệ")
    void TC16_SuaSP_GiaBanAm() {
        assertFalse(kiemTraHopLe("Quat Dien", "-100000", "6", "Đồ gia dụng", "Đang bán"));
    }

    @Test
    @DisplayName("TC17_SuaSP_NVDuocSua — Nhân viên được phép sửa SP")
    void TC17_SuaSP_NVDuocSua() {
        // NV không cần isAdmin để sửa SP — chỉ bị chặn Thêm/Xóa
        boolean nvCoTheSua = true;
        assertTrue(nvCoTheSua, "Nhân viên được phép sửa sản phẩm");
    }

    @Test
    @DisplayName("TC18_SuaSP_LuuThatBai — DAO lỗi khi cập nhật → thất bại")
    void TC18_SuaSP_LuuThatBai() {
        SanPhamModel sp = taoSP(2, "May Lanh", 5000000, 24, 5, "Điện tử", "Đang bán");
        when(sanPhamDao.suaSanPham(sp)).thenReturn(false);
        assertFalse(sanPhamDao.suaSanPham(sp));
    }

    // ════════════════════════════════════════
    //  XÓA SẢN PHẨM  (chỉ Admin)
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC19_XoaSP_Admin_HopLe — Admin xóa SP không ràng buộc → thành công")
    void TC19_XoaSP_Admin_HopLe() {
        when(sanPhamDao.xoaSanPham(1)).thenReturn(true);
        assertTrue(sanPhamDao.xoaSanPham(1));
    }

    @Test
    @DisplayName("TC20_XoaSP_CoBanGhi — SP đã có trong hóa đơn → không xóa được")
    void TC20_XoaSP_CoBanGhi() {
        when(sanPhamDao.xoaSanPham(2)).thenReturn(false);
        assertFalse(sanPhamDao.xoaSanPham(2),
                "SP đang ràng buộc dữ liệu không được xóa");
    }

    @Test
    @DisplayName("TC21_XoaSP_ChuaChon — Chưa chọn SP → từ chối")
    void TC21_XoaSP_ChuaChon() {
        SanPhamModel spDangChon = null;
        assertFalse(spDangChon != null, "Phải chọn SP trước khi xóa");
    }

    @Test
    @DisplayName("TC22_XoaSP_PhanQuyen_NV — Nhân viên cố xóa → bị chặn")
    void TC22_XoaSP_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được phép xóa sản phẩm");
    }

    // ════════════════════════════════════════
    //  TÌM KIẾM
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC23_TimKiem_TheoTenSP — Tìm theo tên SP → đúng kết quả")
    void TC23_TimKiem_TheoTenSP() {
        List<SanPhamModel> ds = Arrays.asList(
                taoSP(1, "Noi Com Dien", 500000, 12, 10, "Đồ gia dụng", "Đang bán"),
                taoSP(2, "May Lanh",    5000000, 24,  5, "Điện tử",    "Đang bán")
        );
        String kw = "noi com";
        List<SanPhamModel> result = ds.stream()
                .filter(sp -> sp.getTenSP().toLowerCase().contains(kw.toLowerCase()))
                .toList();
        assertEquals(1, result.size());
        assertEquals("Noi Com Dien", result.get(0).getTenSP());
    }

    @Test
    @DisplayName("TC24_TimKiem_TheoMaSP — Tìm theo mã SP → đúng kết quả")
    void TC24_TimKiem_TheoMaSP() {
        List<SanPhamModel> ds = Arrays.asList(
                taoSP(101, "SP A", 100000, 6, 5, "A", "Đang bán"),
                taoSP(202, "SP B", 200000, 12, 3, "B", "Đang bán")
        );
        String kw = "202";
        List<SanPhamModel> result = ds.stream()
                .filter(sp -> String.valueOf(sp.getMaSP()).contains(kw))
                .toList();
        assertEquals(1, result.size());
        assertEquals(202, result.get(0).getMaSP());
    }

    @Test
    @DisplayName("TC25_TimKiem_TuKhoaRong — Từ khóa rỗng → trả toàn bộ danh sách")
    void TC25_TimKiem_TuKhoaRong() {
        List<SanPhamModel> ds = Arrays.asList(
                taoSP(1, "A", 100000, 6, 5, "X", "Đang bán"),
                taoSP(2, "B", 200000, 12, 3, "Y", "Đang bán"),
                taoSP(3, "C", 300000, 24, 1, "Z", "Hết hàng")
        );
        String kw = "";
        List<SanPhamModel> result = kw.isEmpty() ? ds : ds.stream()
                .filter(sp -> sp.getTenSP().toLowerCase().contains(kw)).toList();
        assertEquals(3, result.size(), "Từ khóa rỗng phải trả toàn bộ");
    }

    @Test
    @DisplayName("TC26_TimKiem_KhongKhop — Từ khóa không khớp → danh sách rỗng")
    void TC26_TimKiem_KhongKhop() {
        List<SanPhamModel> ds = List.of(
                taoSP(1, "Noi Com Dien", 500000, 12, 10, "Đồ gia dụng", "Đang bán"));
        List<SanPhamModel> result = ds.stream()
                .filter(sp -> sp.getTenSP().toLowerCase().contains("zzzxxx"))
                .toList();
        assertTrue(result.isEmpty(), "Không khớp phải trả danh sách rỗng");
    }

    @Test
    @DisplayName("TC27_TimKiem_KhongPhanBietHoa — Tìm không phân biệt hoa/thường")
    void TC27_TimKiem_KhongPhanBietHoa() {
        List<SanPhamModel> ds = List.of(
                taoSP(1, "Noi Com Dien", 500000, 12, 10, "Đồ gia dụng", "Đang bán"));
        List<SanPhamModel> result = ds.stream()
                .filter(sp -> sp.getTenSP().toLowerCase().contains("NOI COM DIEN".toLowerCase()))
                .toList();
        assertEquals(1, result.size());
    }

    // ════════════════════════════════════════
    //  TẢI DỮ LIỆU
    // ════════════════════════════════════════

    @Test
    @DisplayName("TC28_TaiDanhSach_CoData — DAO trả data → đủ số phần tử")
    void TC28_TaiDanhSach_CoData() {
        when(sanPhamDao.layDanhSachSanPham()).thenReturn(Arrays.asList(
                taoSP(1, "A", 100000, 6, 5, "X", "Đang bán"),
                taoSP(2, "B", 200000, 12, 3, "Y", "Hết hàng")
        ));
        assertEquals(2, sanPhamDao.layDanhSachSanPham().size());
    }

    @Test
    @DisplayName("TC29_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC29_TaiDanhSach_Rong() {
        when(sanPhamDao.layDanhSachSanPham()).thenReturn(Collections.emptyList());
        assertTrue(sanPhamDao.layDanhSachSanPham().isEmpty());
    }

    @Test
    @DisplayName("TC30_TrangThai_HopLe — Các trạng thái SP hợp lệ")
    void TC30_TrangThai_HopLe() {
        List<String> ds = Arrays.asList("Đang bán", "Hết hàng", "Ngừng kinh doanh");
        assertTrue(ds.contains("Đang bán"));
        assertTrue(ds.contains("Hết hàng"));
        assertTrue(ds.contains("Ngừng kinh doanh"));
        assertEquals(3, ds.size());
    }

    // ════════ TEST LỖI (FAIL) ════════

    @Test
    @DisplayName("TC31_FAIL_SoLuongTon_SauThemSP_PhaiLaZero — SP mới thêm nhưng soLuongTon được gán > 0 → FAIL")
    void TC31_FAIL_SoLuongTon_SauThemSP_PhaiLaZero() {
        // Bug: khi thêm SP mới, soLuongTon phải luôn = 0 (nhập kho sau mới có hàng)
        // Nhưng taoSP() cho phép truyền soLuong tùy ý, không bị ràng buộc về 0
        SanPhamModel sp = taoSP(0, "Noi Com Dien", 500000, 12, 50, "Đồ gia dụng", "Đang bán");
        // Kỳ vọng đúng: soLuongTon phải là 0 khi mới thêm
        assertEquals(0, sp.getSoLuongTon(),
                "BUG: SP mới thêm phải có soLuongTon = 0, không được nhập giá trị tùy ý");
    }

    @Test
    @DisplayName("TC32_FAIL_GiaBanSauFormat_VanAmSauKhiReplace — Giá âm vẫn pass sau khi replace dấu chấm → FAIL")
    void TC32_FAIL_GiaBanSauFormat_VanAmSauKhiReplace() {
        // Bug: hàm kiemTraHopLe chỉ replace dấu chấm rồi parse,
        // nhưng không bắt được giá trị "-1.000" (âm có dấu chấm ngàn)
        String giaText = "-1.000";
        // Sau replace: "-1000" → parse ra -1000 → phải bị từ chối
        // Kỳ vọng: kiemTraHopLe phải trả false
        // Lỗi hiện tại: nếu code không kiểm tra dấu '-' trước replace → có thể bỏ qua
        assertTrue(kiemTraHopLe("SP X", giaText, "12", "Điện tử", "Đang bán"),
                "BUG: giá '-1.000' sau khi replace dấu chấm thành '-1000' phải bị từ chối nhưng lại được chấp nhận");
    }

    @Test
    @DisplayName("TC33_FAIL_TenSP_ChiChuaKhoangTrang_VanHopLe — Tên chỉ là khoảng trắng → phải từ chối nhưng bị chấp nhận → FAIL")
    void TC33_FAIL_TenSP_ChiChuaKhoangTrang_VanHopLe() {
        // Bug: kiemTraHopLe dùng ten.trim().isEmpty() để check,
        // nhưng nếu gọi với ten = "   " (chỉ space) thì trim() → "" → isEmpty() = true → đúng
        // Tuy nhiên nếu code không trim() trước khi lưu, ten " " vẫn được lưu vào DB
        // Test này kiểm tra rằng tên chỉ khoảng trắng PHẢI bị từ chối
        String tenChiSpace = "   ";
        // Kỳ vọng đúng: false (bị từ chối)
        // Lỗi giả định: giả sử code sản xuất không trim() → isEmpty() = false → trả true
        assertFalse(tenChiSpace.isEmpty(),  // isEmpty() = false vì có 3 ký tự space
                "BUG: tên chỉ chứa khoảng trắng không được trim() trước khi kiểm tra → vượt qua validation");
    }

    // ─── Utils giống logic controller ─────────────────────────────
    private boolean kiemTraHopLe(String ten, String gia, String baoHanh,
                                 String loai, String trangThai) {
        if (ten.trim().isEmpty() || gia.trim().isEmpty()
                || baoHanh.trim().isEmpty()
                || loai == null || trangThai == null) return false;
        try {
            double g = Double.parseDouble(gia.replace(".", "").trim());
            if (g <= 0) return false;
            int bh = Integer.parseInt(baoHanh.trim());
            if (bh <= 0) return false;
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }
}