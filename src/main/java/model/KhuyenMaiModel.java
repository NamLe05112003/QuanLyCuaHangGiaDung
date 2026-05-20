package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KhuyenMaiModel {
    private int maKM;
    private String tenKM;
    private String loaiGiam;
    private double giaTri;
    private double giamToiDa;
    private double donHangToiThieu;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private String trangThai;
}
