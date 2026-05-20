package controller;

import dao.KhuyenMaiDao;
import dao.ThongKeDao;
import database.dbconnect;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.KhuyenMaiModel;
import util.UserSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    @FXML private Label      lblTenNguoiDung;
    @FXML private AnchorPane contentArea;
    @FXML private javafx.scene.control.ScrollPane vboxTrangChu;

    // Nút phân quyền
    @FXML private Button btnQuanLyNhanVien;
    @FXML private Button btnQuanLyTaiKhoan;
    @FXML private Button btnQuanLyKho;

    // Thẻ thống kê
    @FXML private Label lblNgayGio;
    @FXML private Label lblDoanhThuHomNay;
    @FXML private Label lblSoHoaDonHomNay;
    @FXML private Label lblDoanhThuThangNay;
    @FXML private Label lblSoHoaDonThang;
    @FXML private Label lblTongSanPham;
    @FXML private Label lblSanPhamDangBan;
    @FXML private Label lblTongKhachHang;
    @FXML private Label lblKhachMoi;

    // Panel sản phẩm sắp hết
    @FXML private Label lblSoSanPhamSapHet;
    @FXML private VBox  vboxSanPhamSapHet;
    @FXML private Label lblKhongCoSanPhamSapHet;

    // Panel khuyến mãi
    @FXML private Label lblSoKhuyenMai;
    @FXML private VBox  vboxKhuyenMai;
    @FXML private Label lblKhongCoKhuyenMai;

    private static final NumberFormat CURRENCY_FORMAT =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    // ══════════════════════════════════════════════════════
    //  KHỞI TẠO
    // ══════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            if (contentArea.getScene() != null && contentArea.getScene().getWindow() != null) {
                Stage stage = (Stage) contentArea.getScene().getWindow();
                stage.setMinWidth(1100);
                stage.setMinHeight(700);
            }
        });

        apDungPhanQuyen();
        hienThiNgayGio();
        taiDuLieuTrangChu();
    }

    // ══════════════════════════════════════════════════════
    //  NGÀY GIỜ
    // ══════════════════════════════════════════════════════
    private void hienThiNgayGio() {
        if (lblNgayGio == null) return;
        LocalDateTime now = LocalDateTime.now();
        String[] thu = {"Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy"};
        String tenThu = thu[now.getDayOfWeek().getValue() % 7];
        lblNgayGio.setText(tenThu + ", " + now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm")));
    }

    // ══════════════════════════════════════════════════════
    //  TẢI DỮ LIỆU DASHBOARD (chạy nền)
    // ══════════════════════════════════════════════════════
    private void taiDuLieuTrangChu() {
        new Thread(() -> {
            // Dùng ThongKeDao đã có sẵn cho doanh thu
            ThongKeDao thongKeDao = new ThongKeDao();
            double dtHomNay   = thongKeDao.getDoanhThuHomNay();
            double dtThangNay = thongKeDao.getDoanhThuThangNay();

            // Số liệu còn lại query trực tiếp
            int hdHomNay  = querySingleInt("SELECT COUNT(*) FROM HoaDon WHERE DATE(NgayLap) = CURDATE() AND TrangThai = 'Hoàn thành'");
            int hdThang   = querySingleInt("SELECT COUNT(*) FROM HoaDon WHERE MONTH(NgayLap)=MONTH(CURDATE()) AND YEAR(NgayLap)=YEAR(CURDATE()) AND TrangThai='Hoàn thành'");
            int tongSP    = querySingleInt("SELECT COUNT(*) FROM SanPham");
            int spDangBan = querySingleInt("SELECT COUNT(*) FROM SanPham WHERE TrangThai = 'Đang bán'");
            int tongKH    = querySingleInt("SELECT COUNT(*) FROM KhachHang");
            int khMoi     = querySingleInt("SELECT COUNT(*) FROM KhachHang WHERE DATE(NgayDangKy) = CURDATE()");

            // Sản phẩm sắp hết hàng (tồn <= 5)
            List<String[]> sapHet = querySanPhamSapHet(5);

            // Khuyến mãi đang hoạt động — dùng KhuyenMaiDao sẵn có
            KhuyenMaiDao kmDao = new KhuyenMaiDao();
            List<KhuyenMaiModel> tatCaKM = kmDao.layDanhSachKhuyenMai();
            List<KhuyenMaiModel> kmHoatDong = new ArrayList<>();
            LocalDate today = LocalDate.now();
            for (KhuyenMaiModel km : tatCaKM) {
                if ("Đang áp dụng".equals(km.getTrangThai())
                        && km.getNgayKetThuc() != null
                        && !today.isAfter(km.getNgayKetThuc())) {
                    kmHoatDong.add(km);
                }
            }
            if (kmHoatDong.size() > 8) kmHoatDong = kmHoatDong.subList(0, 8);

            final double _dtHomNay = dtHomNay, _dtThangNay = dtThangNay;
            final int _hdHomNay = hdHomNay, _hdThang = hdThang,
                    _tongSP = tongSP, _spDangBan = spDangBan,
                    _tongKH = tongKH, _khMoi = khMoi;
            final List<String[]> _sapHet = sapHet;
            final List<KhuyenMaiModel> _kmHoatDong = kmHoatDong;

            Platform.runLater(() -> {
                setLabel(lblDoanhThuHomNay,   formatTien(_dtHomNay) + " ₫");
                setLabel(lblSoHoaDonHomNay,   _hdHomNay + " hóa đơn");
                setLabel(lblDoanhThuThangNay, formatTien(_dtThangNay) + " ₫");
                setLabel(lblSoHoaDonThang,    _hdThang + " hóa đơn");
                setLabel(lblTongSanPham,      String.valueOf(_tongSP));
                setLabel(lblSanPhamDangBan,   _spDangBan + " đang bán");
                setLabel(lblTongKhachHang,    String.valueOf(_tongKH));
                setLabel(lblKhachMoi,         _khMoi + " mới hôm nay");

                renderSanPhamSapHet(_sapHet);
                renderKhuyenMai(_kmHoatDong);
            });
        }).start();
    }

    // ══════════════════════════════════════════════════════
    //  RENDER: SẢN PHẨM SẮP HẾT  (String[]: TenSP, TenDM, SoLuongTon)
    // ══════════════════════════════════════════════════════
    private void renderSanPhamSapHet(List<String[]> list) {
        if (vboxSanPhamSapHet == null) return;
        vboxSanPhamSapHet.getChildren().clear();

        boolean empty = (list == null || list.isEmpty());
        setLabel(lblSoSanPhamSapHet, "(" + (empty ? 0 : list.size()) + " sản phẩm)");
        if (lblKhongCoSanPhamSapHet != null) {
            lblKhongCoSanPhamSapHet.setVisible(empty);
            lblKhongCoSanPhamSapHet.setManaged(empty);
        }
        if (empty) return;

        for (String[] sp : list) {
            int ton = Integer.parseInt(sp[2]);

            HBox row = new HBox(10);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #fdecea; -fx-background-radius: 6; -fx-padding: 8 12 8 12;");

            Label lblBadge = new Label(ton == 0 ? "Hết hàng" : "Còn " + ton);
            lblBadge.setStyle("-fx-background-color: " + (ton == 0 ? "#e74c3c" : "#e67e22") +
                    "; -fx-text-fill: white; -fx-background-radius: 4; " +
                    "-fx-padding: 2 8 2 8; -fx-font-size: 11px; -fx-font-weight: bold;");

            Label lblTen = new Label(sp[0]);
            lblTen.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
            lblTen.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblTen, javafx.scene.layout.Priority.ALWAYS);

            Label lblDm = new Label(sp[1]);
            lblDm.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");

            row.getChildren().addAll(lblBadge, lblTen, lblDm);
            vboxSanPhamSapHet.getChildren().add(row);
        }
    }

    // ══════════════════════════════════════════════════════
    //  RENDER: KHUYẾN MÃI (model.KhuyenMaiModel — getNgayKetThuc() → LocalDate)
    // ══════════════════════════════════════════════════════
    private void renderKhuyenMai(List<KhuyenMaiModel> list) {
        if (vboxKhuyenMai == null) return;
        vboxKhuyenMai.getChildren().clear();

        boolean empty = (list == null || list.isEmpty());
        setLabel(lblSoKhuyenMai, "(" + (empty ? 0 : list.size()) + " mã)");
        if (lblKhongCoKhuyenMai != null) {
            lblKhongCoKhuyenMai.setVisible(empty);
            lblKhongCoKhuyenMai.setManaged(empty);
        }
        if (empty) return;

        LocalDate today = LocalDate.now();
        for (KhuyenMaiModel km : list) {
            HBox row = new HBox(10);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #f5eef8; -fx-background-radius: 6; -fx-padding: 8 12 8 12;");

            String giaTri = "Phần trăm".equals(km.getLoaiGiam())
                    ? (int) km.getGiaTri() + "%"
                    : "-" + formatTien(km.getGiaTri()) + "₫";

            Label lblGiaTri = new Label(giaTri);
            lblGiaTri.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; " +
                    "-fx-background-radius: 4; -fx-padding: 2 8 2 8; " +
                    "-fx-font-size: 11px; -fx-font-weight: bold;");

            Label lblTen = new Label(km.getTenKM());
            lblTen.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
            lblTen.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(lblTen, javafx.scene.layout.Priority.ALWAYS);

            // getNgayKetThuc() trả LocalDate
            long daysLeft = ChronoUnit.DAYS.between(today, km.getNgayKetThuc());
            String expText  = daysLeft <= 3
                    ? "⚠ Còn " + daysLeft + " ngày"
                    : "HSD: " + km.getNgayKetThuc().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String expColor = daysLeft <= 3 ? "#e74c3c" : "#95a5a6";

            Label lblExp = new Label(expText);
            lblExp.setStyle("-fx-font-size: 11px; -fx-text-fill: " + expColor + ";");

            row.getChildren().addAll(lblGiaTri, lblTen, lblExp);
            vboxKhuyenMai.getChildren().add(row);
        }
    }

    // ══════════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════════
    private int querySingleInt(String sql) {
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private List<String[]> querySanPhamSapHet(int nguong) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT sp.TenSP, COALESCE(dm.TenDM,'---'), sp.SoLuongTon " +
                "FROM SanPham sp LEFT JOIN DanhMuc dm ON sp.MaDM = dm.MaDM " +
                "WHERE sp.SoLuongTon <= ? AND sp.TrangThai != 'Ngừng bán' " +
                "ORDER BY sp.SoLuongTon ASC LIMIT 8";
        try (Connection conn = dbconnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nguong);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{rs.getString(1), rs.getString(2), String.valueOf(rs.getInt(3))});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private String formatTien(double value) {
        return CURRENCY_FORMAT.format((long) value);
    }

    private void setLabel(Label lbl, String text) {
        if (lbl != null) lbl.setText(text);
    }

    // ══════════════════════════════════════════════════════
    //  PHÂN QUYỀN
    // ══════════════════════════════════════════════════════
    private void apDungPhanQuyen() {
        boolean isAdmin = UserSession.getInstance().isAdmin();

        btnQuanLyNhanVien.setVisible(isAdmin);
        btnQuanLyNhanVien.setManaged(isAdmin);

        btnQuanLyTaiKhoan.setVisible(isAdmin);
        btnQuanLyTaiKhoan.setManaged(isAdmin);

        btnQuanLyKho.setVisible(isAdmin);
        btnQuanLyKho.setManaged(isAdmin);
    }

    // ══════════════════════════════════════════════════════
    //  SET THÔNG TIN NGƯỜI DÙNG
    // ══════════════════════════════════════════════════════
    public void setThongTinNhanVien(String ten) {
        if (lblTenNguoiDung != null) {
            lblTenNguoiDung.setText(ten);
        }
    }

    // ══════════════════════════════════════════════════════
    //  HELPER ĐỔI MÀU NÚT ACTIVE
    // ══════════════════════════════════════════════════════
    private void doiMauNut(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        VBox menuBox = (VBox) clickedButton.getParent();

        for (javafx.scene.Node node : menuBox.getChildren()) {
            if (node instanceof Button) {
                node.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-alignment: center-left; -fx-cursor: hand;");
            }
        }
        clickedButton.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-text-fill: white; " +
                "-fx-alignment: center-left; -fx-cursor: hand; " +
                "-fx-border-color: transparent transparent transparent #3498db; -fx-border-width: 0 0 0 4;");
    }

    // ══════════════════════════════════════════════════════
    //  CÁC ACTION MỞ MÀN HÌNH
    // ══════════════════════════════════════════════════════
    @FXML
    void moTrangChu(ActionEvent event) {
        doiMauNut(event);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(vboxTrangChu);
        AnchorPane.setTopAnchor(vboxTrangChu, 0.0);
        AnchorPane.setBottomAnchor(vboxTrangChu, 0.0);
        AnchorPane.setLeftAnchor(vboxTrangChu, 0.0);
        AnchorPane.setRightAnchor(vboxTrangChu, 0.0);
        hienThiNgayGio();
        taiDuLieuTrangChu();
    }

    @FXML
    void moQuanLySanPham(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/SanPham.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyDanhMuc(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/DanhMuc.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyNhanVien(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) return;
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/NhanVien.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyTaiKhoan(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) return;
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/TaiKhoan.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moNhaCungCap(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/NhaCungCap.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyKhuyenMai(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/KhuyenMai.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyKhachHang(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/KhachHang.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyKho(ActionEvent event) {
        if (!UserSession.getInstance().isAdmin()) return;
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/QuanLyKho.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyHoaDon(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/HoaDon.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moQuanLyChamCong(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/ChamCong.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    void moBaoCaoThongKe(ActionEvent event) {
        try {
            doiMauNut(event);
            Parent fxml = FXMLLoader.load(getClass().getResource("/view/ThongKe.fxml"));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(fxml);
            setAnchor(fxml);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // ══════════════════════════════════════════════════════
    //  ĐĂNG XUẤT
    // ══════════════════════════════════════════════════════
    @FXML
    void xuLyDangXuat(ActionEvent event) {
        UserSession.getInstance().dangXuat();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Đăng nhập - Cửa Hàng Gia Dụng");
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setWidth(500);
            stage.setHeight(620);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ══════════════════════════════════════════════════════
    //  TIỆN ÍCH
    // ══════════════════════════════════════════════════════
    private void setAnchor(Parent fxml) {
        AnchorPane.setTopAnchor(fxml, 0.0);
        AnchorPane.setBottomAnchor(fxml, 0.0);
        AnchorPane.setLeftAnchor(fxml, 0.0);
        AnchorPane.setRightAnchor(fxml, 0.0);
    }
}