package controller;

import dao.NhaCungCapDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.NhaCungCapModel;
import util.UserSession;

import java.util.List;
import java.util.Optional;

public class NhaCungCapController {

    @FXML private TextField txtMaNCC;
    @FXML private TextField txtTenNCC;
    @FXML private TextField txtSoDienThoai;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDiaChi;
    @FXML private TextField txtNguoiLienHe;
    @FXML private ComboBox<String> cbTrangThai;

    @FXML private TableView<NhaCungCapModel> tvNhaCungCap;
    @FXML private TableColumn<NhaCungCapModel, Integer> colMaNCC;
    @FXML private TableColumn<NhaCungCapModel, String> colTenNCC;
    @FXML private TableColumn<NhaCungCapModel, String> colSDT;
    @FXML private TableColumn<NhaCungCapModel, String> colEmail;
    @FXML private TableColumn<NhaCungCapModel, String> colNguoiLienHe;
    @FXML private TableColumn<NhaCungCapModel, String> colTrangThai;

    @FXML private Button btnThemMoi;
    @FXML private Button btnCapNhat;
    @FXML private Button btnXoa;
    @FXML private Button btnLamMoi;

    private NhaCungCapDao nccDao = new NhaCungCapDao();
    private ObservableList<NhaCungCapModel> danhSachNCC;
    private NhaCungCapModel nccDangChon;

