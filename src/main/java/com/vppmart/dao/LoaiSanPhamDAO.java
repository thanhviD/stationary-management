package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.LoaiSanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy xuất bảng LoaiSanPham. */
public class LoaiSanPhamDAO {

    private static final String BASE = "SELECT l.MaLoai, l.TenLoai, l.MoTa, l.TrangThai, "
            + "(SELECT COUNT(*) FROM SanPham s WHERE s.MaLoai = l.MaLoai) AS SoLuongSanPham "
            + "FROM LoaiSanPham l ";

    private LoaiSanPham map(ResultSet rs) throws SQLException {
        LoaiSanPham l = new LoaiSanPham();
        l.setMaLoai(rs.getInt("MaLoai"));
        l.setTenLoai(rs.getString("TenLoai"));
        l.setMoTa(rs.getString("MoTa"));
        l.setTrangThai(rs.getBoolean("TrangThai"));
        l.setSoLuongSanPham(rs.getInt("SoLuongSanPham"));
        return l;
    }

    public List<LoaiSanPham> findAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "ORDER BY l.TenLoai");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách loại sản phẩm: " + e.getMessage(), e);
        }
    }

    public List<LoaiSanPham> findDangSuDung() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE l.TrangThai = 1 ORDER BY l.TenLoai");
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc danh sách loại sản phẩm đang dùng: " + e.getMessage(), e);
        }
    }

    public List<LoaiSanPham> timKiem(String keyword) {
        boolean blank = DaoSupport.isBlank(keyword);
        String sql = BASE + (blank ? "" : "WHERE UPPER(l.TenLoai) LIKE ? ESCAPE '\\' OR UPPER(COALESCE(l.MoTa, '')) LIKE ? ESCAPE '\\' ")
                + "ORDER BY l.TenLoai";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!blank) {
                String pattern = DaoSupport.likePattern(keyword);
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm loại sản phẩm: " + e.getMessage(), e);
        }
    }

    private List<LoaiSanPham> readAll(ResultSet rs) throws SQLException {
        List<LoaiSanPham> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public LoaiSanPham findById(int maLoai) {
        String sql = BASE + "WHERE l.MaLoai = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc loại sản phẩm: " + e.getMessage(), e);
        }
    }

    public int countSanPham(int maLoai) {
        String sql = "SELECT COUNT(*) FROM SanPham WHERE MaLoai = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoai);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đếm sản phẩm theo loại: " + e.getMessage(), e);
        }
    }

    public boolean existsTen(String tenLoai, Integer excludeMaLoai) {
        String sql = "SELECT COUNT(*) FROM LoaiSanPham WHERE UPPER(TenLoai) = UPPER(?) AND MaLoai <> ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenLoai);
            ps.setInt(2, excludeMaLoai == null ? 0 : excludeMaLoai);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi kiểm tra trùng tên loại sản phẩm: " + e.getMessage(), e);
        }
    }

    public int insert(LoaiSanPham loai) {
        String sql = "INSERT INTO LoaiSanPham (TenLoai, MoTa, TrangThai) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loai.getTenLoai());
            ps.setString(2, loai.getMoTa());
            ps.setBoolean(3, loai.isTrangThai());
            ps.executeUpdate();
            return DaoSupport.generatedKey(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm loại sản phẩm: " + e.getMessage(), e);
        }
    }

    public boolean update(LoaiSanPham loai) {
        String sql = "UPDATE LoaiSanPham SET TenLoai = ?, MoTa = ?, TrangThai = ? WHERE MaLoai = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loai.getTenLoai());
            ps.setString(2, loai.getMoTa());
            ps.setBoolean(3, loai.isTrangThai());
            ps.setInt(4, loai.getMaLoai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật loại sản phẩm: " + e.getMessage(), e);
        }
    }

    public boolean delete(int maLoai) {
        String sql = "DELETE FROM LoaiSanPham WHERE MaLoai = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi xóa loại sản phẩm: " + e.getMessage(), e);
        }
    }
}
