package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.HoaDonDAO;
import com.vppmart.dao.PhieuNhapDAO;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.HoaDon;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.dto.DoanhThuKy;
import com.vppmart.model.dto.DoanhThuTheoLoai;
import com.vppmart.model.dto.KhachHangThanhToan;
import com.vppmart.model.dto.SanPhamBanChay;
import com.vppmart.model.dto.ThongKeDoanhThu;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.report.ReportDocument;
import com.vppmart.report.ReportLayout;
import com.vppmart.report.ReportPdfExporter;
import com.vppmart.report.ReportTable;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;
import com.vppmart.util.NumberToWords;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Nghiệp vụ lập báo cáo in ấn / PDF:
 * Hóa đơn bán hàng, Phiếu nhập hàng, Báo cáo tồn kho, Báo cáo doanh thu.
 */
public class ReportBus {

    private static final ReportTable.CanLe T = ReportTable.CanLe.TRAI;
    private static final ReportTable.CanLe P = ReportTable.CanLe.PHAI;
    private static final ReportTable.CanLe G = ReportTable.CanLe.GIUA;

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final PhieuNhapDAO phieuNhapDAO = new PhieuNhapDAO();
    private final ThongKeBus thongKeBus = new ThongKeBus();

    // ------------------------------------------------------------------ hóa đơn

    public ReportDocument buildHoaDon(int maHD) {
        HoaDon hd = hoaDonDAO.findById(maHD);
        if (hd == null) throw new BusinessException("Không tìm thấy hóa đơn cần in.");
        List<ChiTietHoaDon> ds = hoaDonDAO.findChiTiet(maHD);

        ReportDocument doc = new ReportDocument("HÓA ĐƠN BÁN HÀNG");
        doc.phuDe("Số hóa đơn: " + hd.getMaHienThi() + (hd.isDaHuy() ? "   •   [ĐÃ HỦY]" : ""));
        doc.themThongTin("Mã hóa đơn", hd.getMaHienThi());
        doc.themThongTin("Ngày lập", DateUtil.formatDateTime(hd.getNgayLap()));
        doc.themThongTin("Khách hàng", hd.getTenKhachHangHienThi());
        doc.themThongTin("Nhân viên lập", hd.getTenNhanVien());
        doc.themThongTin("Phương thức thanh toán", hd.getPhuongThucTT().getNhan());
        doc.themThongTin("Trạng thái", hd.getTrangThai().getNhan());
        String ghiChu = hd.getGhiChu() == null || hd.getGhiChu().isBlank() ? "—" : hd.getGhiChu();
        doc.themThongTin("Ghi chú", ghiChu);

        ReportTable bang = new ReportTable("Chi tiết sản phẩm",
                new String[]{"STT", "Tên sản phẩm", "ĐVT", "SL", "Đơn giá", "Thành tiền"},
                new int[]{5, 38, 8, 7, 20, 22},
                new ReportTable.CanLe[]{G, T, G, G, P, P});
        int stt = 0;
        int tongSoLuong = 0;
        for (ChiTietHoaDon ct : ds) {
            stt++;
            tongSoLuong += ct.getSoLuong();
            bang.themDong(String.valueOf(stt), ct.getTenSanPham(), ct.getDonViTinh(), String.valueOf(ct.getSoLuong()),
                    tien(ct.getDonGia()), tien(ct.getThanhTien()));
        }
        bang.datDongTong("", "TỔNG CỘNG", "", String.valueOf(tongSoLuong), "Tổng tiền hàng", tien(hd.getTongTien()));
        doc.themBang(bang);

        doc.themDoan("Tổng tiền hàng: " + tien(hd.getTongTien()));
        doc.themDoan("Giảm giá (" + MoneyUtil.formatPercent(hd.getGiamGia()) + "): -" + tien(hd.getSoTienGiam()));
        doc.themDoanDam("THÀNH TIỀN PHẢI THANH TOÁN: " + tien(hd.getThanhTien()));
        doc.themDoan("Bằng chữ: " + NumberToWords.docTien(hd.getThanhTien()) + ".");

        if (hd.isDaHuy()) {
            doc.themGhiChu("Lưu ý: Hóa đơn này đã bị hủy, không có giá trị thanh toán. Hàng hóa đã được hoàn lại kho.");
        } else if (hd.getMaKH() != null) {
            doc.themGhiChu("Điểm tích lũy cộng cho khách hàng: " + HoaDonDAO.tinhDiem(hd.getThanhTien())
                    + " điểm (1 điểm / 10.000 đ thành tiền).");
        }
        doc.themGhiChu("Quý khách vui lòng kiểm tra kỹ hàng hóa và giữ hóa đơn để được hỗ trợ đổi trả trong vòng 7 ngày (còn nguyên tem nhãn).");
        doc.datChuKy("Người mua hàng", "Người lập hóa đơn");
        return doc;
    }

