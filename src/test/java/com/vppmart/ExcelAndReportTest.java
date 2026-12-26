package com.vppmart;

import com.lowagie.text.pdf.PdfReader;
import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.KhachHangBus;
import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.bus.ReportBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.bus.ThongKeBus;
import com.vppmart.model.HoaDon;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiKhachHang;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.SanPham;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.dto.ImportResult;
import com.vppmart.model.dto.ThongKeDoanhThu;
import com.vppmart.report.ReportDocument;
import com.vppmart.report.ReportLayout;
import com.vppmart.report.ReportPdfExporter;
import com.vppmart.report.ReportPrintable;
import com.vppmart.report.ReportRenderer;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.NumberToWords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm thử xuất/nhập Excel, báo cáo (layout, render, PDF, printable) và đọc số tiền bằng chữ. */
class ExcelAndReportTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        TestDb.reset();
    }

    // ------------------------------------------------------------------ Excel

    @Test
    void xuatExcelSanPhamVaDocLai() {
        SanPhamBus bus = new SanPhamBus();
        List<SanPham> ds = bus.timKiem(null, null, null, null);
        assertEquals(40, ds.size());

        File file = tempDir.resolve("sanpham.xlsx").toFile();
        bus.xuatExcel(ds, file);
        assertTrue(file.exists());
        assertTrue(file.length() > 5_000);

        String[] headers = {"Mã SP", "Tên sản phẩm", "Loại sản phẩm", "Nhà cung cấp", "Đơn vị tính", "Giá nhập", "Giá bán",
                "Số lượng tồn", "Mức tối thiểu", "Trạng thái tồn kho", "Vị trí kho", "Mô tả", "Trạng thái kinh doanh"};
        List<ExcelHelper.SheetRow> rows = ExcelHelper.readRows(file, headers);
        assertEquals(ds.size(), rows.size());
        String[] dongTL027 = rows.stream().map(ExcelHelper.SheetRow::getValues)
                .filter(v -> "Bút bi Thiên Long TL-027".equals(v[1]))
                .findFirst().orElseThrow();
        assertEquals("1", dongTL027[0]);
        assertEquals("5,000", dongTL027[6]);
        assertEquals("Đang kinh doanh", dongTL027[12]);
    }

    @Test
    void nhapExcelSanPhamCoDongLoi() {
        SanPhamBus bus = new SanPhamBus();
        LoaiSanPham loai = new LoaiSanPhamBus().layTatCa().get(0);
        NhaCungCap ncc = new NhaCungCapBus().layTatCa().get(0);
        int truoc = bus.timKiem(null, null, null, null).size();

        List<Object[]> rows = new ArrayList<>();
        // Dòng hợp lệ
        rows.add(new Object[]{"Bút Test Excel 01", loai.getTenLoai(), ncc.getTenNCC(), "Cây", "4000", "7000", "15", "5", "Kệ Z", "Mô tả", "Đang kinh doanh"});
        // Loại không tồn tại
        rows.add(new Object[]{"Bút Test Excel 02", "Loại không tồn tại XYZ", "", "Cây", "4000", "7000", "15", "5", "", "", "Đang kinh doanh"});
        // Giá bán nhỏ hơn giá nhập
        rows.add(new Object[]{"Bút Test Excel 03", loai.getTenLoai(), "", "Cây", "9000", "7000", "15", "5", "", "", "Đang kinh doanh"});
        // Trùng tên với dòng hợp lệ
        rows.add(new Object[]{"Bút Test Excel 01", loai.getTenLoai(), "", "Cây", "4000", "7000", "15", "5", "", "", "Đang kinh doanh"});
        // Thiếu tên
        rows.add(new Object[]{"", loai.getTenLoai(), "", "Cây", "4000", "7000", "15", "5", "", "", "Đang kinh doanh"});

        File file = tempDir.resolve("nhap_sanpham.xlsx").toFile();
        ExcelHelper.export(file, "SanPham", "DỮ LIỆU NHẬP SẢN PHẨM", SanPhamBus.EXCEL_HEADERS, rows);

        ImportResult kq = bus.nhapExcel(file);
        assertEquals(5, kq.getTongSo());
        assertEquals(1, kq.getThanhCong());
        assertEquals(4, kq.getLoi().size());
        assertFalse(kq.isThanhCongHoanToan());
        assertTrue(kq.getLoi().get(0).contains("Loại sản phẩm"));
        assertTrue(kq.getLoi().get(1).contains("Giá bán"));
        assertTrue(kq.getLoi().get(2).contains("đã tồn tại"));
        assertTrue(kq.getLoi().get(3).contains("tên sản phẩm"));

        assertEquals(truoc + 1, bus.timKiem(null, null, null, null).size());
        List<SanPham> daNhap = bus.timKiem("Bút Test Excel 01", null, null, null);
        assertEquals(1, daNhap.size());
        assertEquals(15, daNhap.get(0).getSoLuongTon());
        assertEquals(0, new BigDecimal("7000").compareTo(daNhap.get(0).getGiaBan()));
        assertEquals(loai.getTenLoai(), daNhap.get(0).getTenLoai());
        assertEquals(ncc.getTenNCC(), daNhap.get(0).getTenNhaCungCap());
    }

    @Test
    void nhapExcelKhachHangVaFileMau() {
        KhachHangBus bus = new KhachHangBus();
        int truoc = bus.layTatCa().size();

        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"Khách Excel 01", "0901234567", "excel01@test.vn", "Hà Nội", "Bán buôn", "Đang hoạt động"});
        rows.add(new Object[]{"Khách Excel 02", "0901234567", "email-khong-hop-le", "Hà Nội", "Bán lẻ", "Đang hoạt động"});
        rows.add(new Object[]{"Khách Excel 03", "0901234567", "", "Hà Nội", "Loại lạ", "Đang hoạt động"});
        File file = tempDir.resolve("nhap_khachhang.xlsx").toFile();
        ExcelHelper.export(file, "KhachHang", "DỮ LIỆU NHẬP KHÁCH HÀNG", KhachHangBus.EXCEL_HEADERS, rows);

        ImportResult kq = bus.nhapExcel(file);
        assertEquals(3, kq.getTongSo());
        assertEquals(1, kq.getThanhCong());
        assertEquals(2, kq.getLoi().size());
        assertEquals(truoc + 1, bus.layTatCa().size());
        List<KhachHang> daNhap = bus.timKiem("Khách Excel 01");
        assertEquals(1, daNhap.size());
        assertEquals(LoaiKhachHang.BAN_BUON, daNhap.get(0).getLoaiKH());
        assertEquals(0, daNhap.get(0).getDiemTichLuy());

        // File mẫu: tạo được, đúng cột, không có dòng dữ liệu
        File mauSP = tempDir.resolve("mau_sanpham.xlsx").toFile();
        new SanPhamBus().xuatFileMau(mauSP);
        assertTrue(mauSP.exists());
        assertTrue(ExcelHelper.readRows(mauSP, SanPhamBus.EXCEL_HEADERS).isEmpty());

        File mauKH = tempDir.resolve("mau_khachhang.xlsx").toFile();
        bus.xuatFileMau(mauKH);
        assertTrue(mauKH.exists());
        assertTrue(ExcelHelper.readRows(mauKH, KhachHangBus.EXCEL_HEADERS).isEmpty());

        // Xuất danh sách khách hàng đọc lại đúng số dòng
        File xuatKH = tempDir.resolve("khachhang.xlsx").toFile();
        bus.xuatExcel(bus.layTatCa(), xuatKH);
        String[] headersKH = {"Mã KH", "Tên khách hàng", "Điện thoại", "Email", "Địa chỉ", "Loại khách hàng",
                "Điểm tích lũy", "Trạng thái", "Ngày tạo"};
        assertEquals(bus.layTatCa().size(), ExcelHelper.readRows(xuatKH, headersKH).size());
    }

    @Test
    void xuatExcelHoaDonPhieuNhapThongKe() {
        HoaDonBus hdBus = new HoaDonBus();
        List<HoaDon> dsHD = hdBus.timKiem(null, null, null, null);
        File fHD = tempDir.resolve("hoadon.xlsx").toFile();
        hdBus.xuatExcel(dsHD, fHD);
        String[] headersHD = {"Mã hóa đơn", "Ngày lập", "Khách hàng", "Nhân viên lập", "Tổng tiền hàng", "Giảm giá (%)",
                "Số tiền giảm", "Thành tiền", "Phương thức thanh toán", "Trạng thái", "Ghi chú"};
        assertEquals(dsHD.size(), ExcelHelper.readRows(fHD, headersHD).size());

        PhieuNhapBus pnBus = new PhieuNhapBus();
        File fPN = tempDir.resolve("phieunhap.xlsx").toFile();
        pnBus.xuatExcel(pnBus.timKiem(null, null, null, null), fPN);
        String[] headersPN = {"Mã phiếu nhập", "Ngày nhập", "Nhà cung cấp", "Nhân viên nhập", "Tổng tiền nhập", "Trạng thái", "Ghi chú"};
        assertEquals(12, ExcelHelper.readRows(fPN, headersPN).size());

        ThongKeBus tk = new ThongKeBus();
        LocalDate homNay = LocalDate.now();
        ThongKeDoanhThu t = tk.thongKeDoanhThu(homNay.minusDays(6), homNay);
        File fDT = tempDir.resolve("doanhthu.xlsx").toFile();
        tk.xuatExcelDoanhThu(t, fDT);
        String[] headersDT = {"Kỳ", "Từ ngày", "Đến ngày", "Số hóa đơn", "Tổng tiền hàng", "Giảm giá", "Doanh thu thuần"};
        // 7 ngày + 1 dòng tổng cộng
        assertEquals(8, ExcelHelper.readRows(fDT, headersDT).size());

        File fTon = tempDir.resolve("tonkho.xlsx").toFile();
        tk.xuatExcelTonKho(tk.baoCaoTonKho(), fTon);
        String[] headersTon = {"Mã SP", "Tên sản phẩm", "Loại sản phẩm", "ĐVT", "Tồn kho", "Mức tối thiểu",
                "Giá nhập", "Giá trị tồn", "Bán 30 ngày", "Đánh giá"};
        assertEquals(40, ExcelHelper.readRows(fTon, headersTon).size());
    }

    // ------------------------------------------------------------------ đọc số tiền bằng chữ

    @Test
    void docSoTienBangChu() {
        assertEquals("Không đồng", NumberToWords.docTien(BigDecimal.ZERO));
        assertEquals("Không đồng", NumberToWords.docTien(null));
        assertEquals("Mười sáu triệu hai trăm bốn mươi mốt nghìn năm trăm năm mươi đồng",
                NumberToWords.docTien(new BigDecimal("16241550")));
        assertEquals("Một triệu không trăm lẻ năm nghìn đồng", NumberToWords.docTien(new BigDecimal("1005000")));
        assertEquals("Hai trăm lẻ năm nghìn đồng", NumberToWords.docTien(new BigDecimal("205000")));
        assertEquals("Một trăm lẻ một đồng", NumberToWords.docTien(new BigDecimal("101")));
        assertEquals("Mười lăm đồng", NumberToWords.docTien(new BigDecimal("15")));
        assertEquals("Hai mươi mốt đồng", NumberToWords.docTien(new BigDecimal("21")));
        assertEquals("Hai mươi lăm đồng", NumberToWords.docTien(new BigDecimal("25")));
        assertEquals("Chín trăm chín mươi chín nghìn chín trăm chín mươi chín đồng",
                NumberToWords.docTien(new BigDecimal("999999")));
        assertEquals("Một tỷ đồng", NumberToWords.docTien(new BigDecimal("1000000000")));
        assertEquals("Một triệu không trăm năm mươi đồng", NumberToWords.docTien(new BigDecimal("1000050")));
    }

    // ------------------------------------------------------------------ báo cáo

    @Test
    void baoCaoHoaDonVaPhieuNhap() throws Exception {
        ReportBus rb = new ReportBus();
        HoaDonBus hdBus = new HoaDonBus();

        // Hóa đơn thường
        ReportDocument hdDoc = rb.buildHoaDon(1);
        assertTrue(hdDoc.getTieuDe().contains("HÓA ĐƠN"));
        assertTrue(hdDoc.getThongTin().size() >= 6);
        ReportLayout hdLayout = ReportLayout.of(hdDoc);
        assertTrue(hdLayout.soTrang() >= 1);
        assertFalse(hdLayout.getPages().get(0).getOps().isEmpty());
        // Có chữ ký 2 bên
        assertEquals("Người mua hàng", hdDoc.getChuKyTrai());
        assertEquals("Người lập hóa đơn", hdDoc.getChuKyPhai());

        BufferedImage img = ReportRenderer.renderPage(hdLayout, 0, 1.0);
        assertEquals(ReportLayout.PAGE_W, img.getWidth());
        assertEquals(ReportLayout.PAGE_H, img.getHeight());

        File pdfHD = tempDir.resolve("hoadon.pdf").toFile();
        ReportPdfExporter.xuatPdf(hdLayout, pdfHD);
        assertTrue(pdfHD.length() > 2_000);
        assertPdfHeader(pdfHD);
        try (PdfReader reader = new PdfReader(pdfHD.getAbsolutePath())) {
            assertEquals(hdLayout.soTrang(), reader.getNumberOfPages());
        }

        // Hóa đơn đã hủy: có ghi chú [ĐÃ HỦY]
        List<HoaDon> daHuy = hdBus.timKiem(null, null, null, TrangThaiHoaDon.DA_HUY);
        assertFalse(daHuy.isEmpty());
        ReportDocument huyDoc = rb.buildHoaDon(daHuy.get(0).getMaHD());
        assertTrue(huyDoc.getPhuDe().contains("ĐÃ HỦY"));
        assertTrue(ReportLayout.of(huyDoc).soTrang() >= 1);

        // Không tìm thấy
        assertThrows(com.vppmart.common.BusinessException.class, () -> rb.buildHoaDon(999_999));

        // Phiếu nhập
        ReportDocument pnDoc = rb.buildPhieuNhap(12);
        assertTrue(pnDoc.getTieuDe().contains("PHIẾU NHẬP"));
        ReportLayout pnLayout = ReportLayout.of(pnDoc);
        assertTrue(pnLayout.soTrang() >= 1);
        File pdfPN = tempDir.resolve("phieunhap.pdf").toFile();
        ReportPdfExporter.xuatPdf(pnLayout, pdfPN);
        assertPdfHeader(pdfPN);
        assertTrue(pdfPN.length() > 2_000);
        assertThrows(com.vppmart.common.BusinessException.class, () -> rb.buildPhieuNhap(999_999));
    }

    @Test
    void baoCaoTonKhoNhieuTrangVaDoanhThu() throws Exception {
        ReportBus rb = new ReportBus();
        LocalDate homNay = LocalDate.now();

        // Tồn kho 40 sản phẩm → nhiều trang, lặp tiêu đề bảng
        ReportDocument tonDoc = rb.buildBaoCaoTonKho();
        ReportLayout tonLayout = ReportLayout.of(tonDoc);
        assertTrue(tonLayout.soTrang() >= 2, "Báo cáo tồn kho 40 dòng phải ngắt thành nhiều trang");
        File pdfTon = tempDir.resolve("tonkho.pdf").toFile();
        ReportPdfExporter.xuatPdf(tonLayout, pdfTon);
        assertPdfHeader(pdfTon);
        try (PdfReader reader = new PdfReader(pdfTon.getAbsolutePath())) {
            assertEquals(tonLayout.soTrang(), reader.getNumberOfPages());
        }
        // Trang 2 phải có tiêu đề cột lặp lại (chữ "Tên sản phẩm" xuất hiện trong ops)
        boolean coTieuDeCot = tonLayout.getPages().get(1).getOps().stream()
                .anyMatch(op -> op.getText() != null && op.getText().equals("Tên sản phẩm"));
        assertTrue(coTieuDeCot, "Trang tiếp theo phải lặp lại tiêu đề cột");

        // Doanh thu 7 ngày
        ReportDocument dtDoc = rb.buildBaoCaoDoanhThu(homNay.minusDays(6), homNay);
        assertTrue(dtDoc.getTieuDe().contains("DOANH THU"));
        ReportLayout dtLayout = ReportLayout.of(dtDoc);
        assertTrue(dtLayout.soTrang() >= 1);
        File pdfDT = tempDir.resolve("doanhthu.pdf").toFile();
        ReportPdfExporter.xuatPdf(dtLayout, pdfDT);
        assertPdfHeader(pdfDT);
        try (PdfReader reader = new PdfReader(pdfDT.getAbsolutePath())) {
            assertEquals(dtLayout.soTrang(), reader.getNumberOfPages());
        }

        // Doanh thu 100 ngày (gom theo tháng)
        ReportDocument dtDai = rb.buildBaoCaoDoanhThu(homNay.minusDays(100), homNay);
        assertTrue(ReportLayout.of(dtDai).soTrang() >= 1);

        // Khoảng ngày không hợp lệ
        assertThrows(com.vppmart.common.BusinessException.class, () -> rb.buildBaoCaoDoanhThu(homNay, homNay.minusDays(1)));

        // Tiện ích xuất PDF trực tiếp
        File pdfTrucTiep = tempDir.resolve("tructiep.pdf").toFile();
        rb.xuatPdf(dtDoc, pdfTrucTiep);
        assertPdfHeader(pdfTrucTiep);
    }

    @Test
    void inBaoCaoQuaPrintable() throws Exception {
        ReportBus rb = new ReportBus();
        ReportLayout layout = ReportLayout.of(rb.buildHoaDon(1));
        ReportPrintable printable = new ReportPrintable(layout);

        PageFormat pf = new PageFormat();
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        pf.setPaper(paper);

        BufferedImage img = new BufferedImage(700, 900, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            assertEquals(Printable.PAGE_EXISTS, printable.print(g, pf, 0));
            assertEquals(Printable.NO_SUCH_PAGE, printable.print(g, pf, layout.soTrang()));
            assertEquals(Printable.NO_SUCH_PAGE, printable.print(g, pf, -1));
        } finally {
            g.dispose();
        }
    }

    private static void assertPdfHeader(File file) throws Exception {
        byte[] bytes = Files.readAllBytes(file.toPath());
        assertTrue(bytes.length > 4);
        assertEquals("%PDF", new String(bytes, 0, 4, StandardCharsets.US_ASCII));
    }
}
