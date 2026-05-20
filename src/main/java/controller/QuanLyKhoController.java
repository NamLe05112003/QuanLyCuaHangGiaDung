package controller;

import dao.QuanLyKhoDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ChiTietNhapKhoModel;
import model.QuanLyKhoModel;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class QuanLyKhoController {

    @FXML private Label lblTieuDe;
    @FXML private Button btnLuu;

    @FXML private ComboBox<String> cbNCC;
    @FXML private TextField txtTongTienPhieu;

    @FXML private ComboBox<String> cbSanPham;
    @FXML private TextField txtSoLuong;
    @FXML private TextField txtDonGiaNhap;

    @FXML private TableView<ChiTietNhapKhoModel> tvChiTiet;
    @FXML private TableColumn<ChiTietNhapKhoModel, Integer> colMaSP;
    @FXML private TableColumn<ChiTietNhapKhoModel, String> colTenSP;
    @FXML private TableColumn<ChiTietNhapKhoModel, Integer> colSoLuong;
    @FXML private TableColumn<ChiTietNhapKhoModel, Double> colDonGia;
    @FXML private TableColumn<ChiTietNhapKhoModel, Double> colThanhTien;
    @FXML private TableColumn<ChiTietNhapKhoModel, Void> colXoa;

    @FXML private TableView<QuanLyKhoModel> tvLichSuKho;
    @FXML private TableColumn<QuanLyKhoModel, Integer> colLSMaPhieu;
    @FXML private TableColumn<QuanLyKhoModel, String> colLSNCC;
    @FXML private TableColumn<QuanLyKhoModel, String> colLSNgayNhap;
    @FXML private TableColumn<QuanLyKhoModel, Double> colLSTongTien;

    // ====== TÌM KIẾM ======
    @FXML private TextField txtTimKiem;

    private QuanLyKhoDao khoDao = new QuanLyKhoDao();
    private Map<String, Integer> mapNCC;
    private Map<String, Integer> mapSP;

    private ObservableList<ChiTietNhapKhoModel> danhSachChiTietTam = FXCollections.observableArrayList();
    private ObservableList<QuanLyKhoModel> danhSachLichSuGoc = FXCollections.observableArrayList();

    // ====== BIẾN TRẠNG THÁI CHẾ ĐỘ SỬA ======
    // -1 = chế độ tạo mới | > 0 = đang sửa phiếu có mã tương ứng
    private int maPhieuDangSua = -1;

    @FXML
    public void initialize() {
        txtTongTienPhieu.setEditable(false);
        txtTongTienPhieu.setStyle("-fx-background-color: #ecf0f1; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        // 1. Số lượng: Chỉ được phép nhập số nguyên dương
        txtSoLuong.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtSoLuong.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // 2. Đơn giá nhập: Chỉ nhập số và tự động cách 3 chữ số bằng dấu chấm
        txtDonGiaNhap.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) return;
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) {
                txtDonGiaNhap.setText("");
                return;
            }
            try {
                String formatted = String.format(java.util.Locale.US, "%,d", Long.parseLong(rawNumber)).replace(',', '.');
                if (!formatted.equals(newValue)) {
                    txtDonGiaNhap.setText(formatted);
                    txtDonGiaNhap.positionCaret(formatted.length());
                }
            } catch (NumberFormatException e) {
                txtDonGiaNhap.setText(oldValue);
            }
        });

        mapNCC = khoDao.layDanhSachNCC();
        cbNCC.getItems().addAll(mapNCC.keySet());
        capNhatLaiDanhSachSP(null);

        // Bảng giỏ hàng
        colMaSP.setCellValueFactory(new PropertyValueFactory<>("maSP"));
        colTenSP.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colSoLuong.setCellValueFactory(new PropertyValueFactory<>("soLuongNhap"));
        colDonGia.setCellValueFactory(new PropertyValueFactory<>("donGiaNhap"));
        colThanhTien.setCellValueFactory(new PropertyValueFactory<>("thanhTien"));

        colDonGia.setCellFactory(column -> createTienFormatCellDetail());
        colThanhTien.setCellFactory(column -> createTienFormatCellDetail());

        // Cột nút X — xóa trực tiếp từng dòng
        colXoa.setCellFactory(column -> new TableCell<ChiTietNhapKhoModel, Void>() {
            private final Button btnX = new Button("✕");
            {
                btnX.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; " +
                        "-fx-padding: 2 7 2 7;");
                btnX.setOnAction(e -> {
                    ChiTietNhapKhoModel item = getTableView().getItems().get(getIndex());
                    danhSachChiTietTam.remove(item);
                    tinhTongTienPhieu();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnX);
                setStyle("-fx-alignment: center;");
            }
        });

        tvChiTiet.setItems(danhSachChiTietTam);

        // Bảng lịch sử
        colLSMaPhieu.setCellValueFactory(new PropertyValueFactory<>("maNhapKho"));
        colLSNCC.setCellValueFactory(new PropertyValueFactory<>("tenNCC"));
        colLSNgayNhap.setCellValueFactory(new PropertyValueFactory<>("ngayNhap"));
        colLSTongTien.setCellValueFactory(new PropertyValueFactory<>("tongTien"));
        colLSTongTien.setCellFactory(column -> createTienFormatCellMaster());

        taiDuLieuLichSu();

        // Lắng nghe thay đổi ô tìm kiếm → lọc realtime
        txtTimKiem.textProperty().addListener((obs, oldVal, newVal) -> locLichSu(newVal));
    }

    private TableCell<ChiTietNhapKhoModel, Double> createTienFormatCellDetail() {
        return new TableCell<ChiTietNhapKhoModel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format("%,.0f đ", item));
            }
        };
    }

    private TableCell<QuanLyKhoModel, Double> createTienFormatCellMaster() {
        return new TableCell<QuanLyKhoModel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format("%,.0f đ", item));
            }
        };
    }

    public void capNhatLaiDanhSachSP(String tenSPMoi) {
        cbSanPham.getItems().clear();
        mapSP = khoDao.layDanhSachSP();
        cbSanPham.getItems().addAll(mapSP.keySet());
        if (tenSPMoi != null) cbSanPham.setValue(tenSPMoi);
    }

    private void taiDuLieuLichSu() {
        danhSachLichSuGoc.setAll(khoDao.layLichSuNhapKho());
        tvLichSuKho.setItems(danhSachLichSuGoc);
        // Nếu đang có từ khóa tìm kiếm thì lọc lại ngay
        if (txtTimKiem != null && !txtTimKiem.getText().isEmpty()) {
            locLichSu(txtTimKiem.getText());
        }
    }

    // ============================================================
    // TÌM KIẾM LỊCH SỬ PHIẾU NHẬP KHO
    // Tìm theo: Mã phiếu | Tên NCC | Ngày nhập
    // ============================================================
    private void locLichSu(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            tvLichSuKho.setItems(danhSachLichSuGoc);
            return;
        }
        String kw = keyword.trim().toLowerCase();
        ObservableList<QuanLyKhoModel> ketQua = FXCollections.observableArrayList();
        for (QuanLyKhoModel p : danhSachLichSuGoc) {
            boolean khopMa   = String.valueOf(p.getMaNhapKho()).contains(kw);
            boolean khopNCC  = p.getTenNCC() != null && p.getTenNCC().toLowerCase().contains(kw);
            boolean khopNgay = p.getNgayNhap() != null && p.getNgayNhap().toLowerCase().contains(kw);
            if (khopMa || khopNCC || khopNgay) ketQua.add(p);
        }
        tvLichSuKho.setItems(ketQua);
    }

    @FXML
    void xoaTimKiem(ActionEvent event) {
        txtTimKiem.clear();
        tvLichSuKho.setItems(danhSachLichSuGoc);
    }

    private void tinhTongTienPhieu() {
        double tong = 0;
        for (ChiTietNhapKhoModel ct : danhSachChiTietTam) {
            tong += ct.getThanhTien();
        }
        txtTongTienPhieu.setText(String.format("%,.0f", tong));
    }

    @FXML
    void themVaoDanhSach(ActionEvent event) {
        if (cbSanPham.getValue() == null || txtSoLuong.getText().isEmpty() || txtDonGiaNhap.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng nhập đầy đủ thông tin hàng hóa!").showAndWait();
            return;
        }

        String tenSP = cbSanPham.getValue();
        int soLuong = Integer.parseInt(txtSoLuong.getText());
        double donGia = Double.parseDouble(txtDonGiaNhap.getText().replace(".", "").trim());

        ChiTietNhapKhoModel chiTietMoi = new ChiTietNhapKhoModel();
        chiTietMoi.setMaSP(mapSP.get(tenSP));
        chiTietMoi.setTenSP(tenSP);
        chiTietMoi.setSoLuongNhap(soLuong);
        chiTietMoi.setDonGiaNhap(donGia);
        chiTietMoi.setThanhTien(soLuong * donGia);
        danhSachChiTietTam.add(chiTietMoi);

        tinhTongTienPhieu();
        txtSoLuong.clear();
        txtDonGiaNhap.clear();
    }

    // ============================================================
    // XỬ LÝ NÚT "SỬA PHIẾU" - TẢI DỮ LIỆU PHIẾU LÊN FORM
    // ============================================================
    @FXML
    void suaPhieuNhap(ActionEvent event) {
        QuanLyKhoModel chon = tvLichSuKho.getSelectionModel().getSelectedItem();
        if (chon == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn phiếu cần sửa ở bảng lịch sử!").showAndWait();
            return;
        }

        // Xác nhận trước khi tải lên (tránh mất form đang soạn)
        if (!danhSachChiTietTam.isEmpty()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setHeaderText("Bạn có dữ liệu đang soạn chưa lưu.");
            confirm.setContentText("Chuyển sang sửa phiếu #" + chon.getMaNhapKho() + " sẽ xóa dữ liệu hiện tại. Tiếp tục?");
            if (confirm.showAndWait().get() != ButtonType.OK) return;
        }

        // Ghi nhớ mã phiếu đang sửa → chuyển sang chế độ sửa
        maPhieuDangSua = chon.getMaNhapKho();

        // Cập nhật tiêu đề và nút Lưu để người dùng biết đang ở chế độ sửa
        lblTieuDe.setText("✏️ ĐANG SỬA PHIẾU #" + maPhieuDangSua);
        lblTieuDe.setTextFill(javafx.scene.paint.Color.web("#e67e22"));
        btnLuu.setText("💾 CẬP NHẬT PHIẾU #" + maPhieuDangSua);
        btnLuu.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 14px;");

        // Chọn NCC tương ứng trên ComboBox
        cbNCC.setValue(chon.getTenNCC());

        // Tải danh sách chi tiết của phiếu vào bảng tạm
        danhSachChiTietTam.clear();
        List<ChiTietNhapKhoModel> chiTiets = khoDao.layChiTietTheoMaPhieu(maPhieuDangSua);
        danhSachChiTietTam.addAll(chiTiets);

        tinhTongTienPhieu();

        // Cuộn lên đầu để người dùng thấy form chỉnh sửa
        cbNCC.requestFocus();
    }

    // ============================================================
    // NÚT LƯU: dùng chung cho cả Tạo mới và Cập nhật
    // ============================================================
    @FXML
    void hoanTatNhapKho(ActionEvent event) {
        if (cbNCC.getValue() == null || danhSachChiTietTam.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Phiếu nhập chưa đầy đủ thông tin!").showAndWait();
            return;
        }

        if (maPhieuDangSua > 0) {
            // ——— CHẾ ĐỘ CẬP NHẬT ———
            QuanLyKhoModel phieu = new QuanLyKhoModel();
            phieu.setMaNhapKho(maPhieuDangSua);
            phieu.setMaNCC(mapNCC.get(cbNCC.getValue()));
            double tong = 0;
            for (ChiTietNhapKhoModel ct : danhSachChiTietTam) tong += ct.getThanhTien();
            phieu.setTongTien(tong);

            if (khoDao.capNhatPhieuNhapKho(phieu, danhSachChiTietTam)) {
                new Alert(Alert.AlertType.INFORMATION, "Cập nhật phiếu #" + maPhieuDangSua + " thành công!").showAndWait();
                lamMoiPhieu(null);
                taiDuLieuLichSu();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi cập nhật vào CSDL!").showAndWait();
            }
        } else {
            // ——— CHẾ ĐỘ TẠO MỚI ———
            QuanLyKhoModel phieu = new QuanLyKhoModel();
            phieu.setMaNCC(mapNCC.get(cbNCC.getValue()));
            double tong = 0;
            for (ChiTietNhapKhoModel ct : danhSachChiTietTam) tong += ct.getThanhTien();
            phieu.setTongTien(tong);

            if (khoDao.taoPhieuNhapKho(phieu, danhSachChiTietTam)) {
                new Alert(Alert.AlertType.INFORMATION, "Lưu phiếu nhập kho thành công!").showAndWait();
                lamMoiPhieu(null);
                taiDuLieuLichSu();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lỗi khi lưu vào CSDL!").showAndWait();
            }
        }
    }

    @FXML
    void lamMoiPhieu(ActionEvent event) {
        // Reset về chế độ tạo mới
        maPhieuDangSua = -1;
        lblTieuDe.setText("LẬP PHIẾU NHẬP KHO");
        lblTieuDe.setTextFill(javafx.scene.paint.Color.web("#2980b9"));
        btnLuu.setText("✅ LƯU TOÀN BỘ PHIẾU");
        btnLuu.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 14px;");

        cbNCC.getSelectionModel().clearSelection();
        txtTongTienPhieu.setText("0");
        danhSachChiTietTam.clear();
        cbSanPham.getSelectionModel().clearSelection();
        txtSoLuong.clear();
        txtDonGiaNhap.clear();
    }

    @FXML
    void moPopupThemSPNhanh(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ThemSPNhanh.fxml"));
            Parent root = loader.load();
            ThemSPNhanhController popup = loader.getController();
            popup.setQuanLyKhoController(this);

            Stage stage = new Stage();
            stage.setTitle("Khởi tạo Sản Phẩm Mới");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void xemChiTietPhieu(ActionEvent event) {
        QuanLyKhoModel chon = tvLichSuKho.getSelectionModel().getSelectedItem();
        if (chon == null) {
            new Alert(Alert.AlertType.WARNING, "Hãy chọn 1 phiếu từ lịch sử!").showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ChiTietPhieuNhap.fxml"));
            Parent root = loader.load();
            ChiTietPhieuNhapController popup = loader.getController();
            popup.setDuLieu(chon.getMaNhapKho(), chon.getTenNCC());

            Stage stage = new Stage();
            stage.setTitle("Chi Tiết Phiếu Nhập Kho");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void xoaPhieuNhap(ActionEvent event) {
        QuanLyKhoModel chon = tvLichSuKho.getSelectionModel().getSelectedItem();
        if (chon == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn phiếu cần xóa ở bảng lịch sử!").showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Xác nhận xóa phiếu #" + chon.getMaNhapKho() + "?");
        alert.setContentText("Hệ thống sẽ trừ lại tồn kho tương ứng.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            if (khoDao.xoaPhieuNhap(chon.getMaNhapKho())) {
                new Alert(Alert.AlertType.INFORMATION, "Đã xóa thành công!").showAndWait();
                taiDuLieuLichSu();
            }
        }
    }
}