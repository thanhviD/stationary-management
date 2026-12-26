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
