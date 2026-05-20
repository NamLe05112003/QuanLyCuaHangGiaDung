package controller;

import dao.LoginDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Loginmodel;
import util.UserSession; // ← THÊM IMPORT NÀY

import java.io.IOException;

public class Logincontroller {

    @FXML private TextField     txtTenDangNhap;
    @FXML private PasswordField txtMatKhau;
    @FXML private Label         lblThongBao;

    private final LoginDao loginDao = new LoginDao();

    @FXML
    public void xuLyDangNhap(ActionEvent event) {
        String username = txtTenDangNhap.getText();
        String password = txtMatKhau.getText();

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            lblThongBao.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        Loginmodel taiKhoan = loginDao.kiemTraDangNhap(username, password);

        if (taiKhoan != null) {

            // Kiểm tra trạng thái khóa (giữ nguyên logic cũ của bạn)
            if ("Bị khóa".equalsIgnoreCase(taiKhoan.getTrangThai())
                    || "Khóa".equalsIgnoreCase(taiKhoan.getTrangThai())) {
                lblThongBao.setStyle("-fx-text-fill: rgba(255,0,0,0.97);");
                lblThongBao.setText("Tài khoản này đã bị khóa!");
                return;
            }

            // ★ Sửa lỗi NullPointerException: maNV có thể null nếu TK không liên kết NV
            int maNV = (taiKhoan.getMaNV() != null) ? taiKhoan.getMaNV() : 0;

            // ★ LƯU PHIÊN ĐĂNG NHẬP
            UserSession.getInstance().dangNhap(
                    taiKhoan.getTenDangNhap(),
                    taiKhoan.getQuyen(),  // "Admin" hoặc "Nhân viên"
                    maNV
            );

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
                Parent root = loader.load();

                MainController mainCtrl = loader.getController();
                mainCtrl.setThongTinNhanVien(taiKhoan.getTenDangNhap());

                Stage stage = (Stage) txtTenDangNhap.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Hệ thống Quản lý Gia dụng");
                stage.centerOnScreen();
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                lblThongBao.setText("Lỗi: Không tìm thấy giao diện Main!");
            }

        } else {
            lblThongBao.setStyle("-fx-text-fill: red;");
            lblThongBao.setText("Tài khoản hoặc mật khẩu không chính xác!");
        }
    }
}