    // ------------------------------------------------------------------ phiếu nhập

    public ReportDocument buildPhieuNhap(int maPN) {
        PhieuNhap pn = phieuNhapDAO.findById(maPN);
        if (pn == null) throw new BusinessException("Không tìm thấy phiếu nhập cần in.");
        List<ChiTietPhieuNhap> ds = phieuNhapDAO.findChiTiet(maPN);

        ReportDocument doc = new ReportDocument("PHIẾU NHẬP HÀNG");
        doc.phuDe("Số phiếu: " + pn.getMaHienThi() + (pn.isDaHuy() ? "   •   [ĐÃ HỦY]" : ""));
        doc.themThongTin("Mã phiếu nhập", pn.getMaHienThi());
        doc.themThongTin("Ngày nhập", DateUtil.formatDateTime(pn.getNgayNhap()));
        doc.themThongTin("Nhà cung cấp", pn.getTenNhaCungCap());
        doc.themThongTin("Nhân viên nhập", pn.getTenNhanVien());
        doc.themThongTin("Trạng thái", pn.getTrangThai().getNhan());
        String ghiChu = pn.getGhiChu() == null || pn.getGhiChu().isBlank() ? "—" : pn.getGhiChu();
        doc.themThongTin("Ghi chú", ghiChu);

        ReportTable bang = new ReportTable("Chi tiết hàng nhập",
                new String[]{"STT", "Tên sản phẩm", "ĐVT", "SL", "Đơn giá nhập", "Thành tiền"},
                new int[]{5, 39, 8, 7, 19, 22},
                new ReportTable.CanLe[]{G, T, G, G, P, P});
        int stt = 0;
        int tongSoLuong = 0;
        for (ChiTietPhieuNhap ct : ds) {
            stt++;
            tongSoLuong += ct.getSoLuong();
            bang.themDong(String.valueOf(stt), ct.getTenSanPham(), ct.getDonViTinh(), String.valueOf(ct.getSoLuong()),
                    tien(ct.getDonGiaNhap()), tien(ct.getThanhTien()));
        }
        bang.datDongTong("", "TỔNG CỘNG", "", String.valueOf(tongSoLuong), "Tổng tiền nhập", tien(pn.getTongTien()));
        doc.themBang(bang);

        doc.themDoanDam("TỔNG TIỀN NHẬP HÀNG: " + tien(pn.getTongTien()));
        doc.themDoan("Bằng chữ: " + NumberToWords.docTien(pn.getTongTien()) + ".");
        if (pn.isDaHuy()) {
            doc.themGhiChu("Lưu ý: Phiếu nhập này đã bị hủy; hàng hóa đã được thu hồi khỏi kho.");
        } else {
            doc.themGhiChu("Giá nhập của từng sản phẩm được cập nhật theo đơn giá nhập mới sau khi lập phiếu.");
        }
        doc.datChuKy("Người giao hàng", "Người lập phiếu");
        return doc;
    }

    // ------------------------------------------------------------------ tồn kho

