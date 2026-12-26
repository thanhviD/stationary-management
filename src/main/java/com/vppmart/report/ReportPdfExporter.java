package com.vppmart.report;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import com.vppmart.common.BusinessException;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Xuất báo cáo ra file PDF khổ A4 bằng OpenPDF, nhúng font Noto Sans để hiển thị đúng tiếng Việt.
 * Toạ độ trang của {@link ReportLayout} (gốc trên-trái, px @96dpi) được chuyển sang hệ của PDF (gốc dưới-trái, point).
 */
public final class ReportPdfExporter {

    private ReportPdfExporter() {
    }

    public static void xuatPdf(ReportLayout layout, File file) {
        if (layout == null || layout.soTrang() == 0) throw new BusinessException("Chưa có báo cáo để xuất PDF.");
        if (file == null) throw new BusinessException("Chưa chọn file để lưu PDF.");

        Document pdf = null;
        OutputStream out = null;
        try {
            File parent = file.getAbsoluteFile().getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Không tạo được thư mục " + parent.getAbsolutePath());
            }
            out = new FileOutputStream(file);
            pdf = new Document(PageSize.A4, 0, 0, 0, 0);
            PdfWriter writer = PdfWriter.getInstance(pdf, out);
            pdf.addTitle(layout.getTieuDe());
            pdf.addAuthor("VPP Mart");
            pdf.addCreator("VPP Mart - Hệ thống quản lý bán văn phòng phẩm");
            pdf.open();

            BaseFont regular = napFont("/fonts/NotoSans-Regular.ttf", "NotoSans-Regular.ttf");
            BaseFont bold = napFont("/fonts/NotoSans-Bold.ttf", "NotoSans-Bold.ttf");

            float sx = PageSize.A4.getWidth() / ReportLayout.PAGE_W;
            float sy = PageSize.A4.getHeight() / ReportLayout.PAGE_H;
            float fs = (sx + sy) / 2f;

            for (ReportLayout.Page page : layout.getPages()) {
                pdf.newPage();
                PdfContentByte cb = writer.getDirectContent();
                for (ReportLayout.Op op : page.getOps()) {
                    switch (op.getLoai()) {
                        case TEXT -> {
                            BaseFont bf = op.getFont() != null && op.getFont().isBold() ? bold : regular;
                            float size = (op.getFont() == null ? 10f : op.getFont().getSize2D()) * fs;
                            cb.beginText();
                            cb.setFontAndSize(bf, size);
                            cb.setColorFill(op.getColor());
                            cb.setTextMatrix(op.getX() * sx, (ReportLayout.PAGE_H - op.getY()) * sy);
                            cb.showText(op.getText());
                            cb.endText();
                        }
                        case LINE -> {
                            Color c = op.getColor();
                            cb.setColorStroke(c);
                            cb.setLineWidth(Math.max(0.1f, op.getNet()) * fs);
                            cb.setLineCap(PdfContentByte.LINE_CAP_ROUND);
                            cb.moveTo(op.getX() * sx, (ReportLayout.PAGE_H - op.getY()) * sy);
                            cb.lineTo((op.getX() + op.getW()) * sx, (ReportLayout.PAGE_H - (op.getY() + op.getH())) * sy);
                            cb.stroke();
                        }
                        case RECT_FILL -> {
                            cb.setColorFill(op.getColor());
                            cb.rectangle(op.getX() * sx, (ReportLayout.PAGE_H - (op.getY() + op.getH())) * sy,
                                    op.getW() * sx, op.getH() * sy);
                            cb.fill();
                        }
                        case RECT_STROKE -> {
                            cb.setColorStroke(op.getColor());
                            cb.setLineWidth(Math.max(0.1f, op.getNet()) * fs);
                            cb.rectangle(op.getX() * sx, (ReportLayout.PAGE_H - (op.getY() + op.getH())) * sy,
                                    op.getW() * sx, op.getH() * sy);
                            cb.stroke();
                        }
                    }
                }
            }
            pdf.close();
            pdf = null;
            out.close();
            out = null;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Không xuất được file PDF (file có thể đang mở hoặc không có quyền ghi): " + e.getMessage(), e);
        } finally {
            if (pdf != null) {
                try {
                    pdf.close();
                } catch (Exception ignored) {
                    // bỏ qua
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // bỏ qua
                }
            }
        }
    }

    private static BaseFont napFont(String resource, String name) throws IOException, DocumentException {
        byte[] bytes;
        try (InputStream in = ReportPdfExporter.class.getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Thiếu font " + resource + " trong ứng dụng.");
            bytes = in.readAllBytes();
        }
        return BaseFont.createFont(name, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, bytes, null);
    }
}
