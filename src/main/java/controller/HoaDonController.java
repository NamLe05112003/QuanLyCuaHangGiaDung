package controller;

import dao.HoaDonDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.HoaDonModel;
import util.UserSession;

import java.io.IOException;
import java.util.Optional;

public class HoaDonController {

    @FXML private TextField txtTimKiemHD;
    @FXML private TableView<HoaDonModel> tvHoaDon;
    @FXML private TableColumn<HoaDonModel, Integer> colMaHD;
    @FXML private TableColumn<HoaDonModel, String>  colNgayLap;
    @FXML private TableColumn<HoaDonModel, String>  colKhachHang;
    @FXML private TableColumn<HoaDonModel, String>  colNhanVien;
    @FXML private TableColumn<HoaDonModel, Double>  colTongTien;
    @FXML private TableColumn<HoaDonModel, String>  colTrangThai;
    @FXML private TableColumn<HoaDonModel, Void>    colXacNhan;

    // ★ Inject 2 nút chỉ Admin mới được dùng (đã thêm fx:id trong FXML)
    @FXML private Button btnHuyHoaDon;
    @FXML private Button btnXoaHoaDon;

    private HoaDonDao hoaDonDao = new HoaDonDao();
    private ObservableList<HoaDonModel> danhSachHD;
    private FilteredList<HoaDonModel>   danhSachLoc;

