package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietNhapKhoModel {
    private int maCTNK;
    private int maNhapKho;
    private int maSP;
    private String tenSP; // Tên để hiển thị lên bảng giỏ hàng
    private int soLuongNhap;
    private double donGiaNhap;
    private double thanhTien;
}
