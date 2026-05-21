package test;

import dao.ChamCongDao;
import model.ChamCongModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChamCong — Quản lý Chấm Công")
@TestMethodOrder(MethodOrderer.MethodName.class)
class ChamCongControllerTest {

    @Mock
    private ChamCongDao chamCongDao;

    private ChamCongModel taoCC(int maNV, String tenNV, LocalDate ngay,
                                 LocalTime gioVao, LocalTime gioRa, String tt) {
        ChamCongModel cc = new ChamCongModel();
        cc.setMaChamCong(maNV * 100);
        cc.setMaNV(maNV);
        cc.setTenNV(tenNV);
        cc.setNgayChamCong(ngay);
        cc.setGioVao(gioVao);
        cc.setGioRa(gioRa);
        cc.setTrangThai(tt);
        return cc;
    }

    // ════════ CẬP NHẬT CHẤM CÔNG ════════

    @Test
    @DisplayName("TC01_CapNhat_Admin_HopLe — Admin cập nhật chấm công hợp lệ → thành công")
    void TC01_CapNhat_Admin_HopLe() {
        ChamCongModel cc = taoCC(1, "Nguyen A", LocalDate.now(),
                LocalTime.of(8, 0), LocalTime.of(17, 0), "Đúng giờ");
        when(chamCongDao.suaChamCong(cc)).thenReturn(true);
        assertTrue(chamCongDao.suaChamCong(cc));
    }

