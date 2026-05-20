package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietHoaDonModel {
    private int maCTHD;
    private int maHD;
    private int maSP;
    private String tenSP;
    private int soLuong;
    private double donGia;
    private double thanhTien;
}