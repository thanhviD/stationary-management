-- ============================================================================
-- VPP MART - QUAN LY BAN VAN PHONG PHAM
-- Script khoi tao CSDL SQL Server (chay trong SSMS / sqlcmd)
-- Tao database 'QuanLyBanVanPhongPham' (neu chua co) + 9 bang + du lieu mau
-- + thu tuc luu tru sp_DangKyTaiKhoan (dung cho dang ky tai khoan / CallableStatement).
-- Du lieu ngay thang tinh tuong doi theo GETDATE() tai thoi diem chay.
-- ============================================================================
IF DB_ID(N'QuanLyBanVanPhongPham') IS NULL
BEGIN
    CREATE DATABASE QuanLyBanVanPhongPham;
END
GO

USE QuanLyBanVanPhongPham;
GO

-- ============================================================================
-- VPP MART - QUAN LY BAN VAN PHONG PHAM
-- Mo hinh co so du lieu quan he (9 bang)
-- Chay truc tiep tren SQL Server 2016+ hoac H2 (MODE=MSSQLServer)
-- ============================================================================

-- 1. Loai san pham / nghanh hang
CREATE TABLE LoaiSanPham (
    MaLoai      INT IDENTITY(1,1) NOT NULL,
    TenLoai     NVARCHAR(100) NOT NULL,
    MoTa        NVARCHAR(255) NULL,
    TrangThai   BIT NOT NULL DEFAULT 1,
    CONSTRAINT PK_LoaiSanPham PRIMARY KEY (MaLoai),
    CONSTRAINT UQ_LoaiSanPham_TenLoai UNIQUE (TenLoai)
);

-- 2. Nha cung cap
CREATE TABLE NhaCungCap (
    MaNCC       INT IDENTITY(1,1) NOT NULL,
    TenNCC      NVARCHAR(150) NOT NULL,
    NguoiLienHe NVARCHAR(100) NULL,
    DienThoai   VARCHAR(20) NULL,
    Email       VARCHAR(100) NULL,
    DiaChi      NVARCHAR(255) NULL,
    TrangThai   BIT NOT NULL DEFAULT 1,
    CONSTRAINT PK_NhaCungCap PRIMARY KEY (MaNCC)
);

-- 3. Khach hang
CREATE TABLE KhachHang (
    MaKH        INT IDENTITY(1,1) NOT NULL,
    TenKH       NVARCHAR(150) NOT NULL,
    DienThoai   VARCHAR(20) NULL,
    Email       VARCHAR(100) NULL,
    DiaChi      NVARCHAR(255) NULL,
    LoaiKH      NVARCHAR(20) NOT NULL DEFAULT N'Bán lẻ',
    DiemTichLuy INT NOT NULL DEFAULT 0,
    NgayTao     DATETIME NOT NULL DEFAULT GETDATE(),
    TrangThai   BIT NOT NULL DEFAULT 1,
    CONSTRAINT PK_KhachHang PRIMARY KEY (MaKH),
    CONSTRAINT CK_KhachHang_LoaiKH CHECK (LoaiKH IN (N'Bán lẻ', N'Bán buôn')),
    CONSTRAINT CK_KhachHang_DiemTichLuy CHECK (DiemTichLuy >= 0)
);