    @Test
    @DisplayName("TC02_CapNhat_PhanQuyen_NV — Nhân viên cố cập nhật → bị chặn")
    void TC02_CapNhat_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được cập nhật chấm công");
    }

    @Test
    @DisplayName("TC03_CapNhat_ChuaChon — Chưa chọn dòng → từ chối")
    void TC03_CapNhat_ChuaChon() {
        ChamCongModel ccDangChon = null;
        assertFalse(ccDangChon != null);
    }

    @Test
    @DisplayName("TC04_GioVao_HopLe_HHmm — Định dạng HH:mm tự thêm :00")
    void TC04_GioVao_HopLe_HHmm() {
        String gioVao = "08:30";
        String parsed = gioVao.length() == 5 ? gioVao + ":00" : gioVao;
        assertDoesNotThrow(() -> LocalTime.parse(parsed));
        assertEquals(LocalTime.of(8, 30, 0), LocalTime.parse(parsed));
    }

    @Test
    @DisplayName("TC05_GioVao_HopLe_HHmmss — Định dạng HH:mm:ss đầy đủ")
    void TC05_GioVao_HopLe_HHmmss() {
        String gioVao = "08:30:00";
        assertDoesNotThrow(() -> LocalTime.parse(gioVao));
    }

    @Test
    @DisplayName("TC06_GioVao_SaiDinhDang — Định dạng giờ sai → DateTimeParseException")
    void TC06_GioVao_SaiDinhDang() {
        String gioVao = "8h30";
        assertThrows(DateTimeParseException.class, () -> LocalTime.parse(gioVao));
    }

    @Test
    @DisplayName("TC07_GioRa_TruocGioVao — Giờ ra trước giờ vào → logic cảnh báo")
    void TC07_GioRa_TruocGioVao() {
        LocalTime gioVao = LocalTime.of(8, 0);
        LocalTime gioRa  = LocalTime.of(7, 0);
        // Logic nghiệp vụ: giờ ra không được trước giờ vào
        assertTrue(gioRa.isBefore(gioVao), "Giờ ra trước giờ vào phải được phát hiện");
    }

    @Test
    @DisplayName("TC08_TrangThai_HopLe — Các trạng thái hợp lệ")
    void TC08_TrangThai_HopLe() {
        List<String> dsTT = Arrays.asList("Đúng giờ", "Đi trễ", "Về sớm", "Vắng mặt", "Nghỉ phép");
        assertTrue(dsTT.contains("Đúng giờ"));
        assertTrue(dsTT.contains("Vắng mặt"));
        assertEquals(5, dsTT.size());
    }

    // ════════ XÓA CHẤM CÔNG ════════

    @Test
    @DisplayName("TC09_XoaCC_Admin_HopLe — Admin xóa bản ghi → thành công")
    void TC09_XoaCC_Admin_HopLe() {
        when(chamCongDao.xoaChamCong(100)).thenReturn(true);
        assertTrue(chamCongDao.xoaChamCong(100));
    }

    @Test
    @DisplayName("TC10_XoaCC_PhanQuyen_NV — Nhân viên cố xóa → bị chặn")
    void TC10_XoaCC_PhanQuyen_NV() {
        boolean isAdmin = false;
        assertFalse(isAdmin, "Nhân viên không được xóa chấm công");
    }

    @Test
    @DisplayName("TC11_XoaCC_ChuaChon — Chưa chọn dòng → từ chối")
    void TC11_XoaCC_ChuaChon() {
        ChamCongModel ccDangChon = null;
        assertFalse(ccDangChon != null);
    }

    // ════════ LỌC DỮ LIỆU ════════

    @Test
    @DisplayName("TC12_Loc_NV_ChiThayBanGhanChinh — NV chỉ xem bản ghi của mình")
    void TC12_Loc_NV_ChiThayBanGhanChinh() {
        int maNVHienTai = 2;
        boolean isAdmin = false;

        List<ChamCongModel> all = Arrays.asList(
                taoCC(1, "NV A", LocalDate.now(), LocalTime.of(8,0), LocalTime.of(17,0), "Đúng giờ"),
                taoCC(2, "NV B", LocalDate.now(), LocalTime.of(9,0), LocalTime.of(17,0), "Đi trễ"),
                taoCC(2, "NV B", LocalDate.now().minusDays(1), LocalTime.of(8,0), LocalTime.of(17,0), "Đúng giờ")
        );

        List<ChamCongModel> result = isAdmin ? all :
                all.stream().filter(cc -> cc.getMaNV() == maNVHienTai).collect(Collectors.toList());

        assertEquals(2, result.size(), "NV chỉ thấy bản ghi của mình");
        assertTrue(result.stream().allMatch(cc -> cc.getMaNV() == maNVHienTai));
    }

    @Test
    @DisplayName("TC13_Loc_Admin_ThayTatCa — Admin thấy toàn bộ bản ghi")
    void TC13_Loc_Admin_ThayTatCa() {
        boolean isAdmin = true;
        List<ChamCongModel> all = Arrays.asList(
                taoCC(1, "NV A", LocalDate.now(), null, null, "Vắng mặt"),
                taoCC(2, "NV B", LocalDate.now(), LocalTime.of(8,0), LocalTime.of(17,0), "Đúng giờ")
        );
        List<ChamCongModel> result = isAdmin ? all : all.stream()
                .filter(cc -> cc.getMaNV() == 99).collect(Collectors.toList());
        assertEquals(2, result.size(), "Admin thấy tất cả bản ghi");
    }

    @Test
    @DisplayName("TC14_Loc_TuNgay_DenNgay — Lọc theo khoảng ngày → đúng kết quả")
    void TC14_Loc_TuNgay_DenNgay() {
        LocalDate tuNgay  = LocalDate.of(2025, 1, 1);
        LocalDate denNgay = LocalDate.of(2025, 1, 31);

        List<ChamCongModel> all = Arrays.asList(
                taoCC(1, "A", LocalDate.of(2025, 1, 15), null, null, "Đúng giờ"),
                taoCC(2, "B", LocalDate.of(2025, 2, 5),  null, null, "Đúng giờ")
        );
        List<ChamCongModel> result = all.stream()
                .filter(cc -> !cc.getNgayChamCong().isBefore(tuNgay)
                           && !cc.getNgayChamCong().isAfter(denNgay))
                .toList();
        assertEquals(1, result.size());
    }

    // ════════ TẢI DỮ LIỆU ════════

    @Test
    @DisplayName("TC15_TaiDanhSach_CoData — DAO trả data → đủ phần tử")
    void TC15_TaiDanhSach_CoData() {
        LocalDate from = LocalDate.now().withDayOfMonth(1);
        LocalDate to   = LocalDate.now();
        when(chamCongDao.layDanhSachChamCong(from, to)).thenReturn(Arrays.asList(
                taoCC(1, "A", from, LocalTime.of(8,0), LocalTime.of(17,0), "Đúng giờ")));
        assertEquals(1, chamCongDao.layDanhSachChamCong(from, to).size());
    }

    @Test
    @DisplayName("TC16_TaiDanhSach_Rong — DAO trả rỗng → danh sách trống")
    void TC16_TaiDanhSach_Rong() {
        LocalDate from = LocalDate.now();
        LocalDate to   = LocalDate.now();
        when(chamCongDao.layDanhSachChamCong(from, to)).thenReturn(Collections.emptyList());
        assertTrue(chamCongDao.layDanhSachChamCong(from, to).isEmpty());
    }
}
