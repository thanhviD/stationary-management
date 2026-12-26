package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng NhaCungCap + tìm kiếm nâng cao. */
public class NhaCungCapDAO {

    private static final String BASE = "SELECT n.MaNCC, n.TenNCC, n.NguoiLienHe, n.DienThoai, n.Email, n.DiaChi, n.TrangThai FROM NhaCungCap n ";

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.NHA_CUNG_CAP;

    private NhaCungCap map(ResultSet rs) throws SQLException {
        NhaCungCap n = new NhaCungCap();
        n.setMaNCC(rs.getInt("MaNCC"));
        n.setTenNCC(rs.getString("TenNCC"));
        n.setNguoiLienHe(rs.getString("NguoiLienHe"));
        n.setDienThoai(rs.getString("DienThoai"));
        n.setEmail(rs.getString("Email"));
        n.setDiaChi(rs.getString("DiaChi"));
        n.setTrangThai(rs.getBoolean("TrangThai"));
        return n;
    }

    public List<NhaCungCap> findAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "ORDER BY n.TenNCC");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public List<NhaCungCap> findHoatDong() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE n.TrangThai = 1 ORDER BY n.TenNCC");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách nhà cung cấp đang hợp tác: " + e.getMessage(), e);
        }
    }

    public List<NhaCungCap> timKiem(String keyword) {
        boolean blank = DaoSupport.isBlank(keyword);
        String sql = BASE + (blank ? "" : "WHERE UPPER(n.TenNCC) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(n.NguoiLienHe, '')) LIKE ? ESCAPE '\\' "
                + "OR UPPER(COALESCE(n.DienThoai, '')) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(n.Email, '')) LIKE ? ESCAPE '\\' "
                + "OR UPPER(COALESCE(n.DiaChi, '')) LIKE ? ESCAPE '\\' ") + "ORDER BY n.TenNCC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!blank) {
                String pattern = DaoSupport.likePattern(keyword);
                for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public List<NhaCungCap> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY n.TenNCC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) {
                ps.setObject(i + 1, fragment.params().get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao nhà cung cấp: " + e.getMessage(), e);
        }
    }

    private List<NhaCungCap> readAll(ResultSet rs) throws SQLException {
        List<NhaCungCap> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public NhaCungCap findById(int maNCC) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE n.MaNCC = ?")) {
            ps.setInt(1, maNCC);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public boolean existsTen(String tenNCC, Integer excludeMaNCC) {
        String sql = "SELECT COUNT(*) FROM NhaCungCap WHERE UPPER(TenNCC) = UPPER(?) AND MaNCC <> ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenNCC);
            ps.setInt(2, excludeMaNCC == null ? 0 : excludeMaNCC);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra trùng tên nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public int countSanPham(int maNCC) {
        return count("SELECT COUNT(*) FROM SanPham WHERE MaNCC = ?", maNCC);
    }

    public int countPhieuNhap(int maNCC) {
        return count("SELECT COUNT(*) FROM PhieuNhap WHERE MaNCC = ?", maNCC);
    }

    private int count(String sql, int maNCC) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNCC);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra ràng buộc nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public int insert(NhaCungCap ncc) {
        String sql = "INSERT INTO NhaCungCap (TenNCC, NguoiLienHe, DienThoai, Email, DiaChi, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getNguoiLienHe());
            ps.setString(3, ncc.getDienThoai());
            ps.setString(4, ncc.getEmail());
            ps.setString(5, ncc.getDiaChi());
            ps.setBoolean(6, ncc.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public boolean update(NhaCungCap ncc) {
        String sql = "UPDATE NhaCungCap SET TenNCC = ?, NguoiLienHe = ?, DienThoai = ?, Email = ?, DiaChi = ?, TrangThai = ? WHERE MaNCC = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getNguoiLienHe());
            ps.setString(3, ncc.getDienThoai());
            ps.setString(4, ncc.getEmail());
            ps.setString(5, ncc.getDiaChi());
            ps.setBoolean(6, ncc.isTrangThai());
            ps.setInt(7, ncc.getMaNCC());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật nhà cung cấp: " + e.getMessage(), e);
        }
    }

    public boolean delete(int maNCC) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM NhaCungCap WHERE MaNCC = ?")) {
            ps.setInt(1, maNCC);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa nhà cung cấp: " + e.getMessage(), e);
        }
    }
}
