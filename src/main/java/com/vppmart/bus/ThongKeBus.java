package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.HoaDonDAO;
import com.vppmart.dao.ThongKeDAO;
import com.vppmart.model.dto.DoanhThuKy;
import com.vppmart.model.dto.DoanhThuNgay;
import com.vppmart.model.dto.DoanhThuTheoLoai;
import com.vppmart.model.dto.KhachHangThanhToan;
import com.vppmart.model.dto.SanPhamBanChay;
import com.vppmart.model.dto.ThongKeDoanhThu;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.model.dto.TongQuan;
import com.vppmart.util.DateUtil;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.MoneyUtil;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nghiệp vụ thống kê – báo cáo tổng hợp:
 * doanh thu theo kỳ, sản phẩm bán chạy, doanh thu theo loại, khách hàng thân thiết, tồn kho, tổng quan Dashboard.
 */
public class ThongKeBus {

    private static final int SO_NGAY_TOI_DA_GROUP_NGAY = 62;

    private final ThongKeDAO thongKeDAO = new ThongKeDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    /**
     * Thống kê doanh thu trong khoảng [tuNgay, denNgay].
     * - Khoảng ≤ 62 ngày: mỗi ngày một dòng (ngày không bán = 0).
     * - Khoảng dài hơn: gom theo tháng (tháng không bán = 0).
     */
    public ThongKeDoanhThu thongKeDoanhThu(LocalDate tuNgay, LocalDate denNgay) {
        kiemTraKhoangBatBuoc(tuNgay, denNgay);
        List<DoanhThuNgay> raw = thongKeDAO.doanhThuTheoNgay(tuNgay, denNgay);
        Map<LocalDate, DoanhThuNgay> theoNgay = new HashMap<>();
        for (DoanhThuNgay d : raw) theoNgay.put(d.getNgay(), d);

        long soNgay = ChronoUnit.DAYS.between(tuNgay, denNgay) + 1;
        List<DoanhThuKy> dsKy = new ArrayList<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        BigDecimal tongGiamGia = BigDecimal.ZERO;
        BigDecimal tongThanhTien = BigDecimal.ZERO;
        int tongHoaDon = 0;

        if (soNgay <= SO_NGAY_TOI_DA_GROUP_NGAY) {
            for (LocalDate ngay = tuNgay; !ngay.isAfter(denNgay); ngay = ngay.plusDays(1)) {
                DoanhThuNgay x = theoNgay.get(ngay);
                DoanhThuKy ky = new DoanhThuKy();
                ky.setNhan(String.format("%02d/%02d", ngay.getDayOfMonth(), ngay.getMonthValue()));
                ky.setTuNgay(ngay);
                ky.setDenNgay(ngay);
                if (x != null) {
                    ky.setSoHoaDon(x.getSoHoaDon());
                    ky.setTongTien(x.getTongTien());
                    ky.setGiamGia(x.getGiamGia());
                    ky.setThanhTien(x.getThanhTien());
                    tongTien = tongTien.add(x.getTongTien());
                    tongGiamGia = tongGiamGia.add(x.getGiamGia());
                    tongThanhTien = tongThanhTien.add(x.getThanhTien());
                    tongHoaDon += x.getSoHoaDon();
                }
                dsKy.add(ky);
            }
        } else {
            Map<YearMonth, DoanhThuKy> theoThang = new LinkedHashMap<>();
            YearMonth batDau = YearMonth.from(tuNgay);
            YearMonth ketThuc = YearMonth.from(denNgay);
            for (YearMonth ym = batDau; !ym.isAfter(ketThuc); ym = ym.plusMonths(1)) {
                DoanhThuKy ky = new DoanhThuKy();
                ky.setNhan("Tháng " + ym.getMonthValue() + "/" + ym.getYear());
                ky.setTuNgay(ym.atDay(1));
                ky.setDenNgay(ym.atEndOfMonth());
                theoThang.put(ym, ky);
                dsKy.add(ky);
            }
            for (Map.Entry<LocalDate, DoanhThuNgay> e : theoNgay.entrySet()) {
                DoanhThuKy ky = theoThang.get(YearMonth.from(e.getKey()));
                if (ky == null) continue;
                DoanhThuNgay x = e.getValue();
                ky.setSoHoaDon(ky.getSoHoaDon() + x.getSoHoaDon());
                ky.setTongTien(ky.getTongTien().add(x.getTongTien()));
                ky.setGiamGia(ky.getGiamGia().add(x.getGiamGia()));
                ky.setThanhTien(ky.getThanhTien().add(x.getThanhTien()));
                tongTien = tongTien.add(x.getTongTien());
                tongGiamGia = tongGiamGia.add(x.getGiamGia());
                tongThanhTien = tongThanhTien.add(x.getThanhTien());
                tongHoaDon += x.getSoHoaDon();
            }
        }

        ThongKeDoanhThu kq = new ThongKeDoanhThu();
        kq.setTuNgay(tuNgay);
        kq.setDenNgay(denNgay);
        kq.setDsTheoKy(dsKy);
        kq.setTongTien(tongTien);
        kq.setTongGiamGia(tongGiamGia);
        kq.setTongThanhTien(tongThanhTien);
        kq.setTongHoaDon(tongHoaDon);
        kq.setTrungBinhHoaDon(tongHoaDon == 0 ? BigDecimal.ZERO
                : tongThanhTien.divide(BigDecimal.valueOf(tongHoaDon), 0, RoundingMode.HALF_UP));
        return kq;
    }