    public ReportDocument buildBaoCaoTonKho() {
        List<TonKhoItem> ds = thongKeBus.baoCaoTonKho();
        int kinhDoanh = 0, hetHang = 0, sapHet = 0, chamBan = 0, ngungBan = 0;
        BigDecimal giaTriTon = BigDecimal.ZERO;
        for (TonKhoItem t : ds) {
            if (!t.isSanPhamHoatDong()) {
                ngungBan++;
                continue;
            }
            kinhDoanh++;
            giaTriTon = giaTriTon.add(t.getGiaTriTon());
            if (t.isHetHang()) hetHang++;
            else if (t.isSapHet()) sapHet++;
            if (t.isChamBan()) chamBan++;
        }

        ReportDocument doc = new ReportDocument("BÁO CÁO TỒN KHO");
        doc.phuDe("Thời điểm lập: " + DateUtil.formatDateTime(LocalDateTime.now()));
        doc.themThongTin("Tổng số sản phẩm", String.valueOf(ds.size()));
        doc.themThongTin("Đang kinh doanh", String.valueOf(kinhDoanh));
        doc.themThongTin("Hết hàng", String.valueOf(hetHang));
        doc.themThongTin("Sắp hết hàng", String.valueOf(sapHet));
        doc.themThongTin("Chậm bán (tồn > 0, không bán trong 30 ngày)", String.valueOf(chamBan));
        doc.themThongTin("Ngừng kinh doanh", String.valueOf(ngungBan));
        doc.themThongTin("Tổng giá trị tồn (đang kinh doanh)", tien(giaTriTon));
        doc.themThongTin("Đơn vị tiền tệ", "Việt Nam Đồng (VND)");

        ReportTable bang = new ReportTable("Chi tiết tồn kho theo sản phẩm",
                new String[]{"STT", "Mã SP", "Tên sản phẩm", "Loại sản phẩm", "ĐVT", "Tồn kho", "Tối thiểu", "Giá trị tồn", "Đánh giá"},
                new int[]{4, 7, 25, 14, 6, 6, 7, 15, 16},
                new ReportTable.CanLe[]{G, G, T, T, G, P, P, P, G});
        int stt = 0;
        for (TonKhoItem t : ds) {
            stt++;
            bang.themDong(String.valueOf(stt), String.format("SP%03d", t.getMaSP()), t.getTenSP(), t.getTenLoai(),
                    t.getDonViTinh(), String.valueOf(t.getSoLuongTon()), String.valueOf(t.getMucToiThieu()),
                    tien(t.getGiaTriTon()), t.getNhanTrangThai());
        }
        bang.datDongTong("", "", "TỔNG GIÁ TRỊ TỒN (ĐANG KINH DOANH)", "", "", "", "", tien(giaTriTon), "");
        doc.themBang(bang);
        doc.themGhiChu("Ghi chú: Sắp hết = tồn kho > 0 và ≤ mức tối thiểu; Hết hàng = tồn kho ≤ 0; Chậm bán = còn tồn nhưng không phát sinh bán trong 30 ngày gần nhất; Giá trị tồn = Số lượng tồn × Giá nhập hiện tại; Ngừng bán = sản phẩm đã ngừng kinh doanh.");
        doc.datChuKy("Người lập báo cáo", "Quản lý xác nhận");
        return doc;
    }

    // ------------------------------------------------------------------ doanh thu