-- 4. Nhan vien
CREATE TABLE NhanVien (
    MaNV        INT IDENTITY(1,1) NOT NULL,
    TenNV       NVARCHAR(100) NOT NULL,
    GioiTinh    NVARCHAR(10) NULL,
    NgaySinh    DATE NULL,
    DienThoai   VARCHAR(20) NULL,
    Email       VARCHAR(100) NULL,
    DiaChi      NVARCHAR(255) NULL,
    ChucVu      NVARCHAR(50) NULL,
    TenDangNhap VARCHAR(50) NOT NULL,
    MatKhau     VARCHAR(64) NOT NULL,
    VaiTro      NVARCHAR(20) NOT NULL DEFAULT N'Nhân viên',
    NgayVaoLam  DATE NULL,
    TrangThai   BIT NOT NULL DEFAULT 1,
    CONSTRAINT PK_NhanVien PRIMARY KEY (MaNV),
    CONSTRAINT UQ_NhanVien_TenDangNhap UNIQUE (TenDangNhap),
    CONSTRAINT CK_NhanVien_GioiTinh CHECK (GioiTinh IS NULL OR GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    CONSTRAINT CK_NhanVien_VaiTro CHECK (VaiTro IN (N'Quản lý', N'Nhân viên'))
);

-- 5. San pham (van phong pham)
CREATE TABLE SanPham (
    MaSP        INT IDENTITY(1,1) NOT NULL,
    TenSP       NVARCHAR(150) NOT NULL,
    MaLoai      INT NOT NULL,
    MaNCC       INT NULL,
    DonViTinh   NVARCHAR(30) NOT NULL,
    GiaNhap     DECIMAL(18,2) NOT NULL,
    GiaBan      DECIMAL(18,2) NOT NULL,
    SoLuongTon  INT NOT NULL DEFAULT 0,
    MucToiThieu INT NOT NULL DEFAULT 5,
    ViTriKho    NVARCHAR(50) NULL,
    HinhAnh     NVARCHAR(255) NULL,
    MoTa        NVARCHAR(500) NULL,
    TrangThai   BIT NOT NULL DEFAULT 1,
    CONSTRAINT PK_SanPham PRIMARY KEY (MaSP),
    CONSTRAINT FK_SanPham_LoaiSanPham FOREIGN KEY (MaLoai) REFERENCES LoaiSanPham (MaLoai),
    CONSTRAINT FK_SanPham_NhaCungCap FOREIGN KEY (MaNCC) REFERENCES NhaCungCap (MaNCC),
    CONSTRAINT CK_SanPham_GiaNhap CHECK (GiaNhap >= 0),
    CONSTRAINT CK_SanPham_GiaBan CHECK (GiaBan >= 0),
    CONSTRAINT CK_SanPham_SoLuongTon CHECK (SoLuongTon >= 0),
    CONSTRAINT CK_SanPham_MucToiThieu CHECK (MucToiThieu >= 0)
);
CREATE INDEX IX_SanPham_TenSP ON SanPham (TenSP);
CREATE INDEX IX_SanPham_MaLoai ON SanPham (MaLoai);
CREATE INDEX IX_SanPham_MaNCC ON SanPham (MaNCC);

-- 6. Hoa don ban hang
CREATE TABLE HoaDon (
    MaHD         INT IDENTITY(1,1) NOT NULL,
    MaNV         INT NOT NULL,
    MaKH         INT NULL,
    NgayLap      DATETIME NOT NULL DEFAULT GETDATE(),
    TongTien     DECIMAL(18,2) NOT NULL,
    GiamGia      DECIMAL(5,2) NOT NULL DEFAULT 0,
    ThanhTien    DECIMAL(18,2) NOT NULL,
    PhuongThucTT NVARCHAR(20) NOT NULL DEFAULT N'Tiền mặt',
    TrangThai    NVARCHAR(20) NOT NULL DEFAULT N'Hoàn thành',
    GhiChu       NVARCHAR(255) NULL,
    CONSTRAINT PK_HoaDon PRIMARY KEY (MaHD),
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien (MaNV),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (MaKH) REFERENCES KhachHang (MaKH),
    CONSTRAINT CK_HoaDon_TongTien CHECK (TongTien >= 0),
    CONSTRAINT CK_HoaDon_GiamGia CHECK (GiamGia >= 0 AND GiamGia <= 100),
    CONSTRAINT CK_HoaDon_ThanhTien CHECK (ThanhTien >= 0),
    CONSTRAINT CK_HoaDon_PhuongThucTT CHECK (PhuongThucTT IN (N'Tiền mặt', N'Chuyển khoản', N'Thẻ')),
    CONSTRAINT CK_HoaDon_TrangThai CHECK (TrangThai IN (N'Hoàn thành', N'Đã hủy'))
);
CREATE INDEX IX_HoaDon_NgayLap ON HoaDon (NgayLap);
CREATE INDEX IX_HoaDon_MaNV ON HoaDon (MaNV);
CREATE INDEX IX_HoaDon_MaKH ON HoaDon (MaKH);

-- 7. Chi tiet hoa don (khoa chinh phuc hop MaHD + MaSP)
CREATE TABLE ChiTietHoaDon (
    MaHD      INT NOT NULL,
    MaSP      INT NOT NULL,
    SoLuong   INT NOT NULL,
    DonGia    DECIMAL(18,2) NOT NULL,
    ThanhTien DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietHoaDon PRIMARY KEY (MaHD, MaSP),
    CONSTRAINT FK_ChiTietHoaDon_HoaDon FOREIGN KEY (MaHD) REFERENCES HoaDon (MaHD),
    CONSTRAINT FK_ChiTietHoaDon_SanPham FOREIGN KEY (MaSP) REFERENCES SanPham (MaSP),
    CONSTRAINT CK_ChiTietHoaDon_SoLuong CHECK (SoLuong > 0),
    CONSTRAINT CK_ChiTietHoaDon_DonGia CHECK (DonGia >= 0),
    CONSTRAINT CK_ChiTietHoaDon_ThanhTien CHECK (ThanhTien >= 0)
);
CREATE INDEX IX_ChiTietHoaDon_MaSP ON ChiTietHoaDon (MaSP);

-- 8. Phieu nhap hang
CREATE TABLE PhieuNhap (
    MaPN      INT IDENTITY(1,1) NOT NULL,
    MaNCC     INT NOT NULL,
    MaNV      INT NOT NULL,
    NgayNhap  DATETIME NOT NULL DEFAULT GETDATE(),
    TongTien  DECIMAL(18,2) NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL DEFAULT N'Đã nhập',
    GhiChu    NVARCHAR(255) NULL,
    CONSTRAINT PK_PhieuNhap PRIMARY KEY (MaPN),
    CONSTRAINT FK_PhieuNhap_NhaCungCap FOREIGN KEY (MaNCC) REFERENCES NhaCungCap (MaNCC),
    CONSTRAINT FK_PhieuNhap_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien (MaNV),
    CONSTRAINT CK_PhieuNhap_TongTien CHECK (TongTien >= 0),
    CONSTRAINT CK_PhieuNhap_TrangThai CHECK (TrangThai IN (N'Đã nhập', N'Đã hủy'))
);
CREATE INDEX IX_PhieuNhap_NgayNhap ON PhieuNhap (NgayNhap);
CREATE INDEX IX_PhieuNhap_MaNCC ON PhieuNhap (MaNCC);
CREATE INDEX IX_PhieuNhap_MaNV ON PhieuNhap (MaNV);

-- 9. Chi tiet phieu nhap (khoa chinh phuc hop MaPN + MaSP)
CREATE TABLE ChiTietPhieuNhap (
    MaPN        INT NOT NULL,
    MaSP        INT NOT NULL,
    SoLuong     INT NOT NULL,
    DonGiaNhap  DECIMAL(18,2) NOT NULL,
    ThanhTien   DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietPhieuNhap PRIMARY KEY (MaPN, MaSP),
    CONSTRAINT FK_ChiTietPhieuNhap_PhieuNhap FOREIGN KEY (MaPN) REFERENCES PhieuNhap (MaPN),
    CONSTRAINT FK_ChiTietPhieuNhap_SanPham FOREIGN KEY (MaSP) REFERENCES SanPham (MaSP),
    CONSTRAINT CK_ChiTietPhieuNhap_SoLuong CHECK (SoLuong > 0),
    CONSTRAINT CK_ChiTietPhieuNhap_DonGiaNhap CHECK (DonGiaNhap >= 0),
    CONSTRAINT CK_ChiTietPhieuNhap_ThanhTien CHECK (ThanhTien >= 0)
);
CREATE INDEX IX_ChiTietPhieuNhap_MaSP ON ChiTietPhieuNhap (MaSP);
GO

-- ============================================================================
-- VPP MART - DU LIEU MAU (sinh tu dong boi database/generate_seed.py)
-- Cac token {{NOW_MINUS_DAYS:n}}, {{NOW_MINUS_HOURS:n}}, {{NOW_MINUS_MINUTES:n}}, {{TODAY_MINUS_MINUTES:n}},
-- {{DATE_MINUS_DAYS:n}} duoc thay the khi chay (xem DatabaseInitializer / database/build_sql.py)
-- ============================================================================

-- 1. LoaiSanPham
INSERT INTO LoaiSanPham (TenLoai, MoTa, TrangThai) VALUES
    (N'Bút viết', N'Bút bi, bút gel, bút chì, bút xoá, bút dạ quang,...', 1),
    (N'Vở - Sổ tay', N'Vở học sinh, vở Campus, sổ tay, sổ ghi chép', 1),
    (N'Giấy in - Giấy văn phòng', N'Giấy A4, A3, giấy note, giấy nhớ', 1),
    (N'Dụng cụ học tập', N'Thước, êke, compa, tẩy, hộp bút, máy tính khoa học', 1),
    (N'Dụng cụ văn phòng', N'Bấm kim, ghim, kẹp bướm, băng dính, kéo, hồ dán', 1),
    (N'Mực in - Hộp mực', N'Hộp mực laser, mực in phun cho máy in văn phòng', 1),
    (N'File - Bìa hồ sơ', N'File lưu tài liệu, bìa lá, kẹp file', 1),
    (N'Máy tính - Thiết bị văn phòng', N'Máy tính cầm tay, máy tính bàn, đục lỗ, khay tài liệu', 1);

-- 2. NhaCungCap
INSERT INTO NhaCungCap (TenNCC, NguoiLienHe, DienThoai, Email, DiaChi, TrangThai) VALUES
    (N'Công ty CP Văn phòng phẩm Hồng Hà', N'Nguyễn Thị Hoa', N'024.3822.4156', N'hongha@vanphongpham.vn', N'Số 25 Lý Thường Kiệt, Q. Hoàn Kiếm, Hà Nội', 1),
    (N'Công ty CP Tập đoàn Thiên Long', N'Trần Minh Quân', N'028.3855.4780', N'kinhdoanh@thienlong.vn', N'Lô 68 Đường số 2, KCN Tân Tạo, Q. Bình Tân, TP.HCM', 1),
    (N'Công ty CP Văn phòng phẩm Cửu Long', N'Lê Thị Thu Hằng', N'0296.3836.658', N'cuulongvpp@cuulong.vn', N'Số 10 Lê Lợi, TP. Long Xuyên, An Giang', 1),
    (N'Công ty TNHH Văn phòng phẩm Đức Long', N'Phạm Duy Khánh', N'024.3562.7788', N'duc_long.vpp@gmail.com', N'Số 88 Nguyễn Trãi, Q. Thanh Xuân, Hà Nội', 1),
    (N'Công ty CP Giấy Bãi Bằng', N'Đỗ Thị Ngọc', N'0210.3832.136', N'giaybaibang@vppm.vn', N'Xã Phù Ninh, Huyện Phù Ninh, Phú Thọ', 1),
    (N'Công ty TNHH XNK Văn phòng phẩm An Lộc', N'Võ Thành Nam', N'028.3822.1926', N'info@anlocvpp.vn', N'Số 45 Cách Mạng Tháng 8, Q.3, TP.HCM', 1),
    (N'Công ty TNHH TM DV Kỹ thuật Tân Việt', N'Nguyễn Văn Sơn', N'028.3865.4562', N'cskh@tanviet.com.vn', N'Số 68 Lê Văn Chí, TP. Thủ Đức, TP.HCM', 1),
    (N'Công ty CP Văn phòng phẩm Bến Nghé', N'Trần Hoàng Yến', N'028.3822.1234', N'bennghevpp@bennghe.vn', N'Số 126 Nguyễn Thị Minh Khai, Q.3, TP.HCM', 1);

-- 3. KhachHang
INSERT INTO KhachHang (TenKH, DienThoai, Email, DiaChi, LoaiKH, DiemTichLuy, NgayTao, TrangThai) VALUES
    (N'Trường THPT Nguyễn Du', N'024.3943.1122', N'thptnguyendu@gmail.com', N'139 Nguyễn Trãi, Thanh Xuân, Hà Nội', N'Bán buôn', 1313, CAST(DATEADD(DAY, -420, GETDATE()) AS DATE), 1),
    (N'Công ty TNHH Phát Đạt', N'024.3765.8899', N'lienhe@phatdat.vn', N'88 Láng Hạ, Đống Đa, Hà Nội', N'Bán buôn', 1498, CAST(DATEADD(DAY, -380, GETDATE()) AS DATE), 1),
    (N'Văn phòng luật sư Minh Tâm', N'0912.345.678', N'minhtamlaw@gmail.com', N'25 Tràng Tiền, Hoàn Kiếm, Hà Nội', N'Bán lẻ', 329, CAST(DATEADD(DAY, -310, GETDATE()) AS DATE), 1),
    (N'Công ty CP Xây dựng Hòa Bình', N'028.3862.1133', N'vanthu@hoabinh.vn', N'235 Quốc lộ 1A, Q.12, TP.HCM', N'Bán buôn', 540, CAST(DATEADD(DAY, -365, GETDATE()) AS DATE), 1),
    (N'Trường Tiểu học Lê Quý Đôn', N'024.3856.2434', N'thlequydon@gmail.com', N'45 Thái Hà, Đống Đa, Hà Nội', N'Bán buôn', 410, CAST(DATEADD(DAY, -290, GETDATE()) AS DATE), 1),
    (N'Công ty TNHH Truyền thông Sao Mai', N'024.3773.9911', N'saomai.media@gmail.com', N'17 Nguyễn Văn Cừ, Long Biên, Hà Nội', N'Bán lẻ', 219, CAST(DATEADD(DAY, -250, GETDATE()) AS DATE), 1),
    (N'Anh Nguyễn Văn Hùng', N'0987.123.456', N'hungnv@gmail.com', N'52 Chùa Bộc, Đống Đa, Hà Nội', N'Bán lẻ', 121, CAST(DATEADD(DAY, -200, GETDATE()) AS DATE), 1),
    (N'Chị Trần Thị Lan', N'0904.567.890', N'lantran@gmail.com', N'103 Xã Đàn, Đống Đa, Hà Nội', N'Bán lẻ', 40, CAST(DATEADD(DAY, -180, GETDATE()) AS DATE), 1),
    (N'Công ty CP Đầu tư Thăng Long', N'024.3936.8888', N'thanglong.invest@gmail.com', N'22 Lê Trọng Tấn, Thanh Xuân, Hà Nội', N'Bán buôn', 433, CAST(DATEADD(DAY, -150, GETDATE()) AS DATE), 1),
    (N'Trung tâm Anh ngữ Apollo', N'028.3824.0101', N'info@apollo.edu.vn', N'56 Nguyễn Thị Minh Khai, Q.1, TP.HCM', N'Bán buôn', 190, CAST(DATEADD(DAY, -120, GETDATE()) AS DATE), 1),
    (N'Bệnh viện Đa khoa Đức Giang', N'024.3827.1234', N'vattutt@benhvienducgiang.vn', N'54 Trường Lâm, Long Biên, Hà Nội', N'Bán buôn', 95, CAST(DATEADD(DAY, -95, GETDATE()) AS DATE), 1),
    (N'Cô Lê Thị Mai', N'0916.789.012', N'maile91@gmail.com', N'9 Phan Đình Giót, Thanh Xuân, Hà Nội', N'Bán lẻ', 137, CAST(DATEADD(DAY, -60, GETDATE()) AS DATE), 1);

-- 4. NhanVien (mat khau: 123456 - da bam SHA-256)
INSERT INTO NhanVien (TenNV, GioiTinh, NgaySinh, DienThoai, Email, DiaChi, ChucVu, TenDangNhap, MatKhau, VaiTro, NgayVaoLam, TrangThai) VALUES
    (N'Nguyễn Văn An', N'Nam', '1985-03-12', N'0903.112.233', N'an.nguyen@vppmart.vn', N'12 Nguyễn Chí Thanh, Đống Đa, Hà Nội', N'Quản lý cửa hàng', N'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Quản lý', '2018-05-02', 1),
    (N'Trần Thị Bích', N'Nữ', '1994-07-21', N'0912.234.567', N'bich.tran@vppmart.vn', N'45 Trần Đại Nghĩa, Hai Bà Trưng, Hà Nội', N'Nhân viên bán hàng', N'nv01', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên', '2021-08-16', 1),
    (N'Lê Hoàng Cường', N'Nam', '1996-11-02', N'0988.345.678', N'cuong.le@vppmart.vn', N'78 Tây Sơn, Đống Đa, Hà Nội', N'Nhân viên bán hàng', N'nv02', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên', '2022-02-14', 1),
    (N'Phạm Thị Dung', N'Nữ', '1992-01-30', N'0977.456.789', N'dung.pham@vppmart.vn', N'19 Giải Phóng, Hoàng Mai, Hà Nội', N'Kế toán - Thu ngân', N'nv03', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên', '2020-06-01', 1),
    (N'Hoàng Văn Dũng', N'Nam', '1989-09-09', N'0936.567.890', N'dung.hoang@vppmart.vn', N'33 Phạm Văn Đồng, Cầu Giấy, Hà Nội', N'Thủ kho', N'nv04', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên', '2019-10-10', 1),
    (N'Vũ Thị Hạnh', N'Nữ', '1998-05-17', N'0968.678.901', N'hanh.vu@vppmart.vn', N'6 Lạc Long Quân, Tây Hồ, Hà Nội', N'Nhân viên bán hàng', N'nv05', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên', '2023-04-03', 0);

-- 5. SanPham
INSERT INTO SanPham (TenSP, MaLoai, MaNCC, DonViTinh, GiaNhap, GiaBan, SoLuongTon, MucToiThieu, ViTriKho, HinhAnh, MoTa, TrangThai) VALUES
    (N'Bút bi Thiên Long TL-027', 1, 2, N'Cây', 3500, 5000, 120, 20, N'Kệ A1', N'images/products/sp01.png', N'Bút bi mực xanh ngòi 0.7mm, viết êm, nét đều, phù hợp văn phòng và học sinh.', 1),
    (N'Bút bi Thiên Long TL-08', 1, 2, N'Cây', 4000, 6000, 80, 20, N'Kệ A1', N'images/products/sp02.png', N'Bút bi mực xanh ngòi 0.8mm, thân lục giác chống trượt.', 1),
    (N'Bút gel Thiên Long Gel-02', 1, 2, N'Cây', 7000, 11000, 45, 15, N'Kệ A1', N'images/products/sp03.png', N'Bút gel mực đen, ngòi 0.5mm, mực ra đều, nét mượt.', 1),
    (N'Bút chì gỗ 2B Deli', 1, 4, N'Cây', 2500, 4000, 150, 30, N'Kệ A1', N'images/products/sp04.png', N'Bút chì gỗ 2B thân tròn, có tẩy đính đuôi.', 1),
    (N'Bút lông bảng Thiên Long WB-03', 1, 2, N'Cây', 12000, 18000, 8, 10, N'Kệ A2', N'images/products/sp05.png', N'Bút dạ bảng mực xanh, đầu dẹt, xoá nhanh, dùng cho bảng trắng.', 1),
    (N'Bút xoá Thiên Long TL-XO', 1, 2, N'Cây', 9000, 14000, 0, 10, N'Kệ A2', N'images/products/sp06.png', N'Bút xoá nước đầu dẹt, mực trắng, che phủ tốt.', 1),
    (N'Bút dạ quang Deli 5 màu', 1, 4, N'Bộ', 8000, 12000, 36, 10, N'Kệ A2', N'images/products/sp07.png', N'Bộ 5 bút dạ quang đánh dấu nhiều màu, mực huỳnh quang.', 1),
    (N'Vở Campus 200 trang', 2, 3, N'Quyển', 22000, 30000, 200, 40, N'Kệ B1', N'images/products/sp08.png', N'Vở Campus A5 200 trang, giấy trắng mịn chống loá, kẻ ngang.', 1),
    (N'Vở ô ly Hồng Hà 96 trang', 2, 1, N'Quyển', 6500, 9500, 300, 50, N'Kệ B1', N'images/products/sp09.png', N'Vở ô ly 4 ô dành cho tiểu học, bìa ép kiếng, 96 trang.', 1),
    (N'Vở kẻ ngang Hồng Hà 200 trang', 2, 1, N'Quyển', 12000, 17000, 90, 20, N'Kệ B1', N'images/products/sp10.png', N'Vở học sinh 200 trang, giấy trắng, kẻ ngang rõ.', 1),
    (N'Sổ tay A5 bìa da', 2, 5, N'Quyển', 35000, 55000, 18, 10, N'Kệ B2', N'images/products/sp11.png', N'Sổ tay bìa da PU cao cấp, 200 trang, có dây đánh dấu.', 1),
    (N'Sổ ghi chép A4 200 trang', 2, 5, N'Quyển', 38000, 52000, 25, 8, N'Kệ B2', N'images/products/sp12.png', N'Sổ ghi chép kích thước A4, bìa cứng, 200 trang.', 1),
    (N'Giấy A4 Double A 70gsm', 3, 6, N'Ram', 58000, 72000, 85, 20, N'Kệ C1', N'images/products/sp13.png', N'Giấy in A4 70gsm, 500 tờ/ram, trắng sáng, không kẹt máy in.', 1),
    (N'Giấy A4 Bãi Bằng 70gsm', 3, 5, N'Ram', 52000, 66000, 10, 15, N'Kệ C1', N'images/products/sp14.png', N'Giấy in A4 Bãi Bằng 70gsm, 500 tờ/ram, độ trắng tự nhiên.', 1),
    (N'Giấy A3 Double A 80gsm', 3, 6, N'Ram', 110000, 140000, 22, 10, N'Kệ C2', N'images/products/sp15.png', N'Giấy in A3 80gsm, 500 tờ/ram, phù hợp in bản vẽ, biểu mẫu.', 1),
    (N'Giấy note Sticky 76x76', 3, 4, N'Xấp', 7000, 11000, 60, 15, N'Kệ C2', N'images/products/sp16.png', N'Giấy nhớ 5 màu, 100 tờ/xấp, keo dán tiện lợi.', 1),
    (N'Thước kẻ nhựa 30cm', 4, 4, N'Cái', 4000, 7000, 70, 15, N'Kệ D1', N'images/products/sp17.png', N'Thước kẻ nhựa dẻo 30cm, vạch chia rõ ràng.', 1),
    (N'Êke nhựa 45 độ', 4, 4, N'Cái', 3500, 6000, 40, 10, N'Kệ D1', N'images/products/sp18.png', N'Êke nhựa 45 độ dài 21cm, nhựa trong.', 1),
    (N'Tẩy trắng Pentel', 4, 6, N'Cục', 4500, 7000, 55, 10, N'Kệ D1', N'images/products/sp19.png', N'Tẩy trắng Pentel, lau sạch, không để lại vết bẩn.', 1),
    (N'Compa học sinh Deli', 4, 4, N'Cái', 9000, 14000, 25, 8, N'Kệ D1', N'images/products/sp20.png', N'Compa kim loại kèm ngòi chì, dùng cho hình học.', 1),
    (N'Hộp bút vải 2 ngăn', 4, 3, N'Cái', 28000, 45000, 5, 8, N'Kệ D2', N'images/products/sp21.png', N'Hộp bút vải canvas khóa kéo, 2 ngăn tiện dụng.', 1),
    (N'Máy tính Casio FX-580VN X', 8, 7, N'Cái', 520000, 610000, 12, 5, N'Tủ E1', N'images/products/sp22.png', N'Máy tính khoa học 580 hàm, màn hình lớn, phím tiếng Việt.', 1),
    (N'Bấm kim Deli 24/6', 5, 4, N'Cái', 18000, 28000, 30, 8, N'Kệ D2', N'images/products/sp23.png', N'Bấm kim kim loại dùng ghim 24/6, bấm 20 tờ/lần.', 1),
    (N'Ghim bấm 24/6 (hộp 1000 cái)', 5, 4, N'Hộp', 7000, 11000, 12, 15, N'Kệ D2', N'images/products/sp24.png', N'Ghim bấm 24/6, hộp 1000 cái, thép không gỉ.', 1),
    (N'Kẹp bướm 25mm (hộp 12 cái)', 5, 4, N'Hộp', 12000, 18000, 35, 10, N'Kệ D3', N'images/products/sp25.png', N'Kẹp bướm 25mm, hộp 12 cái, kẹp chắc tay.', 1),
    (N'Băng dính trong 1.8cm', 5, 4, N'Cuộn', 3500, 6000, 48, 12, N'Kệ D3', N'images/products/sp26.png', N'Băng dính trong suốt 1.8cm x 20m, bám dính tốt.', 1),
    (N'Hồ dán khô Deli 21g', 5, 4, N'Lọ', 6000, 10000, 28, 8, N'Kệ D3', N'images/products/sp27.png', N'Hồ dán khô Deli 21g, khô nhanh, không mùi khó chịu.', 1),
    (N'Kéo văn phòng Deli 17cm', 5, 4, N'Cái', 15000, 24000, 14, 6, N'Kệ D3', N'images/products/sp28.png', N'Kéo thép không gỉ, cán nhựa êm tay, lưỡi 17cm.', 1),
    (N'Hộp mực in HP 85A', 6, 7, N'Hộp', 185000, 245000, 9, 5, N'Tủ E1', N'images/products/sp29.png', N'Hộp mực laser HP 85A (CC85A) chính hãng, 1600 trang.', 1),
    (N'Hộp mực in Canon 12A', 6, 7, N'Hộp', 175000, 230000, 0, 4, N'Tủ E1', N'images/products/sp30.png', N'Hộp mực laser Canon 12A (Cartridge 303), 2000 trang.', 1),
    (N'Mực in phun Epson 003', 6, 7, N'Lọ', 95000, 125000, 16, 6, N'Tủ E1', N'images/products/sp31.png', N'Mực in phun màu đen Epson 003, chai 65ml.', 1),
    (N'File lưu hồ sơ A4 8cm', 7, 8, N'Cái', 12000, 18000, 42, 10, N'Kệ F1', N'images/products/sp32.png', N'File lưu tài liệu gáy 8cm, bìa giấy cứng, lưu 500 tờ.', 1),
    (N'File lưu hồ sơ A4 5cm', 7, 8, N'Cái', 9000, 14000, 30, 10, N'Kệ F1', N'images/products/sp33.png', N'File lưu hồ sơ gáy 5cm, 200 tờ, bìa cứng.', 1),
    (N'Bìa lá A4 (xấp 10 tờ)', 7, 8, N'Xấp', 12000, 18000, 28, 8, N'Kệ F1', N'images/products/sp34.png', N'Bìa lá nhựa A4, xấp 10 tờ, nhiều màu.', 1),
    (N'Kẹp file nhựa A4', 7, 8, N'Cái', 18000, 26000, 20, 6, N'Kệ F1', N'images/products/sp35.png', N'Bìa kẹp tài liệu có móc kim loại, chất liệu nhựa.', 1),
    (N'Máy tính để bàn Casio DJ-120D', 8, 7, N'Cái', 320000, 410000, 6, 3, N'Tủ E2', N'images/products/sp36.png', N'Máy tính văn phòng 12 chữ số, phím lớn, nguồn kép.', 1),
    (N'Đục lỗ 2 lỗ Deli', 8, 4, N'Cái', 38000, 55000, 9, 4, N'Tủ E2', N'images/products/sp37.png', N'Đục lỗ 2 lỗ, đục được 25 tờ/lần, thân kim loại.', 1),
    (N'Khay đựng tài liệu 3 tầng', 8, 8, N'Cái', 135000, 185000, 7, 3, N'Tủ E2', N'images/products/sp38.png', N'Khay nhựa để tài liệu 3 tầng, tiết kiệm diện tích.', 1),
    (N'Bảng trắng treo tường 60x90cm', 8, 8, N'Cái', 240000, 320000, 4, 3, N'Tủ E3', N'images/products/sp39.png', N'Bảng trắng từ tính, khung nhôm, kèm khay bút.', 1),
    (N'Bút màu sáp 12 màu', 4, 3, N'Hộp', 18000, 26000, 5, 5, N'Kệ D2', N'images/products/sp40.png', N'Bút sáp màu 12 màu cho bé (ngừng kinh doanh).', 0);

-- 6. PhieuNhap + 7. ChiTietPhieuNhap
-- PhieuNhap
INSERT INTO PhieuNhap (MaNCC, MaNV, NgayNhap, TongTien, TrangThai, GhiChu) VALUES
    (2, 5, DATEADD(DAY, -44, GETDATE()), 510000, N'Đã nhập', NULL),
    (1, 5, DATEADD(DAY, -40, GETDATE()), 1905000, N'Đã nhập', NULL),
    (4, 5, DATEADD(DAY, -36, GETDATE()), 844000, N'Đã nhập', NULL),
    (5, 5, DATEADD(DAY, -32, GETDATE()), 4888000, N'Đã nhập', NULL),
    (4, 5, DATEADD(DAY, -28, GETDATE()), 353000, N'Đã hủy', N'Hủy do giao nhầm mẫu mã'),
    (8, 5, DATEADD(DAY, -24, GETDATE()), 822000, N'Đã nhập', NULL),
    (3, 5, DATEADD(DAY, -20, GETDATE()), 2808000, N'Đã nhập', NULL),
    (7, 5, DATEADD(DAY, -16, GETDATE()), 2760000, N'Đã nhập', NULL),
    (4, 5, DATEADD(DAY, -12, GETDATE()), 540000, N'Đã nhập', NULL),
    (6, 5, DATEADD(DAY, -8, GETDATE()), 3400000, N'Đã nhập', NULL),
    (7, 5, DATEADD(DAY, -5, GETDATE()), 4590000, N'Đã nhập', NULL),
    (2, 5, DATEADD(DAY, -1, GETDATE()), 340000, N'Đã nhập', NULL);

-- ChiTietPhieuNhap
INSERT INTO ChiTietPhieuNhap (MaPN, MaSP, SoLuong, DonGiaNhap, ThanhTien) VALUES
    (1, 1, 60, 3500, 210000),
    (1, 2, 40, 4000, 160000),
    (1, 3, 20, 7000, 140000),
    (2, 9, 150, 6500, 975000),
    (2, 10, 60, 12000, 720000),
    (2, 16, 30, 7000, 210000),
    (3, 4, 100, 2500, 250000),
    (3, 23, 20, 18000, 360000),
    (3, 28, 10, 15000, 150000),
    (3, 26, 24, 3500, 84000),
    (4, 13, 40, 58000, 2320000),
    (4, 14, 24, 52000, 1248000),
    (4, 15, 12, 110000, 1320000),
    (5, 17, 20, 4000, 80000),
    (5, 18, 15, 3500, 52500),
    (5, 19, 25, 4500, 112500),
    (5, 20, 12, 9000, 108000),
    (6, 32, 25, 12000, 300000),
    (6, 33, 18, 9000, 162000),
    (6, 34, 15, 12000, 180000),
    (6, 35, 10, 18000, 180000),
    (7, 8, 120, 22000, 2640000),
    (7, 21, 6, 28000, 168000),
    (8, 29, 6, 185000, 1110000),
    (8, 30, 4, 175000, 700000),
    (8, 31, 10, 95000, 950000),
    (9, 7, 24, 8000, 192000),
    (9, 25, 20, 12000, 240000),
    (9, 27, 18, 6000, 108000),
    (10, 13, 30, 58000, 1740000),
    (10, 14, 15, 52000, 780000),
    (10, 15, 8, 110000, 880000),
    (11, 22, 6, 520000, 3120000),
    (11, 36, 4, 320000, 1280000),
    (11, 37, 5, 38000, 190000),
    (12, 1, 30, 3500, 105000),
    (12, 2, 20, 4000, 80000),
    (12, 3, 15, 7000, 105000),
    (12, 4, 20, 2500, 50000);

-- 8. HoaDon + 9. ChiTietHoaDon
-- HoaDon
INSERT INTO HoaDon (MaNV, MaKH, NgayLap, TongTien, GiamGia, ThanhTien, PhuongThucTT, TrangThai, GhiChu) VALUES
    (3, 12, DATEADD(HOUR, -1008, GETDATE()), 628000, 0, 628000, N'Tiền mặt', N'Hoàn thành', N'Mua thêm hộp bút tặng kèm'),
    (4, NULL, DATEADD(HOUR, -1006, GETDATE()), 281000, 0, 281000, N'Tiền mặt', N'Hoàn thành', NULL),
    (2, NULL, DATEADD(HOUR, -936, GETDATE()), 646000, 0, 646000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, NULL, DATEADD(HOUR, -912, GETDATE()), 11000, 0, 11000, N'Tiền mặt', N'Hoàn thành', NULL),
    (5, 9, DATEADD(HOUR, -864, GETDATE()), 678000, 0, 678000, N'Chuyển khoản', N'Hoàn thành', N'Khách mua cho văn phòng'),
    (2, 7, DATEADD(HOUR, -862, GETDATE()), 189500, 0, 189500, N'Chuyển khoản', N'Hoàn thành', NULL),
    (5, 7, DATEADD(HOUR, -768, GETDATE()), 24000, 0, 24000, N'Thẻ', N'Hoàn thành', NULL),
    (2, NULL, DATEADD(HOUR, -744, GETDATE()), 216000, 0, 216000, N'Tiền mặt', N'Hoàn thành', NULL),
    (1, 3, DATEADD(HOUR, -720, GETDATE()), 99000, 5, 94050, N'Chuyển khoản', N'Hoàn thành', NULL),
    (4, 2, DATEADD(HOUR, -696, GETDATE()), 699000, 0, 699000, N'Tiền mặt', N'Hoàn thành', NULL),
    (1, NULL, DATEADD(HOUR, -672, GETDATE()), 204500, 0, 204500, N'Chuyển khoản', N'Hoàn thành', NULL),
    (2, NULL, DATEADD(HOUR, -624, GETDATE()), 18000, 0, 18000, N'Tiền mặt', N'Hoàn thành', NULL),
    (3, NULL, DATEADD(HOUR, -600, GETDATE()), 55000, 0, 55000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, 7, DATEADD(HOUR, -552, GETDATE()), 366000, 0, 366000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, NULL, DATEADD(HOUR, -550, GETDATE()), 163000, 0, 163000, N'Chuyển khoản', N'Hoàn thành', N'Thanh toán đủ'),
    (1, NULL, DATEADD(HOUR, -528, GETDATE()), 193000, 0, 193000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (4, 12, DATEADD(HOUR, -504, GETDATE()), 127000, 0, 127000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (1, NULL, DATEADD(HOUR, -502, GETDATE()), 187000, 0, 187000, N'Thẻ', N'Hoàn thành', NULL),
    (1, NULL, DATEADD(HOUR, -384, GETDATE()), 150000, 0, 150000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (3, NULL, DATEADD(HOUR, -360, GETDATE()), 58000, 0, 58000, N'Tiền mặt', N'Hoàn thành', NULL),
    (2, NULL, DATEADD(HOUR, -336, GETDATE()), 234000, 0, 234000, N'Tiền mặt', N'Hoàn thành', N'Thanh toán đủ'),
    (5, NULL, DATEADD(HOUR, -312, GETDATE()), 290000, 0, 290000, N'Tiền mặt', N'Hoàn thành', NULL),
    (2, 9, DATEADD(HOUR, -288, GETDATE()), 439500, 0, 439500, N'Thẻ', N'Hoàn thành', NULL),
    (1, 6, DATEADD(HOUR, -264, GETDATE()), 250000, 0, 250000, N'Tiền mặt', N'Hoàn thành', N'Khách quen'),
    (1, 1, DATEADD(HOUR, -262, GETDATE()), 208000, 10, 187200, N'Tiền mặt', N'Hoàn thành', NULL),
    (5, NULL, DATEADD(HOUR, -240, GETDATE()), 145000, 0, 145000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (2, 12, DATEADD(HOUR, -192, GETDATE()), 388000, 0, 388000, N'Tiền mặt', N'Hoàn thành', NULL),
    (1, NULL, DATEADD(HOUR, -190, GETDATE()), 10000, 0, 10000, N'Tiền mặt', N'Hoàn thành', N'Khách quen'),
    (4, NULL, DATEADD(HOUR, -168, GETDATE()), 563000, 0, 563000, N'Tiền mặt', N'Hoàn thành', NULL),
    (3, NULL, DATEADD(HOUR, -166, GETDATE()), 112000, 0, 112000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, 1, DATEADD(HOUR, -144, GETDATE()), 507000, 10, 456300, N'Thẻ', N'Hoàn thành', NULL),
    (1, NULL, DATEADD(HOUR, -142, GETDATE()), 46000, 0, 46000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, 9, DATEADD(HOUR, -120, GETDATE()), 488000, 0, 488000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, NULL, DATEADD(HOUR, -118, GETDATE()), 664000, 0, 664000, N'Tiền mặt', N'Hoàn thành', NULL),
    (2, 2, DATEADD(HOUR, -96, GETDATE()), 672000, 5, 638400, N'Tiền mặt', N'Đã hủy', N'Khách đổi ý, hủy hóa đơn'),
    (2, 2, DATEADD(HOUR, -94, GETDATE()), 640500, 0, 640500, N'Tiền mặt', N'Hoàn thành', NULL),
    (5, 2, DATEADD(HOUR, -72, GETDATE()), 2866000, 0, 2866000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, NULL, DATEADD(HOUR, -70, GETDATE()), 93000, 0, 93000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (4, 6, DATEADD(HOUR, -48, GETDATE()), 220000, 0, 220000, N'Chuyển khoản', N'Đã hủy', N'Khách đổi ý, hủy hóa đơn'),
    (1, NULL, DATEADD(HOUR, -46, GETDATE()), 84000, 0, 84000, N'Thẻ', N'Hoàn thành', NULL),
    (4, 6, DATEADD(HOUR, -44, GETDATE()), 144000, 0, 144000, N'Tiền mặt', N'Hoàn thành', NULL),
    (4, NULL, DATEADD(HOUR, -24, GETDATE()), 119000, 0, 119000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (4, 2, DATEADD(HOUR, -22, GETDATE()), 180000, 5, 171000, N'Tiền mặt', N'Hoàn thành', N'Xuất hoá đơn công ty'),
    (5, NULL, DATEADD(HOUR, -20, GETDATE()), 28000, 0, 28000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (1, NULL, CASE WHEN DATEADD(MINUTE, -300, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 360 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -300, GETDATE()) END, 76000, 0, 76000, N'Tiền mặt', N'Hoàn thành', NULL),
    (2, NULL, CASE WHEN DATEADD(MINUTE, -240, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 300 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -240, GETDATE()) END, 61000, 0, 61000, N'Tiền mặt', N'Hoàn thành', NULL),
    (5, NULL, CASE WHEN DATEADD(MINUTE, -170, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 230 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -170, GETDATE()) END, 75000, 0, 75000, N'Thẻ', N'Hoàn thành', NULL),
    (5, NULL, CASE WHEN DATEADD(MINUTE, -110, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 170 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -110, GETDATE()) END, 323000, 0, 323000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (3, NULL, CASE WHEN DATEADD(MINUTE, -60, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 120 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -60, GETDATE()) END, 276000, 0, 276000, N'Chuyển khoản', N'Hoàn thành', NULL),
    (5, 2, CASE WHEN DATEADD(MINUTE, -15, GETDATE()) < CAST(GETDATE() AS DATE) THEN DATEADD(SECOND, CAST(DATEDIFF(SECOND, CAST(GETDATE() AS DATE), GETDATE()) * 60.0 / 75 AS INT), CAST(GETDATE() AS DATE)) ELSE DATEADD(MINUTE, -15, GETDATE()) END, 2024000, 0, 2024000, N'Chuyển khoản', N'Hoàn thành', NULL);

-- ChiTietHoaDon
INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES
    (1, 22, 1, 610000, 610000),
    (1, 34, 1, 18000, 18000),
    (2, 29, 1, 245000, 245000),
    (2, 32, 2, 18000, 36000),
    (3, 2, 3, 6000, 18000),
    (3, 18, 3, 6000, 18000),
    (3, 22, 1, 610000, 610000),
    (4, 24, 1, 11000, 11000),
    (5, 2, 9, 6000, 54000),
    (5, 14, 8, 66000, 528000),
    (5, 28, 4, 24000, 96000),
    (6, 3, 1, 11000, 11000),
    (6, 9, 15, 9500, 142500),
    (6, 34, 2, 18000, 36000),
    (7, 28, 1, 24000, 24000),
    (8, 13, 3, 72000, 216000),
    (9, 1, 6, 5000, 30000),
    (9, 16, 3, 11000, 33000),
    (9, 17, 2, 7000, 14000),
    (9, 24, 2, 11000, 22000),
    (10, 1, 10, 5000, 50000),
    (10, 9, 2, 9500, 19000),
    (10, 13, 6, 72000, 432000),
    (10, 14, 3, 66000, 198000),
    (11, 4, 8, 4000, 32000),
    (11, 9, 15, 9500, 142500),
    (11, 27, 3, 10000, 30000),
    (12, 34, 1, 18000, 18000),
    (13, 24, 5, 11000, 55000),
    (14, 5, 3, 18000, 54000),
    (14, 13, 1, 72000, 72000),
    (14, 14, 3, 66000, 198000),
    (14, 20, 3, 14000, 42000),
    (15, 7, 2, 12000, 24000),
    (15, 9, 14, 9500, 133000),
    (15, 26, 1, 6000, 6000),
    (16, 1, 6, 5000, 30000),
    (16, 4, 6, 4000, 24000),
    (16, 14, 2, 66000, 132000),
    (16, 19, 1, 7000, 7000),
    (17, 19, 5, 7000, 35000),
    (17, 23, 2, 28000, 56000),
    (17, 32, 2, 18000, 36000),
    (18, 2, 6, 6000, 36000),
    (18, 3, 1, 11000, 11000),
    (18, 15, 1, 140000, 140000),
    (19, 2, 4, 6000, 24000),
    (19, 13, 1, 72000, 72000),
    (19, 34, 3, 18000, 54000),
    (20, 4, 1, 4000, 4000),
    (20, 5, 3, 18000, 54000),
    (21, 13, 2, 72000, 144000),
    (21, 21, 2, 45000, 90000),
    (22, 1, 5, 5000, 25000),
    (22, 3, 5, 11000, 55000),
    (22, 8, 7, 30000, 210000),
    (23, 1, 9, 5000, 45000),
    (23, 2, 24, 6000, 144000),
    (23, 9, 15, 9500, 142500),
    (23, 26, 10, 6000, 60000),
    (23, 28, 2, 24000, 48000),
    (24, 31, 2, 125000, 250000),
    (25, 9, 12, 9500, 114000),
    (25, 24, 2, 11000, 22000),
    (25, 26, 12, 6000, 72000),
    (26, 2, 2, 6000, 12000),
    (26, 9, 14, 9500, 133000),
    (27, 2, 5, 6000, 30000),
    (27, 5, 3, 18000, 54000),
    (27, 7, 2, 12000, 24000),
    (27, 15, 2, 140000, 280000),
    (28, 1, 2, 5000, 10000),
    (29, 2, 2, 6000, 12000),
    (29, 13, 3, 72000, 216000),
    (29, 21, 2, 45000, 90000),
    (29, 29, 1, 245000, 245000),
    (30, 2, 1, 6000, 6000),
    (30, 3, 5, 11000, 55000),
    (30, 16, 3, 11000, 33000),
    (30, 32, 1, 18000, 18000),
    (31, 14, 6, 66000, 396000),
    (31, 18, 8, 6000, 48000),
    (31, 19, 9, 7000, 63000),
    (32, 1, 1, 5000, 5000),
    (32, 3, 1, 11000, 11000),
    (32, 27, 3, 10000, 30000),
    (33, 4, 18, 4000, 72000),
    (33, 12, 6, 52000, 312000),
    (33, 19, 2, 7000, 14000),
    (33, 27, 9, 10000, 90000),
    (34, 6, 3, 14000, 42000),
    (34, 14, 2, 66000, 132000),
    (34, 29, 2, 245000, 490000),
    (35, 8, 12, 30000, 360000),
    (35, 23, 6, 28000, 168000),
    (35, 34, 8, 18000, 144000),
    (36, 1, 10, 5000, 50000),
    (36, 9, 39, 9500, 370500),
    (36, 37, 4, 55000, 220000),
    (37, 26, 24, 6000, 144000),
    (37, 29, 6, 245000, 1470000),
    (37, 30, 2, 230000, 460000),
    (37, 31, 6, 125000, 750000),
    (37, 33, 3, 14000, 42000),
    (38, 13, 1, 72000, 72000),
    (38, 19, 3, 7000, 21000),
    (39, 8, 7, 30000, 210000),
    (39, 27, 1, 10000, 10000),
    (40, 8, 2, 30000, 60000),
    (40, 28, 1, 24000, 24000),
    (41, 13, 2, 72000, 144000),
    (42, 2, 6, 6000, 36000),
    (42, 16, 5, 11000, 55000),
    (42, 17, 4, 7000, 28000),
    (43, 2, 8, 6000, 48000),
    (43, 3, 4, 11000, 44000),
    (43, 24, 8, 11000, 88000),
    (44, 24, 2, 11000, 22000),
    (44, 26, 1, 6000, 6000),
    (45, 7, 3, 12000, 36000),
    (45, 17, 1, 7000, 7000),
    (45, 24, 3, 11000, 33000),
    (46, 6, 2, 14000, 28000),
    (46, 16, 3, 11000, 33000),
    (47, 4, 5, 4000, 20000),
    (47, 24, 5, 11000, 55000),
    (48, 1, 4, 5000, 20000),
    (48, 3, 3, 11000, 33000),
    (48, 8, 9, 30000, 270000),
    (49, 8, 8, 30000, 240000),
    (49, 32, 2, 18000, 36000),
    (50, 6, 6, 14000, 84000),
    (50, 12, 12, 52000, 624000),
    (50, 14, 6, 66000, 396000),
    (50, 30, 4, 230000, 920000);
GO

-- ============================================================================
-- VPP MART - THU TUC LUU TRU (SQL Server 2016+)
-- sp_DangKyTaiKhoan: dang ky tai khoan nhan vien moi (mat khau da bam SHA-256)
-- Tra ve MaNV vua tao qua gia tri RETURN (doc bang CallableStatement "{? = call ...}")
-- Luu y: khong dat dau ; ben trong than thu tuc de bo tach cau lenh cua ung dung doc duoc.
-- ============================================================================
DROP PROCEDURE IF EXISTS dbo.sp_DangKyTaiKhoan
GO
CREATE PROCEDURE dbo.sp_DangKyTaiKhoan
    @TenNV NVARCHAR(100),
    @TenDangNhap VARCHAR(50),
    @MatKhau VARCHAR(64),
    @VaiTro NVARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON
    INSERT INTO NhanVien (TenNV, ChucVu, TenDangNhap, MatKhau, VaiTro, NgayVaoLam, TrangThai)
    VALUES (@TenNV, N'Nhân viên', @TenDangNhap, @MatKhau, @VaiTro, CAST(GETDATE() AS DATE), 1)
    RETURN CAST(SCOPE_IDENTITY() AS INT)
END
GO
GO
