package com.vppmart.dao;

import com.vppmart.common.BusinessException;
import com.vppmart.common.DataAccessException;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.HoaDon;
import com.vppmart.model.PhuongThucThanhToan;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Truy xuất HoaDon + ChiTietHoaDon; lập/hủy hóa đơn trong transaction (trừ/hoàn kho, cộng/trừ điểm). */
public class HoaDonDAO {

    private static final String BASE = "SELECT h.MaHD, h.MaNV, h.MaKH, h.NgayLap, h.TongTien, h.GiamGia, h.ThanhTien, h.PhuongThucTT, "
            + "h.TrangThai, h.GhiChu, k.TenKH AS TenKhachHang, n.TenNV AS TenNhanVien "
            + "FROM HoaDon h JOIN NhanVien n ON n.MaNV = h.MaNV LEFT JOIN KhachHang k ON k.MaKH = h.MaKH ";

    private static final Pattern MA_HD = Pattern.compile("(?i)^HD0*(\\d{1,9})$");
    private static final BigDecimal DIEM_DON_VI = BigDecimal.valueOf(10000);

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.HOA_DON;

    private HoaDon map(ResultSet rs) throws SQLException {
        HoaDon hd = new HoaDon();
        hd.setMaHD(rs.getInt("MaHD"));
        hd.setMaNV(rs.getInt("MaNV"));
        hd.setMaKH(DaoSupport.getNullableInt(rs, "MaKH"));
        hd.setNgayLap(DaoSupport.getLocalDateTime(rs, "NgayLap"));
        hd.setTongTien(rs.getBigDecimal("TongTien"));
        hd.setGiamGia(rs.getBigDecimal("GiamGia"));
        hd.setThanhTien(rs.getBigDecimal("ThanhTien"));
        hd.setPhuongThucTT(PhuongThucThanhToan.fromNhan(rs.getString("PhuongThucTT")));
        hd.setTrangThai(TrangThaiHoaDon.fromNhan(rs.getString("TrangThai")));
        hd.setGhiChu(rs.getString("GhiChu"));
        hd.setTenKhachHang(rs.getString("TenKhachHang"));
        hd.setTenNhanVien(rs.getString("TenNhanVien"));
        return hd;
    }