    /** Top sản phẩm bán chạy nhất trong khoảng ngày (theo số lượng bán giảm dần). */
    public List<SanPhamBanChay> topSanPhamBanChay(LocalDate tuNgay, LocalDate denNgay, int limit) {
        kiemTraKhoangBatBuoc(tuNgay, denNgay);
        int soLuong = limit <= 0 ? 10 : limit;
        return thongKeDAO.topSanPhamBanChay(tuNgay, denNgay, soLuong);
    }

    /** Doanh thu theo loại sản phẩm kèm tỷ trọng % trên tổng doanh thu. */
    public List<DoanhThuTheoLoai> doanhThuTheoLoai(LocalDate tuNgay, LocalDate denNgay) {
        kiemTraKhoangBatBuoc(tuNgay, denNgay);
        List<DoanhThuTheoLoai> ds = thongKeDAO.doanhThuTheoLoai(tuNgay, denNgay);
        BigDecimal tong = BigDecimal.ZERO;
        for (DoanhThuTheoLoai d : ds) tong = tong.add(d.getDoanhThu());
        for (DoanhThuTheoLoai d : ds) {
            d.setTyTrong(tong.signum() == 0 ? 0.0 : d.getDoanhThu().doubleValue() * 100.0 / tong.doubleValue());
        }
        return ds;
    }

    /** Top khách hàng chi tiêu nhiều nhất trong khoảng ngày. */
    public List<KhachHangThanhToan> topKhachHang(LocalDate tuNgay, LocalDate denNgay, int limit) {
        kiemTraKhoangBatBuoc(tuNgay, denNgay);
        int soLuong = limit <= 0 ? 10 : limit;
        return thongKeDAO.topKhachHang(tuNgay, denNgay, soLuong);
    }

    /** Báo cáo tồn kho toàn bộ sản phẩm (kèm số lượng đã bán 30 ngày gần đây). */
    public List<TonKhoItem> baoCaoTonKho() {
        return thongKeDAO.baoCaoTonKho();
    }

