package controller;

import dao.QuanLyKhoDao;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ChiTietNhapKhoModel;

import java.util.List;

public class ChiTietPhieuNhapController {

    @FXML private Label lblTieuDe;
    @FXML private TableView<ChiTietNhapKhoModel> tvChiTiet;

    @FXML private TableColumn<ChiTietNhapKhoModel, Integer> colMaCTNK;
    @FXML private TableColumn<ChiTietNhapKhoModel, Integer> colMaSP;
    @FXML private TableColumn<ChiTietNhapKhoModel, String> colTenSP;
    @FXML private TableColumn<ChiTietNhapKhoModel, Integer> colSoLuong;
    @FXML private TableColumn<ChiTietNhapKhoModel, Double> colDonGia;
    @FXML private TableColumn<ChiTietNhapKhoModel, Double> colThanhTien;

    private QuanLyKhoDao khoDao = new QuanLyKhoDao();

    public void setDuLieu(int maNhapKho, String tenNCC) {
        lblTieuDe.setText("Chi tiết Phiếu Nhập KHO-" + maNhapKho + " | Đối tác: " + tenNCC);

        colMaCTNK.setCellValueFactory(new PropertyValueFactory<>("maCTNK"));
        colMaSP.setCellValueFactory(new PropertyValueFactory<>("maSP"));
        colTenSP.setCellValueFactory(new PropertyValueFactory<>("tenSP"));
        colSoLuong.setCellValueFactory(new PropertyValueFactory<>("soLuongNhap"));
        colDonGia.setCellValueFactory(new PropertyValueFactory<>("donGiaNhap"));
        colThanhTien.setCellValueFactory(new PropertyValueFactory<>("thanhTien"));

        colDonGia.setCellFactory(column -> createTienFormatCell());
        colThanhTien.setCellFactory(column -> createTienFormatCell());

        List<ChiTietNhapKhoModel> list = khoDao.layChiTietTheoMaPhieu(maNhapKho);
        tvChiTiet.setItems(FXCollections.observableArrayList(list));
    }

    private TableCell<ChiTietNhapKhoModel, Double> createTienFormatCell() {
        return new TableCell<ChiTietNhapKhoModel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(String.format("%,.0f đ", item));
            }
        };
    }
}