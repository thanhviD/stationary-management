package com.vppmart.dao;

import com.vppmart.common.BusinessException;
import com.vppmart.common.DataAccessException;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.TrangThaiPhieuNhap;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchFields;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Truy xuất PhieuNhap + ChiTietPhieuNhap; lập phiếu nhập (cộng kho) / hủy phiếu nhập (trừ kho có kiểm tra tồn). */
public class PhieuNhapDAO {

    private static final String BASE = "SELECT p.MaPN, p.MaNCC, p.MaNV, p.NgayNhap, p.TongTien, p.TrangThai, p.GhiChu, "
            + "n.TenNCC AS TenNhaCungCap, v.TenNV AS TenNhanVien "
            + "FROM PhieuNhap p JOIN NhaCungCap n ON n.MaNCC = p.MaNCC JOIN NhanVien v ON v.MaNV = p.MaNV ";

    private static final Pattern MA_PN = Pattern.compile("(?i)^PN0*(\\d{1,9})$");

    public static final SearchQueryBuilder.SearchColumns SEARCH_COLUMNS = SearchFields.PHIEU_NHAP;

    private PhieuNhap map(ResultSet rs) throws SQLException {
        PhieuNhap pn = new PhieuNhap();
        pn.setMaPN(rs.getInt("MaPN"));
        pn.setMaNCC(rs.getInt("MaNCC"));
        pn.setMaNV(rs.getInt("MaNV"));
        pn.setNgayNhap(DaoSupport.getLocalDateTime(rs, "NgayNhap"));
        pn.setTongTien(rs.getBigDecimal("TongTien"));
        pn.setTrangThai(TrangThaiPhieuNhap.fromNhan(rs.getString("TrangThai")));
        pn.setGhiChu(rs.getString("GhiChu"));
        pn.setTenNhaCungCap(rs.getString("TenNhaCungCap"));
        pn.setTenNhanVien(rs.getString("TenNhanVien"));
        return pn;
    }

    public List<PhieuNhap> timKiem(LocalDate tuNgay, LocalDate denNgay, String keyword, TrangThaiPhieuNhap trangThai) {
        StringBuilder sql = new StringBuilder(BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (tuNgay != null) {
            sql.append("AND p.NgayNhap >= ? ");
            params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        }
        if (denNgay != null) {
            sql.append("AND p.NgayNhap < ? ");
            params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
        }
        if (!DaoSupport.isBlank(keyword)) {
            String kw = keyword.trim();
            String pattern = DaoSupport.likePattern(kw);
            sql.append("AND (UPPER(n.TenNCC) LIKE ? ESCAPE '\\' OR UPPER(v.TenNV) LIKE ? ESCAPE '\\' ")
                    .append("OR UPPER(COALESCE(p.GhiChu, '')) LIKE ? ESCAPE '\\' OR CAST(p.MaPN AS VARCHAR(20)) LIKE ? ESCAPE '\\' ");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            Matcher m = MA_PN.matcher(kw);
            if (m.matches()) {
                sql.append("OR p.MaPN = ? ");
                params.add(Integer.parseInt(m.group(1)));
            }
            sql.append(") ");
        }
        if (trangThai != null) {
            sql.append("AND p.TrangThai = ? ");
            params.add(trangThai.getNhan());
        }
        sql.append("ORDER BY p.NgayNhap DESC, p.MaPN DESC");
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm phiếu nhập: " + e.getMessage(), e);
        }
    }

