package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiKhachHang;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng KhachHang + tìm kiếm nâng cao. */
public class KhachHangDAO {

    private static final String BASE = "SELECT k.MaKH, k.TenKH, k.DienThoai, k.Email, k.DiaChi, k.LoaiKH, k.DiemTichLuy, k.NgayTao, k.TrangThai FROM KhachHang k ";

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.KHACH_HANG;

    private KhachHang map(ResultSet rs) throws SQLException {
        KhachHang k = new KhachHang();
        k.setMaKH(rs.getInt("MaKH"));
        k.setTenKH(rs.getString("TenKH"));
        k.setDienThoai(rs.getString("DienThoai"));
        k.setEmail(rs.getString("Email"));
        k.setDiaChi(rs.getString("DiaChi"));
        k.setLoaiKH(LoaiKhachHang.fromNhan(rs.getString("LoaiKH")));
        k.setDiemTichLuy(rs.getInt("DiemTichLuy"));
        k.setNgayTao(DaoSupport.getLocalDateTime(rs, "NgayTao"));
        k.setTrangThai(rs.getBoolean("TrangThai"));
        return k;
    }

    public List<KhachHang> findAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "ORDER BY k.TenKH");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách khách hàng: " + e.getMessage(), e);
        }
    }

    public List<KhachHang> findHoatDong() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE k.TrangThai = 1 ORDER BY k.TenKH");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách khách hàng đang hoạt động: " + e.getMessage(), e);
        }
    }

    public KhachHang findById(int maKH) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE k.MaKH = ?")) {
            ps.setInt(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc khách hàng: " + e.getMessage(), e);
        }
    }

    public List<KhachHang> timKiem(String keyword, LoaiKhachHang loaiKH) {
        boolean blank = DaoSupport.isBlank(keyword);
        StringBuilder sql = new StringBuilder(BASE).append("WHERE 1 = 1 ");
        if (!blank) {
            sql.append("AND (UPPER(k.TenKH) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(k.DienThoai, '')) LIKE ? ESCAPE '\\' ")
                    .append("OR UPPER(COALESCE(k.Email, '')) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(k.DiaChi, '')) LIKE ? ESCAPE '\\') ");
        }
        if (loaiKH != null) sql.append("AND k.LoaiKH = ? ");
        sql.append("ORDER BY k.TenKH");
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!blank) {
                String pattern = DaoSupport.likePattern(keyword);
                for (int i = 0; i < 4; i++) ps.setString(idx++, pattern);
            }
            if (loaiKH != null) ps.setString(idx, loaiKH.getNhan());
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm khách hàng: " + e.getMessage(), e);
        }
    }

    public List<KhachHang> timKiem(String keyword) {
        return timKiem(keyword, null);
    }

    public List<KhachHang> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY k.TenKH";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) ps.setObject(i + 1, fragment.params().get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao khách hàng: " + e.getMessage(), e);
        }
    }

    private List<KhachHang> readAll(ResultSet rs) throws SQLException {
        List<KhachHang> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    /** Trùng khách hàng khi trùng cả tên và số điện thoại (số điện thoại rỗng coi như trùng). */
    public boolean existsTenAndPhone(String tenKH, String dienThoai, Integer excludeMaKH) {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE UPPER(TenKH) = UPPER(?) AND UPPER(COALESCE(DienThoai, '')) = UPPER(?) AND MaKH <> ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenKH);
            ps.setString(2, dienThoai == null ? "" : dienThoai);
            ps.setInt(3, excludeMaKH == null ? 0 : excludeMaKH);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra trùng khách hàng: " + e.getMessage(), e);
        }
    }

    public int countHoaDon(int maKH) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM HoaDon WHERE MaKH = ?")) {
            ps.setInt(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra ràng buộc khách hàng: " + e.getMessage(), e);
        }
    }

    public int insert(KhachHang kh) {
        String sql = "INSERT INTO KhachHang (TenKH, DienThoai, Email, DiaChi, LoaiKH, DiemTichLuy, NgayTao, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime ngayTao = kh.getNgayTao() == null ? LocalDateTime.now() : kh.getNgayTao();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getDienThoai());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());
            ps.setString(5, kh.getLoaiKH().getNhan());
            ps.setInt(6, kh.getDiemTichLuy());
            ps.setObject(7, DaoSupport.dbDateTime(ngayTao));
            ps.setBoolean(8, kh.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm khách hàng: " + e.getMessage(), e);
        }
    }

    public boolean update(KhachHang kh) {
        String sql = "UPDATE KhachHang SET TenKH = ?, DienThoai = ?, Email = ?, DiaChi = ?, LoaiKH = ?, TrangThai = ? WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getDienThoai());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());
            ps.setString(5, kh.getLoaiKH().getNhan());
            ps.setBoolean(6, kh.isTrangThai());
            ps.setInt(7, kh.getMaKH());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật khách hàng: " + e.getMessage(), e);
        }
    }

    public boolean delete(int maKH) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM KhachHang WHERE MaKH = ?")) {
            ps.setInt(1, maKH);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa khách hàng: " + e.getMessage(), e);
        }
    }

    /** Dùng nội bộ khi nhập Excel: thêm khách hàng với điểm 0. */
    public int insertWithPoint(KhachHang kh, int diem) {
        String sql = "INSERT INTO KhachHang (TenKH, DienThoai, Email, DiaChi, LoaiKH, DiemTichLuy, NgayTao, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getDienThoai());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());
            ps.setString(5, kh.getLoaiKH().getNhan());
            ps.setInt(6, diem);
            ps.setTimestamp(7, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            ps.setBoolean(8, kh.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm khách hàng: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unused")
    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
