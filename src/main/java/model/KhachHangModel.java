package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KhachHangModel {
    private int maKH;
    private String tenKH;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private LocalDateTime ngayDangKy;
    private int diemTichLuy;
}