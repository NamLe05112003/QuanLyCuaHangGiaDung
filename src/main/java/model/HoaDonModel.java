package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoaDonModel {
    private int maHD;
    private int maNV;
    private String tenNV;
    private int maKH;
    private String tenKH;
    private int maKM;
    private String tenKM;
    private String ngayLap;
    private double tongTienGoc;
    private double soTienGiam;
    private int diemSuDung;
    private double soTienTuDiem;
    private double tongThanhToan;
    private String phuongThucTT;
    private double tienKhachDua;
    private double tienThua;
    private String trangThai;
}