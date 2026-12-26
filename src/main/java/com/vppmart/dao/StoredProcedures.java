package com.vppmart.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Hiện thực thủ tục lưu trữ phía H2 (CREATE ALIAS ... FOR ...) để ứng dụng dùng chung một câu gọi
 * CallableStatement cho cả SQL Server và H2 Demo.
 * <p>Trên SQL Server, thủ tục tương đương được tạo bởi tài nguyên {@code db/procedures_sqlserver.sql}.</p>
 */
public final class StoredProcedures {

    private StoredProcedures() {
    }

    /**
     * Tương đương {@code dbo.sp_DangKyTaiKhoan} trên SQL Server: thêm một nhân viên mới đang hoạt động,
     * chức vụ "Nhân viên", ngày vào làm là ngày hiện tại.
     *
     * @return mã nhân viên vừa tạo (MaNV) — dùng làm giá trị trả về của {@code {? = call sp_DangKyTaiKhoan(?, ?, ?, ?)}}
     */
    public static int sp_DangKyTaiKhoan(Connection conn, String tenNV, String tenDangNhap, String matKhauHash,
                                        String vaiTro) throws SQLException {
        String sql = "INSERT INTO NhanVien (TenNV, ChucVu, TenDangNhap, MatKhau, VaiTro, NgayVaoLam, TrangThai) "
                + "VALUES (?, N'Nhân viên', ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tenNV);
            ps.setString(2, tenDangNhap);
            ps.setString(3, matKhauHash);
            ps.setString(4, vaiTro);
            ps.setDate(5, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                throw new SQLException("Không lấy được MaNV sau khi thêm nhân viên.");
            }
        }
    }
}
