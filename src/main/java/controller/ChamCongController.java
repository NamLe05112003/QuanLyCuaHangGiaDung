package controller;

import dao.ChamCongDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ChamCongModel;
import util.UserSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ChamCongController {

    @FXML private DatePicker dpTuNgay;
    @FXML private DatePicker dpDenNgay;

    @FXML private TextField            txtMaNV;
    @FXML private TextField            txtTenNV;
    @FXML private DatePicker           dpNgayChamCong;
    @FXML private TextField            txtGioVao;
    @FXML private TextField            txtGioRa;
    @FXML private ComboBox<String>     cbTrangThai;

    // ★ Inject 2 nút chỉ Admin mới được dùng
    @FXML private Button btnCapNhatChamCong;
    @FXML private Button btnXoaChamCong;

    @FXML private TableView<ChamCongModel>              tvChamCong;
    @FXML private TableColumn<ChamCongModel, Integer>   colMaNV;
    @FXML private TableColumn<ChamCongModel, String>    colTenNV;
    @FXML private TableColumn<ChamCongModel, LocalDate> colNgay;
    @FXML private TableColumn<ChamCongModel, LocalTime> colGioVao;
    @FXML private TableColumn<ChamCongModel, LocalTime> colGioRa;
    @FXML private TableColumn<ChamCongModel, String>    colTrangThai;

    private ChamCongDao chamCongDao = new ChamCongDao();
    private ObservableList<ChamCongModel> danhSachCC;
    private ChamCongModel ccDangChon;

    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    // ══════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        cbTrangThai.getItems().addAll("Đúng giờ", "Đi trễ", "Về sớm", "Vắng mặt", "Nghỉ phép");

        // Các ô luôn không cho sửa trực tiếp
        txtMaNV.setEditable(false);
        txtTenNV.setEditable(false);
        dpNgayChamCong.setDisable(true);
        txtMaNV.setStyle("-fx-background-color: #ecf0f1;");
        txtTenNV.setStyle("-fx-background-color: #ecf0f1;");

        // Cấu hình cột bảng
        colMaNV     .setCellValueFactory(new PropertyValueFactory<>("maNV"));
        colTenNV    .setCellValueFactory(new PropertyValueFactory<>("tenNV"));
        colNgay     .setCellValueFactory(new PropertyValueFactory<>("ngayChamCong"));
        colGioVao   .setCellValueFactory(new PropertyValueFactory<>("gioVao"));
        colGioRa    .setCellValueFactory(new PropertyValueFactory<>("gioRa"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        colNgay.setCellFactory(column -> new TableCell<ChamCongModel, LocalDate>() {
            @Override protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : dateFormatter.format(item));
            }
        });
        colGioVao.setCellFactory(column -> formatTimeCell());
        colGioRa .setCellFactory(column -> formatTimeCell());

        colTrangThai.setCellFactory(c -> new TableCell<ChamCongModel, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    if      (item.equals("Đúng giờ")) setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    else if (item.equals("Đi trễ") || item.equals("Về sớm")) setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                }
            }
        });

        // Listener click bảng
        tvChamCong.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                ccDangChon = newSel;
                txtMaNV.setText(String.valueOf(ccDangChon.getMaNV()));
                txtTenNV.setText(ccDangChon.getTenNV());
                dpNgayChamCong.setValue(ccDangChon.getNgayChamCong());
                txtGioVao.setText(ccDangChon.getGioVao() != null ? ccDangChon.getGioVao().toString() : "");
                txtGioRa .setText(ccDangChon.getGioRa()  != null ? ccDangChon.getGioRa() .toString() : "");
                cbTrangThai.setValue(ccDangChon.getTrangThai());
            }
        });

        dpTuNgay .setValue(LocalDate.now().withDayOfMonth(1));
        dpDenNgay.setValue(LocalDate.now());
        taiDuLieuLenBang();

        // ★ ÁP DỤNG PHÂN QUYỀN
        apDungPhanQuyen();
    }

    // ══════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    //  - Admin     : Xem tất cả NV + Cập nhật + Xóa + Lọc ngày
    //  - Nhân viên : Chỉ xem chấm công của chính mình
    //    → Ẩn Cập nhật, Xóa
    //    → Khóa toàn bộ ô nhập liệu (readonly)
    //    → Bảng chỉ hiện dữ liệu của maNV khớp với tài khoản
    // ══════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        // Ẩn 2 nút Admin
        btnCapNhatChamCong.setVisible(isAdmin);
        btnCapNhatChamCong.setManaged(isAdmin);

        btnXoaChamCong.setVisible(isAdmin);
        btnXoaChamCong.setManaged(isAdmin);

        // Nhân viên: khóa toàn bộ ô nhập liệu — chỉ xem
        if (!isAdmin) {
            txtGioVao  .setEditable(false);
            txtGioRa   .setEditable(false);
            cbTrangThai.setDisable(true);
            txtGioVao  .setStyle("-fx-background-color: #ecf0f1;");
            txtGioRa   .setStyle("-fx-background-color: #ecf0f1;");
        }
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION
    // ══════════════════════════════════════════════════════

    @FXML
    void locDuLieu(ActionEvent event) {
        taiDuLieuLenBang();
    }

    /** Chỉ Admin — bảo vệ lần 2 */
    @FXML
    void capNhatChamCong(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) {
            new Alert(Alert.AlertType.ERROR,
                    "Bạn không có quyền cập nhật chấm công!\n(Chỉ Admin mới được thực hiện)").showAndWait();
            return;
        }
        if (ccDangChon == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn 1 dòng để cập nhật!").showAndWait();
            return;
        }
        try {
            if (!txtGioVao.getText().isEmpty()) {
                String gVao = txtGioVao.getText().length() == 5 ? txtGioVao.getText() + ":00" : txtGioVao.getText();
                ccDangChon.setGioVao(LocalTime.parse(gVao));
            } else { ccDangChon.setGioVao(null); }

            if (!txtGioRa.getText().isEmpty()) {
                String gRa = txtGioRa.getText().length() == 5 ? txtGioRa.getText() + ":00" : txtGioRa.getText();
                ccDangChon.setGioRa(LocalTime.parse(gRa));
            } else { ccDangChon.setGioRa(null); }

        } catch (DateTimeParseException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Lỗi định dạng giờ! Vui lòng nhập theo dạng HH:mm (Ví dụ: 08:30)").showAndWait();
            return;
        }

        ccDangChon.setTrangThai(cbTrangThai.getValue());

        if (chamCongDao.suaChamCong(ccDangChon)) {
            new Alert(Alert.AlertType.INFORMATION, "Cập nhật thành công!").showAndWait();
            taiDuLieuLenBang();
        } else {
            new Alert(Alert.AlertType.ERROR, "Cập nhật thất bại!").showAndWait();
        }
    }

    /** Chỉ Admin — bảo vệ lần 2 */
    @FXML
    void xoaChamCong(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) {
            new Alert(Alert.AlertType.ERROR,
                    "Bạn không có quyền xóa bản ghi chấm công!\n(Chỉ Admin mới được thực hiện)").showAndWait();
            return;
        }
        if (ccDangChon == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn dữ liệu cần xóa!").showAndWait();
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc muốn xóa bản ghi chấm công này?");
        Optional<ButtonType> rs = alert.showAndWait();
        if (rs.isPresent() && rs.get() == ButtonType.OK) {
            if (chamCongDao.xoaChamCong(ccDangChon.getMaChamCong())) {
                new Alert(Alert.AlertType.INFORMATION, "Xóa thành công!").showAndWait();
                taiDuLieuLenBang();
                lamMoi();
            }
        }
    }

    @FXML
    void lamMoiGiaoDien(ActionEvent event) {
        lamMoi();
    }

    // ══════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════
    private void taiDuLieuLenBang() {
        List<ChamCongModel> list = chamCongDao.layDanhSachChamCong(dpTuNgay.getValue(), dpDenNgay.getValue());

        // Nếu là nhân viên: chỉ hiển thị bản ghi chấm công của chính mình
        if (!UserSession.getInstance().isAdmin()) {
            int maNVHienTai = UserSession.getInstance().getMaNV();
            list = list.stream()
                    .filter(cc -> cc.getMaNV() == maNVHienTai)
                    .collect(java.util.stream.Collectors.toList());
        }

        danhSachCC = FXCollections.observableArrayList(list);
        tvChamCong.setItems(danhSachCC);
    }

    private void lamMoi() {
        ccDangChon = null;
        tvChamCong.getSelectionModel().clearSelection();
        txtMaNV.clear();
        txtTenNV.clear();
        dpNgayChamCong.setValue(null);
        txtGioVao.clear();
        txtGioRa.clear();
        cbTrangThai.getSelectionModel().clearSelection();
        taiDuLieuLenBang();
    }

    private TableCell<ChamCongModel, LocalTime> formatTimeCell() {
        return new TableCell<ChamCongModel, LocalTime>() {
            @Override protected void updateItem(LocalTime item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "--:--" : timeFormatter.format(item));
            }
        };
    }
}