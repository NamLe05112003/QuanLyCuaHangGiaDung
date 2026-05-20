package controller;

import dao.KhuyenMaiDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.KhuyenMaiModel;
import util.UserSession;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class KhuyenMaiController {

    @FXML private TextField txtTenKM; // Dùng để nhập Mã Code KM (Ví dụ: SALE10)
    @FXML private ComboBox<String> cbLoaiGiam;
    @FXML private TextField txtGiaTri;
    @FXML private TextField txtGiamToiDa;
    @FXML private TextField txtDonHangToiThieu;
    @FXML private DatePicker dpNgayBatDau;
    @FXML private DatePicker dpNgayKetThuc;
    @FXML private ComboBox<String> cbTrangThai;

    @FXML private Button btnThemMoi;
    @FXML private Button btnCapNhat;
    @FXML private Button btnXoa;
    @FXML private Button btnLamMoi;

    @FXML private TableView<KhuyenMaiModel> tvKhuyenMai;

    // Đã đổi thành String để hiển thị TenKM (Mã code) thay vì MaKM (Số ID)
    @FXML private TableColumn<KhuyenMaiModel, String> colTenKM;

    @FXML private TableColumn<KhuyenMaiModel, String> colLoaiGiam;
    @FXML private TableColumn<KhuyenMaiModel, Double> colGiaTri;
    @FXML private TableColumn<KhuyenMaiModel, LocalDate> colNgayBatDau;
    @FXML private TableColumn<KhuyenMaiModel, LocalDate> colNgayKetThuc;
    @FXML private TableColumn<KhuyenMaiModel, String> colTrangThai;

    private KhuyenMaiDao khuyenMaiDao = new KhuyenMaiDao();
    private ObservableList<KhuyenMaiModel> danhSachKM;
    private KhuyenMaiModel kmDangChon;

    private boolean isUpdatingFromTable = false;

    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        cbLoaiGiam.getItems().addAll("Phần trăm", "Tiền mặt");
        cbTrangThai.getItems().addAll("Chưa áp dụng", "Đang áp dụng", "Hết hạn", "Tạm dừng");

        // MỞ KHÓA CHO ADMIN TỰ NHẬP MÃ KHUYẾN MẠI
        txtTenKM.setEditable(true);
        txtTenKM.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 4; -fx-background-radius: 4;");

        cbLoaiGiam.valueProperty().addListener((obs, oldVal, newVal) -> {
            javafx.scene.Node vboxGiamToiDa = txtGiamToiDa.getParent();
            if ("Tiền mặt".equals(newVal)) {
                vboxGiamToiDa.setVisible(false);
                vboxGiamToiDa.setManaged(false);
                txtGiamToiDa.setText("0");
            } else {
                vboxGiamToiDa.setVisible(true);
                vboxGiamToiDa.setManaged(true);
            }
        });

        dpNgayBatDau.valueProperty().addListener((obs, oldVal, newVal) -> capNhatTrangThaiTuDong());
        dpNgayKetThuc.valueProperty().addListener((obs, oldVal, newVal) -> capNhatTrangThaiTuDong());

        dpNgayBatDau.setValue(LocalDate.now());
        dpNgayBatDau.setDisable(false);
        dpNgayBatDau.setStyle("-fx-background-color: white;");

        dinhDangTienTe(txtGiaTri);
        dinhDangTienTe(txtGiamToiDa);
        dinhDangTienTe(txtDonHangToiThieu);

        // Nối cột hiển thị TenKM (Mã code)
        colTenKM.setCellValueFactory(new PropertyValueFactory<>("tenKM"));
        colLoaiGiam.setCellValueFactory(new PropertyValueFactory<>("loaiGiam"));
        colGiaTri.setCellValueFactory(new PropertyValueFactory<>("giaTri"));

        colGiaTri.setCellFactory(column -> new TableCell<KhuyenMaiModel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                // ✅ Kiểm tra null để tránh NullPointerException khi JavaFX resize cột
                if (getTableRow() == null || getTableRow().getItem() == null) {
                    setText(item.toString());
                    return;
                }
                KhuyenMaiModel km = getTableRow().getItem();
                if ("Phần trăm".equals(km.getLoaiGiam())) {
                    setText(String.format("%.0f %%", item));
                } else {
                    setText(String.format("%,.0f VNĐ", item).replace(',', '.'));
                }
            }
        });

        colNgayBatDau.setCellValueFactory(new PropertyValueFactory<>("ngayBatDau"));
        colNgayKetThuc.setCellValueFactory(new PropertyValueFactory<>("ngayKetThuc"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        colNgayBatDau.setCellFactory(column -> new TableCell<KhuyenMaiModel, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(dateFormatter.format(item));
            }
        });

        colNgayKetThuc.setCellFactory(column -> new TableCell<KhuyenMaiModel, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(dateFormatter.format(item));
            }
        });

        taiDuLieuLenBang();
        apDungPhanQuyen();

        tvKhuyenMai.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                isUpdatingFromTable = true;
                kmDangChon = newSelection;

                // Hiển thị Mã KM lên ô nhập
                txtTenKM.setText(kmDangChon.getTenKM());
                // Khóa lại không cho sửa mã khi đang ở chế độ Cập nhật (giống Shopee, mã đã tạo thì không đổi tên mã)
                txtTenKM.setEditable(false);
                txtTenKM.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-radius: 4; -fx-background-radius: 4;");

                cbLoaiGiam.setValue(kmDangChon.getLoaiGiam());

                txtGiaTri.setText(String.format(java.util.Locale.US, "%,.0f", kmDangChon.getGiaTri()).replace(',', '.'));
                txtGiamToiDa.setText(String.format(java.util.Locale.US, "%,.0f", kmDangChon.getGiamToiDa()).replace(',', '.'));
                txtDonHangToiThieu.setText(String.format(java.util.Locale.US, "%,.0f", kmDangChon.getDonHangToiThieu()).replace(',', '.'));

                dpNgayBatDau.setValue(kmDangChon.getNgayBatDau());
                dpNgayKetThuc.setValue(kmDangChon.getNgayKetThuc());
                cbTrangThai.setValue(kmDangChon.getTrangThai());

                isUpdatingFromTable = false;
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    // ══════════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        // Ẩn 3 nút Thêm / Cập nhật / Xóa với nhân viên
        btnThemMoi.setVisible(isAdmin);
        btnThemMoi.setManaged(isAdmin);

        btnCapNhat.setVisible(isAdmin);
        btnCapNhat.setManaged(isAdmin);

        btnXoa.setVisible(isAdmin);
        btnXoa.setManaged(isAdmin);

        // Khoá toàn bộ form nhập liệu (chỉ xem)
        if (!isAdmin) {
            txtTenKM.setEditable(false);
            txtTenKM.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-radius: 4; -fx-background-radius: 4;");
            txtGiaTri.setEditable(false);
            txtGiaTri.setStyle("-fx-background-color: #ecf0f1;");
            txtGiamToiDa.setEditable(false);
            txtGiamToiDa.setStyle("-fx-background-color: #ecf0f1;");
            txtDonHangToiThieu.setEditable(false);
            txtDonHangToiThieu.setStyle("-fx-background-color: #ecf0f1;");
            cbLoaiGiam.setDisable(true);
            cbTrangThai.setDisable(true);
            dpNgayBatDau.setDisable(true);
            dpNgayKetThuc.setDisable(true);

            // Căn nút Làm mới ra giữa: đặt lại columnIndex=0, span 2 cột, row=0
            javafx.scene.layout.GridPane.setColumnIndex(btnLamMoi, 0);
            javafx.scene.layout.GridPane.setRowIndex(btnLamMoi, 0);
            javafx.scene.layout.GridPane.setColumnSpan(btnLamMoi, 2);
        }
    }

    private boolean kiemTraQuyen() {
        if (!UserSession.getInstance().isAdmin()) {
            thongBaoLoi("Bạn không có quyền thực hiện thao tác này!\n(Chỉ Admin mới được quản lý khuyến mại)");
            return false;
        }
        return true;
    }

    private void capNhatTrangThaiTuDong() {
        if (isUpdatingFromTable) return;
        if ("Tạm dừng".equals(cbTrangThai.getValue())) return;

        LocalDate start = dpNgayBatDau.getValue();
        LocalDate end = dpNgayKetThuc.getValue();
        LocalDate today = LocalDate.now();

        if (start != null && end != null) {
            if (today.isBefore(start)) {
                cbTrangThai.setValue("Chưa áp dụng");
            } else if (today.isAfter(end)) {
                cbTrangThai.setValue("Hết hạn");
            } else {
                cbTrangThai.setValue("Đang áp dụng");
            }
        }
    }

    private void dinhDangTienTe(TextField textField) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) return;
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) {
                textField.setText("");
                return;
            }
            try {
                String formatted = String.format(java.util.Locale.US, "%,d", Long.parseLong(rawNumber)).replace(',', '.');
                if (!formatted.equals(newValue)) {
                    textField.setText(formatted);
                    textField.positionCaret(formatted.length());
                }
            } catch (NumberFormatException e) {
                textField.setText(oldValue);
            }
        });
    }

    private void taiDuLieuLenBang() {
        List<KhuyenMaiModel> list = khuyenMaiDao.layDanhSachKhuyenMai();
        LocalDate today = LocalDate.now();

        for (KhuyenMaiModel km : list) {
            if (!"Tạm dừng".equals(km.getTrangThai())) {
                String trangThaiChuan = "";
                if (today.isBefore(km.getNgayBatDau())) {
                    trangThaiChuan = "Chưa áp dụng";
                } else if (today.isAfter(km.getNgayKetThuc())) {
                    trangThaiChuan = "Hết hạn";
                } else {
                    trangThaiChuan = "Đang áp dụng";
                }

                if (!trangThaiChuan.equals(km.getTrangThai())) {
                    km.setTrangThai(trangThaiChuan);
                    khuyenMaiDao.suaKhuyenMai(km);
                }
            }
        }

        danhSachKM = FXCollections.observableArrayList(list);
        tvKhuyenMai.setItems(danhSachKM);
    }

    @FXML
    void themKhuyenMai(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (!kiemTraHopLe()) return;

        KhuyenMaiModel km = new KhuyenMaiModel();
        capNhatDuLieuTuForm(km);

        if (khuyenMaiDao.themKhuyenMai(km)) {
            thongBaoThanhCong("Thêm khuyến mại thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi hệ thống! Mã khuyến mại (" + km.getTenKM() + ") có thể đã tồn tại.");
        }
    }

    @FXML
    void suaKhuyenMai(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (kmDangChon == null) {
            thongBaoLoi("Vui lòng chọn khuyến mại cần sửa!");
            return;
        }
        if (!kiemTraHopLe()) return;

        capNhatDuLieuTuForm(kmDangChon);

        if (khuyenMaiDao.suaKhuyenMai(kmDangChon)) {
            thongBaoThanhCong("Cập nhật thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi cập nhật CSDL!");
        }
    }

    @FXML
    void xoaKhuyenMai(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (kmDangChon == null) {
            thongBaoLoi("Vui lòng chọn khuyến mại để xóa!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Bạn có chắc muốn xóa khuyến mại: " + kmDangChon.getTenKM() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (khuyenMaiDao.xoaKhuyenMai(kmDangChon.getMaKM())) {
                thongBaoThanhCong("Xóa thành công!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Không thể xóa do khuyến mại đã được áp dụng trong hóa đơn!");
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        kmDangChon = null;
        tvKhuyenMai.getSelectionModel().clearSelection();

        // Làm mới ô Mã KM và cho phép nhập
        txtTenKM.clear();
        txtTenKM.setEditable(true);
        txtTenKM.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 4; -fx-background-radius: 4;");

        cbLoaiGiam.getSelectionModel().clearSelection();
        txtGiaTri.clear();
        txtGiamToiDa.setText("0");
        txtDonHangToiThieu.setText("0");

        isUpdatingFromTable = true;
        dpNgayBatDau.setValue(LocalDate.now());
        dpNgayKetThuc.setValue(null);
        cbTrangThai.getSelectionModel().clearSelection();
        isUpdatingFromTable = false;

        capNhatTrangThaiTuDong();
    }

    private void capNhatDuLieuTuForm(KhuyenMaiModel km) {
        // Gắn TenKM bằng ô nhập liệu
        km.setTenKM(txtTenKM.getText().trim());

        km.setLoaiGiam(cbLoaiGiam.getValue());

        km.setGiaTri(Double.parseDouble(txtGiaTri.getText().replace(".", "").trim()));

        String giamToiDa = txtGiamToiDa.getText().replace(".", "").trim();
        km.setGiamToiDa(giamToiDa.isEmpty() ? 0 : Double.parseDouble(giamToiDa));

        String toiThieu = txtDonHangToiThieu.getText().replace(".", "").trim();
        km.setDonHangToiThieu(toiThieu.isEmpty() ? 0 : Double.parseDouble(toiThieu));

        km.setNgayBatDau(dpNgayBatDau.getValue());
        km.setNgayKetThuc(dpNgayKetThuc.getValue());
        km.setTrangThai(cbTrangThai.getValue());
    }

    private boolean kiemTraHopLe() {
        // Đã bổ sung kiểm tra ô Mã KM (txtTenKM) không được để trống
        if (txtTenKM.getText().trim().isEmpty() || txtGiaTri.getText().trim().isEmpty() ||
                cbLoaiGiam.getValue() == null || cbTrangThai.getValue() == null ||
                dpNgayBatDau.getValue() == null || dpNgayKetThuc.getValue() == null) {
            thongBaoLoi("Vui lòng nhập đầy đủ Mã khuyến mại và các trường bắt buộc (*)");
            return false;
        }

        if (dpNgayBatDau.getValue().isAfter(dpNgayKetThuc.getValue())) {
            thongBaoLoi("Ngày bắt đầu không thể sau ngày kết thúc!");
            return false;
        }
        return true;
    }

    private void thongBaoLoi(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }

    private void thongBaoThanhCong(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}