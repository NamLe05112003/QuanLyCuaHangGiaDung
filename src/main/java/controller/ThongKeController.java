package controller;

import dao.ThongKeDao;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ThongKeController {

    // ===== KPI CARDS DOANH THU =====
    @FXML private Label lblTieuDeNgay;
    @FXML private Label lblTieuDeThang;
    @FXML private Label lblDoanhThuNgay;
    @FXML private Label lblDoanhThuThang;
    @FXML private Label lblChiPhiNhap;

    // ===== BỘ LỌC NGÀY =====
    @FXML private DatePicker dpTuNgay;
    @FXML private DatePicker dpDenNgay;

    // ===== CHẾ ĐỘ XEM =====
    @FXML private ComboBox<String> cbCheDoXem;

    // ===== NHÃN ĐỘNG TAB 1 =====
    @FXML private Label lblTieuDeBang;
    @FXML private Label lblTieuDeBieuDo;

    // ===== TAB 1: DOANH THU =====
    @FXML private PieChart pcDoanhThuDanhMuc;
    @FXML private TableView<ThongKeThangModel> tvThongKe;
    @FXML private TableColumn<ThongKeThangModel, String> colThoiGian;
    @FXML private TableColumn<ThongKeThangModel, Integer> colTongDon;
    @FXML private TableColumn<ThongKeThangModel, Double> colDoanhThu;
    @FXML private TableColumn<ThongKeThangModel, Double> colChiPhi;
    @FXML private TableColumn<ThongKeThangModel, Double> colLoiNhuan;

    // ===== TAB 2: SẢN PHẨM BÁN CHẠY =====
    @FXML private BarChart<String, Number> bcTopSanPham;
    @FXML private ComboBox<Integer> cbTopSP;
    @FXML private TableView<BaoCaoSanPhamModel> tvSanPhamBanChay;
    @FXML private TableColumn<BaoCaoSanPhamModel, Integer> colSPSTT;
    @FXML private TableColumn<BaoCaoSanPhamModel, String> colSPTen;
    @FXML private TableColumn<BaoCaoSanPhamModel, String> colSPDanhMuc;
    @FXML private TableColumn<BaoCaoSanPhamModel, Integer> colSPSoLuongBan;
    @FXML private TableColumn<BaoCaoSanPhamModel, Double> colSPDoanhThu;
    @FXML private TableColumn<BaoCaoSanPhamModel, Integer> colSPTonKho;

    // ===== TAB 3: CHẤM CÔNG =====
    @FXML private TextField txtTimKiemCC;
    @FXML private Label lblTongNV;
    @FXML private Label lblTongDungGio;
    @FXML private Label lblTongDiTre;
    @FXML private Label lblTongVang;
    @FXML private TableView<BaoCaoChamCongModel> tvChamCongBC;
    @FXML private TableColumn<BaoCaoChamCongModel, Integer> colCCMaNV;
    @FXML private TableColumn<BaoCaoChamCongModel, String> colCCTenNV;
    @FXML private TableColumn<BaoCaoChamCongModel, Integer> colCCTongNgay;
    @FXML private TableColumn<BaoCaoChamCongModel, Integer> colCCDungGio;
    @FXML private TableColumn<BaoCaoChamCongModel, Integer> colCCDiTre;
    @FXML private TableColumn<BaoCaoChamCongModel, Integer> colCCVang;
    @FXML private TableColumn<BaoCaoChamCongModel, Double> colCCSoGioLam;

    // ===== TAB 4: KHÁCH HÀNG =====
    @FXML private TextField txtTimKiemKH;
    @FXML private Label lblTongKH;
    @FXML private Label lblTongDiem;
    @FXML private Label lblKHCaoDiem;
    @FXML private Label lblDiemTB;
    @FXML private BarChart<String, Number> bcTopKhachHang;
    @FXML private TableView<BaoCaoKhachHangModel> tvKhachHangBC;
    @FXML private TableColumn<BaoCaoKhachHangModel, Integer> colKHMa;
    @FXML private TableColumn<BaoCaoKhachHangModel, String> colKHTen;
    @FXML private TableColumn<BaoCaoKhachHangModel, String> colKHSDT;
    @FXML private TableColumn<BaoCaoKhachHangModel, String> colKHEmail;
    @FXML private TableColumn<BaoCaoKhachHangModel, Integer> colKHDiem;
    @FXML private TableColumn<BaoCaoKhachHangModel, Integer> colKHTongHD;
    @FXML private TableColumn<BaoCaoKhachHangModel, Double> colKHTongMua;

    // ===== DAO & DỮ LIỆU =====
    private ThongKeDao thongKeDao = new ThongKeDao();
    private DecimalFormat formatter = new DecimalFormat("#,### VNĐ");
    private ObservableList<ThongKeThangModel> danhSachThongKe;
    private ObservableList<BaoCaoKhachHangModel> danhSachKH;
    private FilteredList<BaoCaoKhachHangModel> danhSachKHLoc;
    private ObservableList<BaoCaoChamCongModel> danhSachCC;
    private FilteredList<BaoCaoChamCongModel> danhSachCCLoc;
    private ObservableList<BaoCaoSanPhamModel> danhSachSP;

    // Các hằng chế độ xem
    private static final String CHE_DO_THEO_NGAY   = "Theo ngày";
    private static final String CHE_DO_THEO_THANG  = "Theo tháng";
    private static final String CHE_DO_KHOANG      = "Khoảng ngày";

    // =========================================================
    // INNER MODEL CLASSES
    // =========================================================

    /** Model dùng cho bảng Doanh thu (theo ngày hoặc theo tháng) */
    public static class ThongKeThangModel {
        private String thoiGian;
        private int tongDon;
        private double doanhThu, chiPhi, loiNhuan;

        public ThongKeThangModel() {}

        public String getThoiGian() { return thoiGian; }
        public void setThoiGian(String thoiGian) { this.thoiGian = thoiGian; }

        public int getTongDon() { return tongDon; }
        public void setTongDon(int tongDon) { this.tongDon = tongDon; }

        public double getDoanhThu() { return doanhThu; }
        public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }

        public double getChiPhi() { return chiPhi; }
        public void setChiPhi(double chiPhi) { this.chiPhi = chiPhi; }

        public double getLoiNhuan() { return loiNhuan; }
        public void setLoiNhuan(double loiNhuan) { this.loiNhuan = loiNhuan; }
    }

    /** Model dùng cho bảng Sản phẩm bán chạy */
    public static class BaoCaoSanPhamModel {
        private int stt, soLuongBan, tonKho;
        private String tenSP, danhMuc;
        private double doanhThu;

        public BaoCaoSanPhamModel(int stt, String tenSP, String danhMuc, int soLuongBan, double doanhThu, int tonKho) {
            this.stt = stt; this.tenSP = tenSP; this.danhMuc = danhMuc;
            this.soLuongBan = soLuongBan; this.doanhThu = doanhThu; this.tonKho = tonKho;
        }
        public int getStt() { return stt; }
        public String getTenSP() { return tenSP; }
        public String getDanhMuc() { return danhMuc; }
        public int getSoLuongBan() { return soLuongBan; }
        public double getDoanhThu() { return doanhThu; }
        public int getTonKho() { return tonKho; }
    }

    /** Model dùng cho bảng tổng hợp Chấm công */
    public static class BaoCaoChamCongModel {
        private int maNV, tongNgay, dungGio, diTre, vangMat;
        private double soGioLam;
        private String tenNV;

        public BaoCaoChamCongModel(int maNV, String tenNV, int tongNgay, int dungGio, int diTre, int vangMat, double soGioLam) {
            this.maNV = maNV; this.tenNV = tenNV; this.tongNgay = tongNgay;
            this.dungGio = dungGio; this.diTre = diTre;
            this.vangMat = vangMat; this.soGioLam = soGioLam;
        }
        public int getMaNV() { return maNV; }
        public String getTenNV() { return tenNV; }
        public int getTongNgay() { return tongNgay; }
        public int getDungGio() { return dungGio; }
        public int getDiTre() { return diTre; }
        public int getVangMat() { return vangMat; }
        public double getSoGioLam() { return soGioLam; }
    }

    /** Model dùng cho bảng Khách hàng */
    public static class BaoCaoKhachHangModel {
        private int maKH, diemTichLuy, tongHoaDon;
        private String tenKH, soDienThoai, email;
        private double tongChiTieu;

        public BaoCaoKhachHangModel(int maKH, String tenKH, String soDienThoai, String email,
                                    int diemTichLuy, int tongHoaDon, double tongChiTieu) {
            this.maKH = maKH; this.tenKH = tenKH; this.soDienThoai = soDienThoai;
            this.email = email; this.diemTichLuy = diemTichLuy;
            this.tongHoaDon = tongHoaDon; this.tongChiTieu = tongChiTieu;
        }
        public int getMaKH() { return maKH; }
        public String getTenKH() { return tenKH; }
        public String getSoDienThoai() { return soDienThoai; }
        public String getEmail() { return email; }
        public int getDiemTichLuy() { return diemTichLuy; }
        public int getTongHoaDon() { return tongHoaDon; }
        public double getTongChiTieu() { return tongChiTieu; }
    }

    // =========================================================
    // INITIALIZE
    // =========================================================
    @FXML
    public void initialize() {
        // --- Khởi tạo ComboBox chế độ xem ---
        cbCheDoXem.getItems().addAll(CHE_DO_THEO_THANG, CHE_DO_THEO_NGAY, CHE_DO_KHOANG);
        cbCheDoXem.setValue(CHE_DO_THEO_THANG);

        // Khi đổi chế độ → cập nhật DatePicker và label gợi ý
        cbCheDoXem.valueProperty().addListener((obs, oldVal, newVal) -> capNhatGiaoDienTheoCheDo(newVal));

        // --- Cấu hình bảng Tab 1: Doanh thu ---
        colThoiGian.setCellValueFactory(new PropertyValueFactory<>("thoiGian"));
        colTongDon.setCellValueFactory(new PropertyValueFactory<>("tongDon"));
        colDoanhThu.setCellValueFactory(new PropertyValueFactory<>("doanhThu"));
        colChiPhi.setCellValueFactory(new PropertyValueFactory<>("chiPhi"));
        colLoiNhuan.setCellValueFactory(new PropertyValueFactory<>("loiNhuan"));
        formatCurrencyColumn(colDoanhThu);
        formatCurrencyColumn(colChiPhi);
        formatCurrencyColumnLN(colLoiNhuan);

        // --- Cấu hình bảng Tab 2: Sản phẩm ---
        colSPSTT.setCellValueFactory(new PropertyValueFactory<>("stt"));
        colSPTen.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colSPDanhMuc.setCellValueFactory(new PropertyValueFactory<>("danhMuc"));
        colSPSoLuongBan.setCellValueFactory(new PropertyValueFactory<>("soLuongBan"));
        colSPDoanhThu.setCellValueFactory(new PropertyValueFactory<>("doanhThu"));
        colSPTonKho.setCellValueFactory(new PropertyValueFactory<>("tonKho"));
        colSPDoanhThu.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
        colSPTonKho.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.valueOf(item));
                    setStyle(item <= 5 ? "-fx-text-fill: #e74c3c; -fx-font-weight: bold;" : "-fx-text-fill: #27ae60;");
                } else { setText(null); setStyle(""); }
            }
        });
        cbTopSP.getItems().addAll(5, 10, 15, 20);
        cbTopSP.setValue(10);

        // --- Cấu hình bảng Tab 3: Chấm công ---
        colCCMaNV.setCellValueFactory(new PropertyValueFactory<>("maNV"));
        colCCTenNV.setCellValueFactory(new PropertyValueFactory<>("tenNV"));
        colCCTongNgay.setCellValueFactory(new PropertyValueFactory<>("tongNgay"));
        colCCDungGio.setCellValueFactory(new PropertyValueFactory<>("dungGio"));
        colCCDiTre.setCellValueFactory(new PropertyValueFactory<>("diTre"));
        colCCVang.setCellValueFactory(new PropertyValueFactory<>("vangMat"));
        colCCSoGioLam.setCellValueFactory(new PropertyValueFactory<>("soGioLam"));
        colCCSoGioLam.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("%.1f giờ", item));
            }
        });
        colCCDungGio.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.valueOf(item));
                    setStyle(item > 0 ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : "-fx-text-fill: #7f8c8d;");
                } else { setText(null); setStyle(""); }
            }
        });
        colCCDiTre.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.valueOf(item));
                    setStyle(item > 0 ? "-fx-text-fill: #f39c12; -fx-font-weight: bold;" : "-fx-text-fill: #7f8c8d;");
                } else { setText(null); setStyle(""); }
            }
        });
        colCCVang.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.valueOf(item));
                    setStyle(item > 0 ? "-fx-text-fill: #e74c3c; -fx-font-weight: bold;" : "-fx-text-fill: #7f8c8d;");
                } else { setText(null); setStyle(""); }
            }
        });

        // Tìm kiếm live chấm công
        txtTimKiemCC.textProperty().addListener((obs, oldVal, newVal) -> {
            if (danhSachCCLoc == null) return;
            String keyword = (newVal == null) ? "" : newVal.trim().toLowerCase();
            if (keyword.isEmpty()) {
                danhSachCCLoc.setPredicate(cc -> true);
            } else {
                danhSachCCLoc.setPredicate(cc ->
                        cc.getTenNV().toLowerCase().contains(keyword)
                                || String.valueOf(cc.getMaNV()).contains(keyword)
                );
            }
        });

        // --- Cấu hình bảng Tab 4: Khách hàng ---
        colKHMa.setCellValueFactory(new PropertyValueFactory<>("maKH"));
        colKHTen.setCellValueFactory(new PropertyValueFactory<>("tenKH"));
        colKHSDT.setCellValueFactory(new PropertyValueFactory<>("soDienThoai"));
        colKHEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colKHDiem.setCellValueFactory(new PropertyValueFactory<>("diemTichLuy"));
        colKHTongHD.setCellValueFactory(new PropertyValueFactory<>("tongHoaDon"));
        colKHTongMua.setCellValueFactory(new PropertyValueFactory<>("tongChiTieu"));
        colKHTongMua.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
        colKHDiem.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.valueOf(item));
                    setStyle(item >= 100 ? "-fx-text-fill: #8e44ad; -fx-font-weight: bold;"
                            : item >= 50 ? "-fx-text-fill: #2980b9;"
                            : "-fx-text-fill: #7f8c8d;");
                } else { setText(null); setStyle(""); }
            }
        });
        txtTimKiemKH.textProperty().addListener((obs, old, newVal) -> {
            if (danhSachKHLoc != null) {
                danhSachKHLoc.setPredicate(kh -> {
                    if (newVal == null || newVal.isEmpty()) return true;
                    String lower = newVal.toLowerCase();
                    return kh.getTenKH().toLowerCase().contains(lower)
                            || kh.getSoDienThoai().contains(lower);
                });
            }
        });

        // Giá trị mặc định DatePicker
        dpTuNgay.setValue(LocalDate.now().withDayOfMonth(1));
        dpDenNgay.setValue(LocalDate.now());

        Platform.runLater(this::taiToanBoDuLieu);
    }

    /**
     * Cập nhật giao diện (DatePicker prompt, KPI label, tiêu đề bảng) theo chế độ được chọn.
     */
    private void capNhatGiaoDienTheoCheDo(String cheDoMoi) {
        if (cheDoMoi == null) return;
        switch (cheDoMoi) {
            case CHE_DO_THEO_NGAY -> {
                dpTuNgay.setPromptText("Chọn ngày");
                dpDenNgay.setPromptText("Chọn ngày");
                dpTuNgay.setValue(LocalDate.now());
                dpDenNgay.setValue(LocalDate.now());
                if (lblTieuDeBang != null)
                    lblTieuDeBang.setText("Chi tiết Doanh thu - Lợi nhuận theo ngày");
            }
            case CHE_DO_THEO_THANG -> {
                dpTuNgay.setPromptText("Đầu tháng");
                dpDenNgay.setPromptText("Cuối tháng");
                dpTuNgay.setValue(LocalDate.now().withDayOfMonth(1));
                dpDenNgay.setValue(LocalDate.now());
                if (lblTieuDeBang != null)
                    lblTieuDeBang.setText("Chi tiết Doanh thu - Lợi nhuận theo tháng");
            }
            case CHE_DO_KHOANG -> {
                dpTuNgay.setPromptText("Từ ngày");
                dpDenNgay.setPromptText("Đến ngày");
                if (lblTieuDeBang != null)
                    lblTieuDeBang.setText("Chi tiết Doanh thu - Lợi nhuận (khoảng ngày)");
            }
        }
    }

    // =========================================================
    // TẢI DỮ LIỆU CHÍNH
    // =========================================================
    private void taiToanBoDuLieu() {
        taiDuLieuDoanhThu();
        taiDuLieuSanPham();
        taiDuLieuChamCong();
        taiDuLieuKhachHang();
    }

    /** Tab 1: Doanh thu — tải theo chế độ mặc định (theo tháng, toàn bộ) */
    private void taiDuLieuDoanhThu() {
        // KPI cards: luôn hiển thị hôm nay / tháng này
        capNhatKpiCards(LocalDate.now(), LocalDate.now(),
                LocalDate.now().withDayOfMonth(1), LocalDate.now());

        // Bảng + biểu đồ theo chế độ hiện tại
        String cheDoHienTai = cbCheDoXem.getValue();
        if (cheDoHienTai == null) cheDoHienTai = CHE_DO_THEO_THANG;

        switch (cheDoHienTai) {
            case CHE_DO_THEO_THANG -> hienThiTheoThang();
            case CHE_DO_THEO_NGAY  -> hienThiTheoNgay(dpTuNgay.getValue(), dpDenNgay.getValue());
            case CHE_DO_KHOANG     -> hienThiTheoKhoang(dpTuNgay.getValue(), dpDenNgay.getValue());
        }
    }

    /** Cập nhật 2 KPI card doanh thu (hôm nay & tháng này) */
    private void capNhatKpiCards(LocalDate tuNgay, LocalDate denNgay,
                                 LocalDate tuThang, LocalDate denThang) {
        lblDoanhThuNgay.setText(formatter.format(thongKeDao.getDoanhThuHomNay()));
        lblDoanhThuThang.setText(formatter.format(thongKeDao.getDoanhThuThangNay()));
        lblChiPhiNhap.setText(formatter.format(thongKeDao.getTongChiPhiNhapHang()));
        lblTieuDeNgay.setText("💰  Doanh thu hôm nay");
        lblTieuDeThang.setText("📈  Doanh thu tháng này");
    }

    // ── Chế độ: theo tháng (12 tháng gần nhất) ──────────────────────────────
    private void hienThiTheoThang() {
        List<ThongKeThangModel> dsThang = thongKeDao.getThongKeTheoThang();
        danhSachThongKe = FXCollections.observableArrayList(dsThang);
        tvThongKe.setItems(danhSachThongKe);

        if (lblTieuDeBang != null)
            lblTieuDeBang.setText("Chi tiết Doanh thu - Lợi nhuận theo tháng (12 tháng gần nhất)");

        // Biểu đồ tròn theo tháng hiện tại
        capNhatBieuDoTron(
                thongKeDao.getDoanhThuTheoDanhMucThangNay(),
                "Doanh thu theo danh mục - Tháng " + LocalDate.now().getMonthValue() + "/" + LocalDate.now().getYear()
        );
    }

    // ── Chế độ: theo ngày (từng ngày trong khoảng) ──────────────────────────
    private void hienThiTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) return;

        List<ThongKeThangModel> dsNgay = thongKeDao.getThongKeTheoNgay(tuNgay, denNgay);
        danhSachThongKe = FXCollections.observableArrayList(dsNgay);
        tvThongKe.setItems(danhSachThongKe);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (lblTieuDeBang != null)
            lblTieuDeBang.setText("Chi tiết Doanh thu theo ngày: "
                    + tuNgay.format(fmt) + " → " + denNgay.format(fmt));

        // Biểu đồ tròn theo khoảng ngày
        capNhatBieuDoTron(
                thongKeDao.getDoanhThuTheoDanhMucTheoKhoang(tuNgay, denNgay),
                "Doanh thu theo danh mục: " + tuNgay.format(fmt) + " → " + denNgay.format(fmt)
        );
    }

    // ── Chế độ: khoảng ngày tuỳ chọn (tổng hợp 1 dòng) ─────────────────────
    private void hienThiTheoKhoang(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) return;

        // Hiển thị từng ngày trong khoảng (reuse getThongKeTheoNgay)
        List<ThongKeThangModel> dsKhoang = thongKeDao.getThongKeTheoNgay(tuNgay, denNgay);
        danhSachThongKe = FXCollections.observableArrayList(dsKhoang);
        tvThongKe.setItems(danhSachThongKe);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (lblTieuDeBang != null)
            lblTieuDeBang.setText("Chi tiết Doanh thu khoảng: "
                    + tuNgay.format(fmt) + " → " + denNgay.format(fmt));

        capNhatBieuDoTron(
                thongKeDao.getDoanhThuTheoDanhMucTheoKhoang(tuNgay, denNgay),
                "Doanh thu theo danh mục: " + tuNgay.format(fmt) + " → " + denNgay.format(fmt)
        );
    }

    /** Vẽ lại PieChart từ map dữ liệu và cập nhật tiêu đề */
    private void capNhatBieuDoTron(Map<String, Double> mapData, String tieuDe) {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        if (mapData == null || mapData.isEmpty()) {
            pieData.add(new PieChart.Data("Chưa có dữ liệu", 1));
        } else {
            for (Map.Entry<String, Double> entry : mapData.entrySet()) {
                String label = entry.getKey() + " (" + formatter.format(entry.getValue()) + ")";
                pieData.add(new PieChart.Data(label, entry.getValue()));
            }
        }
        pcDoanhThuDanhMuc.setData(pieData);
        pcDoanhThuDanhMuc.setTitle(tieuDe);
        if (lblTieuDeBieuDo != null)
            lblTieuDeBieuDo.setText("🏷️  " + tieuDe);
    }

    /** Tab 2: Sản phẩm bán chạy */
    private void taiDuLieuSanPham() {
        int top = cbTopSP.getValue() != null ? cbTopSP.getValue() : 10;
        List<BaoCaoSanPhamModel> list = thongKeDao.getBaoCaoSanPhamBanChay(top);
        danhSachSP = FXCollections.observableArrayList(list);
        tvSanPhamBanChay.setItems(danhSachSP);

        bcTopSanPham.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (BaoCaoSanPhamModel sp : list) {
            String tenRutGon = sp.getTenSP().length() > 15 ? sp.getTenSP().substring(0, 12) + "..." : sp.getTenSP();
            series.getData().add(new XYChart.Data<>(tenRutGon, sp.getSoLuongBan()));
        }
        bcTopSanPham.getData().add(series);
    }

    /** Tab 3: Chấm công */
    private void taiDuLieuChamCong() {
        List<BaoCaoChamCongModel> list = thongKeDao.getBaoCaoChamCong();
        danhSachCC = FXCollections.observableArrayList(list);
        danhSachCCLoc = new FilteredList<>(danhSachCC, cc -> true);
        tvChamCongBC.setItems(danhSachCCLoc);

        String keyword = txtTimKiemCC != null ? txtTimKiemCC.getText().trim().toLowerCase() : "";
        if (!keyword.isEmpty()) {
            danhSachCCLoc.setPredicate(cc ->
                    cc.getTenNV().toLowerCase().contains(keyword)
                            || String.valueOf(cc.getMaNV()).contains(keyword)
            );
        }

        lblTongNV.setText(String.valueOf(list.size()));
        lblTongDungGio.setText(String.valueOf(list.stream().mapToInt(BaoCaoChamCongModel::getDungGio).sum()));
        lblTongDiTre.setText(String.valueOf(list.stream().mapToInt(BaoCaoChamCongModel::getDiTre).sum()));
        lblTongVang.setText(String.valueOf(list.stream().mapToInt(BaoCaoChamCongModel::getVangMat).sum()));
    }

    /** Tab 4: Khách hàng & điểm tích lũy */
    private void taiDuLieuKhachHang() {
        List<BaoCaoKhachHangModel> list = thongKeDao.getBaoCaoKhachHang();
        danhSachKH = FXCollections.observableArrayList(list);
        danhSachKHLoc = new FilteredList<>(danhSachKH, b -> true);
        tvKhachHangBC.setItems(danhSachKHLoc);

        int tongKH = list.size();
        long tongDiem = list.stream().mapToLong(BaoCaoKhachHangModel::getDiemTichLuy).sum();
        double diemTB = tongKH > 0 ? (double) tongDiem / tongKH : 0;
        String khCaoDiem = list.isEmpty() ? "---"
                : list.stream().max(java.util.Comparator.comparingInt(BaoCaoKhachHangModel::getDiemTichLuy))
                .map(kh -> kh.getTenKH() + " (" + kh.getDiemTichLuy() + " đ)")
                .orElse("---");

        lblTongKH.setText(String.valueOf(tongKH));
        lblTongDiem.setText(new DecimalFormat("#,###").format(tongDiem) + " điểm");
        lblKHCaoDiem.setText(khCaoDiem);
        lblDiemTB.setText(String.format("%.0f điểm", diemTB));

        bcTopKhachHang.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        list.stream()
                .sorted((a, b) -> b.getDiemTichLuy() - a.getDiemTichLuy())
                .limit(5)
                .forEach(kh -> series.getData().add(new XYChart.Data<>(kh.getTenKH(), kh.getDiemTichLuy())));
        bcTopKhachHang.getData().add(series);
    }

    // =========================================================
    // XỬ LÝ SỰ KIỆN
    // =========================================================

    /**
     * Nút "🔍 Tìm kiếm" — xử lý theo chế độ đã chọn.
     */
    @FXML
    void timKiemDuLieu(ActionEvent event) {
        LocalDate tuNgay  = dpTuNgay.getValue();
        LocalDate denNgay = dpDenNgay.getValue();

        if (tuNgay == null || denNgay == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn đầy đủ khoảng thời gian!").show();
            return;
        }
        if (tuNgay.isAfter(denNgay)) {
            new Alert(Alert.AlertType.WARNING, "\"Từ\" không được lớn hơn \"Đến\"!").show();
            return;
        }

        // Cập nhật KPI cards theo khoảng đã chọn
        lblDoanhThuNgay.setText(formatter.format(thongKeDao.getDoanhThuHomNay()));
        lblDoanhThuThang.setText(formatter.format(thongKeDao.getDoanhThuThangNay()));
        lblChiPhiNhap.setText(formatter.format(thongKeDao.getTongChiPhiNhapHang()));

        String cheDo = cbCheDoXem.getValue();
        if (cheDo == null) cheDo = CHE_DO_THEO_THANG;

        switch (cheDo) {
            case CHE_DO_THEO_THANG -> hienThiTheoThang();
            case CHE_DO_THEO_NGAY  -> hienThiTheoNgay(tuNgay, denNgay);
            case CHE_DO_KHOANG     -> hienThiTheoKhoang(tuNgay, denNgay);
        }
    }

    /** Giữ lại tên cũ để FXML cũ vẫn biên dịch được (delegate sang timKiemDuLieu) */
    @FXML
    void locDuLieu(ActionEvent event) {
        timKiemDuLieu(event);
    }

    @FXML
    void lamMoiDuLieu(ActionEvent event) {
        cbCheDoXem.setValue(CHE_DO_THEO_THANG);
        dpTuNgay.setValue(LocalDate.now().withDayOfMonth(1));
        dpDenNgay.setValue(LocalDate.now());
        taiToanBoDuLieu();
    }

    @FXML
    void locSanPham(ActionEvent event) {
        taiDuLieuSanPham();
    }

    @FXML
    void locKhachHang(ActionEvent event) {
        // Tìm kiếm đã xử lý live qua txtTimKiemKH listener
    }

    // =========================================================
    // XUẤT EXCEL
    // =========================================================
    @FXML
    void xuatExcel(ActionEvent event) {
        if (danhSachThongKe == null || danhSachThongKe.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Không có dữ liệu doanh thu để xuất!").show();
            return;
        }
        File file = chonFileExcel("BaoCaoDoanhThu.xlsx");
        if (file == null) return;

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Doanh Thu");
            CellStyle headerStyle = taoStyleHeader(wb);

            Row headerRow = sheet.createRow(0);
            String[] cols = {"Thời gian", "Tổng số đơn", "Doanh Thu (VNĐ)", "Chi Phí Nhập (VNĐ)", "Lợi Nhuận Gộp (VNĐ)"};
            for (int i = 0; i < cols.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowNum = 1;
            for (ThongKeThangModel tk : danhSachThongKe) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(tk.getThoiGian());
                row.createCell(1).setCellValue(tk.getTongDon());
                row.createCell(2).setCellValue(tk.getDoanhThu());
                row.createCell(3).setCellValue(tk.getChiPhi());
                row.createCell(4).setCellValue(tk.getLoiNhuan());
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(file)) { wb.write(out); }
            new Alert(Alert.AlertType.INFORMATION, "✅ Xuất Excel doanh thu thành công!").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "❌ Lỗi khi xuất Excel!").show();
        }
    }

    @FXML
    void xuatExcelChamCong(ActionEvent event) {
        if (danhSachCC == null || danhSachCC.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Không có dữ liệu chấm công để xuất!").show();
            return;
        }
        File file = chonFileExcel("BaoCaoChamCong.xlsx");
        if (file == null) return;

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Chấm Công");
            CellStyle headerStyle = taoStyleHeader(wb);

            Row headerRow = sheet.createRow(0);
            String[] cols = {"Mã NV", "Tên Nhân Viên", "Tổng Ngày CC", "Đúng Giờ", "Đi Muộn", "Vắng Mặt", "Số Giờ Làm"};
            for (int i = 0; i < cols.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowNum = 1;
            for (BaoCaoChamCongModel cc : danhSachCC) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(cc.getMaNV());
                row.createCell(1).setCellValue(cc.getTenNV());
                row.createCell(2).setCellValue(cc.getTongNgay());
                row.createCell(3).setCellValue(cc.getDungGio());
                row.createCell(4).setCellValue(cc.getDiTre());
                row.createCell(5).setCellValue(cc.getVangMat());
                row.createCell(6).setCellValue(String.format("%.1f giờ", cc.getSoGioLam()));
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(file)) { wb.write(out); }
            new Alert(Alert.AlertType.INFORMATION, "✅ Xuất Excel chấm công thành công!").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "❌ Lỗi khi xuất Excel!").show();
        }
    }

    @FXML
    void xuatExcelKhachHang(ActionEvent event) {
        if (danhSachKH == null || danhSachKH.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Không có dữ liệu khách hàng để xuất!").show();
            return;
        }
        File file = chonFileExcel("BaoCaoKhachHang.xlsx");
        if (file == null) return;

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Khách Hàng");
            CellStyle headerStyle = taoStyleHeader(wb);

            Row headerRow = sheet.createRow(0);
            String[] cols = {"Mã KH", "Tên Khách Hàng", "Số Điện Thoại", "Email", "Điểm Tích Lũy", "Tổng Hóa Đơn", "Tổng Chi Tiêu (VNĐ)"};
            for (int i = 0; i < cols.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowNum = 1;
            for (BaoCaoKhachHangModel kh : danhSachKH) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(kh.getMaKH());
                row.createCell(1).setCellValue(kh.getTenKH());
                row.createCell(2).setCellValue(kh.getSoDienThoai());
                row.createCell(3).setCellValue(kh.getEmail());
                row.createCell(4).setCellValue(kh.getDiemTichLuy());
                row.createCell(5).setCellValue(kh.getTongHoaDon());
                row.createCell(6).setCellValue(kh.getTongChiTieu());
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(file)) { wb.write(out); }
            new Alert(Alert.AlertType.INFORMATION, "✅ Xuất Excel khách hàng thành công!").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "❌ Lỗi khi xuất Excel!").show();
        }
    }

    // =========================================================
    // HELPER: FORMAT CỘT TIỀN TỆ
    // =========================================================
    private void formatCurrencyColumn(TableColumn<ThongKeThangModel, Double> col) {
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
    }

    private void formatCurrencyColumnLN(TableColumn<ThongKeThangModel, Double> col) {
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(formatter.format(item));
                    setStyle(item >= 0 ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                            : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                }
            }
        });
    }

    private File chonFileExcel(String tenMacDinh) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Lưu file Excel");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        fc.setInitialFileName(tenMacDinh);
        return fc.showSaveDialog(tvThongKe.getScene().getWindow());
    }

    private CellStyle taoStyleHeader(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }
}