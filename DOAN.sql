CREATE DATABASE IF NOT EXISTS QuanLyCuaHangGiaDung
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE QuanLyCuaHangGiaDung;

-- 1. BẢNG NHÂN VIÊN
CREATE TABLE NhanVien (
    MaNV INT AUTO_INCREMENT PRIMARY KEY,
    TenNV VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) UNIQUE NOT NULL,
    Email VARCHAR(100),
    DiaChi TEXT,
    NgayVaoLam DATE,
    AnhKhuonMat    LONGBLOB  NULL,
    ChucVu      VARCHAR(100),
    TrangThai ENUM('Đang làm việc', 'Đã nghỉ') DEFAULT 'Đang làm việc'
);

-- 2. BẢNG TÀI KHOẢN
CREATE TABLE TaiKhoan (
    TenDangNhap VARCHAR(50) PRIMARY KEY,
    MatKhau     VARCHAR(255) NOT NULL,
    MaNV        INT UNIQUE,
    Quyen       ENUM('Admin', 'Nhân viên') DEFAULT 'Nhân viên',
    TrangThai   ENUM('Hoạt động', 'Bị khóa') DEFAULT 'Hoạt động',
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON DELETE SET NULL
);

-- 3. BẢNG KHÁCH HÀNG
CREATE TABLE KhachHang (
    MaKH        INT AUTO_INCREMENT PRIMARY KEY,
    TenKH       VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) UNIQUE NOT NULL,
    Email       VARCHAR(100),
    DiaChi      TEXT,
    NgayDangKy  DATETIME DEFAULT CURRENT_TIMESTAMP,
    DiemTichLuy INT DEFAULT 0
);

-- 4. BẢNG NHÀ CUNG CẤP
CREATE TABLE NhaCungCap (
    MaNCC       INT AUTO_INCREMENT PRIMARY KEY,
    TenNCC      VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15),
    Email       VARCHAR(100),
    DiaChi      TEXT,
    NguoiLienHe VARCHAR(100),
    TrangThai   ENUM('Đang hợp tác', 'Ngừng hợp tác') DEFAULT 'Đang hợp tác'
);

-- 5. BẢNG DANH MỤC SẢN PHẨM
CREATE TABLE DanhMuc (
    MaDM  INT AUTO_INCREMENT PRIMARY KEY,
    TenDM VARCHAR(100) NOT NULL
);

-- 6. BẢNG SẢN PHẨM
CREATE TABLE SanPham (
    MaSP            INT AUTO_INCREMENT PRIMARY KEY,
    TenSP           VARCHAR(255) NOT NULL,
    MaDM            INT,
    HinhAnh         VARCHAR(255),
    GiaBan          DECIMAL(15,2) NOT NULL,
    ThoiGianBaoHanh INT DEFAULT 12,
    SoLuongTon      INT DEFAULT 0,
    TrangThai       ENUM('Đang bán', 'Ngừng bán', 'Hết hàng') DEFAULT 'Đang bán',
    FOREIGN KEY (MaDM) REFERENCES DanhMuc(MaDM) ON DELETE SET NULL
);

-- 7. BẢNG KHUYẾN MÃI
CREATE TABLE KhuyenMai (
    MaKM            INT AUTO_INCREMENT PRIMARY KEY,
    TenKM			VARCHAR(255),
    LoaiGiam        ENUM('Phần trăm', 'Tiền mặt') DEFAULT 'Phần trăm',
    GiaTri          DECIMAL(15,2) NOT NULL,          -- % hoặc số tiền tùy LoaiGiam
    GiamToiDa       DECIMAL(15,2),                   -- Giới hạn giảm tối đa (áp dụng khi giảm %)
    DonHangToiThieu DECIMAL(15,2) DEFAULT 0,         -- Giá trị đơn hàng tối thiểu để áp dụng
    NgayBatDau      DATETIME DEFAULT CURRENT_TIMESTAMP,
    NgayKetThuc     DATETIME NOT NULL,
    TrangThai       ENUM('Đang áp dụng', 'Hết hạn', 'Tạm dừng') DEFAULT 'Đang áp dụng'
);

