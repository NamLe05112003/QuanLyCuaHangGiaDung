package controller;

import dao.QuanLyKhoDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.SanPhamModel;

import java.io.File;
import java.util.Map;

public class ThemSPNhanhController {

    @FXML private TextField txtTenSP;
    @FXML private ComboBox<String> cbLoaiSP;
    @FXML private TextField txtGiaBan;
    @FXML private TextField txtBaoHanh;
    @FXML private ComboBox<String> cbTrangThai;
    @FXML private ImageView imgSanPham;

    private QuanLyKhoDao khoDao = new QuanLyKhoDao();
    private Map<String, Integer> danhMucMap;
    private String duongDanAnh = "";

    // Lưu link tới form Kho để load lại combobox khi thêm xong
    private QuanLyKhoController formKhoGoc;

    public void setQuanLyKhoController(QuanLyKhoController controller) {
        this.formKhoGoc = controller;
    }

    @FXML
    public void initialize() {
        danhMucMap = khoDao.layDanhSachDanhMuc();
        cbLoaiSP.getItems().addAll(danhMucMap.keySet());

        cbTrangThai.getItems().addAll("Đang bán", "Ngừng kinh doanh");
        cbTrangThai.setValue("Đang bán");

        // ==========================================
        // RÀNG BUỘC DỮ LIỆU LÚC GÕ
        // ==========================================

        // 1. Tên SP: Chặn ký tự đặc biệt, chỉ cho phép chữ, số và khoảng trắng
        txtTenSP.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\p{L}\\s\\d]*")) {
                txtTenSP.setText(newVal.replaceAll("[^\\p{L}\\s\\d]", ""));
            }
        });

        // 2. Giá Bán: Định dạng cách 3 số có 1 dấu chấm (VD: 1.500.000)
        txtGiaBan.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) return;
            // Xóa toàn bộ các ký tự không phải là số (kể cả dấu chấm cũ)
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) {
                txtGiaBan.setText("");
                return;
            }
            try {
                // Định dạng lại số với dấu phẩy, sau đó thay thế dấu phẩy thành dấu chấm
                String formatted = String.format(java.util.Locale.US, "%,d", Long.parseLong(rawNumber)).replace(',', '.');
                if (!formatted.equals(newValue)) {
                    txtGiaBan.setText(formatted);
                    // Giữ con trỏ chuột ở cuối dòng
                    txtGiaBan.positionCaret(formatted.length());
                }
            } catch (NumberFormatException e) {
                txtGiaBan.setText(oldValue);
            }
        });

        // 3. Thời gian bảo hành: Chỉ nhập số
        txtBaoHanh.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                txtBaoHanh.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });
    }

    @FXML
    void chonAnh(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn ảnh sản phẩm");
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            duongDanAnh = file.getAbsolutePath();
            imgSanPham.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    void luuSanPham(ActionEvent event) {
        if (txtTenSP.getText().trim().isEmpty() || cbLoaiSP.getValue() == null || txtGiaBan.getText().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Vui lòng nhập Tên, Loại và Giá bán!").showAndWait();
            return;
        }

        SanPhamModel sp = new SanPhamModel();
        sp.setTenSP(txtTenSP.getText().trim());
        sp.setMaDM(danhMucMap.get(cbLoaiSP.getValue()));

        // Xóa các dấu chấm đi trước khi ép kiểu số để lưu DB
        sp.setGiaBan(Double.parseDouble(txtGiaBan.getText().replace(".", "").trim()));

        sp.setThoiGianBaoHanh(txtBaoHanh.getText().isEmpty() ? 12 : Integer.parseInt(txtBaoHanh.getText().trim()));
        sp.setHinhAnh(duongDanAnh);
        sp.setTrangThai(cbTrangThai.getValue());

        int idMoi = khoDao.themSanPhamNhanh(sp);
        if (idMoi > 0) {
            new Alert(Alert.AlertType.INFORMATION, "Đã đẩy toàn bộ dữ liệu SP sang module Quản lý Sản phẩm!").showAndWait();

            // Ép form Kho tải lại danh sách SP và tự động chọn SP vừa thêm
            if (formKhoGoc != null) {
                formKhoGoc.capNhatLaiDanhSachSP(sp.getTenSP());
            }
            dongForm(null);
        } else {
            new Alert(Alert.AlertType.ERROR, "Lỗi! Tên sản phẩm có thể bị trùng.").showAndWait();
        }
    }

    @FXML
    void dongForm(ActionEvent event) {
        Stage stage = (Stage) txtTenSP.getScene().getWindow();
        stage.close();
    }
}