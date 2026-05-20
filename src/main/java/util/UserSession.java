package util;

/**
 * Lớp Singleton lưu thông tin phiên đăng nhập hiện tại.
 * Gọi UserSession.getInstance() từ bất kỳ Controller nào để lấy thông tin user.
 */
public class UserSession {

    private static UserSession instance;

    private String tenDangNhap;
    private String quyen;   // "Admin" hoặc "Nhân viên"
    private int maNV;

    // Constructor private - không cho tạo instance từ bên ngoài
    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    /** Gọi hàm này ngay sau khi đăng nhập thành công */
    public void dangNhap(String tenDangNhap, String quyen, int maNV) {
        this.tenDangNhap = tenDangNhap;
        this.quyen       = quyen;
        this.maNV        = maNV;
    }

    /** Gọi hàm này khi đăng xuất */
    public void dangXuat() {
        this.tenDangNhap = null;
        this.quyen       = null;
        this.maNV        = 0;
    }

    // ── Getter ──────────────────────────────────────────────
    public String getTenDangNhap() { return tenDangNhap; }
    public String getQuyen()       { return quyen; }
    public int    getMaNV()        { return maNV; }

    /** Tiện ích: kiểm tra có phải Admin không */
    public boolean isAdmin() {
        return "Admin".equals(quyen);
    }
}
