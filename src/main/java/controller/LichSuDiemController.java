package controller;

import dao.KhachHangDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.LichSuDiemModel;

import java.util.List;

public class LichSuDiemController {

    @FXML private Label lblTenKhachHang;
    @FXML private TableView<LichSuDiemModel> tvLichSu;
    @FXML private TableColumn<LichSuDiemModel, String> colThoiGian;
    @FXML private TableColumn<LichSuDiemModel, String> colLoaiGiaoDich;
    @FXML private TableColumn<LichSuDiemModel, Integer> colSoDiem;
    @FXML private TableColumn<LichSuDiemModel, Integer> colDiemConLai;
    @FXML private TableColumn<LichSuDiemModel, String> colGhiChu;

    private KhachHangDao khachHangDao = new KhachHangDao();

    // Hàm này được gọi từ KhachHangController để truyền Mã KH sang
    public void setDuLieu(int maKH, String tenKH) {
        lblTenKhachHang.setText("Lịch sử tích/tiêu điểm của: " + tenKH);

        // Thiết lập cột
        colThoiGian.setCellValueFactory(new PropertyValueFactory<>("thoiGian"));
        colLoaiGiaoDich.setCellValueFactory(new PropertyValueFactory<>("loaiGiaoDich"));
        colSoDiem.setCellValueFactory(new PropertyValueFactory<>("soDiem"));
        colDiemConLai.setCellValueFactory(new PropertyValueFactory<>("diemConLai"));
        colGhiChu.setCellValueFactory(new PropertyValueFactory<>("ghiChu"));

        // Đổi màu cột Số điểm (Cộng màu Xanh, Trừ màu Đỏ)
        colSoDiem.setCellFactory(column -> new TableCell<LichSuDiemModel, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                // ✅ Kiểm tra empty, item null VÀ cả getTableRow().getItem() null
                if (empty || item == null || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                    return;
                }

                LichSuDiemModel ls = getTableRow().getItem();
                if ("Cộng điểm".equals(ls.getLoaiGiaoDich())) {
                    setText("+" + item);
                    setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;"); // Màu xanh lá
                } else {
                    setText("-" + item);
                    setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;"); // Màu đỏ
                }
            }
        });

        // Tải dữ liệu
        List<LichSuDiemModel> list = khachHangDao.layLichSuDiemTheoMaKH(maKH);
        ObservableList<LichSuDiemModel> data = FXCollections.observableArrayList(list);
        tvLichSu.setItems(data);
    }
}