    /**
     * Tổng quan cho Dashboard: doanh thu hôm nay, cảnh báo tồn kho, sản phẩm chậm bán,
     * hóa đơn gần đây và biểu đồ doanh thu 7 ngày.
     */
    public TongQuan layTongQuan() {
        LocalDate homNay = LocalDate.now();
        TongQuan tq = new TongQuan();

        // Hôm nay
        List<DoanhThuNgay> homNayRaw = thongKeDAO.doanhThuTheoNgay(homNay, homNay);
        if (!homNayRaw.isEmpty()) {
            DoanhThuNgay x = homNayRaw.get(0);
            tq.setDoanhThuHomNay(x.getThanhTien());
            tq.setSoHoaDonHomNay(x.getSoHoaDon());
            tq.setTrungBinhHomNay(x.getSoHoaDon() == 0 ? BigDecimal.ZERO
                    : x.getThanhTien().divide(BigDecimal.valueOf(x.getSoHoaDon()), 0, RoundingMode.HALF_UP));
        }

        // Tồn kho
        List<TonKhoItem> ton = thongKeDAO.baoCaoTonKho();
        List<TonKhoItem> sapHet = new ArrayList<>();
        List<TonKhoItem> chamBan = new ArrayList<>();
        int soSapHet = 0;
        int soHetHang = 0;
        int soChamBan = 0;
        int soKinhDoanh = 0;
        BigDecimal giaTriTon = BigDecimal.ZERO;
        for (TonKhoItem t : ton) {
            if (!t.isSanPhamHoatDong()) continue;
            soKinhDoanh++;
            giaTriTon = giaTriTon.add(t.getGiaTriTon());
            if (t.isHetHang()) soHetHang++;
            else if (t.isSapHet()) soSapHet++;
            if (t.isChamBan()) soChamBan++;
            if (t.isHetHang() || t.isSapHet()) sapHet.add(t);
            if (t.isChamBan()) chamBan.add(t);
        }
        sapHet.sort((a, b) -> {
            int c = Integer.compare(a.getSoLuongTon(), b.getSoLuongTon());
            return c != 0 ? c : a.getTenSP().compareToIgnoreCase(b.getTenSP());
        });
        chamBan.sort((a, b) -> {
            int c = Integer.compare(b.getSoLuongTon(), a.getSoLuongTon());
            return c != 0 ? c : a.getTenSP().compareToIgnoreCase(b.getTenSP());
        });
        tq.setSanPhamSapHet(soSapHet);
        tq.setSanPhamHetHang(soHetHang);
        tq.setSanPhamChamBan(soChamBan);
        tq.setTongSanPhamKinhDoanh(soKinhDoanh);
        tq.setTongGiaTriTon(giaTriTon);
        tq.setDsSapHet(sapHet);
        tq.setDsChamBan(chamBan);

        // Hóa đơn gần đây
        tq.setHoaDonGanDay(hoaDonDAO.findGanDay(8));

        // Doanh thu 7 ngày gần nhất (bù ngày 0)
        LocalDate tu7 = homNay.minusDays(6);
        List<DoanhThuNgay> raw7 = thongKeDAO.doanhThuTheoNgay(tu7, homNay);
        Map<LocalDate, DoanhThuNgay> map7 = new HashMap<>();
        for (DoanhThuNgay d : raw7) map7.put(d.getNgay(), d);
        List<DoanhThuKy> ds7 = new ArrayList<>();
        for (LocalDate ngay = tu7; !ngay.isAfter(homNay); ngay = ngay.plusDays(1)) {
            DoanhThuKy ky = new DoanhThuKy();
            ky.setNhan(String.format("%02d/%02d", ngay.getDayOfMonth(), ngay.getMonthValue()));
            ky.setTuNgay(ngay);
            ky.setDenNgay(ngay);
            DoanhThuNgay x = map7.get(ngay);
            if (x != null) {
                ky.setSoHoaDon(x.getSoHoaDon());
                ky.setTongTien(x.getTongTien());
                ky.setGiamGia(x.getGiamGia());
                ky.setThanhTien(x.getThanhTien());
            }
            ds7.add(ky);
        }
        tq.setDsDoanhThu7Ngay(ds7);
        return tq;
    }

    // ------------------------------------------------------------------ kiểm tra & xuất Excel