    public List<HoaDon> timKiem(LocalDate tuNgay, LocalDate denNgay, String keyword, TrangThaiHoaDon trangThai) {
        StringBuilder sql = new StringBuilder(BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (tuNgay != null) {
            sql.append("AND h.NgayLap >= ? ");
            params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        }
        if (denNgay != null) {
            sql.append("AND h.NgayLap < ? ");
            params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
        }
        if (!DaoSupport.isBlank(keyword)) {
            String kw = keyword.trim();
            String pattern = DaoSupport.likePattern(kw);
            sql.append("AND (UPPER(COALESCE(k.TenKH, '')) LIKE ? ESCAPE '\\' OR UPPER(n.TenNV) LIKE ? ESCAPE '\\' ")
                    .append("OR UPPER(COALESCE(h.GhiChu, '')) LIKE ? ESCAPE '\\' OR CAST(h.MaHD AS VARCHAR(20)) LIKE ? ESCAPE '\\' ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            Matcher m = MA_HD.matcher(kw);
            if (m.matches()) {
                sql.append("OR h.MaHD = ? ");
                params.add(Integer.parseInt(m.group(1)));
            }
            sql.append(") ");
        }
        if (trangThai != null) {
            sql.append("AND h.TrangThai = ? ");
            params.add(trangThai.getNhan());
        }
        sql.append("ORDER BY h.NgayLap DESC, h.MaHD DESC");
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm hóa đơn: " + e.getMessage(), e);
        }
    }

    public List<HoaDon> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY h.NgayLap DESC, h.MaHD DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) ps.setObject(i + 1, fragment.params().get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao hóa đơn: " + e.getMessage(), e);
        }
    }

    private List<HoaDon> readAll(ResultSet rs) throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public HoaDon findById(int maHD) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE h.MaHD = ?")) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc hóa đơn: " + e.getMessage(), e);
        }
    }

    /** Danh sách hóa đơn mới nhất (mọi trạng thái) cho màn hình tổng quan. */
    public List<HoaDon> findGanDay(int limit) {
        String sql = BASE + "ORDER BY h.NgayLap DESC, h.MaHD DESC";
        List<HoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setMaxRows(Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next() && list.size() < limit) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc hóa đơn gần đây: " + e.getMessage(), e);
        }
    }

    public List<ChiTietHoaDon> findChiTiet(int maHD) {
        String sql = "SELECT ct.MaHD, ct.MaSP, ct.SoLuong, ct.DonGia, ct.ThanhTien, sp.TenSP AS TenSanPham, sp.DonViTinh "
                + "FROM ChiTietHoaDon ct JOIN SanPham sp ON sp.MaSP = ct.MaSP WHERE ct.MaHD = ? ORDER BY sp.TenSP";
        List<ChiTietHoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon();
                    ct.setMaHD(rs.getInt("MaHD"));
                    ct.setMaSP(rs.getInt("MaSP"));
                    ct.setSoLuong(rs.getInt("SoLuong"));
                    ct.setDonGia(rs.getBigDecimal("DonGia"));
                    ct.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    ct.setTenSanPham(rs.getString("TenSanPham"));
                    ct.setDonViTinh(rs.getString("DonViTinh"));
                    list.add(ct);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc chi tiết hóa đơn: " + e.getMessage(), e);
        }
    }

    /**
     * Lập hóa đơn trong một transaction:
     * 1) Trừ tồn kho có điều kiện (SoLuongTon >= SoLuong), thiếu hàng -> BusinessException + rollback.
     * 2) Thêm HoaDon + ChiTietHoaDon.
     * 3) Cộng điểm tích lũy cho khách hàng = floor(ThanhTien / 10.000).
     * @return mã hóa đơn vừa tạo
     */
    public int insert(HoaDon hd, List<ChiTietHoaDon> chiTiet) {
        if (chiTiet == null || chiTiet.isEmpty()) {
            throw new BusinessException("Hóa đơn phải có ít nhất một sản phẩm.");
        }
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1) Trừ kho
            try (PreparedStatement ps = conn.prepareStatement("UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?")) {
                for (ChiTietHoaDon ct : chiTiet) {
                    ps.setInt(1, ct.getSoLuong());
                    ps.setInt(2, ct.getMaSP());
                    ps.setInt(3, ct.getSoLuong());
                    if (ps.executeUpdate() == 0) {
                        String ten = layTenSanPham(conn, ct.getMaSP());
                        if (ten == null) {
                            throw new BusinessException("Không tìm thấy sản phẩm mã " + ct.getMaSP() + " để lập hóa đơn.");
                        }
                        int ton = layTonKho(conn, ct.getMaSP());
                        throw new BusinessException("Sản phẩm \"" + ten + "\" chỉ còn " + ton + " trong kho, không đủ " + ct.getSoLuong() + " để bán.");
                    }
                }
            }

            // 2) Header
            LocalDateTime ngayLap = hd.getNgayLap() == null ? LocalDateTime.now() : hd.getNgayLap();
            hd.setNgayLap(ngayLap);
            TrangThaiHoaDon trangThai = hd.getTrangThai() == null ? TrangThaiHoaDon.HOAN_THANH : hd.getTrangThai();
            String sqlHd = "INSERT INTO HoaDon (MaNV, MaKH, NgayLap, TongTien, GiamGia, ThanhTien, PhuongThucTT, TrangThai, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            int maHD;
            try (PreparedStatement ps = conn.prepareStatement(sqlHd, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, hd.getMaNV());
                if (hd.getMaKH() == null) ps.setNull(2, Types.INTEGER);
                else ps.setInt(2, hd.getMaKH());
                ps.setTimestamp(3, Timestamp.valueOf(ngayLap));
                ps.setBigDecimal(4, hd.getTongTien());
                ps.setBigDecimal(5, hd.getGiamGia());
                ps.setBigDecimal(6, hd.getThanhTien());
                ps.setString(7, hd.getPhuongThucTT().getNhan());
                ps.setString(8, trangThai.getNhan());
                ps.setString(9, hd.getGhiChu());
                ps.executeUpdate();
                maHD = DaoSupport.generatedKey(ps);
            }
            hd.setMaHD(maHD);
            hd.setTrangThai(trangThai);

            // 3) Chi tiết
            String sqlCt = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlCt)) {
                for (ChiTietHoaDon ct : chiTiet) {
                    ct.setMaHD(maHD);
                    ps.setInt(1, maHD);
                    ps.setInt(2, ct.getMaSP());
                    ps.setInt(3, ct.getSoLuong());
                    ps.setBigDecimal(4, ct.getDonGia());
                    ps.setBigDecimal(5, ct.getThanhTien());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // 4) Cộng điểm tích lũy (chỉ hóa đơn Hoàn thành)
            if (trangThai == TrangThaiHoaDon.HOAN_THANH && hd.getMaKH() != null) {
                int diem = tinhDiem(hd.getThanhTien());
                if (diem > 0) {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE KhachHang SET DiemTichLuy = DiemTichLuy + ? WHERE MaKH = ?")) {
                        ps.setInt(1, diem);
                        ps.setInt(2, hd.getMaKH());
                        ps.executeUpdate();
                    }
                }
            }
            conn.commit();
            return maHD;
        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("Lỗi lập hóa đơn: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Hủy hóa đơn (chỉ áp dụng cho hóa đơn Hoàn thành) trong transaction:
     * đổi trạng thái -> Đã hủy, hoàn lại tồn kho, trừ điểm tích lũy đã cộng.
     * @return true nếu hủy thành công; false nếu không tìm thấy hoặc đã hủy trước đó
     */
    public boolean huyHoaDon(int maHD, int nguoiHuy) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            TrangThaiHoaDon trangThaiHienTai = null;
            Integer maKH = null;
            BigDecimal thanhTien = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement("SELECT TrangThai, MaKH, ThanhTien FROM HoaDon WHERE MaHD = ?")) {
                ps.setInt(1, maHD);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        trangThaiHienTai = TrangThaiHoaDon.fromNhan(rs.getString("TrangThai"));
                        maKH = DaoSupport.getNullableInt(rs, "MaKH");
                        thanhTien = rs.getBigDecimal("ThanhTien");
                    }
                }
            }
            if (trangThaiHienTai != TrangThaiHoaDon.HOAN_THANH) {
                conn.rollback();
                return false;
            }

            int updated;
            try (PreparedStatement ps = conn.prepareStatement("UPDATE HoaDon SET TrangThai = ? WHERE MaHD = ? AND TrangThai = ?")) {
                ps.setString(1, TrangThaiHoaDon.DA_HUY.getNhan());
                ps.setInt(2, maHD);
                ps.setString(3, TrangThaiHoaDon.HOAN_THANH.getNhan());
                updated = ps.executeUpdate();
            }
            if (updated == 0) {
                conn.rollback();
                return false;
            }

            // Hoàn kho
            List<int[]> dsHoan = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement("SELECT MaSP, SoLuong FROM ChiTietHoaDon WHERE MaHD = ?")) {
                ps.setInt(1, maHD);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) dsHoan.add(new int[]{rs.getInt("MaSP"), rs.getInt("SoLuong")});
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?")) {
                for (int[] dong : dsHoan) {
                    ps.setInt(1, dong[1]);
                    ps.setInt(2, dong[0]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Trừ điểm tích lũy đã cộng (không để âm)
            if (maKH != null && thanhTien != null) {
                int diem = tinhDiem(thanhTien);
                if (diem > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE KhachHang SET DiemTichLuy = CASE WHEN DiemTichLuy >= ? THEN DiemTichLuy - ? ELSE 0 END WHERE MaKH = ?")) {
                        ps.setInt(1, diem);
                        ps.setInt(2, diem);
                        ps.setInt(3, maKH);
                        ps.executeUpdate();
                    }
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("Lỗi hủy hóa đơn: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    /** Điểm tích lũy được cộng cho hóa đơn: floor(thanhTien / 10.000). */
    public static int tinhDiem(BigDecimal thanhTien) {
        if (thanhTien == null || thanhTien.signum() <= 0) return 0;
        return thanhTien.divideToIntegralValue(DIEM_DON_VI).intValue();
    }

    private String layTenSanPham(Connection conn, int maSP) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT TenSP FROM SanPham WHERE MaSP = ?")) {
            ps.setInt(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private int layTonKho(Connection conn, int maSP) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT SoLuongTon FROM SanPham WHERE MaSP = ?")) {
            ps.setInt(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // bỏ qua
            }
        }
    }

    private static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // bỏ qua
            }
            DBConnection.closeQuietly(conn);
        }
    }
}