    public ReportDocument buildBaoCaoDoanhThu(LocalDate tuNgay, LocalDate denNgay) {
        ThongKeDoanhThu tk = thongKeBus.thongKeDoanhThu(tuNgay, denNgay);
        List<SanPhamBanChay> topSP = thongKeBus.topSanPhamBanChay(tuNgay, denNgay, 10);
        List<DoanhThuTheoLoai> theoLoai = thongKeBus.doanhThuTheoLoai(tuNgay, denNgay);
        List<KhachHangThanhToan> topKH = thongKeBus.topKhachHang(tuNgay, denNgay, 5);

        ReportDocument doc = new ReportDocument("BÁO CÁO DOANH THU BÁN HÀNG");
        doc.phuDe("Từ ngày " + DateUtil.formatDate(tuNgay) + " đến ngày " + DateUtil.formatDate(denNgay));
        doc.themThongTin("Kỳ báo cáo", DateUtil.formatDate(tuNgay) + " - " + DateUtil.formatDate(denNgay));
        doc.themThongTin("Ngày lập báo cáo", DateUtil.formatDateTime(LocalDateTime.now()));
        doc.themThongTin("Tổng doanh thu thuần", tien(tk.getTongThanhTien()));
        doc.themThongTin("Tổng tiền hàng", tien(tk.getTongTien()));
        doc.themThongTin("Tổng giảm giá", tien(tk.getTongGiamGia()));
        doc.themThongTin("Số hóa đơn hoàn thành", String.valueOf(tk.getTongHoaDon()));
        doc.themThongTin("Trung bình mỗi hóa đơn", tien(tk.getTrungBinhHoaDon()));

        // 1. Doanh thu theo kỳ
        ReportTable bangKy = new ReportTable("1. Doanh thu theo kỳ",
                new String[]{"Kỳ", "Số hóa đơn", "Tổng tiền hàng", "Giảm giá", "Doanh thu thuần"},
                new int[]{22, 14, 22, 18, 24},
                new ReportTable.CanLe[]{T, G, P, P, P});
        for (DoanhThuKy k : tk.getDsTheoKy()) {
            bangKy.themDong(k.getNhan(), String.valueOf(k.getSoHoaDon()), tien(k.getTongTien()),
                    tien(k.getGiamGia()), tien(k.getThanhTien()));
        }
        bangKy.datDongTong("TỔNG CỘNG", String.valueOf(tk.getTongHoaDon()), tien(tk.getTongTien()),
                tien(tk.getTongGiamGia()), tien(tk.getTongThanhTien()));
        doc.themBang(bangKy);

        // 2. Top sản phẩm bán chạy
        ReportTable bangSP = new ReportTable("2. Top 10 sản phẩm bán chạy",
                new String[]{"STT", "Mã SP", "Tên sản phẩm", "Loại sản phẩm", "ĐVT", "SL bán", "Doanh thu", "Lợi nhuận"},
                new int[]{5, 7, 29, 14, 6, 7, 17, 15},
                new ReportTable.CanLe[]{G, G, T, T, G, P, P, P});
        if (topSP.isEmpty()) {
            bangSP.themDong("", "", "Chưa có sản phẩm nào được bán trong kỳ", "", "", "", "", "");
        } else {
            int stt = 0, tongSL = 0;
            BigDecimal tongDT = BigDecimal.ZERO, tongLN = BigDecimal.ZERO;
            for (SanPhamBanChay s : topSP) {
                stt++;
                tongSL += s.getSoLuongBan();
                tongDT = tongDT.add(s.getDoanhThu());
                tongLN = tongLN.add(s.getLoiNhuan());
                bangSP.themDong(String.valueOf(stt), String.format("SP%03d", s.getMaSP()), s.getTenSP(), s.getTenLoai(),
                        s.getDonViTinh(), String.valueOf(s.getSoLuongBan()), tien(s.getDoanhThu()), tien(s.getLoiNhuan()));
            }
            bangSP.datDongTong("", "", "TỔNG CỘNG", "", "", String.valueOf(tongSL), tien(tongDT), tien(tongLN));
        }
        doc.themBang(bangSP);

        // 3. Doanh thu theo loại
        ReportTable bangLoai = new ReportTable("3. Doanh thu theo loại sản phẩm",
                new String[]{"STT", "Loại sản phẩm", "Số lượng bán", "Doanh thu", "Tỷ trọng"},
                new int[]{7, 41, 14, 22, 16},
                new ReportTable.CanLe[]{G, T, P, P, P});
        if (theoLoai.isEmpty()) {
            bangLoai.themDong("", "Chưa có dữ liệu trong kỳ", "", "", "");
        } else {
            int stt = 0, tongSL = 0;
            BigDecimal tongDT = BigDecimal.ZERO;
            for (DoanhThuTheoLoai d : theoLoai) {
                stt++;
                tongSL += d.getSoLuongBan();
                tongDT = tongDT.add(d.getDoanhThu());
                bangLoai.themDong(String.valueOf(stt), d.getTenLoai(), String.valueOf(d.getSoLuongBan()),
                        tien(d.getDoanhThu()), String.format("%.1f%%", d.getTyTrong()).replace('.', ','));
            }
            bangLoai.datDongTong("", "TỔNG CỘNG", String.valueOf(tongSL), tien(tongDT), "100,0%");
        }
        doc.themBang(bangLoai);

        // 4. Top khách hàng
        ReportTable bangKH = new ReportTable("4. Top 5 khách hàng chi tiêu nhiều nhất",
                new String[]{"Hạng", "Khách hàng", "Điện thoại", "Số HĐ", "Tổng chi tiêu", "Điểm tích lũy"},
                new int[]{7, 31, 16, 9, 21, 16},
                new ReportTable.CanLe[]{G, T, T, G, P, P});
        if (topKH.isEmpty()) {
            bangKH.themDong("", "Chưa có khách hàng nào phát sinh trong kỳ", "", "", "", "");
        } else {
            int hang = 0;
            for (KhachHangThanhToan k : topKH) {
                hang++;
                bangKH.themDong(String.valueOf(hang), k.getTenKH(), k.getDienThoai() == null ? "—" : k.getDienThoai(),
                        String.valueOf(k.getSoHoaDon()), tien(k.getTongChiTieu()), String.valueOf(k.getDiemTichLuy()));
            }
        }
        doc.themBang(bangKH);

        doc.themGhiChu("Ghi chú: Doanh thu chỉ tính các hóa đơn có trạng thái Hoàn thành (không gồm hóa đơn Đã hủy). "
                + "Lợi nhuận ước tính = Σ Số lượng bán × (Đơn giá bán – Giá nhập hiện tại của sản phẩm). "
                + "Điểm tích lũy trong bảng khách hàng là điểm hiện tại trên hệ thống.");
        doc.datChuKy("Người lập báo cáo", "Quản lý xác nhận");
        return doc;
    }

    /** Tiện ích: xuất trực tiếp một ReportDocument ra PDF. */
    public void xuatPdf(ReportDocument doc, File file) {
        ReportPdfExporter.xuatPdf(ReportLayout.of(doc), file);
    }

    private static String tien(BigDecimal value) {
        return MoneyUtil.formatNumber(value) + " đ";
    }
}
