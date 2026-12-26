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
