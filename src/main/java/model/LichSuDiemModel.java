package model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LichSuDiemModel {
    private String loaiGiaoDich;
    private int soDiem;
    private int diemConLai;
    private String ghiChu;
    private String thoiGian; // Dùng String để hiển thị ngày giờ cho đẹp
}
