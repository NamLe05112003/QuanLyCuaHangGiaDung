package controller;

import dao.DanhMucDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.DanhMucModel;

import java.util.List;
import java.util.Optional;

public class DanhMucController {

    @FXML private TextField txtMaDM;
    @FXML private TextField txtTenDM;
    @FXML private TextField txtTimKiem;

    @FXML private TableView<DanhMucModel> tvDanhMuc;
    @FXML private TableColumn<DanhMucModel, Integer> colMaDM;
    @FXML private TableColumn<DanhMucModel, String> colTenDM;

    private DanhMucDao danhMucDao = new DanhMucDao();
    private ObservableList<DanhMucModel> danhSachDM;
    private FilteredList<DanhMucModel> danhSachLoc;
    private DanhMucModel dmDangChon;

    @FXML
    public void initialize() {
        txtMaDM.setEditable(false);
        txtMaDM.setStyle("-fx-background-color: #ecf0f1;");

        colMaDM.setCellValueFactory(new PropertyValueFactory<>("maDM"));
        colTenDM.setCellValueFactory(new PropertyValueFactory<>("tenDM"));

        taiDuLieuLenBang();
        caiDatTimKiem();

        tvDanhMuc.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                dmDangChon = newSelection;
                txtMaDM.setText(String.valueOf(dmDangChon.getMaDM()));
                txtTenDM.setText(dmDangChon.getTenDM());
            }
        });
    }

    private void taiDuLieuLenBang() {
        List<DanhMucModel> list = danhMucDao.layDanhSachDanhMuc();
        danhSachDM = FXCollections.observableArrayList(list);
        danhSachLoc = new FilteredList<>(danhSachDM, b -> true);
        tvDanhMuc.setItems(danhSachLoc);
    }

    private void caiDatTimKiem() {
        txtTimKiem.textProperty().addListener((observable, oldValue, newValue) -> {
            danhSachLoc.setPredicate(dm -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                boolean timTheoTen = dm.getTenDM() != null && dm.getTenDM().toLowerCase().contains(lowerCaseFilter);
                boolean timTheoMa = String.valueOf(dm.getMaDM()).contains(lowerCaseFilter);

                return timTheoTen || timTheoMa;
            });
        });
    }

    @FXML
    void themDanhMuc(ActionEvent event) {
        if (kiemTraRong()) return;
        DanhMucModel dm = new DanhMucModel(0, txtTenDM.getText());
        if (danhMucDao.themDanhMuc(dm)) {
            thongBaoThanhCong("Thêm danh mục thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi khi thêm vào CSDL!");
        }
    }

    @FXML
    void suaDanhMuc(ActionEvent event) {
        if (dmDangChon == null) {
            thongBaoLoi("Vui lòng chọn danh mục để cập nhật!");
            return;
        }
        if (kiemTraRong()) return;

        dmDangChon.setTenDM(txtTenDM.getText());
        if (danhMucDao.suaDanhMuc(dmDangChon)) {
            thongBaoThanhCong("Cập nhật danh mục thành công!");
            taiDuLieuLenBang();
            lamMoi(null);
        } else {
            thongBaoLoi("Lỗi khi cập nhật CSDL!");
        }
    }

    @FXML
    void xoaDanhMuc(ActionEvent event) {
        if (dmDangChon == null) {
            thongBaoLoi("Vui lòng chọn danh mục để xóa!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa danh mục: " + dmDangChon.getTenDM() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (danhMucDao.xoaDanhMuc(dmDangChon.getMaDM())) {
                thongBaoThanhCong("Đã xóa danh mục!");
                taiDuLieuLenBang();
                lamMoi(null);
            } else {
                thongBaoLoi("Lỗi khi xóa CSDL!");
            }
        }
    }

    @FXML
    void lamMoi(ActionEvent event) {
        dmDangChon = null;
        tvDanhMuc.getSelectionModel().clearSelection();
        txtMaDM.clear();
        txtTenDM.clear();
    }

    private boolean kiemTraRong() {
        if (txtTenDM.getText().trim().isEmpty()) {
            thongBaoLoi("Vui lòng nhập tên danh mục!");
            return true;
        }
        return false;
    }

    private void thongBaoLoi(String noiDung) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi"); alert.setHeaderText(null); alert.setContentText(noiDung); alert.showAndWait();
    }

    private void thongBaoThanhCong(String noiDung) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công"); alert.setHeaderText(null); alert.setContentText(noiDung); alert.showAndWait();
    }
}