    private static void kiemTraKhoangBatBuoc(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            throw new BusinessException("Vui lòng chọn đầy đủ Từ ngày và Đến ngày.");
        }
        if (tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Từ ngày không được sau Đến ngày.");
        }
    }

    public void xuatExcelDoanhThu(ThongKeDoanhThu tk, File file) {
        String[] headers = {"Kỳ", "Từ ngày", "Đến ngày", "Số hóa đơn", "Tổng tiền hàng", "Giảm giá", "Doanh thu thuần"};
        List<Object[]> rows = new ArrayList<>();
        if (tk != null) {
            for (DoanhThuKy k : tk.getDsTheoKy()) {
                rows.add(new Object[]{k.getNhan(), DateUtil.formatDate(k.getTuNgay()), DateUtil.formatDate(k.getDenNgay()),
                        k.getSoHoaDon(), k.getTongTien(), k.getGiamGia(), k.getThanhTien()});
            }
            rows.add(new Object[]{"TỔNG CỘNG", DateUtil.formatDate(tk.getTuNgay()), DateUtil.formatDate(tk.getDenNgay()),
                    tk.getTongHoaDon(), tk.getTongTien(), tk.getTongGiamGia(), tk.getTongThanhTien()});
        }
        ExcelHelper.export(file, "DoanhThu", "THỐNG KÊ DOANH THU BÁN HÀNG", headers, rows);
    }

    public void xuatExcelSanPhamBanChay(List<SanPhamBanChay> ds, File file) {
        String[] headers = {"Mã SP", "Tên sản phẩm", "Loại sản phẩm", "ĐVT", "Số lượng bán", "Doanh thu", "Lợi nhuận ước tính"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (SanPhamBanChay s : ds) {
                rows.add(new Object[]{s.getMaSP(), s.getTenSP(), s.getTenLoai(), s.getDonViTinh(), s.getSoLuongBan(),
                        s.getDoanhThu(), s.getLoiNhuan()});
            }
        }
        ExcelHelper.export(file, "SanPhamBanChay", "TOP SẢN PHẨM BÁN CHẠY", headers, rows);
    }

    public void xuatExcelDoanhThuTheoLoai(List<DoanhThuTheoLoai> ds, File file) {
        String[] headers = {"Mã loại", "Loại sản phẩm", "Số lượng bán", "Doanh thu", "Tỷ trọng (%)"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (DoanhThuTheoLoai d : ds) {
                rows.add(new Object[]{d.getMaLoai(), d.getTenLoai(), d.getSoLuongBan(), d.getDoanhThu(),
                        String.format("%.1f%%", d.getTyTrong())});
            }
        }
        ExcelHelper.export(file, "DoanhThuTheoLoai", "DOANH THU THEO LOẠI SẢN PHẨM", headers, rows);
    }

    public void xuatExcelKhachHang(List<KhachHangThanhToan> ds, File file) {
        String[] headers = {"Mã KH", "Khách hàng", "Điện thoại", "Số hóa đơn", "Tổng chi tiêu", "Điểm tích lũy"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (KhachHangThanhToan k : ds) {
                rows.add(new Object[]{k.getMaKH(), k.getTenKH(), k.getDienThoai(), k.getSoHoaDon(),
                        k.getTongChiTieu(), k.getDiemTichLuy()});
            }
        }
        ExcelHelper.export(file, "KhachHang", "TOP KHÁCH HÀNG CHI TIÊU", headers, rows);
    }

    public void xuatExcelTonKho(List<TonKhoItem> ds, File file) {
        String[] headers = {"Mã SP", "Tên sản phẩm", "Loại sản phẩm", "ĐVT", "Tồn kho", "Mức tối thiểu",
                "Giá nhập", "Giá trị tồn", "Bán 30 ngày", "Đánh giá"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (TonKhoItem t : ds) {
                rows.add(new Object[]{t.getMaSP(), t.getTenSP(), t.getTenLoai(), t.getDonViTinh(), t.getSoLuongTon(),
                        t.getMucToiThieu(), t.getGiaNhap(), t.getGiaTriTon(), t.getSoLuongBan30Ngay(), t.getNhanTrangThai()});
            }
        }
        ExcelHelper.export(file, "TonKho", "BÁO CÁO TỒN KHO", headers, rows);
    }

    @SuppressWarnings("unused")
    private static String formatVnd(BigDecimal value) {
        return MoneyUtil.formatVnd(value);
    }
}
