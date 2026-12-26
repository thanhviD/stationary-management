package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.NhanVien;
import com.vppmart.model.VaiTro;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng NhanVien + tìm kiếm nâng cao. */
public class NhanVienDAO {

    private static final String BASE = "SELECT n.MaNV, n.TenNV, n.GioiTinh, n.NgaySinh, n.DienThoai, n.Email, n.DiaChi, n.ChucVu, "
            + "n.TenDangNhap, n.MatKhau, n.VaiTro, n.NgayVaoLam, n.TrangThai FROM NhanVien n ";

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.NHAN_VIEN;

    private NhanVien map(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setMaNV(rs.getInt("MaNV"));
        nv.setTenNV(rs.getString("TenNV"));
        nv.setGioiTinh(rs.getString("GioiTinh"));
        nv.setNgaySinh(DaoSupport.getLocalDate(rs, "NgaySinh"));
        nv.setDienThoai(rs.getString("DienThoai"));
        nv.setEmail(rs.getString("Email"));
        nv.setDiaChi(rs.getString("DiaChi"));
        nv.setChucVu(rs.getString("ChucVu"));
        nv.setTenDangNhap(rs.getString("TenDangNhap"));
        nv.setMatKhau(rs.getString("MatKhau"));
        nv.setVaiTro(VaiTro.fromNhan(rs.getString("VaiTro")));
        nv.setNgayVaoLam(DaoSupport.getLocalDate(rs, "NgayVaoLam"));
        nv.setTrangThai(rs.getBoolean("TrangThai"));
        return nv;
    }

    public List<NhanVien> findAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "ORDER BY n.TenNV");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách nhân viên: " + e.getMessage(), e);
        }
    }

    public List<NhanVien> findHoatDong() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE n.TrangThai = 1 ORDER BY n.TenNV");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách nhân viên đang làm việc: " + e.getMessage(), e);
        }
    }

    public NhanVien findById(int maNV) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE n.MaNV = ?")) {
            ps.setInt(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc nhân viên: " + e.getMessage(), e);
        }
    }

    public NhanVien findByTenDangNhap(String tenDangNhap) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE UPPER(n.TenDangNhap) = UPPER(?)")) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc nhân viên theo tên đăng nhập: " + e.getMessage(), e);
        }
    }

    public List<NhanVien> timKiem(String keyword) {
        boolean blank = DaoSupport.isBlank(keyword);
        String sql = BASE + (blank ? "" : "WHERE UPPER(n.TenNV) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(n.TenDangNhap, '')) LIKE ? ESCAPE '\\' "
                + "OR UPPER(COALESCE(n.DienThoai, '')) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(n.Email, '')) LIKE ? ESCAPE '\\' "
                + "OR UPPER(COALESCE(n.ChucVu, '')) LIKE ? ESCAPE '\\' ") + "ORDER BY n.TenNV";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!blank) {
                String pattern = DaoSupport.likePattern(keyword);
                for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nhân viên: " + e.getMessage(), e);
        }
    }

    public List<NhanVien> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY n.TenNV";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) ps.setObject(i + 1, fragment.params().get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao nhân viên: " + e.getMessage(), e);
        }
    }

    private List<NhanVien> readAll(ResultSet rs) throws SQLException {
        List<NhanVien> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public boolean existsTenDangNhap(String tenDangNhap, Integer excludeMaNV) {
        String sql = "SELECT COUNT(*) FROM NhanVien WHERE UPPER(TenDangNhap) = UPPER(?) AND MaNV <> ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setInt(2, excludeMaNV == null ? 0 : excludeMaNV);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra trùng tên đăng nhập: " + e.getMessage(), e);
        }
    }

    public int countHoaDon(int maNV) {
        return count("SELECT COUNT(*) FROM HoaDon WHERE MaNV = ?", maNV);
    }

    public int countPhieuNhap(int maNV) {
        return count("SELECT COUNT(*) FROM PhieuNhap WHERE MaNV = ?", maNV);
    }

    private int count(String sql, int maNV) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra ràng buộc nhân viên: " + e.getMessage(), e);
        }
    }

    public int insert(NhanVien nv) {
        String sql = "INSERT INTO NhanVien (TenNV, GioiTinh, NgaySinh, DienThoai, Email, DiaChi, ChucVu, TenDangNhap, MatKhau, VaiTro, NgayVaoLam, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindCommonFields(ps, nv);
            ps.setString(9, nv.getMatKhau());
            ps.setString(10, nv.getVaiTro().getNhan());
            ps.setObject(11, DaoSupport.dbDate(nv.getNgayVaoLam()));
            ps.setBoolean(12, nv.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm nhân viên: " + e.getMessage(), e);
        }
    }

    /**
     * Đăng ký tài khoản mới thông qua thủ tục lưu trữ {@code sp_DangKyTaiKhoan} bằng CallableStatement.
     * Cùng một câu gọi JDBC cho cả SQL Server và H2 Demo (xem db/procedures_sqlserver.sql, db/procedures_h2.sql).
     * Thủ tục thêm nhân viên đang hoạt động với chức vụ "Nhân viên", ngày vào làm hôm nay và trả về MaNV mới.
     *
     * @return mã nhân viên vừa tạo
     */
    public int dangKyTaiKhoan(String tenNV, String tenDangNhap, String matKhauHash, String vaiTro) {
        String sql = "{? = call sp_DangKyTaiKhoan(?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, tenNV);
            cs.setString(3, tenDangNhap);
            cs.setString(4, matKhauHash);
            cs.setString(5, vaiTro);
            cs.execute();
            return cs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đăng ký tài khoản qua thủ tục lưu trữ: " + e.getMessage(), e);
        }
    }

    public boolean update(NhanVien nv) {
        String sql = "UPDATE NhanVien SET TenNV = ?, GioiTinh = ?, NgaySinh = ?, DienThoai = ?, Email = ?, DiaChi = ?, ChucVu = ?, TenDangNhap = ?, VaiTro = ?, NgayVaoLam = ?, TrangThai = ? WHERE MaNV = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindCommonFields(ps, nv);
            ps.setString(9, nv.getVaiTro().getNhan());
            ps.setObject(10, DaoSupport.dbDate(nv.getNgayVaoLam()));
            ps.setBoolean(11, nv.isTrangThai());
            ps.setInt(12, nv.getMaNV());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật nhân viên: " + e.getMessage(), e);
        }
    }

    /** Ghi đè mật khẩu (hash SHA-256) cho nhân viên. */
    public boolean updateMatKhau(int maNV, String matKhauHash) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE NhanVien SET MatKhau = ? WHERE MaNV = ?")) {
            ps.setString(1, matKhauHash);
            ps.setInt(2, maNV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật mật khẩu: " + e.getMessage(), e);
        }
    }

    /** Gán các cột 1..8 dùng chung cho cả INSERT và UPDATE (các cột còn lại do hàm gọi tự gán). */
    private void bindCommonFields(PreparedStatement ps, NhanVien nv) throws SQLException {
        ps.setString(1, nv.getTenNV());
        ps.setString(2, nv.getGioiTinh());
        ps.setObject(3, DaoSupport.dbDate(nv.getNgaySinh()));
        ps.setString(4, nv.getDienThoai());
        ps.setString(5, nv.getEmail());
        ps.setString(6, nv.getDiaChi());
        ps.setString(7, nv.getChucVu());
        ps.setString(8, nv.getTenDangNhap());
    }

    public boolean delete(int maNV) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM NhanVien WHERE MaNV = ?")) {
            ps.setInt(1, maNV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa nhân viên: " + e.getMessage(), e);
        }
    }
}
