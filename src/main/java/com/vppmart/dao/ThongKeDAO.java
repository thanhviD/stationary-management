package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.dto.DoanhThuNgay;
import com.vppmart.model.dto.DoanhThuTheoLoai;
import com.vppmart.model.dto.KhachHangThanhToan;
import com.vppmart.model.dto.SanPhamBanChay;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.model.TrangThaiHoaDon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn thống kê tổng hợp trên HoaDon / ChiTietHoaDon / SanPham (chỉ tính hóa đơn Hoàn thành). */
public class ThongKeDAO {

    private static final String DIEU_KIEN_HOAN_THANH = "h.TrangThai = ? AND h.NgayLap >= ? AND h.NgayLap < ? ";

    /** Doanh thu theo từng ngày có phát sinh (các ngày không bán sẽ do tầng BUS bù 0). */
    public List<DoanhThuNgay> doanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        String sql = "SELECT CAST(h.NgayLap AS DATE) AS Ngay, COUNT(*) AS SoHoaDon, "
                + "SUM(h.TongTien) AS TongTien, SUM(h.TongTien - h.ThanhTien) AS GiamGia, SUM(h.ThanhTien) AS ThanhTien "
                + "FROM HoaDon h WHERE " + DIEU_KIEN_HOAN_THANH + "GROUP BY CAST(h.NgayLap AS DATE) ORDER BY CAST(h.NgayLap AS DATE)";
        List<DoanhThuNgay> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKhoang(ps, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DoanhThuNgay d = new DoanhThuNgay();
                    d.setNgay(DaoSupport.getLocalDate(rs, "Ngay"));
                    d.setSoHoaDon(rs.getInt("SoHoaDon"));
                    d.setTongTien(orZero(rs.getBigDecimal("TongTien")));
                    d.setGiamGia(orZero(rs.getBigDecimal("GiamGia")));
                    d.setThanhTien(orZero(rs.getBigDecimal("ThanhTien")));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê doanh thu theo ngày: " + e.getMessage(), e);
        }
    }

    public List<SanPhamBanChay> topSanPhamBanChay(LocalDate tuNgay, LocalDate denNgay, int limit) {
        String sql = "SELECT sp.MaSP, sp.TenSP, l.TenLoai, sp.DonViTinh, SUM(ct.SoLuong) AS SoLuongBan, "
                + "SUM(ct.ThanhTien) AS DoanhThu, SUM(ct.SoLuong * (ct.DonGia - sp.GiaNhap)) AS LoiNhuan "
                + "FROM ChiTietHoaDon ct JOIN HoaDon h ON h.MaHD = ct.MaHD JOIN SanPham sp ON sp.MaSP = ct.MaSP "
                + "JOIN LoaiSanPham l ON l.MaLoai = sp.MaLoai WHERE " + DIEU_KIEN_HOAN_THANH
                + "GROUP BY sp.MaSP, sp.TenSP, l.TenLoai, sp.DonViTinh ORDER BY SoLuongBan DESC, DoanhThu DESC";
        List<SanPhamBanChay> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKhoang(ps, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next() && list.size() < limit) {
                    SanPhamBanChay s = new SanPhamBanChay();
                    s.setMaSP(rs.getInt("MaSP"));
                    s.setTenSP(rs.getString("TenSP"));
                    s.setTenLoai(rs.getString("TenLoai"));
                    s.setDonViTinh(rs.getString("DonViTinh"));
                    s.setSoLuongBan(rs.getInt("SoLuongBan"));
                    s.setDoanhThu(orZero(rs.getBigDecimal("DoanhThu")));
                    s.setLoiNhuan(orZero(rs.getBigDecimal("LoiNhuan")));
                    list.add(s);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê sản phẩm bán chạy: " + e.getMessage(), e);
        }
    }

    public List<DoanhThuTheoLoai> doanhThuTheoLoai(LocalDate tuNgay, LocalDate denNgay) {
        String sql = "SELECT l.MaLoai, l.TenLoai, SUM(ct.SoLuong) AS SoLuongBan, SUM(ct.ThanhTien) AS DoanhThu "
                + "FROM ChiTietHoaDon ct JOIN HoaDon h ON h.MaHD = ct.MaHD JOIN SanPham sp ON sp.MaSP = ct.MaSP "
                + "JOIN LoaiSanPham l ON l.MaLoai = sp.MaLoai WHERE " + DIEU_KIEN_HOAN_THANH
                + "GROUP BY l.MaLoai, l.TenLoai ORDER BY DoanhThu DESC";
        List<DoanhThuTheoLoai> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKhoang(ps, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DoanhThuTheoLoai d = new DoanhThuTheoLoai();
                    d.setMaLoai(rs.getInt("MaLoai"));
                    d.setTenLoai(rs.getString("TenLoai"));
                    d.setSoLuongBan(rs.getInt("SoLuongBan"));
                    d.setDoanhThu(orZero(rs.getBigDecimal("DoanhThu")));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê doanh thu theo loại: " + e.getMessage(), e);
        }
    }

    public List<KhachHangThanhToan> topKhachHang(LocalDate tuNgay, LocalDate denNgay, int limit) {
        String sql = "SELECT k.MaKH, k.TenKH, k.DienThoai, COUNT(*) AS SoHoaDon, SUM(h.ThanhTien) AS TongChiTieu, k.DiemTichLuy "
                + "FROM HoaDon h JOIN KhachHang k ON k.MaKH = h.MaKH WHERE " + DIEU_KIEN_HOAN_THANH
                + "GROUP BY k.MaKH, k.TenKH, k.DienThoai, k.DiemTichLuy ORDER BY TongChiTieu DESC";
        List<KhachHangThanhToan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKhoang(ps, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next() && list.size() < limit) {
                    KhachHangThanhToan k = new KhachHangThanhToan();
                    k.setMaKH(rs.getInt("MaKH"));
                    k.setTenKH(rs.getString("TenKH"));
                    k.setDienThoai(rs.getString("DienThoai"));
                    k.setSoHoaDon(rs.getInt("SoHoaDon"));
                    k.setTongChiTieu(orZero(rs.getBigDecimal("TongChiTieu")));
                    k.setDiemTichLuy(rs.getInt("DiemTichLuy"));
                    list.add(k);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thống kê khách hàng: " + e.getMessage(), e);
        }
    }

    /**
     * Báo cáo tồn kho toàn bộ sản phẩm kèm số lượng đã bán trong 30 ngày gần đây (tính từ thời điểm gọi).
     */
    public List<TonKhoItem> baoCaoTonKho() {
        String sql = "SELECT sp.MaSP, sp.TenSP, l.TenLoai, sp.DonViTinh, sp.SoLuongTon, sp.MucToiThieu, sp.GiaNhap, sp.TrangThai, "
                + "COALESCE((SELECT SUM(ct.SoLuong) FROM ChiTietHoaDon ct JOIN HoaDon h ON h.MaHD = ct.MaHD "
                + "WHERE ct.MaSP = sp.MaSP AND h.TrangThai = ? AND h.NgayLap >= ?), 0) AS Ban30Ngay "
                + "FROM SanPham sp JOIN LoaiSanPham l ON l.MaLoai = sp.MaLoai ORDER BY l.TenLoai, sp.TenSP";
        Timestamp tu30Ngay = Timestamp.valueOf(LocalDate.now().minusDays(30).atStartOfDay());
        List<TonKhoItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TrangThaiHoaDon.HOAN_THANH.getNhan());
            ps.setTimestamp(2, tu30Ngay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TonKhoItem t = new TonKhoItem();
                    t.setMaSP(rs.getInt("MaSP"));
                    t.setTenSP(rs.getString("TenSP"));
                    t.setTenLoai(rs.getString("TenLoai"));
                    t.setDonViTinh(rs.getString("DonViTinh"));
                    t.setSoLuongTon(rs.getInt("SoLuongTon"));
                    t.setMucToiThieu(rs.getInt("MucToiThieu"));
                    t.setGiaNhap(orZero(rs.getBigDecimal("GiaNhap")));
                    t.setSoLuongBan30Ngay(rs.getInt("Ban30Ngay"));
                    t.setSanPhamHoatDong(rs.getBoolean("TrangThai"));
                    list.add(t);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi lập báo cáo tồn kho: " + e.getMessage(), e);
        }
    }

    private static void bindKhoang(PreparedStatement ps, LocalDate tuNgay, LocalDate denNgay) throws SQLException {
        ps.setString(1, TrangThaiHoaDon.HOAN_THANH.getNhan());
        ps.setTimestamp(2, Timestamp.valueOf(tuNgay.atStartOfDay()));
        ps.setTimestamp(3, Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
    }

    private static java.math.BigDecimal orZero(java.math.BigDecimal value) {
        return value == null ? java.math.BigDecimal.ZERO : value;
    }
}
