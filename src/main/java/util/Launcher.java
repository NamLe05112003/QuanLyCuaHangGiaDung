package util;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Launcher {

    // 1. Tạo một Lớp nội bộ (Inner Class) kế thừa Application ngay bên trong Launcher
    public static class AppGiaoDien extends Application {
        @Override
        public void start(Stage primaryStage) throws Exception {
            URL url = getClass().getResource("/view/Login.fxml");

            if (url == null) {
                System.out.println("LỖI: Không tìm thấy file Login.fxml");
                System.exit(1);
            }

            Parent root = FXMLLoader.load(url);
            primaryStage.setTitle("Đăng nhập - Quản lý Cửa hàng Gia dụng");
            primaryStage.setScene(new Scene(root));
            primaryStage.centerOnScreen();
            primaryStage.show();
        }
    }

    // 2. Hàm main nằm ở class ngoài (Launcher) để đánh lừa JavaFX
    public static void main(String[] args) {
        // Gọi class nội bộ AppGiaoDien chạy
        Application.launch(AppGiaoDien.class, args);
    }
}