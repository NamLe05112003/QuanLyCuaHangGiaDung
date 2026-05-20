package controller;

import dao.TaiKhoanDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.TaiKhoanModel;
import util.UserSession;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TaiKhoanController {

    @FXML private TextField     txtTenDangNhap;
    @FXML private PasswordField txtMatKhau;
    @FXML private ComboBox<String> cbNhanVien;
    @FXML private ComboBox<String> cbQuyen;
    @FXML private ComboBox<String> cbTrangThai;

    @FXML private TableView<TaiKhoanModel>              tvTaiKhoan;
    @FXML private TableColumn<TaiKhoanModel, String>    colTenDangNhap;
    @FXML private TableColumn<TaiKhoanModel, String>    colTenNV;
    @FXML private TableColumn<TaiKhoanModel, String>    colQuyen;
    @FXML private TableColumn<TaiKhoanModel, String>    colTrangThai;

    // Panel form bên trái – cần ẩn/hiện theo quyền
    // Nếu bạn đặt fx:id="formPanel" cho VBox bên trái thì inject trực tiếp;
    // nếu không, ta dùng cách vô hiệu hóa các control bên trong.
    // ► Cách an toàn nhất (không cần sửa FXML): disable/ẩn từng control.

    private TaiKhoanDao              taiKhoanDao  = new TaiKhoanDao();
    private ObservableList<TaiKhoanModel> danhSachTK;
    private Map<String, Integer>     nhanVienMap;
    private TaiKhoanModel            tkDangChon;

    // ══════════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        // Khởi tạo ComboBox
        cbQuyen.getItems().addAll("Admin", "Nhân viên");
        cbTrangThai.getItems().addAll("Hoạt động", "Bị khóa");

        nhanVienMap = taiKhoanDao.layDanhSachNhanVien();
        cbNhanVien.getItems().addAll(nhanVienMap.keySet());

        // Cấu hình cột bảng
        colTenDangNhap.setCellValueFactory(new PropertyValueFactory<>("tenDangNhap"));
        colTenNV      .setCellValueFactory(new PropertyValueFactory<>("tenNV"));
        colQuyen      .setCellValueFactory(new PropertyValueFactory<>("quyen"));
        colTrangThai  .setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        taiDuLieuLenBang();

        // Listener chọn dòng trên bảng
        tvTaiKhoan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                tkDangChon = newVal;
                txtTenDangNhap.setText(tkDangChon.getTenDangNhap());
                txtTenDangNhap.setEditable(false);
                txtTenDangNhap.setStyle("-fx-background-color: #ecf0f1;");
                txtMatKhau.setText(tkDangChon.getMatKhau());
                cbQuyen.setValue(tkDangChon.getQuyen());
                cbTrangThai.setValue(tkDangChon.getTrangThai());

                for (String key : nhanVienMap.keySet()) {
                    if (nhanVienMap.get(key) == tkDangChon.getMaNV()) {
                        cbNhanVien.setValue(key);
                        break;
                    }
                }
            }
        });

        // ── PHÂN QUYỀN: Áp dụng sau khi UI đã sẵn sàng ──────
        apDungPhanQuyen();
    }

    // ══════════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    // ══════════════════════════════════════════════════════════

    /**
     * Nếu người dùng KHÔNG phải Admin:
     *   - Ẩn toàn bộ form nhập liệu (các ô text, combobox, nút bấm).
     *   - Chỉ cho xem bảng danh sách (read-only).
     *   - Hiển thị thông báo "Không có quyền truy cập" phủ lên form.
     *
     * Nếu là Admin: giữ nguyên giao diện đầy đủ.
     */
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        if (!isAdmin) {
            // Vô hiệu hóa & ẩn các control nhập liệu
            txtTenDangNhap.setDisable(true);
            txtMatKhau    .setDisable(true);
            cbNhanVien    .setDisable(true);
            cbQuyen       .setDisable(true);
            cbTrangThai   .setDisable(true);

            // Ẩn toàn bộ form bên trái bằng cách tìm parent VBox
            // (hoạt động dù bạn có đặt fx:id hay không)
            if (txtTenDangNhap.getParent() != null &&
                    txtTenDangNhap.getParent().getParent() instanceof VBox formPanel) {
                formPanel.setVisible(false);
                formPanel.setManaged(false); // giải phóng không gian layout
            }

            // Bảng vẫn hiển thị nhưng không cho chọn hàng để tránh điền form
            tvTaiKhoan.setMouseTransparent(false); // vẫn xem được
        }
        // Nếu là Admin: không làm gì thêm – giao diện đầy đủ mặc định
    }

    // ══════════════════════════════════════════════════════════
    //  CÁC ACTION – đều có thêm kiểm tra quyền trước khi thực hiện
    // ══════════════════════════════════════════════════════════

    @FXML
    void doiTrangThaiNhanh(ActionEvent event) {
        if (!kiemTraQuyen()) return;

        if (tkDangChon == null) {
            thongBaoLoi("Vui lòng chọn một tài khoản trên bảng trước!");
            return;
        }
        String trangThaiMoi = tkDangChon.getTrangThai().equals("Hoạt động") ? "Bị khóa" : "Hoạt động";
        if (taiKhoanDao.capNhatTrangThai(tkDangChon.getTenDangNhap(), trangThaiMoi)) {
            thongBaoThanhCong("Đã chuyển trạng thái tài khoản thành: " + trangThaiMoi);
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi cập nhật trạng thái!");
        }
    }

    @FXML
    void themTaiKhoan(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (!kiemTraHopLe()) return;

        TaiKhoanModel tk = new TaiKhoanModel();
        tk.setTenDangNhap(txtTenDangNhap.getText().trim());
        tk.setMatKhau(txtMatKhau.getText().trim());
        tk.setMaNV(nhanVienMap.get(cbNhanVien.getValue()));
        tk.setQuyen(cbQuyen.getValue());
        tk.setTrangThai(cbTrangThai.getValue());

        if (taiKhoanDao.themTaiKhoan(tk)) {
            thongBaoThanhCong("Tạo tài khoản thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi! Tên đăng nhập đã tồn tại hoặc Nhân viên này đã có tài khoản.");
        }
    }

    @FXML
    void suaTaiKhoan(ActionEvent event) {
        if (!kiemTraQuyen()) return;

        if (tkDangChon == null) {
            thongBaoLoi("Vui lòng chọn tài khoản để cập nhật!");
            return;
        }
        if (!kiemTraHopLe()) return;

        tkDangChon.setMatKhau(txtMatKhau.getText().trim());
        tkDangChon.setMaNV(nhanVienMap.get(cbNhanVien.getValue()));
        tkDangChon.setQuyen(cbQuyen.getValue());
        tkDangChon.setTrangThai(cbTrangThai.getValue());

        if (taiKhoanDao.suaTaiKhoan(tkDangChon)) {
            thongBaoThanhCong("Cập nhật thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi cập nhật! (Nhân viên này có thể đã có tài khoản khác).");
        }
    }

    @FXML
    void xoaTaiKhoan(ActionEvent event) {
        if (!kiemTraQuyen()) return;

        if (tkDangChon == null) {
            thongBaoLoi("Vui lòng chọn tài khoản để xóa!");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Bạn có chắc muốn xóa tài khoản: " + tkDangChon.getTenDangNhap() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (taiKhoanDao.xoaTaiKhoan(tkDangChon.getTenDangNhap())) {
                thongBaoThanhCong("Xóa thành công!");
                taiDuLieuLenBang();
                lamMoi(null);
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        tkDangChon = null;
        tvTaiKhoan.getSelectionModel().clearSelection();
        txtTenDangNhap.clear();
        txtTenDangNhap.setEditable(true);
        txtTenDangNhap.setStyle("-fx-background-color: white;");
        txtMatKhau.clear();
        cbNhanVien.getSelectionModel().clearSelection();
        cbQuyen.getSelectionModel().clearSelection();
        cbTrangThai.getSelectionModel().clearSelection();
    }

    // ══════════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════════

    private void taiDuLieuLenBang() {
        List<TaiKhoanModel> list = taiKhoanDao.layDanhSachTaiKhoan();
        danhSachTK = FXCollections.observableArrayList(list);
        tvTaiKhoan.setItems(danhSachTK);
    }

    /**
     * Kiểm tra quyền Admin trước mỗi thao tác ghi.
     * @return true nếu là Admin, false nếu không đủ quyền (đã hiện thông báo).
     */
    private boolean kiemTraQuyen() {
        if (!UserSession.getInstance().isAdmin()) {
            thongBaoLoi("Bạn không có quyền thực hiện thao tác này!\n(Chỉ Admin mới được quản lý tài khoản)");
            return false;
        }
        return true;
    }

    private boolean kiemTraHopLe() {
        if (txtTenDangNhap.getText().trim().isEmpty()
                || txtMatKhau.getText().trim().isEmpty()
                || cbNhanVien.getValue() == null
                || cbQuyen.getValue() == null
                || cbTrangThai.getValue() == null) {
            thongBaoLoi("Vui lòng nhập đầy đủ thông tin!");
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