package com.vppmart;

import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.KhachHangBus;
import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.bus.NhanVienBus;
import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.common.BusinessException;
import com.vppmart.dao.SanPhamDAO;
import com.vppmart.model.HoaDon;
import com.vppmart.model.KhachHang;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.NhanVien;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.SanPham;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.TrangThaiPhieuNhap;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchCondition.Logic;
import com.vppmart.model.search.SearchOperator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm thử tìm kiếm nâng cao (AND/OR, nhiều kiểu dữ liệu) trên tất cả các màn hình có hỗ trợ. */
class TimKiemNangCaoTest {

    @BeforeEach
    void setUp() {
        TestDb.reset();
    }

    private static SearchCondition dk(Logic logic, String field, SearchOperator op, String value, String value2) {
        return new SearchCondition(logic, field, op, value, value2);
    }

    private static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase();
    }

    private static Set<Integer> idsSanPham(List<SanPham> ds) {
        return ds.stream().map(SanPham::getMaSP).collect(Collectors.toSet());
    }

    @Test
    void sanPhamAndOrNhieuDieuKien() {
        SanPhamBus bus = new SanPhamBus();
        List<SanPham> tatCa = new SanPhamDAO().findAll();

        // 1) AND: giá bán >= 50.000 VÀ tồn kho <= 0
        List<SearchCondition> dieuKienAnd = List.of(
                dk(Logic.AND, "giaBan", SearchOperator.GTE, "50000", null),
                dk(Logic.AND, "soLuongTon", SearchOperator.LTE, "0", null));
        List<SanPham> kqAnd = bus.timKiemNangCao(dieuKienAnd);
        Set<Integer> mongDoiAnd = tatCa.stream()
                .filter(s -> s.getGiaBan().compareTo(new BigDecimal("50000")) >= 0 && s.getSoLuongTon() <= 0)
                .map(SanPham::getMaSP).collect(Collectors.toSet());
        assertEquals(mongDoiAnd, idsSanPham(kqAnd));
        assertTrue(kqAnd.stream().allMatch(s -> s.getGiaBan().compareTo(new BigDecimal("50000")) >= 0 && s.getSoLuongTon() <= 0));

        // 2) OR: giá bán >= 100.000 HOẶC tồn kho <= 0
        List<SearchCondition> dieuKienOr = List.of(
                dk(Logic.AND, "giaBan", SearchOperator.GTE, "100000", null),
                dk(Logic.OR, "soLuongTon", SearchOperator.LTE, "0", null));
        List<SanPham> kqOr = bus.timKiemNangCao(dieuKienOr);
        Set<Integer> mongDoiOr = tatCa.stream()
                .filter(s -> s.getGiaBan().compareTo(new BigDecimal("100000")) >= 0 || s.getSoLuongTon() <= 0)
                .map(SanPham::getMaSP).collect(Collectors.toSet());
        assertEquals(mongDoiOr, idsSanPham(kqOr));
        assertTrue(kqOr.size() >= kqAnd.size());

        // 3) Ba điều kiện, kết hợp BETWEEN + CONTAINS + OR:
        //    ((Loại chứa "bút" AND Giá bán trong khoảng 5.000..20.000) OR Tồn kho <= 0)
        List<SearchCondition> baDieuKien = List.of(
                dk(Logic.AND, "tenLoai", SearchOperator.CONTAINS, "bút", null),
                dk(Logic.AND, "giaBan", SearchOperator.BETWEEN, "5000", "20000"),
                dk(Logic.OR, "soLuongTon", SearchOperator.LTE, "0", null));
        List<SanPham> kqBa = bus.timKiemNangCao(baDieuKien);
        Set<Integer> mongDoiBa = tatCa.stream()
                .filter(s -> (norm(s.getTenLoai()).contains("but")
                        && s.getGiaBan().compareTo(new BigDecimal("5000")) >= 0
                        && s.getGiaBan().compareTo(new BigDecimal("20000")) <= 0)
                        || s.getSoLuongTon() <= 0)
                .map(SanPham::getMaSP).collect(Collectors.toSet());
        assertEquals(mongDoiBa, idsSanPham(kqBa));
        assertTrue(kqBa.stream().anyMatch(s -> norm(s.getTenLoai()).contains("but")));

        // 4) Choice + trạng thái: "Ngừng kinh doanh" (sp40)
        List<SanPham> ngung = bus.timKiemNangCao(List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Ngừng kinh doanh", null)));
        assertTrue(ngung.stream().anyMatch(s -> s.getMaSP() == 40));
        assertTrue(ngung.stream().allMatch(s -> !s.isTrangThai()));

        // 5) NOT_CONTAINS + STARTS_WITH
        List<SearchCondition> phuDinh = List.of(
                dk(Logic.AND, "tenSP", SearchOperator.STARTS_WITH, "Bút", null),
                dk(Logic.AND, "tenSP", SearchOperator.NOT_CONTAINS, "Thiên Long", null));
        List<SanPham> kqPhuDinh = bus.timKiemNangCao(phuDinh);
        Set<Integer> mongDoiPhuDinh = tatCa.stream()
                .filter(s -> norm(s.getTenSP()).startsWith("but") && !norm(s.getTenSP()).contains("thien long"))
                .map(SanPham::getMaSP).collect(Collectors.toSet());
        assertEquals(mongDoiPhuDinh, idsSanPham(kqPhuDinh));
    }

    @Test
    void sanPhamDieuKienKhongHopLe() {
        SanPhamBus bus = new SanPhamBus();
        // Không có điều kiện
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of()));
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(null));
        // Trường không tồn tại (chống injection qua fieldKey)
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "tenSP; DROP TABLE SanPham;--", SearchOperator.CONTAINS, "x", null))));
        // Sai kiểu số
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "giaBan", SearchOperator.GTE, "không-phải-số", null))));
        // Toán tử không hỗ trợ cho kiểu dữ liệu
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "tenSP", SearchOperator.GT, "10", null))));
        // BETWEEN thiếu giá trị thứ hai / khoảng ngược
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "giaBan", SearchOperator.BETWEEN, "10000", null))));
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "giaBan", SearchOperator.BETWEEN, "20000", "10000"))));
        // Choice không hợp lệ
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Không tồn tại", null))));
        // Giá trị rỗng
        assertThrows(BusinessException.class, () -> bus.timKiemNangCao(List.of(
                dk(Logic.AND, "tenSP", SearchOperator.CONTAINS, "   ", null))));
    }

    @Test
    void hoaDonVaPhieuNhap() {
        LocalDate homNay = LocalDate.now();
        HoaDonBus hdBus = new HoaDonBus();
        PhieuNhapBus pnBus = new PhieuNhapBus();

        // Hóa đơn: ngày lập trong khoảng 7 ngày AND trạng thái Hoàn thành
        List<SearchCondition> dkHD = List.of(
                dk(Logic.AND, "ngayLap", SearchOperator.BETWEEN, homNay.minusDays(6).toString(), homNay.toString()),
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Hoàn thành", null));
        List<HoaDon> kqHD = hdBus.timKiemNangCao(dkHD);
        List<HoaDon> mongDoiHD = hdBus.timKiem(homNay.minusDays(6), homNay, null, TrangThaiHoaDon.HOAN_THANH);
        assertEquals(mongDoiHD.size(), kqHD.size());
        assertEquals(mongDoiHD.stream().map(HoaDon::getMaHD).collect(Collectors.toSet()),
                kqHD.stream().map(HoaDon::getMaHD).collect(Collectors.toSet()));
        assertTrue(kqHD.stream().allMatch(h -> !h.isDaHuy()));

        // Hóa đơn: trạng thái Đã hủy OR thành tiền >= 1.000.000
        List<SearchCondition> dkHD2 = List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Đã hủy", null),
                dk(Logic.OR, "thanhTien", SearchOperator.GTE, "1000000", null));
        List<HoaDon> kqHD2 = hdBus.timKiemNangCao(dkHD2);
        List<HoaDon> tatCaHD = hdBus.timKiem(null, null, null, null);
        Set<Integer> mongDoiHD2 = tatCaHD.stream()
                .filter(h -> h.isDaHuy() || h.getThanhTien().compareTo(new BigDecimal("1000000")) >= 0)
                .map(HoaDon::getMaHD).collect(Collectors.toSet());
        assertEquals(mongDoiHD2, kqHD2.stream().map(HoaDon::getMaHD).collect(Collectors.toSet()));
        assertTrue(kqHD2.stream().anyMatch(HoaDon::isDaHuy));

        // Hóa đơn: phương thức thanh toán EQUALS + tổng tiền > 0
        List<HoaDon> kqPttt = hdBus.timKiemNangCao(List.of(
                dk(Logic.AND, "phuongThucTT", SearchOperator.EQUALS, "Tiền mặt", null),
                dk(Logic.AND, "tongTien", SearchOperator.GT, "0", null)));
        assertTrue(kqPttt.stream().allMatch(h -> h.getPhuongThucTT().getNhan().equals("Tiền mặt")));

        // Phiếu nhập: trạng thái Đã hủy
        List<PhieuNhap> kqHuy = pnBus.timKiemNangCao(List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Đã hủy", null)));
        assertEquals(pnBus.timKiem(null, null, null, TrangThaiPhieuNhap.DA_HUY).size(), kqHuy.size());
        assertTrue(kqHuy.stream().allMatch(PhieuNhap::isDaHuy));

        // Phiếu nhập: ngày nhập trong 30 ngày AND tổng tiền >= 1.000.000
        List<PhieuNhap> kqPN = pnBus.timKiemNangCao(List.of(
                dk(Logic.AND, "ngayNhap", SearchOperator.BETWEEN, homNay.minusDays(30).toString(), homNay.toString()),
                dk(Logic.AND, "tongTien", SearchOperator.GTE, "1000000", null)));
        Set<Integer> mongDoiPN = pnBus.timKiem(homNay.minusDays(30), homNay, null, null).stream()
                .filter(p -> p.getTongTien().compareTo(new BigDecimal("1000000")) >= 0)
                .map(PhieuNhap::getMaPN).collect(Collectors.toSet());
        assertEquals(mongDoiPN, kqPN.stream().map(PhieuNhap::getMaPN).collect(Collectors.toSet()));
    }

    @Test
    void khachHangNhanVienNhaCungCap() {
        KhachHangBus khBus = new KhachHangBus();
        NhanVienBus nvBus = new NhanVienBus();
        NhaCungCapBus nccBus = new NhaCungCapBus();

        // Khách hàng: Bán buôn OR điểm tích lũy >= 50
        List<KhachHang> kqKH = khBus.timKiemNangCao(List.of(
                dk(Logic.AND, "loaiKH", SearchOperator.EQUALS, "Bán buôn", null),
                dk(Logic.OR, "diemTichLuy", SearchOperator.GTE, "50", null)));
        List<KhachHang> tatCaKH = khBus.layTatCa();
        Set<Integer> mongDoiKH = tatCaKH.stream()
                .filter(k -> k.isBanBuon() || k.getDiemTichLuy() >= 50)
                .map(KhachHang::getMaKH).collect(Collectors.toSet());
        assertEquals(mongDoiKH, kqKH.stream().map(KhachHang::getMaKH).collect(Collectors.toSet()));
        assertTrue(kqKH.stream().anyMatch(KhachHang::isBanBuon));

        // Khách hàng: trạng thái "Ngừng hoạt động"
        List<KhachHang> khNghi = khBus.timKiemNangCao(List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Ngừng hoạt động", null)));
        assertTrue(khNghi.stream().allMatch(k -> !k.isTrangThai()));

        // Nhân viên: vai trò Quản lý AND đang làm việc
        List<NhanVien> kqNV = nvBus.timKiemNangCao(List.of(
                dk(Logic.AND, "vaiTro", SearchOperator.EQUALS, "Quản lý", null),
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Đang làm việc", null)));
        List<NhanVien> tatCaNV = nvBus.layTatCa();
        Set<Integer> mongDoiNV = tatCaNV.stream()
                .filter(n -> n.isQuanLy() && n.isHoatDong())
                .map(NhanVien::getMaNV).collect(Collectors.toSet());
        assertEquals(mongDoiNV, kqNV.stream().map(NhanVien::getMaNV).collect(Collectors.toSet()));
        assertTrue(kqNV.stream().anyMatch(n -> n.getTenDangNhap().equals("admin")));

        // Nhân viên: giới tính Nữ AND tên chứa "Thị"
        List<NhanVien> nvNu = nvBus.timKiemNangCao(List.of(
                dk(Logic.AND, "gioiTinh", SearchOperator.EQUALS, "Nữ", null),
                dk(Logic.AND, "tenNV", SearchOperator.CONTAINS, "Thị", null)));
        Set<Integer> mongDoiNu = tatCaNV.stream()
                .filter(n -> "Nữ".equals(n.getGioiTinh()) && norm(n.getTenNV()).contains("thi"))
                .map(NhanVien::getMaNV).collect(Collectors.toSet());
        assertEquals(mongDoiNu, nvNu.stream().map(NhanVien::getMaNV).collect(Collectors.toSet()));
        assertTrue(nvNu.stream().allMatch(n -> "Nữ".equals(n.getGioiTinh())));

        // Nhà cung cấp: đang hợp tác AND (tên chứa "a" OR điện thoại bắt đầu bằng "09")
        List<NhaCungCap> kqNCC = nccBus.timKiemNangCao(List.of(
                dk(Logic.AND, "trangThai", SearchOperator.EQUALS, "Đang hợp tác", null),
                dk(Logic.AND, "tenNCC", SearchOperator.CONTAINS, "a", null),
                dk(Logic.OR, "dienThoai", SearchOperator.STARTS_WITH, "09", null)));
        List<NhaCungCap> tatCaNCC = nccBus.layTatCa();
        Set<Integer> mongDoiNCC = tatCaNCC.stream()
                .filter(n -> n.isTrangThai()
                        && (n.getTenNCC().toLowerCase().contains("a") || (n.getDienThoai() != null && n.getDienThoai().startsWith("09"))))
                .map(NhaCungCap::getMaNCC).collect(Collectors.toSet());
        assertEquals(mongDoiNCC, kqNCC.stream().map(NhaCungCap::getMaNCC).collect(Collectors.toSet()));
    }
}