-- 8. BẢNG HÓA ĐƠN BÁN HÀNG
CREATE TABLE HoaDon (
    MaHD          INT AUTO_INCREMENT PRIMARY KEY,
    MaNV          INT,                              -- Nhân viên lập hóa đơn
    MaKH          INT,                              -- NULL nếu khách vãng lai
    MaKM          INT,                              -- NULL nếu không áp dụng KM
    NgayLap       DATETIME DEFAULT CURRENT_TIMESTAMP,
    TongTienGoc   DECIMAL(15,2) NOT NULL,           -- Tổng trước khi giảm
    SoTienGiam    DECIMAL(15,2) DEFAULT 0,          -- Tiền giảm từ khuyến mãi
    DiemSuDung    INT DEFAULT 0,                    -- Số điểm KH dùng lần này
    SoTienTuDiem  DECIMAL(15,2) DEFAULT 0,          -- Tiền quy đổi từ điểm (1 điểm = 1đ)
    TongThanhToan DECIMAL(15,2) NOT NULL,           -- TongTienGoc - SoTienGiam - SoTienTuDiem
    PhuongThucTT  ENUM('Tiền mặt', 'Chuyển khoản', 'Thẻ', 'Ví điện tử') DEFAULT 'Tiền mặt',
    TienKhachDua  DECIMAL(15,2),                    -- Dùng cho thanh toán tiền mặt
    TienThua      DECIMAL(15,2),
    TrangThai     ENUM('Hoàn thành', 'Đã hủy', 'Đang xử lý') DEFAULT 'Đang xử lý',
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)  ON DELETE SET NULL,
    FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH) ON DELETE SET NULL,
    FOREIGN KEY (MaKM) REFERENCES KhuyenMai(MaKM) ON DELETE SET NULL
);

-- 9. BẢNG CHI TIẾT HÓA ĐƠN
CREATE TABLE ChiTietHoaDon (
    MaCTHD    INT AUTO_INCREMENT PRIMARY KEY,
    MaHD      INT NOT NULL,
    MaSP      INT NOT NULL,
    SoLuong   INT NOT NULL,
    DonGia    DECIMAL(15,2) NOT NULL,               -- Giá tại thời điểm bán
    ThanhTien DECIMAL(15,2) NOT NULL,               -- SoLuong * DonGia
    FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD)  ON DELETE CASCADE,
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

-- 10. BẢNG QUẢN LÝ KHO
CREATE TABLE QuanLyKho (
    MaNhapKho INT AUTO_INCREMENT PRIMARY KEY,
    MaNV INT,
    MaNCC INT NOT NULL,
    NgayNhap DATETIME,
    TongTien DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON DELETE SET NULL,
    FOREIGN KEY (MaNCC) REFERENCES NhaCungCap(MaNCC)
);

CREATE TABLE ChiTietNhapKho (
    MaCTNK INT AUTO_INCREMENT PRIMARY KEY,
    MaNhapKho INT NOT NULL,
    MaSP INT NOT NULL,
    SoLuongNhap INT NOT NULL,
    DonGiaNhap DECIMAL(15,2) NOT NULL,
    ThanhTien DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (MaNhapKho) REFERENCES QuanLyKho(MaNhapKho) ON DELETE CASCADE,
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

-- 11. BẢNG LỊCH SỬ ĐIỂM (Tích hợp trong quản lý khách hàng)
CREATE TABLE LichSuDiem (
    MaLS         INT AUTO_INCREMENT PRIMARY KEY,
    MaKH         INT NOT NULL,
    MaHD         INT,                               -- Hóa đơn phát sinh điểm
    LoaiGiaoDich ENUM('Cộng điểm', 'Trừ điểm') NOT NULL,
    SoDiem       INT NOT NULL,
    DiemConLai   INT NOT NULL,
    GhiChu       VARCHAR(255),
    ThoiGian     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH) ON DELETE CASCADE,
    FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD)    ON DELETE SET NULL
);

-- 12. BẢNG CHẤM CÔNG NHÂN VIÊN
CREATE TABLE ChamCong (
    MaChamCong   INT AUTO_INCREMENT PRIMARY KEY,
    MaNV         INT NOT NULL,
    NgayChamCong DATE NOT NULL,
    GioVao       TIME,
	AnhCheckIn LONGTEXT NULL,
    GioRa        TIME,
    AnhCheckOut LONGTEXT NULL,
    TrangThai    ENUM('Đúng giờ', 'Đi trễ', 'Về sớm', 'Vắng mặt', 'Nghỉ phép') DEFAULT 'Đúng giờ',
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV) ON DELETE CASCADE,
    UNIQUE KEY unique_chamcong (MaNV, NgayChamCong) -- Mỗi NV chỉ 1 bản ghi/ngày
);
-- 1. Thêm nhân viên quản trị
INSERT INTO NhanVien (TenNV, SoDienThoai, Email, DiaChi, NgayVaoLam, TrangThai)
VALUES ('Hoang Nam', '0789105373', 'admin@gmail.com', 'Hà Nam', CURDATE(), 'Đang làm việc');

-- 2. Thêm tài khoản admin liên kết với nhân viên vừa tạo
INSERT INTO TaiKhoan (TenDangNhap, MatKhau, MaNV, Quyen, TrangThai)
VALUES ('admin', '123456', LAST_INSERT_ID(), 'Admin', 'Hoạt động');

select * from NhanVien;
select * from TaiKhoan;

DROP DATABASE quanlycuahanggiadung;
