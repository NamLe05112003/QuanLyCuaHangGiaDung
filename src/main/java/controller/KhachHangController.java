package controller;

import dao.KhachHangDao;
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
import model.KhachHangModel;
import util.UserSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class KhachHangController {

    @FXML private TextField txtMaKH;
    @FXML private TextField txtTenKH;
    @FXML private TextField txtSoDienThoai;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDiaChi;
    @FXML private TextField txtDiemTichLuy;
    @FXML private TextField txtNgayDangKy;
    @FXML private TextField txtTimKiem;

    // ★ Inject nút Xóa — chỉ Admin mới thấy
    @FXML private Button btnXoaKhachHang;

    @FXML private TableView<KhachHangModel> tvKhachHang;
    @FXML private TableColumn<KhachHangModel, Integer>       colMaKH;
    @FXML private TableColumn<KhachHangModel, String>        colTenKH;
    @FXML private TableColumn<KhachHangModel, String>        colSDT;
    @FXML private TableColumn<KhachHangModel, String>        colEmail;
    @FXML private TableColumn<KhachHangModel, Integer>       colDiem;
    @FXML private TableColumn<KhachHangModel, LocalDateTime> colNgayDangKy;

    private KhachHangDao khachHangDao = new KhachHangDao();
    private ObservableList<KhachHangModel> danhSachKH;
    private FilteredList<KhachHangModel>   danhSachLoc;
    private KhachHangModel khDangChon;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ══════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        txtMaKH.setEditable(false);
        txtMaKH.setStyle("-fx-background-color: #ecf0f1;");
        txtDiemTichLuy.setEditable(false);
        txtDiemTichLuy.setStyle("-fx-background-color: #ecf0f1; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
        txtNgayDangKy.setEditable(false);
        txtNgayDangKy.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #7f8c8d;");

        // Ràng buộc Tên KH: chỉ chữ và khoảng trắng
        txtTenKH.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\p{L}\\s]*"))
                txtTenKH.setText(newVal.replaceAll("[^\\p{L}\\s]", ""));
        });

        // Ràng buộc SĐT: chỉ số, tối đa 10 ký tự
        txtSoDienThoai.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*"))
                txtSoDienThoai.setText(newVal.replaceAll("[^\\d]", ""));
            if (txtSoDienThoai.getText().length() > 10)
                txtSoDienThoai.setText(txtSoDienThoai.getText().substring(0, 10));
        });

        // Cấu hình cột bảng
        colMaKH    .setCellValueFactory(new PropertyValueFactory<>("maKH"));
        colTenKH   .setCellValueFactory(new PropertyValueFactory<>("tenKH"));
        colSDT     .setCellValueFactory(new PropertyValueFactory<>("soDienThoai"));
        colEmail   .setCellValueFactory(new PropertyValueFactory<>("email"));
        colDiem    .setCellValueFactory(new PropertyValueFactory<>("diemTichLuy"));
        colNgayDangKy.setCellValueFactory(new PropertyValueFactory<>("ngayDangKy"));
        colNgayDangKy.setCellFactory(column -> new TableCell<KhachHangModel, LocalDateTime>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : formatter.format(item));
            }
        });

        taiDuLieuLenBang();
        caiDatTimKiem();

        // Listener click bảng
        tvKhachHang.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                khDangChon = newVal;
                txtMaKH.setText(String.valueOf(khDangChon.getMaKH()));
                txtTenKH.setText(khDangChon.getTenKH());
                txtSoDienThoai.setText(khDangChon.getSoDienThoai());

                String emailHienThi = khDangChon.getEmail();
                if (emailHienThi != null && emailHienThi.endsWith("@gmail.com"))
                    emailHienThi = emailHienThi.replace("@gmail.com", "");
                txtEmail.setText(emailHienThi);

                txtDiaChi.setText(khDangChon.getDiaChi());
                txtDiemTichLuy.setText(String.valueOf(khDangChon.getDiemTichLuy()));
                txtNgayDangKy.setText(khDangChon.getNgayDangKy() != null
                        ? formatter.format(khDangChon.getNgayDangKy()) : "");
            }
        });

        // ★ ÁP DỤNG PHÂN QUYỀN
        apDungPhanQuyen();
    }

    // ══════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    //  - Admin     : toàn quyền (Thêm, Sửa, Xóa, Làm mới)
    //  - Nhân viên : Thêm, Sửa, Làm mới → ẩn nút Xóa
    //    Khi Xóa bị ẩn: HBox hàng 2 chỉ còn Làm mới chiếm toàn bộ chiều rộng
    // ══════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();
        btnXoaKhachHang.setVisible(isAdmin);
        btnXoaKhachHang.setManaged(isAdmin); // không chiếm chỗ khi ẩn
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION
    // ══════════════════════════════════════════════════════

    @FXML
    void themKhachHang(ActionEvent event) {
        if (!kiemTraHopLe()) return;
        KhachHangModel kh = new KhachHangModel();
        kh.setTenKH(txtTenKH.getText().trim());
        kh.setSoDienThoai(txtSoDienThoai.getText().trim());
        kh.setEmail(xuLyEmailTuDong(txtEmail.getText()));
        kh.setDiaChi(txtDiaChi.getText().trim());

        if (khachHangDao.themKhachHang(kh)) {
            thongBaoThanhCong("Thêm khách hàng thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi! Số điện thoại này đã tồn tại trong hệ thống.");
        }
    }

    @FXML
    void suaKhachHang(ActionEvent event) {
        if (khDangChon == null) { thongBaoLoi("Vui lòng chọn khách hàng cần sửa!"); return; }
        if (!kiemTraHopLe()) return;

        khDangChon.setTenKH(txtTenKH.getText().trim());
        khDangChon.setSoDienThoai(txtSoDienThoai.getText().trim());
        khDangChon.setEmail(xuLyEmailTuDong(txtEmail.getText()));
        khDangChon.setDiaChi(txtDiaChi.getText().trim());

        if (khachHangDao.suaKhachHang(khDangChon)) {
            thongBaoThanhCong("Cập nhật thông tin khách hàng thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi! Số điện thoại bị trùng với khách hàng khác.");
        }
    }

    /** Chỉ Admin — bảo vệ lần 2 */
    @FXML
    void xoaKhachHang(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) {
            thongBaoLoi("Bạn không có quyền xóa khách hàng!\n(Chỉ Admin mới được thực hiện thao tác này)");
            return;
        }
        if (khDangChon == null) { thongBaoLoi("Vui lòng chọn khách hàng để xóa!"); return; }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Xóa khách hàng: " + khDangChon.getTenKH() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (khachHangDao.xoaKhachHang(khDangChon.getMaKH())) {
                thongBaoThanhCong("Xóa thành công!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Không thể xóa do khách hàng này đã phát sinh hóa đơn giao dịch!");
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        khDangChon = null;
        tvKhachHang.getSelectionModel().clearSelection();
        txtMaKH.clear();
        txtTenKH.clear();
        txtSoDienThoai.clear();
        txtEmail.clear();
        txtDiaChi.clear();
        txtDiemTichLuy.setText("0");
        txtNgayDangKy.clear();
        txtTimKiem.clear();
    }

    @FXML
    void xemLichSuDiem(ActionEvent event) {
        if (khDangChon == null) {
            thongBaoLoi("Vui lòng chọn 1 khách hàng trên bảng để xem lịch sử điểm!");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LichSuDiem.fxml"));
            Parent root = loader.load();
            LichSuDiemController controller = loader.getController();
            controller.setDuLieu(khDangChon.getMaKH(), khDangChon.getTenKH());

            Stage stage = new Stage();
            stage.setTitle("Lịch sử tích lũy điểm");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            thongBaoLoi("Lỗi mở form lịch sử điểm!");
        }
    }

    // ══════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════
    private void taiDuLieuLenBang() {
        List<KhachHangModel> list = khachHangDao.layDanhSachKhachHang();
        danhSachKH  = FXCollections.observableArrayList(list);
        danhSachLoc = new FilteredList<>(danhSachKH, b -> true);
        tvKhachHang.setItems(danhSachLoc);
    }

    private void caiDatTimKiem() {
        txtTimKiem.textProperty().addListener((obs, oldVal, newVal) ->
                danhSachLoc.setPredicate(kh -> {
                    if (newVal == null || newVal.isEmpty()) return true;
                    String lower = newVal.toLowerCase();
                    if (kh.getTenKH() != null && kh.getTenKH().toLowerCase().contains(lower)) return true;
                    return kh.getSoDienThoai() != null && kh.getSoDienThoai().contains(lower);
                })
        );
    }

    private String xuLyEmailTuDong(String emailInput) {
        if (emailInput == null || emailInput.trim().isEmpty()) return "";
        emailInput = emailInput.trim();
        if (emailInput.endsWith("@gmail.com")) return emailInput;
        else if (emailInput.contains("@")) return emailInput.substring(0, emailInput.indexOf('@')) + "@gmail.com";
        else return emailInput + "@gmail.com";
    }

    private boolean kiemTraHopLe() {
        String ten    = txtTenKH.getText().trim();
        String sdt    = txtSoDienThoai.getText().trim();
        String diaChi = txtDiaChi.getText().trim();

        if (ten.isEmpty() || sdt.isEmpty()) {
            thongBaoLoi("Tên và Số điện thoại là trường bắt buộc, không được để trống!");
            return false;
        }
        if (!ten.matches("^[\\p{L}\\s]+$")) {
            thongBaoLoi("Tên khách hàng không hợp lệ!\nChỉ được phép nhập chữ cái, không bao gồm số hoặc ký tự đặc biệt.");
            return false;
        }
        if (sdt.length() != 10) {
            thongBaoLoi("Số điện thoại không hợp lệ!\nVui lòng nhập đầy đủ 10 chữ số.");
            return false;
        }
        if (!diaChi.isEmpty() && !diaChi.matches("^[\\p{L}\\p{N}\\s,./\\-]*$")) {
            thongBaoLoi("Địa chỉ không hợp lệ!\nKhông được chứa các ký tự đặc biệt lạ.");
            return false;
        }
        return true;
    }

    private void thongBaoLoi(String msg)      { new Alert(Alert.AlertType.ERROR,       msg).showAndWait(); }
    private void thongBaoThanhCong(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
}