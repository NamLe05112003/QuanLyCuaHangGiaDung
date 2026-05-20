package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NhaCungCapModel {
    private int maNCC;
    private String tenNCC;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String nguoiLienHe;
    private String trangThai;
}