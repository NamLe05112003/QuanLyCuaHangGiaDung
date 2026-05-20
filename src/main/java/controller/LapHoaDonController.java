package controller;

import dao.HoaDonDao;
import database.dbconnect;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import model.ChiTietHoaDonModel;
import model.HoaDonModel;
import model.SanPhamModel;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Import thư viện xuất PDF (iText 5)
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class LapHoaDonController {

    @FXML private TextField txtTimKiemSP;
    @FXML private TableView<SanPhamModel> tvSanPham;
    @FXML private TableColumn<SanPhamModel, String> colSPTen;
    @FXML private TableColumn<SanPhamModel, Integer> colSPTon;
    @FXML private TableColumn<SanPhamModel, Double> colSPGia;
    @FXML private TextField txtSoLuong;
    @FXML private Button btnThemMon;

    @FXML private TableView<ChiTietHoaDonModel> tvGioHang;
    @FXML private TableColumn<ChiTietHoaDonModel, String> colGioTen;
    @FXML private TableColumn<ChiTietHoaDonModel, Integer> colGioSL;
    @FXML private TableColumn<ChiTietHoaDonModel, Double> colGioGia;
    @FXML private TableColumn<ChiTietHoaDonModel, Double> colGioThanhTien;
    @FXML private Button btnXoaMon;

    @FXML private ComboBox<String> cbKhachHang;
    @FXML private Label lblDiemHienCo;
    @FXML private ComboBox<String> cbKhuyenMai;
    @FXML private TextField txtDiemSuDung;
    @FXML private ComboBox<String> cbPhuongThucTT;
    @FXML private TextField txtTienKhachDua;
    @FXML private Label lblTongTienGoc, lblGiamGiaKM, lblGiamGiaDiem, lblKhachCanTra, lblTienThua;
    @FXML private Button btnThanhToan, btnInHoaDon;

    private HoaDonDao hoaDonDao = new HoaDonDao();
    private ObservableList<SanPhamModel> dsKho = FXCollections.observableArrayList();
    private FilteredList<SanPhamModel> dsKhoLoc;
    private ObservableList<ChiTietHoaDonModel> gioHang = FXCollections.observableArrayList();

    private Map<String, Integer> mapKH = new HashMap<>();
    private Map<String, Integer> mapDiemKH = new HashMap<>();

    private Map<String, Double[]> mapKM = new HashMap<>();

    private boolean isViewMode = false;
    private boolean isEditMode = false;
    private int maHDHienTai = 0;

    @FXML
    public void initialize() {
        colSPTen.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colSPTon.setCellValueFactory(new PropertyValueFactory<>("soLuongTon"));
        colSPGia.setCellValueFactory(new PropertyValueFactory<>("giaBan"));
        colSPGia.setCellFactory(c -> new TableCell<SanPhamModel, Double>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null); else setText(String.format("%,.0f đ", item));
            }
        });

        colGioTen.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colGioSL.setCellValueFactory(new PropertyValueFactory<>("soLuong"));
        colGioGia.setCellValueFactory(new PropertyValueFactory<>("donGia"));
        colGioThanhTien.setCellValueFactory(new PropertyValueFactory<>("thanhTien"));
        tvGioHang.setItems(gioHang);

        cbPhuongThucTT.getItems().addAll("Tiền mặt", "Chuyển khoản", "Thẻ", "Ví điện tử");
        cbPhuongThucTT.setValue("Tiền mặt");

        loadDuLieu();

        txtTimKiemSP.textProperty().addListener((obs, old, newVal) -> {
            dsKhoLoc.setPredicate(sp -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return sp.getTenSP().toLowerCase().contains(newVal.toLowerCase());
            });
        });

        cbKhachHang.valueProperty().addListener((obs, old, newVal) -> {
            if(newVal != null && mapDiemKH.containsKey(newVal)) lblDiemHienCo.setText("Điểm hiện có: " + mapDiemKH.get(newVal));
            else { lblDiemHienCo.setText("Khách vãng lai"); txtDiemSuDung.setText("0"); }
            tinhTien();
        });

        cbKhuyenMai.valueProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && mapKM.containsKey(newVal)) {
                double tongGoc = gioHang.stream().mapToDouble(c -> c.getThanhTien()).sum();
                double toiThieu = mapKM.get(newVal)[3];

                if (tongGoc < toiThieu) {
                    Platform.runLater(() -> {
                        cbKhuyenMai.setValue(null);
                        new Alert(Alert.AlertType.WARNING, "Mã khuyến mãi này yêu cầu đơn hàng tối thiểu là " + String.format("%,.0f đ", toiThieu) + ".\nTổng tiền hiện tại chưa đủ điều kiện!").showAndWait();
                    });
                    return;
                }
            }
            tinhTien();
        });

        txtDiemSuDung.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) txtDiemSuDung.setText(newVal.replaceAll("[^\\d]", ""));
            tinhTien();
        });
        txtTienKhachDua.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d*)?")) txtTienKhachDua.setText(newVal.replaceAll("[^\\d.]", ""));
            tinhTien();
        });
        txtSoLuong.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) txtSoLuong.setText(newVal.replaceAll("[^\\d]", ""));
        });
    }

    private void loadDuLieu() {
        try (Connection conn = dbconnect.getConnection()) {
            ResultSet rsKH = conn.createStatement().executeQuery("SELECT MaKH, TenKH, DiemTichLuy FROM KhachHang");
            while(rsKH.next()) {
                mapKH.put(rsKH.getString("TenKH"), rsKH.getInt("MaKH"));
                mapDiemKH.put(rsKH.getString("TenKH"), rsKH.getInt("DiemTichLuy"));
                cbKhachHang.getItems().add(rsKH.getString("TenKH"));
            }

            ResultSet rsKM = conn.createStatement().executeQuery("SELECT MaKM, LoaiGiam, GiaTri, GiamToiDa, DonHangToiThieu FROM KhuyenMai WHERE TrangThai = 'Đang áp dụng'");
            while(rsKM.next()) {
                double isPercent = rsKM.getString("LoaiGiam").equals("Phần trăm") ? 1.0 : 0.0;
                // Ép luôn MaKM thành tên hiển thị của mã Khuyến mãi
                String maKM = String.valueOf(rsKM.getInt("MaKM"));
                mapKM.put(maKM, new Double[]{
                        isPercent,
                        rsKM.getDouble("GiaTri"),
                        rsKM.getDouble("GiamToiDa"),
                        rsKM.getDouble("DonHangToiThieu")
                });
                cbKhuyenMai.getItems().add(maKM);
            }

            ResultSet rsSP = conn.createStatement().executeQuery("SELECT MaSP, TenSP, GiaBan, SoLuongTon FROM SanPham WHERE TrangThai = 'Đang bán'");
            while(rsSP.next()) {
                SanPhamModel sp = new SanPhamModel();
                sp.setMaSP(rsSP.getInt("MaSP")); sp.setTenSP(rsSP.getString("TenSP"));
                sp.setGiaBan(rsSP.getDouble("GiaBan")); sp.setSoLuongTon(rsSP.getInt("SoLuongTon"));
                dsKho.add(sp);
            }
            dsKhoLoc = new FilteredList<>(dsKho, b -> true);
            tvSanPham.setItems(dsKhoLoc);
        } catch (Exception e) {}
    }

    // --- CHẾ ĐỘ XEM ---
    public void setCheDoXemChiTiet(HoaDonModel hd) {
        isViewMode = true; maHDHienTai = hd.getMaHD();
        cbKhachHang.setValue(hd.getTenKH()); cbKhachHang.setDisable(true);
        cbKhuyenMai.setValue(hd.getTenKM()); cbKhuyenMai.setDisable(true); // Hiển thị MaKM đã được map trong SQL
        cbPhuongThucTT.setValue(hd.getPhuongThucTT()); cbPhuongThucTT.setDisable(true);
        txtDiemSuDung.setText(String.valueOf(hd.getDiemSuDung())); txtDiemSuDung.setDisable(true);
        txtTienKhachDua.setText(String.valueOf(hd.getTienKhachDua())); txtTienKhachDua.setDisable(true);

        lblTongTienGoc.setText(String.format("%,.0f đ", hd.getTongTienGoc()));
        lblGiamGiaKM.setText(String.format("%,.0f đ", hd.getSoTienGiam()));
        lblGiamGiaDiem.setText(String.format("%,.0f đ", hd.getSoTienTuDiem()));
        lblKhachCanTra.setText(String.format("%,.0f đ", hd.getTongThanhToan()));
        lblTienThua.setText(String.format("%,.0f đ", hd.getTienThua()));

        tvSanPham.setDisable(true); txtSoLuong.setDisable(true); btnThemMon.setDisable(true); btnXoaMon.setDisable(true);
        btnThanhToan.setDisable(true); txtTimKiemSP.setDisable(true);
        gioHang.setAll(hoaDonDao.layChiTietHoaDon(hd.getMaHD()));
    }

    // --- CHẾ ĐỘ SỬA ---
    public void setCheDoSua(HoaDonModel hd) {
        isEditMode = true; isViewMode = false; maHDHienTai = hd.getMaHD();
        cbKhachHang.setValue(hd.getTenKH());
        cbKhuyenMai.setValue(hd.getTenKM());
        cbPhuongThucTT.setValue(hd.getPhuongThucTT());
        txtDiemSuDung.setText(String.valueOf(hd.getDiemSuDung()));
        txtTienKhachDua.setText(String.valueOf(hd.getTienKhachDua()));

        gioHang.setAll(hoaDonDao.layChiTietHoaDon(hd.getMaHD()));
        btnThanhToan.setText("🔄 CẬP NHẬT HÓA ĐƠN");
        tinhTien();
    }

    @FXML void themVaoGio(ActionEvent event) {
        SanPhamModel spChon = tvSanPham.getSelectionModel().getSelectedItem();
        if (spChon == null || txtSoLuong.getText().isEmpty()) return;
        int sl = Integer.parseInt(txtSoLuong.getText());

        boolean found = false;
        for (ChiTietHoaDonModel ct : gioHang) {
            if (ct.getMaSP() == spChon.getMaSP()) {
                ct.setSoLuong(ct.getSoLuong() + sl); ct.setThanhTien(ct.getSoLuong() * ct.getDonGia());
                found = true; tvGioHang.refresh(); break;
            }
        }
        if (!found) gioHang.add(new ChiTietHoaDonModel(0, 0, spChon.getMaSP(), spChon.getTenSP(), sl, spChon.getGiaBan(), sl * spChon.getGiaBan()));

        tinhTien(); txtSoLuong.clear();
    }

    @FXML void xoaKhoiGio(ActionEvent event) {
        ChiTietHoaDonModel ct = tvGioHang.getSelectionModel().getSelectedItem();
        if (ct != null) { gioHang.remove(ct); tinhTien(); }
    }

    private void tinhTien() {
        if(isViewMode) return;
        double tongGoc = gioHang.stream().mapToDouble(c -> c.getThanhTien()).sum();
        double giamKM = 0;

        if (cbKhuyenMai.getValue() != null && mapKM.containsKey(cbKhuyenMai.getValue())) {
            Double[] km = mapKM.get(cbKhuyenMai.getValue());

            if (tongGoc < km[3]) {
                Platform.runLater(() -> {
                    cbKhuyenMai.setValue(null);
                    new Alert(Alert.AlertType.WARNING, "Tổng đơn hàng đã tụt xuống dưới mức tối thiểu. Hệ thống tự động gỡ mã khuyến mãi!").showAndWait();
                });
                giamKM = 0;
            } else {
                if (km[0] == 1.0) {
                    giamKM = tongGoc * (km[1] / 100.0);
                    if (km[2] > 0 && giamKM > km[2]) giamKM = km[2];
                } else {
                    giamKM = km[1];
                }
            }
        }

        int diemDung = txtDiemSuDung.getText().isEmpty() ? 0 : Integer.parseInt(txtDiemSuDung.getText());
        double giamDiem = diemDung * 500.0;

        double canTra = tongGoc - giamKM - giamDiem; if (canTra < 0) canTra = 0;
        double khachDua = txtTienKhachDua.getText().isEmpty() ? 0 : Double.parseDouble(txtTienKhachDua.getText());
        double tienThua = khachDua - canTra;

        lblTongTienGoc.setText(String.format("%,.0f đ", tongGoc)); lblGiamGiaKM.setText(String.format("%,.0f đ", giamKM));
        lblGiamGiaDiem.setText(String.format("%,.0f đ", giamDiem)); lblKhachCanTra.setText(String.format("%,.0f đ", canTra));
        lblTienThua.setText(tienThua >= 0 ? String.format("%,.0f đ", tienThua) : "Chưa đủ tiền");
    }

    @FXML void xuLyThanhToan(ActionEvent event) {
        if (gioHang.isEmpty()) { new Alert(Alert.AlertType.ERROR, "Giỏ hàng trống!").showAndWait(); return; }
        double canTra = Double.parseDouble(lblKhachCanTra.getText().replaceAll("[^\\d]", ""));
        double khachDua = txtTienKhachDua.getText().isEmpty() ? 0 : Double.parseDouble(txtTienKhachDua.getText());
        if (khachDua < canTra && "Tiền mặt".equals(cbPhuongThucTT.getValue())) { new Alert(Alert.AlertType.ERROR, "Khách đưa chưa đủ!").showAndWait(); return; }

        HoaDonModel hd = new HoaDonModel();
        hd.setMaKH(cbKhachHang.getValue() != null ? mapKH.get(cbKhachHang.getValue()) : 0);

        // Đã cập nhật để tự động lưu số MaKM đang chọn vào Database
        hd.setMaKM(cbKhuyenMai.getValue() != null ? Integer.parseInt(cbKhuyenMai.getValue()) : 0);

        hd.setTongTienGoc(Double.parseDouble(lblTongTienGoc.getText().replaceAll("[^\\d]", "")));
        hd.setSoTienGiam(Double.parseDouble(lblGiamGiaKM.getText().replaceAll("[^\\d]", "")));
        hd.setDiemSuDung(txtDiemSuDung.getText().isEmpty() ? 0 : Integer.parseInt(txtDiemSuDung.getText()));
        hd.setSoTienTuDiem(Double.parseDouble(lblGiamGiaDiem.getText().replaceAll("[^\\d]", "")));
        hd.setTongThanhToan(canTra); hd.setPhuongThucTT(cbPhuongThucTT.getValue());
        hd.setTienKhachDua(khachDua); hd.setTienThua(khachDua - canTra);

        if (isEditMode) {
            hd.setMaHD(maHDHienTai);
            if (hoaDonDao.capNhatHoaDonFull(hd, gioHang)) {
                new Alert(Alert.AlertType.INFORMATION, "Cập nhật hóa đơn thành công!").showAndWait();
                tvGioHang.getScene().getWindow().hide();
            }
        } else {
            if (hoaDonDao.luuHoaDonFull(hd, gioHang)) {
                int diemNhanDuoc = (int) (canTra / 10000);
                String msg = "Tạo hóa đơn thành công!";
                if (diemNhanDuoc > 0 && hd.getMaKH() > 0) msg += "\nKhách được cộng " + diemNhanDuoc + " điểm.";
                new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); tvGioHang.getScene().getWindow().hide();
            }
        }
    }

    // --- IN HÓA ĐƠN ĐIỆN TỬ (HIỂN THỊ TRỰC TIẾP TRÊN PHẦN MỀM NHƯ BILL MÁY IN NHIỆT) ---
    @FXML
    void inHoaDon(ActionEvent event) {
        if (gioHang.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Giỏ hàng trống! Không có dữ liệu để in.").showAndWait();
            return;
        }

        double tongGoc = Double.parseDouble(lblTongTienGoc.getText().replaceAll("[^\\d]", ""));
        double giamGia = Double.parseDouble(lblGiamGiaKM.getText().replaceAll("[^\\d]", "")) + Double.parseDouble(lblGiamGiaDiem.getText().replaceAll("[^\\d]", ""));
        double canTra = Double.parseDouble(lblKhachCanTra.getText().replaceAll("[^\\d]", ""));

        // =========================================================
        // 1. TẠO TỜ GIẤY IN NHIỆT ẢO (Rộng 320px ~ Khổ 80mm)
        // =========================================================
        javafx.scene.layout.VBox billBox = new javafx.scene.layout.VBox(8);
        billBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        billBox.setMaxWidth(320);
        billBox.setMinWidth(320);

        // --- HEADER CỬA HÀNG ---
        javafx.scene.control.Label lblTitle = new javafx.scene.control.Label("CỬA HÀNG GIA DỤNG");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        javafx.scene.control.Label lblAddress = new javafx.scene.control.Label("Tiểu khu 2, Thị trấn Nga Sơn, Thanh Hóa");
        lblAddress.setStyle("-fx-font-size: 12px;");

        javafx.scene.layout.VBox headerBox = new javafx.scene.layout.VBox(3, lblTitle, lblAddress);
        headerBox.setAlignment(javafx.geometry.Pos.CENTER);

        javafx.scene.control.Label lblLoaiHD = new javafx.scene.control.Label("HÓA ĐƠN THANH TOÁN");
        lblLoaiHD.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        javafx.scene.layout.VBox typeBox = new javafx.scene.layout.VBox(lblLoaiHD);
        typeBox.setAlignment(javafx.geometry.Pos.CENTER);
        typeBox.setPadding(new javafx.geometry.Insets(10, 0, 10, 0));

        // --- THÔNG TIN KHÁCH HÀNG ---
        javafx.scene.control.Label lblMa = new javafx.scene.control.Label("Mã HĐ: " + (maHDHienTai > 0 ? "HD0" + maHDHienTai : "Chưa lưu"));
        javafx.scene.control.Label lblNgay = new javafx.scene.control.Label("Ngày: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        javafx.scene.control.Label lblKhach = new javafx.scene.control.Label("Khách: " + (cbKhachHang.getValue() != null ? cbKhachHang.getValue() : "Khách lẻ"));
        javafx.scene.layout.VBox infoBox = new javafx.scene.layout.VBox(3, lblMa, lblNgay, lblKhach);
        infoBox.setStyle("-fx-font-size: 13px;");

        // --- BẢNG DANH SÁCH SẢN PHẨM ---
        javafx.scene.layout.HBox rowHeader = new javafx.scene.layout.HBox();
        javafx.scene.control.Label h1 = new javafx.scene.control.Label("Tên món"); h1.setPrefWidth(160); h1.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        javafx.scene.control.Label h2 = new javafx.scene.control.Label("SL"); h2.setPrefWidth(30); h2.setStyle("-fx-font-weight: bold; -fx-alignment: center; -fx-font-size: 13px;");
        javafx.scene.control.Label h3 = new javafx.scene.control.Label("T.Tiền"); h3.setPrefWidth(90); h3.setStyle("-fx-font-weight: bold; -fx-alignment: center-right; -fx-font-size: 13px;");
        rowHeader.getChildren().addAll(h1, h2, h3);
        rowHeader.setStyle("-fx-border-color: transparent transparent black transparent; -fx-border-width: 1; -fx-padding: 0 0 5 0;");

        javafx.scene.layout.VBox tableBox = new javafx.scene.layout.VBox(5);
        tableBox.getChildren().add(rowHeader);

        for (model.ChiTietHoaDonModel ct : gioHang) {
            javafx.scene.layout.HBox row = new javafx.scene.layout.HBox();

            javafx.scene.layout.VBox colName = new javafx.scene.layout.VBox();
            colName.setPrefWidth(160);
            javafx.scene.control.Label name = new javafx.scene.control.Label(ct.getTenSP());
            name.setWrapText(true); name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            javafx.scene.control.Label price = new javafx.scene.control.Label("Đ.Giá: " + String.format("%,.0f", ct.getDonGia()));
            price.setStyle("-fx-font-size: 11px; -fx-font-style: italic;");
            colName.getChildren().addAll(name, price);

            javafx.scene.control.Label sl = new javafx.scene.control.Label(String.valueOf(ct.getSoLuong()));
            sl.setPrefWidth(30); sl.setStyle("-fx-alignment: top-center; -fx-font-size: 13px;");

            javafx.scene.control.Label tt = new javafx.scene.control.Label(String.format("%,.0f", ct.getThanhTien()));
            tt.setPrefWidth(90); tt.setStyle("-fx-font-weight: bold; -fx-alignment: top-right; -fx-font-size: 13px;");

            row.getChildren().addAll(colName, sl, tt);
            tableBox.getChildren().add(row);
        }
        tableBox.setStyle("-fx-border-color: transparent transparent black transparent; -fx-border-width: 1; -fx-padding: 0 0 10 0;");

        // --- TỔNG KẾT TIỀN ---
        javafx.scene.layout.GridPane gridTotal = new javafx.scene.layout.GridPane();
        gridTotal.setVgap(5); gridTotal.setHgap(10);
        gridTotal.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        javafx.scene.control.Label t1 = new javafx.scene.control.Label("Tổng tiền:"); t1.setStyle("-fx-font-size: 13px;");
        javafx.scene.control.Label t2 = new javafx.scene.control.Label(String.format("%,.0f", tongGoc)); t2.setStyle("-fx-font-size: 13px; -fx-alignment: center-right; -fx-font-weight: bold;");
        gridTotal.add(t1, 0, 0); gridTotal.add(t2, 1, 0);

        javafx.scene.control.Label g1 = new javafx.scene.control.Label("Giảm giá:"); g1.setStyle("-fx-font-size: 13px;");
        javafx.scene.control.Label g2 = new javafx.scene.control.Label(String.format("- %,.0f", giamGia)); g2.setStyle("-fx-font-size: 13px; -fx-alignment: center-right;");
        gridTotal.add(g1, 0, 1); gridTotal.add(g2, 1, 1);

        javafx.scene.control.Label pt1 = new javafx.scene.control.Label("THANH TOÁN:"); pt1.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        javafx.scene.control.Label pt2 = new javafx.scene.control.Label(String.format("%,.0f", canTra)); pt2.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-alignment: center-right; -fx-text-fill: #c0392b;");
        gridTotal.add(pt1, 0, 2); gridTotal.add(pt2, 1, 2);

        javafx.scene.control.Label pttt1 = new javafx.scene.control.Label("Hình thức:"); pttt1.setStyle("-fx-font-size: 11px; -fx-font-style: italic;");
        javafx.scene.control.Label pttt2 = new javafx.scene.control.Label(cbPhuongThucTT.getValue()); pttt2.setStyle("-fx-font-size: 11px; -fx-alignment: center-right; -fx-font-style: italic;");
        gridTotal.add(pttt1, 0, 3); gridTotal.add(pttt2, 1, 3);

        javafx.scene.layout.ColumnConstraints col1 = new javafx.scene.layout.ColumnConstraints(); col1.setHalignment(javafx.geometry.HPos.RIGHT);
        javafx.scene.layout.ColumnConstraints col2 = new javafx.scene.layout.ColumnConstraints(); col2.setHalignment(javafx.geometry.HPos.RIGHT); col2.setPrefWidth(100);
        gridTotal.getColumnConstraints().addAll(col1, col2);

        javafx.scene.layout.VBox totalBox = new javafx.scene.layout.VBox(gridTotal);
        totalBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        totalBox.setPadding(new javafx.geometry.Insets(10, 0, 0, 0));

        // =========================================================
        // --- MÃ QR THANH TOÁN MOMO CỦA LÊ ĐỨC HOÀNG NAM ---
        // =========================================================
        javafx.scene.layout.VBox qrBox = new javafx.scene.layout.VBox(5);
        qrBox.setAlignment(javafx.geometry.Pos.CENTER);
        qrBox.setPadding(new javafx.geometry.Insets(15, 0, 10, 0));
        javafx.scene.control.Label lblQR = new javafx.scene.control.Label("QUÉT MÃ ĐỂ THANH TOÁN");
        lblQR.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        qrBox.getChildren().add(lblQR);

        try {
            String qrUrl = String.format("https://img.vietqr.io/image/momo-0961108654-compact2.png?amount=%d&addInfo=ThanhToanHD%d&accountName=LE%%20DUC%%20HOANG%%20NAM", (long)canTra, maHDHienTai);

            javafx.scene.image.ImageView qrImage = new javafx.scene.image.ImageView(new javafx.scene.image.Image(qrUrl, 180, 180, true, true));
            qrBox.getChildren().add(qrImage);
        } catch (Exception e) {
            System.out.println("Lỗi load mã QR: " + e.getMessage());
        }

        // --- FOOTER ---
        javafx.scene.control.Label lblFooter = new javafx.scene.control.Label("Cảm ơn & Hẹn gặp lại!\nWifi: cuahang123");
        lblFooter.setStyle("-fx-font-style: italic; -fx-font-size: 12px; -fx-text-alignment: center;");
        javafx.scene.layout.VBox footerBox = new javafx.scene.layout.VBox(lblFooter);
        footerBox.setAlignment(javafx.geometry.Pos.CENTER);

        // Đưa tất cả vào tờ giấy
        billBox.getChildren().addAll(headerBox, typeBox, infoBox, tableBox, totalBox, qrBox, footerBox);

        // =========================================================
        // 2. TẠO KHUNG NỀN XÁM (GIẢ LẬP MẶT BÀN) CHỨA TỜ GIẤY
        // =========================================================
        javafx.scene.layout.StackPane background = new javafx.scene.layout.StackPane(billBox);
        background.setStyle("-fx-background-color: #bdc3c7; -fx-padding: 30;"); // Màu nền xám

        javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane(background);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(600); // Chiều cao tối đa của cửa sổ
        scrollPane.setStyle("-fx-background: #bdc3c7; -fx-border-color: transparent;");

        // =========================================================
        // 3. HIỂN THỊ CỬA SỔ (POPUP) BẤT NGỜ
        // =========================================================
        javafx.scene.control.Dialog<Void> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Hóa Đơn Điện Tử");
        dialog.getDialogPane().setContent(scrollPane);

        // Thêm nút Đóng
        javafx.scene.control.ButtonType btnClose = new javafx.scene.control.ButtonType("Đóng Hóa Đơn", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(btnClose);

        dialog.showAndWait();
    }
}