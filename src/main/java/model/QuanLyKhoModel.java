package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuanLyKhoModel {
    private int maNhapKho;
    private int maNV;
    private int maNCC;
    private String tenNCC; // Tên để hiển thị lên bảng
    private String ngayNhap;
    private double tongTien;
    private String trangThai;
}