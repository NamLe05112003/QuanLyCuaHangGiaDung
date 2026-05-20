package controller;

import dao.SanPhamDao;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import model.SanPhamModel;
import util.UserSession;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SanPhamController {

    @FXML private TextField txtMaSP;
    @FXML private TextField txtTenSP;
    @FXML private TextField txtGiaBan;
    @FXML private TextField txtThoiGianBaoHanh;
    @FXML private TextField txtSoLuong;
    @FXML private TextField txtTimKiem;
    @FXML private ComboBox<String> cbLoaiSP;
    @FXML private ComboBox<String> cbTrangThai;
    @FXML private ImageView imgSanPham;

    // ★ Inject 2 nút chỉ Admin mới được dùng
    @FXML private Button btnThemSanPham;
    @FXML private Button btnXoaSanPham;

    @FXML private TableView<SanPhamModel> tvSanPham;
    @FXML private TableColumn<SanPhamModel, Integer>   colMaSP;
    @FXML private TableColumn<SanPhamModel, ImageView> colHinhAnh;
    @FXML private TableColumn<SanPhamModel, String>    colTenSP;
    @FXML private TableColumn<SanPhamModel, String>    colLoaiSP;
    @FXML private TableColumn<SanPhamModel, Double>    colGiaBan;
    @FXML private TableColumn<SanPhamModel, Integer>   colSoLuong;
    @FXML private TableColumn<SanPhamModel, Integer>   colBaoHanh;
    @FXML private TableColumn<SanPhamModel, String>    colTrangThai;

    private SanPhamDao sanPhamDao = new SanPhamDao();
    private ObservableList<SanPhamModel> danhSachSP;
    private FilteredList<SanPhamModel>   danhSachLoc;
    private SanPhamModel spDangChon;
    private String duongDanAnh = "";
    private Map<String, Integer> danhMucMap;

    // ══════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        // Cấu hình các trường chỉ đọc
        txtMaSP.setEditable(false);
        txtSoLuong.setEditable(false);
        txtSoLuong.setStyle("-fx-background-color: #ecf0f1;");
        txtMaSP.setStyle("-fx-background-color: #ecf0f1;");

        // Load ComboBox
        cbTrangThai.getItems().addAll("Đang bán", "Hết hàng", "Ngừng kinh doanh");
        danhMucMap = sanPhamDao.layDanhSachDanhMuc();
        cbLoaiSP.getItems().addAll(danhMucMap.keySet());

        // Validation: Tên sản phẩm chỉ chữ, số, khoảng trắng
        txtTenSP.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\p{L}\\s\\d]*"))
                txtTenSP.setText(newVal.replaceAll("[^\\p{L}\\s\\d]", ""));
        });

        // Validation: Giá bán định dạng 1.500.000
        txtGiaBan.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) return;
            String rawNumber = newVal.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtGiaBan.setText(""); return; }
            try {
                String formatted = String.format(java.util.Locale.US, "%,d", Long.parseLong(rawNumber)).replace(',', '.');
                if (!formatted.equals(newVal)) {
                    txtGiaBan.setText(formatted);
                    txtGiaBan.positionCaret(formatted.length());
                }
            } catch (NumberFormatException e) { txtGiaBan.setText(oldVal); }
        });

        // Validation: Bảo hành chỉ số nguyên
        txtThoiGianBaoHanh.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*"))
                txtThoiGianBaoHanh.setText(newVal.replaceAll("[^\\d]", ""));
        });

        // Cấu hình cột bảng
        colMaSP.setCellValueFactory(new PropertyValueFactory<>("maSP"));
        colHinhAnh.setCellValueFactory(cellData -> {
            String path = cellData.getValue().getHinhAnh();
            ImageView imageView = new ImageView();
            imageView.setFitHeight(40); imageView.setFitWidth(40); imageView.setPreserveRatio(true);
            if (path != null && !path.isEmpty()) {
                File file = new File(path);
                if (file.exists()) imageView.setImage(new Image(file.toURI().toString(), 40, 40, true, true));
            }
            return new SimpleObjectProperty<>(imageView);
        });
        colTenSP.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colLoaiSP.setCellValueFactory(new PropertyValueFactory<>("tenDM"));
        colGiaBan.setCellValueFactory(new PropertyValueFactory<>("giaBan"));
        colGiaBan.setCellFactory(column -> new TableCell<SanPhamModel, Double>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format(java.util.Locale.US, "%,.0f", item).replace(',', '.'));
            }
        });
        colSoLuong.setCellValueFactory(new PropertyValueFactory<>("soLuongTon"));
        colBaoHanh.setCellValueFactory(new PropertyValueFactory<>("thoiGianBaoHanh"));
        colTrangThai.setCellValueFactory(new PropertyValueFactory<>("trangThai"));

        taiDuLieuLenBang();
        caiDatTimKiem();

        // Listener click bảng
        tvSanPham.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                spDangChon = newVal;
                txtMaSP.setText(String.valueOf(spDangChon.getMaSP()));
                txtTenSP.setText(spDangChon.getTenSP());
                txtGiaBan.setText(String.format(java.util.Locale.US, "%,.0f", spDangChon.getGiaBan()).replace(',', '.'));
                txtThoiGianBaoHanh.setText(String.valueOf(spDangChon.getThoiGianBaoHanh()));
                txtSoLuong.setText(String.valueOf(spDangChon.getSoLuongTon()));
                cbLoaiSP.setValue(spDangChon.getTenDM());
                cbTrangThai.setValue(spDangChon.getTrangThai());
                duongDanAnh = spDangChon.getHinhAnh();
                hienThiAnh(duongDanAnh);
            }
        });

        // ★ ÁP DỤNG PHÂN QUYỀN sau khi UI sẵn sàng
        apDungPhanQuyen();
    }

    // ══════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    //  - Admin     : toàn quyền (Thêm, Sửa, Xóa, Làm mới)
    //  - Nhân viên : chỉ Sửa và Làm mới → ẩn nút Thêm và Xóa
    // ══════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        btnThemSanPham.setVisible(isAdmin);
        btnThemSanPham.setManaged(isAdmin); // không chiếm chỗ khi ẩn

        btnXoaSanPham.setVisible(isAdmin);
        btnXoaSanPham.setManaged(isAdmin);
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION
    // ══════════════════════════════════════════════════════

    @FXML
    void chonAnh(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn ảnh sản phẩm");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            duongDanAnh = file.getAbsolutePath();
            hienThiAnh(duongDanAnh);
        }
    }

    /** Chỉ Admin — bảo vệ lần 2 */
    @FXML
    void themSanPham(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (!kiemTraHopLe()) return;

        SanPhamModel sp = new SanPhamModel();
        sp.setTenSP(txtTenSP.getText().trim());
        sp.setMaDM(danhMucMap.get(cbLoaiSP.getValue()));
        sp.setGiaBan(Double.parseDouble(txtGiaBan.getText().replace(".", "").trim()));
        sp.setThoiGianBaoHanh(Integer.parseInt(txtThoiGianBaoHanh.getText().trim()));
        sp.setTrangThai(cbTrangThai.getValue());
        sp.setHinhAnh(duongDanAnh);

        if (sanPhamDao.themSanPham(sp)) {
            thongBaoThanhCong("Thêm sản phẩm thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi khi thêm vào CSDL!");
        }
    }

    /** Nhân viên và Admin đều được sửa */
    @FXML
    void suaSanPham(ActionEvent event) {
        if (spDangChon == null) {
            thongBaoLoi("Vui lòng chọn một sản phẩm trên bảng để cập nhật!");
            return;
        }
        if (!kiemTraHopLe()) return;

        spDangChon.setTenSP(txtTenSP.getText().trim());
        spDangChon.setMaDM(danhMucMap.get(cbLoaiSP.getValue()));
        spDangChon.setGiaBan(Double.parseDouble(txtGiaBan.getText().replace(".", "").trim()));
        spDangChon.setThoiGianBaoHanh(Integer.parseInt(txtThoiGianBaoHanh.getText().trim()));
        spDangChon.setTrangThai(cbTrangThai.getValue());
        spDangChon.setHinhAnh(duongDanAnh);

        if (sanPhamDao.suaSanPham(spDangChon)) {
            thongBaoThanhCong("Cập nhật sản phẩm thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi khi cập nhật CSDL!");
        }
    }

    /** Chỉ Admin — bảo vệ lần 2 */
    @FXML
    void xoaSanPham(ActionEvent event) {
        if (!kiemTraQuyen()) return;
        if (spDangChon == null) {
            thongBaoLoi("Vui lòng chọn một sản phẩm trên bảng để xóa!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa sản phẩm: " + spDangChon.getTenSP() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (sanPhamDao.xoaSanPham(spDangChon.getMaSP())) {
                thongBaoThanhCong("Đã xóa sản phẩm!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Không thể xóa. Sản phẩm đang bị ràng buộc dữ liệu!");
            }
        }
    }

    /** Nhân viên và Admin đều được làm mới */
    @FXML
    void lamMoi(ActionEvent event) {
        spDangChon = null;
        tvSanPham.getSelectionModel().clearSelection();
        txtMaSP.clear();
        txtTenSP.clear();
        txtGiaBan.clear();
        txtThoiGianBaoHanh.clear();
        txtSoLuong.setText("0");
        cbLoaiSP.getSelectionModel().clearSelection();
        cbTrangThai.getSelectionModel().clearSelection();
        imgSanPham.setImage(null);
        duongDanAnh = "";
    }

    // ══════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════
    private void taiDuLieuLenBang() {
        List<SanPhamModel> list = sanPhamDao.layDanhSachSanPham();
        danhSachSP  = FXCollections.observableArrayList(list);
        danhSachLoc = new FilteredList<>(danhSachSP, b -> true);
        tvSanPham.setItems(danhSachLoc);
    }

    private void caiDatTimKiem() {
        txtTimKiem.textProperty().addListener((obs, oldVal, newVal) ->
                danhSachLoc.setPredicate(sp -> {
                    if (newVal == null || newVal.isEmpty()) return true;
                    String lower = newVal.toLowerCase();
                    boolean timTheoTen = sp.getTenSP() != null && sp.getTenSP().toLowerCase().contains(lower);
                    boolean timTheoMa  = String.valueOf(sp.getMaSP()).contains(lower);
                    return timTheoTen || timTheoMa;
                })
        );
    }

    private void hienThiAnh(String path) {
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) imgSanPham.setImage(new Image(file.toURI().toString()));
            else imgSanPham.setImage(null);
        } else {
            imgSanPham.setImage(null);
        }
    }

    /**
     * Bảo vệ lần 2 tại action — dù nút bị ẩn, nếu có cách gọi khác vẫn chặn được.
     */
    private boolean kiemTraQuyen() {
        if (!UserSession.getInstance().isAdmin()) {
            thongBaoLoi("Bạn không có quyền thực hiện thao tác này!\n(Chỉ Admin mới được Thêm / Xóa sản phẩm)");
            return false;
        }
        return true;
    }

    private boolean kiemTraHopLe() {
        if (txtTenSP.getText().trim().isEmpty() || txtGiaBan.getText().trim().isEmpty() ||
                txtThoiGianBaoHanh.getText().trim().isEmpty() ||
                cbLoaiSP.getValue() == null || cbTrangThai.getValue() == null) {
            thongBaoLoi("Vui lòng nhập đầy đủ thông tin bắt buộc!");
            return false;
        }
        try {
            double giaBan = Double.parseDouble(txtGiaBan.getText().replace(".", "").trim());
            if (giaBan <= 0) { thongBaoLoi("Giá bán phải lớn hơn 0!"); return false; }
            int baoHanh = Integer.parseInt(txtThoiGianBaoHanh.getText().trim());
            if (baoHanh <= 0) { thongBaoLoi("Thời gian bảo hành phải lớn hơn 0!"); return false; }
        } catch (NumberFormatException e) {
            thongBaoLoi("Dữ liệu số không hợp lệ!"); return false;
        }
        return true;
    }

    private void thongBaoLoi(String noiDung) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi"); alert.setHeaderText(null);
        alert.setContentText(noiDung); alert.showAndWait();
    }

    private void thongBaoThanhCong(String noiDung) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công"); alert.setHeaderText(null);
        alert.setContentText(noiDung); alert.showAndWait();
    }
}