    // ══════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        colMaHD     .setCellValueFactory(new PropertyValueFactory<>("maHD"));
        colNgayLap  .setCellValueFactory(new PropertyValueFactory<>("ngayLap"));
        colKhachHang.setCellValueFactory(new PropertyValueFactory<>("tenKH"));
        colNhanVien .setCellValueFactory(new PropertyValueFactory<>("tenNV"));
        colTongTien .setCellValueFactory(new PropertyValueFactory<>("tongThanhToan"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        // Định dạng cột Tổng Tiền
        colTongTien.setCellFactory(c -> new TableCell<HoaDonModel, Double>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format("%,.0f đ", item));
            }
        });

        // Định dạng cột Trạng Thái (màu sắc)
        colTrangThai.setCellFactory(c -> new TableCell<HoaDonModel, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    if      (item.equals("Đang xử lý")) setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    else if (item.equals("Đã hủy"))     setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    else                                 setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                }
            }
        });

        // Cột dấu tích xác nhận thanh toán
        colXacNhan.setCellFactory(c -> new TableCell<HoaDonModel, Void>() {
            private final CheckBox checkBox = new CheckBox();
            {
                checkBox.setStyle("-fx-cursor: hand;");
                checkBox.setOnAction(e -> {
                    HoaDonModel hd = getTableView().getItems().get(getIndex());
                    if ("Hoàn thành".equals(hd.getTrangThai())) {
                        checkBox.setSelected(true);
                        return;
                    }
                    if ("Đã hủy".equals(hd.getTrangThai())) {
                        checkBox.setSelected(false);
                        new Alert(Alert.AlertType.ERROR, "Hóa đơn đã bị hủy, không thể xác nhận thanh toán!").showAndWait();
                        return;
                    }
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setHeaderText("Xác nhận thanh toán hóa đơn #" + hd.getMaHD() + "?");
                    confirm.setContentText("Hóa đơn sẽ chuyển sang trạng thái 'Hoàn thành'.");
                    Optional<ButtonType> rs = confirm.showAndWait();
                    if (rs.isPresent() && rs.get() == ButtonType.OK) {
                        if (hoaDonDao.xacNhanThanhToan(hd.getMaHD())) {
                            taiDanhSach();
                        }
                    } else {
                        checkBox.setSelected(false);
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                HoaDonModel hd = getTableView().getItems().get(getIndex());
                checkBox.setSelected("Hoàn thành".equals(hd.getTrangThai()));
                checkBox.setDisable("Đã hủy".equals(hd.getTrangThai()));
                setStyle("-fx-alignment: center;");
                setGraphic(checkBox);
            }
        });

        taiDanhSach();

        // Tìm kiếm realtime
        txtTimKiemHD.textProperty().addListener((obs, old, newVal) ->
                danhSachLoc.setPredicate(hd -> {
                    if (newVal == null || newVal.isEmpty()) return true;
                    String lower = newVal.toLowerCase();
                    return String.valueOf(hd.getMaHD()).contains(lower)
                            || hd.getTenKH().toLowerCase().contains(lower);
                })
        );

        // ★ ÁP DỤNG PHÂN QUYỀN sau khi UI đã sẵn sàng
        apDungPhanQuyen();
    }

    // ══════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    //  - Admin      : toàn quyền (tất cả nút)
    //  - Nhân viên  : chỉ Tạo mới, Xem chi tiết, Xác nhận thanh toán
    //                 → Ẩn nút SỬA, HỦY, XÓA
    // ══════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        // setManaged(false) giúp nút không chiếm chỗ khi bị ẩn

        btnHuyHoaDon.setVisible(isAdmin);
        btnHuyHoaDon.setManaged(isAdmin);

        btnXoaHoaDon.setVisible(isAdmin);
        btnXoaHoaDon.setManaged(isAdmin);
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION – Nhân viên được phép
    // ══════════════════════════════════════════════════════
    @FXML
    void moPopupLapHoaDon(ActionEvent event) {
        moFormCon(null, false);
    }

    @FXML
    void xemChiTietHoaDon(ActionEvent event) {
        HoaDonModel chon = tvHoaDon.getSelectionModel().getSelectedItem();
        if (chon == null) { new Alert(Alert.AlertType.WARNING, "Vui lòng chọn 1 hóa đơn!").showAndWait(); return; }
        moFormCon(chon, false);
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION – Chỉ Admin (có bảo vệ lần 2)
//  (Nhân viên được Sửa nhưng không được Hủy/Xóa)
    // ══════════════════════════════════════════════════════
    @FXML
    void suaHoaDon(ActionEvent event) {
        HoaDonModel chon = tvHoaDon.getSelectionModel().getSelectedItem();
        if (chon == null) { new Alert(Alert.AlertType.WARNING, "Vui lòng chọn 1 hóa đơn để sửa!").showAndWait(); return; }
        if ("Đã hủy"    .equals(chon.getTrangThai())) { new Alert(Alert.AlertType.ERROR, "Hóa đơn đã bị hủy không thể sửa!").showAndWait(); return; }
        if ("Hoàn thành".equals(chon.getTrangThai())) { new Alert(Alert.AlertType.ERROR, "Hóa đơn đã thanh toán không thể sửa!").showAndWait(); return; }
        moFormCon(chon, true);
    }

    @FXML
    void huyHoaDon(ActionEvent event) {
        if (!kiemTraQuyen()) return; // bảo vệ lần 2

        HoaDonModel chon = tvHoaDon.getSelectionModel().getSelectedItem();
        if (chon == null) { new Alert(Alert.AlertType.WARNING, "Vui lòng chọn 1 hóa đơn!").showAndWait(); return; }
        if ("Đã hủy".equals(chon.getTrangThai())) { new Alert(Alert.AlertType.ERROR, "Hóa đơn này đã hủy từ trước!").showAndWait(); return; }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Xác nhận HỦY hóa đơn #" + chon.getMaHD() + "?");
        alert.setContentText("Hệ thống sẽ hoàn lại số lượng tồn kho và hoàn điểm cho khách hàng (nếu có).");
        Optional<ButtonType> rs = alert.showAndWait();
        if (rs.isPresent() && rs.get() == ButtonType.OK) {
            if (hoaDonDao.huyHoaDon(chon)) {
                new Alert(Alert.AlertType.INFORMATION, "Đã hủy hóa đơn thành công!").showAndWait();
                taiDanhSach();
            }
        }
    }

    @FXML
    void xoaHoaDon(ActionEvent event) {
        if (!kiemTraQuyen()) return; // bảo vệ lần 2

        HoaDonModel chon = tvHoaDon.getSelectionModel().getSelectedItem();
        if (chon == null) { new Alert(Alert.AlertType.WARNING, "Vui lòng chọn 1 hóa đơn để xóa!").showAndWait(); return; }

        if (!"Đã hủy".equals(chon.getTrangThai())) {
            new Alert(Alert.AlertType.ERROR,
                    "Lỗi bảo mật dữ liệu!\nBạn chỉ có thể xóa vĩnh viễn những hóa đơn có trạng thái 'Đã hủy'.\n"
                            + "Vui lòng bấm HỦY hóa đơn trước để hệ thống hoàn lại tồn kho và điểm cho khách!")
                    .showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Xác nhận XÓA VĨNH VIỄN hóa đơn #" + chon.getMaHD() + "?");
        alert.setContentText("Hành động này sẽ xóa sạch dữ liệu hóa đơn và không thể khôi phục. Bạn có chắc chắn?");
        Optional<ButtonType> rs = alert.showAndWait();
        if (rs.isPresent() && rs.get() == ButtonType.OK) {
            if (hoaDonDao.xoaHoaDonVinhVien(chon.getMaHD())) {
                new Alert(Alert.AlertType.INFORMATION, "Đã xóa vĩnh viễn hóa đơn thành công!").showAndWait();
                taiDanhSach();
            } else {
                new Alert(Alert.AlertType.ERROR, "Có lỗi xảy ra khi xóa dữ liệu!").showAndWait();
            }
        }
    }

    // ══════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════
    private void taiDanhSach() {
        danhSachHD  = FXCollections.observableArrayList(hoaDonDao.layDanhSachHoaDon());
        danhSachLoc = new FilteredList<>(danhSachHD, b -> true);
        tvHoaDon.setItems(danhSachLoc);
    }

    /**
     * Bảo vệ lần 2: chặn ngay tại action nếu không phải Admin.
     * Dù nút đã bị ẩn, đây là tầng bảo vệ dự phòng.
     */
    private boolean kiemTraQuyen() {
        if (!UserSession.getInstance().isAdmin()) {
            new Alert(Alert.AlertType.ERROR,
                    "Bạn không có quyền thực hiện thao tác này!\n(Chỉ Admin mới được Sửa / Hủy / Xóa hóa đơn)")
                    .showAndWait();
            return false;
        }
        return true;
    }

    private void moFormCon(HoaDonModel hd, boolean isEditMode) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LapHoaDon.fxml"));
            Parent root = loader.load();
            LapHoaDonController popup = loader.getController();

            if (hd != null) {
                if (isEditMode) popup.setCheDoSua(hd);
                else            popup.setCheDoXemChiTiet(hd);
            }

            Stage stage = new Stage();
            stage.setTitle(hd == null ? "Lập Hóa Đơn Bán Hàng"
                    : (isEditMode ? "Sửa Hóa Đơn #" + hd.getMaHD()
                    : "Chi Tiết Hóa Đơn #" + hd.getMaHD()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            taiDanhSach();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}