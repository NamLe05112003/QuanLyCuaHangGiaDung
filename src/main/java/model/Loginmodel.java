package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loginmodel {
    private String tenDangNhap;
    private String matKhau;
    private Integer maNV;
    private String quyen;
    private String trangThai;
}