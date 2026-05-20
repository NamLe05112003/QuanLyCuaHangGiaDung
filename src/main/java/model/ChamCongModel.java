package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChamCongModel {
    private int maChamCong;
    private int maNV;
    private String tenNV; // Lấy thêm từ bảng NhanVien để hiển thị cho dễ nhìn
    private LocalDate ngayChamCong;
    private LocalTime gioVao;
    private LocalTime gioRa;
    private String trangThai;
}
