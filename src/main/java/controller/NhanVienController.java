package controller;

import dao.NhanVienDao;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import model.NhanVienModel;

import java.io.ByteArrayInputStream;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class NhanVienController {

    @FXML private TextField        txtMaNV;
    @FXML private TextField        txtTenNV;
    @FXML private TextField        txtSoDienThoai;
    @FXML private TextField        txtEmail;
    @FXML private TextField        txtDiaChi;
    @FXML private DatePicker       dpNgayVaoLam;
    @FXML private ComboBox<String> cbTrangThai;
    @FXML private TextField        txtTimKiem;

    @FXML private TableView<NhanVienModel>            tvNhanVien;
    @FXML private TableColumn<NhanVienModel, Integer> colMaNV;
    @FXML private TableColumn<NhanVienModel, String>  colTenNV;
    @FXML private TableColumn<NhanVienModel, String>  colSDT;
    @FXML private TableColumn<NhanVienModel, String>  colEmail;
    @FXML private TableColumn<NhanVienModel, String>  colDiaChi;
    @FXML private TableColumn<NhanVienModel, Date>    colNgayVaoLam;
    @FXML private TableColumn<NhanVienModel, String>  colTrangThai;

    @FXML private ImageView imgKhuonMat;
    @FXML private Label     lblTrangThaiKhuonMat;
    @FXML private Label     lblNoFace;

    private final NhanVienDao nhanVienDao = new NhanVienDao();
    private ObservableList<NhanVienModel> danhSachNV;
    private FilteredList<NhanVienModel>  danhSachLoc;
    private NhanVienModel nvDangChon;

    @FXML
    public void initialize() {
        txtMaNV.setEditable(false);
        txtMaNV.setStyle("-fx-background-color: #ecf0f1;");
        cbTrangThai.getItems().addAll("Đang làm việc", "Đã nghỉ việc", "Đang nghỉ phép");
        dpNgayVaoLam.setValue(LocalDate.now());

        txtTenNV.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("[\\p{L}\\s]*"))
                txtTenNV.setText(n.replaceAll("[^\\p{L}\\s]", ""));
        });

        txtSoDienThoai.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*")) txtSoDienThoai.setText(n.replaceAll("[^\\d]", ""));
            if (txtSoDienThoai.getText().length() > 10)
                txtSoDienThoai.setText(txtSoDienThoai.getText().substring(0, 10));
        });

        colMaNV.setCellValueFactory(new PropertyValueFactory<>("maNV"));
        colTenNV.setCellValueFactory(new PropertyValueFactory<>("tenNV"));
        colSDT.setCellValueFactory(new PropertyValueFactory<>("soDienThoai"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDiaChi.setCellValueFactory(new PropertyValueFactory<>("diaChi"));
        colNgayVaoLam.setCellValueFactory(new PropertyValueFactory<>("ngayVaoLam"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        colNgayVaoLam.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : sdf.format(item));
            }
        });

        taiDuLieuLenBang();
        caiDatTimKiem();

        tvNhanVien.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                nvDangChon = newVal;
                txtMaNV.setText(String.valueOf(nvDangChon.getMaNV()));
                txtTenNV.setText(nvDangChon.getTenNV());
                txtSoDienThoai.setText(nvDangChon.getSoDienThoai());

                String email = nvDangChon.getEmail();
                if (email != null && email.endsWith("@gmail.com"))
                    email = email.replace("@gmail.com", "");
                txtEmail.setText(email);

                txtDiaChi.setText(nvDangChon.getDiaChi());
                cbTrangThai.setValue(nvDangChon.getTrangThai());
                dpNgayVaoLam.setValue(nvDangChon.getNgayVaoLam() != null
                        ? nvDangChon.getNgayVaoLam().toLocalDate() : null);

                hienThiKhuonMat(nvDangChon);
            }
        });
    }

    // =========================================================
    // HIỂN THỊ PREVIEW ẢNH KHUÔN MẶT
    // =========================================================
    private void hienThiKhuonMat(NhanVienModel nv) {
        boolean coAnh = nv.getAnhKhuonMat() != null && nv.getAnhKhuonMat().length > 0;

        if (coAnh) {
            try {
                imgKhuonMat.setImage(new Image(new ByteArrayInputStream(nv.getAnhKhuonMat())));
            } catch (Exception e) {
                imgKhuonMat.setImage(null);
            }
            if (lblNoFace != null) lblNoFace.setVisible(false);
            if (lblTrangThaiKhuonMat != null) {
                lblTrangThaiKhuonMat.setText("✅ Đã đăng ký (chamcong.py)");
                lblTrangThaiKhuonMat.setTextFill(Color.web("#27ae60"));
            }
        } else {
            imgKhuonMat.setImage(null);
            if (lblNoFace != null) lblNoFace.setVisible(true);
            if (lblTrangThaiKhuonMat != null) {
                lblTrangThaiKhuonMat.setText("⚠ Chưa đăng ký");
                lblTrangThaiKhuonMat.setTextFill(Color.web("#e67e22"));
            }
        }
    }

    // =========================================================
    // XÓA DỮ LIỆU KHUÔN MẶT
    // =========================================================
    @FXML
    void xoaKhuonMat(ActionEvent event) {
        if (nvDangChon == null) {
            thongBaoLoi("Vui lòng chọn nhân viên để xóa khuôn mặt!");
            return;
        }
        if (nvDangChon.getAnhKhuonMat() == null || nvDangChon.getAnhKhuonMat().length == 0) {
            thongBaoLoi("Nhân viên này chưa có dữ liệu khuôn mặt!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa khuôn mặt");
        alert.setHeaderText("Xóa khuôn mặt của: " + nvDangChon.getTenNV() + "?");
        alert.setContentText("Nhân viên sẽ không thể chấm công bằng khuôn mặt cho đến khi đăng ký lại qua chamcong.py.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (nhanVienDao.xoaDuLieuKhuonMat(nvDangChon.getMaNV())) {
                nvDangChon.setAnhKhuonMat(null);
                nvDangChon.setDuLieuKhuonMat(null);
                hienThiKhuonMat(nvDangChon);
                taiDuLieuLenBang();
                thongBaoThanhCong("Đã xóa dữ liệu khuôn mặt!\nĐăng ký lại bằng chamcong.py.");
            } else {
                thongBaoLoi("Lỗi khi xóa dữ liệu khuôn mặt!");
            }
        }
    }

    // =========================================================
    // THÊM / SỬA / XÓA NHÂN VIÊN
    // =========================================================
    @FXML
    void themNhanVien(ActionEvent event) {
        if (!kiemTraHopLe()) return;

        NhanVienModel nv = new NhanVienModel();
        nv.setTenNV(txtTenNV.getText().trim());
        nv.setSoDienThoai(txtSoDienThoai.getText().trim());
        nv.setEmail(xuLyEmailTuDong(txtEmail.getText()));
        nv.setDiaChi(txtDiaChi.getText().trim());
        nv.setNgayVaoLam(Date.valueOf(dpNgayVaoLam.getValue()));
        nv.setTrangThai(cbTrangThai.getValue());

        if (nhanVienDao.themNhanVien(nv)) {
            thongBaoThanhCong("Thêm nhân viên thành công!\nĐăng ký khuôn mặt bằng chamcong.py.");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi! Số điện thoại có thể đã tồn tại trong hệ thống.");
        }
    }

    @FXML
    void suaNhanVien(ActionEvent event) {
        if (nvDangChon == null) {
            thongBaoLoi("Vui lòng chọn nhân viên để cập nhật!");
            return;
        }
        if (!kiemTraHopLe()) return;

        nvDangChon.setTenNV(txtTenNV.getText().trim());
        nvDangChon.setSoDienThoai(txtSoDienThoai.getText().trim());
        nvDangChon.setEmail(xuLyEmailTuDong(txtEmail.getText()));
        nvDangChon.setDiaChi(txtDiaChi.getText().trim());
        nvDangChon.setNgayVaoLam(Date.valueOf(dpNgayVaoLam.getValue()));
        nvDangChon.setTrangThai(cbTrangThai.getValue());

        if (nhanVienDao.suaNhanVien(nvDangChon)) {
            thongBaoThanhCong("Cập nhật thông tin nhân viên thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi cập nhật! Số điện thoại có thể bị trùng.");
        }
    }

    @FXML
    void xoaNhanVien(ActionEvent event) {
        if (nvDangChon == null) {
            thongBaoLoi("Vui lòng chọn nhân viên để xóa!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa nhân viên: " + nvDangChon.getTenNV() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (nhanVienDao.xoaNhanVien(nvDangChon.getMaNV())) {
                thongBaoThanhCong("Đã xóa nhân viên!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Không thể xóa. Nhân viên đang có dữ liệu tài khoản/hóa đơn!");
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        nvDangChon = null;
        tvNhanVien.getSelectionModel().clearSelection();
        txtMaNV.clear();
        txtTenNV.clear();
        txtSoDienThoai.clear();
        txtEmail.clear();
        txtDiaChi.clear();
        dpNgayVaoLam.setValue(LocalDate.now());
        cbTrangThai.getSelectionModel().clearSelection();
        txtTimKiem.clear();
        imgKhuonMat.setImage(null);
        if (lblNoFace != null) lblNoFace.setVisible(true);
        if (lblTrangThaiKhuonMat != null) {
            lblTrangThaiKhuonMat.setText("Chưa đăng ký");
            lblTrangThaiKhuonMat.setTextFill(Color.web("#7f8c8d"));
        }
    }

    // =========================================================
    // HỖ TRỢ
    // =========================================================
    private void taiDuLieuLenBang() {
        List<NhanVienModel> list = nhanVienDao.layDanhSachNhanVien();
        danhSachNV  = FXCollections.observableArrayList(list);
        danhSachLoc = new FilteredList<>(danhSachNV, b -> true);
        tvNhanVien.setItems(danhSachLoc);
    }

    private void caiDatTimKiem() {
        txtTimKiem.textProperty().addListener((obs, o, keyword) ->
                danhSachLoc.setPredicate(nv -> {
                    if (keyword == null || keyword.isEmpty()) return true;
                    String kw = keyword.toLowerCase();
                    return (nv.getTenNV()       != null && nv.getTenNV().toLowerCase().contains(kw))
                            || (nv.getSoDienThoai() != null && nv.getSoDienThoai().contains(kw))
                            || String.valueOf(nv.getMaNV()).contains(kw);
                })
        );
    }

    private String xuLyEmailTuDong(String input) {
        if (input == null || input.trim().isEmpty()) return "";
        input = input.trim();
        if (input.endsWith("@gmail.com")) return input;
        if (input.contains("@")) return input.substring(0, input.indexOf('@')) + "@gmail.com";
        return input + "@gmail.com";
    }

    private boolean kiemTraHopLe() {
        String ten    = txtTenNV.getText().trim();
        String sdt    = txtSoDienThoai.getText().trim();
        String diaChi = txtDiaChi.getText().trim();

        if (ten.isEmpty() || sdt.isEmpty()
                || dpNgayVaoLam.getValue() == null
                || cbTrangThai.getValue() == null) {
            thongBaoLoi("Vui lòng nhập đầy đủ Tên, SĐT, Ngày vào làm và Trạng thái!");
            return false;
        }
        if (!ten.matches("^[\\p{L}\\s]+$")) {
            thongBaoLoi("Tên nhân viên không hợp lệ!\nChỉ được phép nhập chữ cái.");
            return false;
        }
        if (sdt.length() != 10) {
            thongBaoLoi("Số điện thoại phải đủ 10 chữ số!");
            return false;
        }
        if (!diaChi.isEmpty() && !diaChi.matches("^[\\p{L}\\p{N}\\s,./\\-]*$")) {
            thongBaoLoi("Địa chỉ không được chứa ký tự đặc biệt!");
            return false;
        }
        return true;
    }

    private void thongBaoLoi(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Lỗi");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void thongBaoThanhCong(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Thành công");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}