package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NhanVienModel {
    private int maNV;
    private String tenNV;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private Date ngayVaoLam;
    private String trangThai;
    private byte[] anhKhuonMat;      // Ảnh khuôn mặt dạng binary (LONGBLOB)
    private String duLieuKhuonMat;   // Vector đặc trưng khuôn mặt dạng JSON/Base64
}
