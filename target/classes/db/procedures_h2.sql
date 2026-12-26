-- ============================================================================
-- VPP MART - THU TUC LUU TRU TREN H2 (che do tuong thich MSSQLServer)
-- H2 khong ho tro CREATE PROCEDURE T-SQL, nen dung CREATE ALIAS anh xa toi
-- phuong thuc Java com.vppmart.dao.StoredProcedures.sp_DangKyTaiKhoan.
-- Cung chu ky goi nhu SQL Server: {? = call sp_DangKyTaiKhoan(?, ?, ?, ?)}
-- ============================================================================
CREATE ALIAS IF NOT EXISTS sp_DangKyTaiKhoan FOR "com.vppmart.dao.StoredProcedures.sp_DangKyTaiKhoan";