    public List<PhieuNhap> timKiemNangCao(List<SearchCondition> conditions) {
        SearchQueryBuilder.SqlFragment fragment = SearchQueryBuilder.build(SEARCH_COLUMNS, conditions);
        String sql = BASE + "WHERE " + fragment.sql() + " ORDER BY p.NgayNhap DESC, p.MaPN DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < fragment.params().size(); i++) ps.setObject(i + 1, fragment.params().get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi tìm kiếm nâng cao phiếu nhập: " + e.getMessage(), e);
        }
    }

    private List<PhieuNhap> readAll(ResultSet rs) throws SQLException {
        List<PhieuNhap> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    public PhieuNhap findById(int maPN) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + "WHERE p.MaPN = ?")) {
            ps.setInt(1, maPN);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc phiếu nhập: " + e.getMessage(), e);
        }
    }

    public List<ChiTietPhieuNhap> findChiTiet(int maPN) {
        String sql = "SELECT ct.MaPN, ct.MaSP, ct.SoLuong, ct.DonGiaNhap, ct.ThanhTien, sp.TenSP AS TenSanPham, sp.DonViTinh "
                + "FROM ChiTietPhieuNhap ct JOIN SanPham sp ON sp.MaSP = ct.MaSP WHERE ct.MaPN = ? ORDER BY sp.TenSP";
        List<ChiTietPhieuNhap> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
                    ct.setMaPN(rs.getInt("MaPN"));
                    ct.setMaSP(rs.getInt("MaSP"));
                    ct.setSoLuong(rs.getInt("SoLuong"));
                    ct.setDonGiaNhap(rs.getBigDecimal("DonGiaNhap"));
                    ct.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    ct.setTenSanPham(rs.getString("TenSanPham"));
                    ct.setDonViTinh(rs.getString("DonViTinh"));
                    list.add(ct);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc chi tiết phiếu nhập: " + e.getMessage(), e);
        }
    }

    /**
     * Lập phiếu nhập trong transaction: thêm PhieuNhap + ChiTietPhieuNhap,
     * cộng tồn kho và cập nhật GiáNhập = Đơn giá nhập mới cho từng sản phẩm.
     * @return mã phiếu nhập vừa tạo
     */
    public int insert(PhieuNhap pn, List<ChiTietPhieuNhap> chiTiet) {
        if (chiTiet == null || chiTiet.isEmpty()) {
            throw new BusinessException("Phiếu nhập phải có ít nhất một sản phẩm.");
        }
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            LocalDateTime ngayNhap = pn.getNgayNhap() == null ? LocalDateTime.now() : pn.getNgayNhap();
            pn.setNgayNhap(ngayNhap);
            TrangThaiPhieuNhap trangThai = pn.getTrangThai() == null ? TrangThaiPhieuNhap.DA_NHAP : pn.getTrangThai();
            String sqlHeader = "INSERT INTO PhieuNhap (MaNCC, MaNV, NgayNhap, TongTien, TrangThai, GhiChu) VALUES (?, ?, ?, ?, ?, ?)";
            int maPN;
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pn.getMaNCC());
                ps.setInt(2, pn.getMaNV());
                ps.setTimestamp(3, Timestamp.valueOf(ngayNhap));
                ps.setBigDecimal(4, pn.getTongTien());
                ps.setString(5, trangThai.getNhan());
                ps.setString(6, pn.getGhiChu());
                ps.executeUpdate();
                maPN = DaoSupport.generatedKey(ps);
            }
            pn.setMaPN(maPN);
            pn.setTrangThai(trangThai);

            String sqlCt = "INSERT INTO ChiTietPhieuNhap (MaPN, MaSP, SoLuong, DonGiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlCt)) {
                for (ChiTietPhieuNhap ct : chiTiet) {
                    ct.setMaPN(maPN);
                    ps.setInt(1, maPN);
                    ps.setInt(2, ct.getMaSP());
                    ps.setInt(3, ct.getSoLuong());
                    ps.setBigDecimal(4, ct.getDonGiaNhap());
                    ps.setBigDecimal(5, ct.getThanhTien());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Cộng tồn kho + cập nhật giá nhập (chỉ khi giá nhập mới <= giá bán hiện tại)
            String sqlKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ?, GiaNhap = ? WHERE MaSP = ? AND GiaBan >= ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlKho)) {
                for (ChiTietPhieuNhap ct : chiTiet) {
                    ps.setInt(1, ct.getSoLuong());
                    ps.setBigDecimal(2, ct.getDonGiaNhap());
                    ps.setInt(3, ct.getMaSP());
                    ps.setBigDecimal(4, ct.getDonGiaNhap());
                    if (ps.executeUpdate() == 0) {
                        String ten = layTenSanPham(conn, ct.getMaSP());
                        if (ten == null) {
                            throw new BusinessException("Không tìm thấy sản phẩm mã " + ct.getMaSP() + " để nhập hàng.");
                        }
                        throw new BusinessException("Giá nhập mới của \"" + ten + "\" (" + ct.getDonGiaNhap().toPlainString()
                                + " đ) không được lớn hơn giá bán hiện tại của sản phẩm.");
                    }
                }
            }
            conn.commit();
            return maPN;
        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("Lỗi lập phiếu nhập: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Hủy phiếu nhập (chỉ phiếu Đã nhập) trong transaction: đổi trạng thái -> Đã hủy và trừ lại tồn kho.
     * Nếu có sản phẩm không đủ tồn kho để thu hồi -> BusinessException và rollback toàn bộ.
     * @return true nếu hủy thành công; false nếu không tìm thấy hoặc đã hủy trước đó
     */
    public boolean huyPhieuNhap(int maPN, int nguoiHuy) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            TrangThaiPhieuNhap trangThaiHienTai = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT TrangThai FROM PhieuNhap WHERE MaPN = ?")) {
                ps.setInt(1, maPN);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) trangThaiHienTai = TrangThaiPhieuNhap.fromNhan(rs.getString("TrangThai"));
                }
            }
            if (trangThaiHienTai != TrangThaiPhieuNhap.DA_NHAP) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE PhieuNhap SET TrangThai = ? WHERE MaPN = ? AND TrangThai = ?")) {
                ps.setString(1, TrangThaiPhieuNhap.DA_HUY.getNhan());
                ps.setInt(2, maPN);
                ps.setString(3, TrangThaiPhieuNhap.DA_NHAP.getNhan());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            List<ChiTietPhieuNhap> chiTiet = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ct.MaSP, ct.SoLuong, sp.TenSP FROM ChiTietPhieuNhap ct JOIN SanPham sp ON sp.MaSP = ct.MaSP WHERE ct.MaPN = ?")) {
                ps.setInt(1, maPN);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
                        ct.setMaSP(rs.getInt("MaSP"));
                        ct.setSoLuong(rs.getInt("SoLuong"));
                        ct.setTenSanPham(rs.getString("TenSP"));
                        chiTiet.add(ct);
                    }
                }
            }

            String sqlTru = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlTru)) {
                for (ChiTietPhieuNhap ct : chiTiet) {
                    ps.setInt(1, ct.getSoLuong());
                    ps.setInt(2, ct.getMaSP());
                    ps.setInt(3, ct.getSoLuong());
                    if (ps.executeUpdate() == 0) {
                        int ton = layTonKho(conn, ct.getMaSP());
                        throw new BusinessException("Không thể hủy phiếu nhập " + pnHienThi(maPN) + ": sản phẩm \"" + ct.getTenSanPham()
                                + "\" chỉ còn " + ton + " trong kho, không đủ " + ct.getSoLuong() + " để thu hồi về nhà cung cấp.");
                    }
                }
            }
            conn.commit();
            return true;
        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("Lỗi hủy phiếu nhập: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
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

    private static String pnHienThi(int maPN) {
        return String.format("PN%06d", maPN);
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
