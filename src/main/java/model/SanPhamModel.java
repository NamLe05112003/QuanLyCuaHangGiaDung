package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SanPhamModel {
    private int maSP;
    private String tenSP;
    private int maDM;
    private String tenDM;
    private String hinhAnh;
    private double giaBan;
    private int soLuongTon;
    private int thoiGianBaoHanh;
    private String trangThai;
}