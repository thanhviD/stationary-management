package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.SanPham;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng SanPham (kèm tên loại, tên nhà cung cấp) + tìm kiếm thường & nâng cao. */
public class SanPhamDAO {

    private static final String BASE = "SELECT sp.MaSP, sp.TenSP, sp.MaLoai, sp.MaNCC, sp.DonViTinh, sp.GiaNhap, sp.GiaBan, sp.SoLuongTon, "
            + "sp.MucToiThieu, sp.ViTriKho, sp.HinhAnh, sp.MoTa, sp.TrangThai, l.TenLoai, n.TenNCC AS TenNhaCungCap "
            + "FROM SanPham sp JOIN LoaiSanPham l ON l.MaLoai = sp.MaLoai LEFT JOIN NhaCungCap n ON n.MaNCC = sp.MaNCC ";

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.SAN_PHAM;

    private SanPham map(ResultSet rs) throws SQLException {
        SanPham sp = new SanPham();
        sp.setMaSP(rs.getInt("MaSP"));
        sp.setTenSP(rs.getString("TenSP"));
        sp.setMaLoai(rs.getInt("MaLoai"));
        sp.setMaNCC(DaoSupport.getNullableInt(rs, "MaNCC"));
        sp.setDonViTinh(rs.getString("DonViTinh"));
        sp.setGiaNhap(rs.getBigDecimal("GiaNhap"));
        sp.setGiaBan(rs.getBigDecimal("GiaBan"));
        sp.setSoLuongTon(rs.getInt("SoLuongTon"));
        sp.setMucToiThieu(rs.getInt("MucToiThieu"));
        sp.setViTriKho(rs.getString("ViTriKho"));
        sp.setHinhAnh(rs.getString("HinhAnh"));
        sp.setMoTa(rs.getString("MoTa"));
        sp.setTrangThai(rs.getBoolean("TrangThai"));
        sp.setTenLoai(rs.getString("TenLoai"));
        sp.setTenNhaCungCap(rs.getString("TenNhaCungCap"));
        return sp;
    }

    public List<SanPham> findAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "ORDER BY l.TenLoai, sp.TenSP");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<SanPham> findDangKinhDoanh() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE sp.TrangThai = 1 ORDER BY sp.TenSP");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách sản phẩm đang kinh doanh: " + e.getMessage(), e);
        }
    }

    public SanPham findById(int maSP) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE sp.MaSP = ?")) {
            ps.setInt(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Tìm kiếm thường: keyword (tên, mô tả, loại), lọc theo loại, trạng thái kinh doanh, sắp hết hàng (tồn <= mức tối thiểu).
     * sapHet = null/false: không lọc; true: chỉ sản phẩm có tồn kho <= mức tối thiểu.
     */
    public List<SanPham> timKiem(String keyword, Integer maLoai, Boolean dangKinhDoanh, Boolean sapHet) {
        StringBuilder sql = new StringBuilder(BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (!DaoSupport.isBlank(keyword)) {
            sql.append("AND (UPPER(sp.TenSP) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(sp.MoTa, '')) LIKE ? ESCAPE '\\' OR UPPER(l.TenLoai) LIKE ? ESCAPE '\\') ");
            String pattern = DaoSupport.likePattern(keyword);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (maLoai != null) {
            sql.append("AND sp.MaLoai = ? ");
            params.add(maLoai);
        }
        if (dangKinhDoanh != null) {
            sql.append("AND sp.TrangThai = ? ");
            params.add(dangKinhDoanh ? 1 : 0);
        }
        if (Boolean.TRUE.equals(sapHet)) {
            sql.append("AND sp.SoLuongTon <= sp.MucToiThieu ");
        }
        sql.append("ORDER BY sp.TenSP");
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<SanPham> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY sp.TenSP";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) ps.setObject(i + 1, fragment.params().get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao sản phẩm: " + e.getMessage(), e);
        }
    }

    private List<SanPham> readAll(ResultSet rs) throws SQLException {
        List<SanPham> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public boolean existsTen(String tenSP, Integer excludeMaSP) {
        String sql = "SELECT COUNT(*) FROM SanPham WHERE UPPER(TenSP) = UPPER(?) AND MaSP <> ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenSP);
            ps.setInt(2, excludeMaSP == null ? 0 : excludeMaSP);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra trùng tên sản phẩm: " + e.getMessage(), e);
        }
    }

    public int countChiTietHoaDon(int maSP) {
        return count("SELECT COUNT(*) FROM ChiTietHoaDon WHERE MaSP = ?", maSP);
    }

    public int countChiTietPhieuNhap(int maSP) {
        return count("SELECT COUNT(*) FROM ChiTietPhieuNhap WHERE MaSP = ?", maSP);
    }

    private int count(String sql, int maSP) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra ràng buộc sản phẩm: " + e.getMessage(), e);
        }
    }

    public int insert(SanPham sp) {
        String sql = "INSERT INTO SanPham (TenSP, MaLoai, MaNCC, DonViTinh, GiaNhap, GiaBan, SoLuongTon, MucToiThieu, ViTriKho, HinhAnh, MoTa, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindSanPham(ps, sp);
            ps.setBoolean(12, sp.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm sản phẩm: " + e.getMessage(), e);
        }
    }

    public boolean update(SanPham sp) {
        String sql = "UPDATE SanPham SET TenSP = ?, MaLoai = ?, MaNCC = ?, DonViTinh = ?, GiaNhap = ?, GiaBan = ?, SoLuongTon = ?, MucToiThieu = ?, "
                + "ViTriKho = ?, HinhAnh = ?, MoTa = ?, TrangThai = ? WHERE MaSP = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindSanPham(ps, sp);
            ps.setBoolean(12, sp.isTrangThai());
            ps.setInt(13, sp.getMaSP());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật sản phẩm: " + e.getMessage(), e);
        }
    }

    private void bindSanPham(PreparedStatement ps, SanPham sp) throws SQLException {
        ps.setString(1, sp.getTenSP());
        ps.setInt(2, sp.getMaLoai());
        if (sp.getMaNCC() == null) ps.setNull(3, Types.INTEGER);
        else ps.setInt(3, sp.getMaNCC());
        ps.setString(4, sp.getDonViTinh());
        ps.setBigDecimal(5, sp.getGiaNhap());
        ps.setBigDecimal(6, sp.getGiaBan());
        ps.setInt(7, sp.getSoLuongTon());
        ps.setInt(8, sp.getMucToiThieu());
        ps.setString(9, sp.getViTriKho());
        ps.setString(10, sp.getHinhAnh());
        ps.setString(11, sp.getMoTa());
    }

    public boolean delete(int maSP) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM SanPham WHERE MaSP = ?")) {
            ps.setInt(1, maSP);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa sản phẩm: " + e.getMessage(), e);
        }
    }
}