    @FXML
    public void initialize() {
        // Cấu hình giao diện
        txtMaNCC.setEditable(false);
        txtMaNCC.setStyle("-fx-background-color: #ecf0f1;");
        cbTrangThai.getItems().addAll("Đang hợp tác", "Ngừng hợp tác");

        // ==========================================
        // RÀNG BUỘC Ô NHẬP LÚC GÕ
        // ==========================================

        // Tên NCC: Chỉ cho phép gõ chữ cái và khoảng trắng (không số, không ký tự đặc biệt)
        txtTenNCC.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\p{L}\\s]*")) {
                txtTenNCC.setText(newVal.replaceAll("[^\\p{L}\\s]", ""));
            }
        });

        // Người liên hệ: Chỉ cho phép gõ chữ cái và khoảng trắng
        txtNguoiLienHe.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\p{L}\\s]*")) {
                txtNguoiLienHe.setText(newVal.replaceAll("[^\\p{L}\\s]", ""));
            }
        });

        // Số điện thoại: Chỉ nhập số và tối đa 10 số
        txtSoDienThoai.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtSoDienThoai.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (txtSoDienThoai.getText().length() > 10) {
                txtSoDienThoai.setText(txtSoDienThoai.getText().substring(0, 10));
            }
        });

        // Đổ dữ liệu vào các cột
        colMaNCC.setCellValueFactory(new PropertyValueFactory<>("maNCC"));
        colTenNCC.setCellValueFactory(new PropertyValueFactory<>("tenNCC"));
        colSDT.setCellValueFactory(new PropertyValueFactory<>("soDienThoai"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colNguoiLienHe.setCellValueFactory(new PropertyValueFactory<>("nguoiLienHe"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        taiDuLieuLenBang();
        apDungPhanQuyen();

        // Xử lý khi click vào 1 dòng trên bảng
        tvNhaCungCap.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                nccDangChon = newSelection;
                txtMaNCC.setText(String.valueOf(nccDangChon.getMaNCC()));
                txtTenNCC.setText(nccDangChon.getTenNCC());
                txtSoDienThoai.setText(nccDangChon.getSoDienThoai());

                // Rút gọn @gmail.com khi hiển thị lên form
                String emailHienThi = nccDangChon.getEmail();
                if(emailHienThi != null && emailHienThi.endsWith("@gmail.com")) {
                    emailHienThi = emailHienThi.replace("@gmail.com", "");
                }
                txtEmail.setText(emailHienThi);

                txtDiaChi.setText(nccDangChon.getDiaChi());
                txtNguoiLienHe.setText(nccDangChon.getNguoiLienHe());
                cbTrangThai.setValue(nccDangChon.getTrangThai());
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
            txtTenNCC.setEditable(false);
            txtTenNCC.setStyle("-fx-background-color: #ecf0f1;");
            txtSoDienThoai.setEditable(false);
            txtSoDienThoai.setStyle("-fx-background-color: #ecf0f1;");
            txtEmail.setEditable(false);
            txtEmail.setStyle("-fx-background-color: #ecf0f1;");
            txtDiaChi.setEditable(false);
            txtDiaChi.setStyle("-fx-background-color: #ecf0f1;");
            txtNguoiLienHe.setEditable(false);
            txtNguoiLienHe.setStyle("-fx-background-color: #ecf0f1;");
            cbTrangThai.setDisable(true);

            // Căn nút Làm mới ra giữa: chiếm full 2 cột, hàng 0
            javafx.scene.layout.GridPane.setColumnIndex(btnLamMoi, 0);
            javafx.scene.layout.GridPane.setRowIndex(btnLamMoi, 0);
            javafx.scene.layout.GridPane.setColumnSpan(btnLamMoi, 2);
        }
    }

    private boolean kiemTraQuyen() {
        if (!UserSession.getInstance().isAdmin()) {
            thongBaoLoi("Bạn không có quyền thực hiện thao tác này!\n(Chỉ Admin mới được quản lý nhà cung cấp)");
            return false;
        }
        return true;
    }

    private void taiDuLieuLenBang() {
        List<NhaCungCapModel> list = nccDao.layDanhSachNhaCungCap();
        danhSachNCC = FXCollections.observableArrayList(list);
        tvNhaCungCap.setItems(danhSachNCC);
    }

    // ==========================================
    // HÀM XỬ LÝ TỰ ĐỘNG THÊM @GMAIL.COM
    // ==========================================
    private String xuLyEmailTuDong(String emailInput) {
        if (emailInput == null || emailInput.trim().isEmpty()) {
            return "";
        }
        emailInput = emailInput.trim();
        if (emailInput.endsWith("@gmail.com")) {
            return emailInput;
        } else if (emailInput.contains("@")) {
            return emailInput.substring(0, emailInput.indexOf('@')) + "@gmail.com";
        } else {
            return emailInput + "@gmail.com";
        }
    }

    @FXML
    void themNhaCungCap(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (!kiemTraHopLe()) return;

        NhaCungCapModel ncc = new NhaCungCapModel();
        ncc.setTenNCC(txtTenNCC.getText().trim());
        ncc.setSoDienThoai(txtSoDienThoai.getText().trim());
        ncc.setEmail(xuLyEmailTuDong(txtEmail.getText())); // Tự động gắn đuôi gmail
        ncc.setDiaChi(txtDiaChi.getText().trim());
        ncc.setNguoiLienHe(txtNguoiLienHe.getText().trim());
        ncc.setTrangThai(cbTrangThai.getValue());

        if (nccDao.themNhaCungCap(ncc)) {
            thongBaoThanhCong("Thêm Nhà cung cấp thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi khi thêm vào cơ sở dữ liệu!");
        }
    }

    @FXML
    void suaNhaCungCap(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (nccDangChon == null) {
            thongBaoLoi("Vui lòng chọn một nhà cung cấp trên bảng để sửa!");
            return;
        }
        if (!kiemTraHopLe()) return;

        nccDangChon.setTenNCC(txtTenNCC.getText().trim());
        nccDangChon.setSoDienThoai(txtSoDienThoai.getText().trim());
        nccDangChon.setEmail(xuLyEmailTuDong(txtEmail.getText())); // Tự động gắn đuôi gmail
        nccDangChon.setDiaChi(txtDiaChi.getText().trim());
        nccDangChon.setNguoiLienHe(txtNguoiLienHe.getText().trim());
        nccDangChon.setTrangThai(cbTrangThai.getValue());

        if (nccDao.suaNhaCungCap(nccDangChon)) {
            thongBaoThanhCong("Cập nhật thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi cập nhật CSDL!");
        }
    }

    @FXML
    void xoaNhaCungCap(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (nccDangChon == null) {
            thongBaoLoi("Vui lòng chọn nhà cung cấp để xóa!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("Bạn có chắc muốn xóa: " + nccDangChon.getTenNCC() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (nccDao.xoaNhaCungCap(nccDangChon.getMaNCC())) {
                thongBaoThanhCong("Xóa thành công!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Không thể xóa vì nhà cung cấp này có thể đang tồn tại trong phiếu nhập kho!");
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        nccDangChon = null;
        tvNhaCungCap.getSelectionModel().clearSelection();
        txtMaNCC.clear();
        txtTenNCC.clear();
        txtSoDienThoai.clear();
        txtEmail.clear();
        txtDiaChi.clear();
        txtNguoiLienHe.clear();
        cbTrangThai.getSelectionModel().clearSelection();
    }

    // ==========================================
    // KIỂM TRA ĐIỀU KIỆN TRƯỚC KHI LƯU
    // ==========================================
    private boolean kiemTraHopLe() {
        String tenNCC = txtTenNCC.getText().trim();
        String sdt = txtSoDienThoai.getText().trim();
        String nguoiLienHe = txtNguoiLienHe.getText().trim();

        if (tenNCC.isEmpty() || sdt.isEmpty() || cbTrangThai.getValue() == null) {
            thongBaoLoi("Vui lòng nhập đầy đủ: Tên NCC, Số điện thoại và Trạng thái!");
            return false;
        }

        // Tên NCC: Bắt buộc là chữ
        if (!tenNCC.matches("^[\\p{L}\\s]+$")) {
            thongBaoLoi("Tên Nhà cung cấp không hợp lệ!\nChỉ được phép nhập chữ cái, không bao gồm số hoặc ký tự đặc biệt.");
            return false;
        }

        // SĐT: Bắt buộc đủ 10 số
        if (sdt.length() != 10) {
            thongBaoLoi("Số điện thoại không hợp lệ!\nVui lòng nhập đầy đủ 10 chữ số.");
            return false;
        }

        // Người liên hệ: Nếu nhập thì phải là chữ
        if (!nguoiLienHe.isEmpty() && !nguoiLienHe.matches("^[\\p{L}\\s]+$")) {
            thongBaoLoi("Người liên hệ không hợp lệ!\nChỉ được phép nhập chữ cái.");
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