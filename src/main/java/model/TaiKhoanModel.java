package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaiKhoanModel {
    private String tenDangNhap;
    private String matKhau;
    private int maNV;
    private String tenNV;
    private String quyen;
    private String trangThai;
}