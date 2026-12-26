package com.vppmart.report;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dựng bố cục (layout) báo cáo trên khổ A4 dọc (794 × 1123 px @ 96 dpi):
 * - Tự động ngắt trang khi hết chỗ, lặp lại tiêu đề bảng ở trang tiếp theo.
 * - Sinh danh sách thao tác vẽ (Op) độc lập để dùng chung cho xem trước, in và xuất PDF.
 * - Chân trang "Trang x / y" được thêm sau khi biết tổng số trang.
 */
public final class ReportLayout {

    public static final int PAGE_W = 794;
    public static final int PAGE_H = 1123;
    private static final float LEFT = 50f;
    private static final float RIGHT = PAGE_W - 50f;
    private static final float CONTENT_W = RIGHT - LEFT;
    private static final float CONTENT_BOTTOM = PAGE_H - 66f;

    static final Color PRIMARY = new Color(0x2F, 0x6B, 0x4F);
    static final Color PRIMARY_DARK = new Color(0x18, 0x3D, 0x2C);
    static final Color TEXT = new Color(0x1F, 0x2A, 0x24);
    static final Color MUTED = new Color(0x5B, 0x6B, 0x63);
    static final Color BORDER = new Color(0xD5, 0xDF, 0xD9);
    static final Color ALT_ROW = new Color(0xF4, 0xF7, 0xF5);
    static final Color TOTAL_BG = new Color(0xE8, 0xF1, 0xEC);

    public enum OpLoai { TEXT, LINE, RECT_FILL, RECT_STROKE }

    /** Một thao tác vẽ trên trang. Với TEXT: (x, y) là điểm bắt đầu đường chân chữ. LINE: (x,y) → (x+w, y+h). */
    public static final class Op {
        private final OpLoai loai;
        private final float x;
        private final float y;
        private final float w;
        private final float h;
        private final String text;
        private final Font font;
        private final Color color;
        private final float net;

        private Op(OpLoai loai, float x, float y, float w, float h, String text, Font font, Color color, float net) {
            this.loai = loai;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.text = text;
            this.font = font;
            this.color = color;
            this.net = net;
        }

        static Op text(float x, float baselineY, String text, Font font, Color color) {
            return new Op(OpLoai.TEXT, x, baselineY, 0, 0, text, font, color, 0);
        }

        static Op line(float x1, float y1, float x2, float y2, Color color, float net) {
            return new Op(OpLoai.LINE, x1, y1, x2 - x1, y2 - y1, null, null, color, net);
        }

        static Op fill(float x, float y, float w, float h, Color color) {
            return new Op(OpLoai.RECT_FILL, x, y, w, h, null, null, color, 0);
        }

        static Op stroke(float x, float y, float w, float h, Color color, float net) {
            return new Op(OpLoai.RECT_STROKE, x, y, w, h, null, null, color, net);
        }

        public OpLoai getLoai() { return loai; }
        public float getX() { return x; }
        public float getY() { return y; }
        public float getW() { return w; }
        public float getH() { return h; }
        public String getText() { return text; }
        public Font getFont() { return font; }
        public Color getColor() { return color; }
        public float getNet() { return net; }
    }

    public static final class Page {
        private final List<Op> ops = new ArrayList<>();

        public List<Op> getOps() {
            return ops;
        }
    }

    private final String tieuDe;
    private final List<Page> pages;

    private ReportLayout(String tieuDe, List<Page> pages) {
        this.tieuDe = tieuDe;
        this.pages = pages;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public List<Page> getPages() {
        return pages;
    }

    public int soTrang() {
        return pages.size();
    }

    /** Dựng bố cục từ mô tả báo cáo. */
    public static ReportLayout of(ReportDocument doc) {
        return new LayoutEngine(doc).run();
    }

    // =========================================================================================

    private static final class LayoutEngine {

        private final ReportDocument doc;
        private final List<Page> pages = new ArrayList<>();
        private final Graphics2D g = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        private final String printTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
        private Page page;
        private float y;

        LayoutEngine(ReportDocument doc) {
            this.doc = doc == null ? new ReportDocument("BÁO CÁO") : doc;
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }

        ReportLayout run() {
            try {
                startPage();
                layoutInfo();
                for (ReportBlock b : doc.getKhoi()) {
                    if (b instanceof ReportParagraph p) layoutParagraph(p);
                    else if (b instanceof ReportTable t) layoutTable(t);
                }
                layoutSignature();
                addFooters();
                return new ReportLayout(doc.getTieuDe(), pages);
            } finally {
                g.dispose();
            }
        }

        // ------------------------------------------------------------- đo & vẽ chữ

        private FontMetrics fm(Font f) {
            g.setFont(f);
            return g.getFontMetrics(f);
        }

        private float width(String s, Font f) {
            g.setFont(f);
            return (float) g.getFontMetrics(f).stringWidth(s);
        }

        /** Vẽ chữ với toạ độ top (mép trên) – tự cộng ascent để thành baseline. */
        private void drawTop(float x, float top, String text, Font font, Color color) {
            page.ops.add(Op.text(x, top + fm(font).getAscent(), text, font, color));
        }

        private void drawTopRight(float rightX, float top, String text, Font font, Color color) {
            drawTop(rightX - width(text, font), top, text, font, color);
        }

        private void drawTopCenter(float centerX, float top, String text, Font font, Color color) {
            drawTop(centerX - width(text, font) / 2f, top, text, font, color);
        }

        private void addLine(float x1, float y1, float x2, float y2, Color color, float net) {
            page.ops.add(Op.line(x1, y1, x2, y2, color, net));
        }

        private void addRectFill(float x, float top, float w, float h, Color color) {
            page.ops.add(Op.fill(x, top, w, h, color));
        }

        // ------------------------------------------------------------- trang & tiêu đề

        private void startPage() {
            page = new Page();
            pages.add(page);
            if (pages.size() == 1) headerFirstPage();
            else headerNextPage();
        }

        private void newPage() {
            startPage();
        }

        private void headerFirstPage() {
            drawTop(LEFT, 34, "VPP MART", ReportFonts.dam(21f), PRIMARY);
            drawTop(LEFT, 61, "VĂN PHÒNG PHẨM  •  BÁN LẺ & BÁN BUÔN", ReportFonts.dam(7.8f), MUTED);
            drawTopRight(RIGHT, 42, "HỆ THỐNG QUẢN LÝ BÁN VĂN PHÒNG PHẨM", ReportFonts.dam(8.4f), PRIMARY);
            drawTopRight(RIGHT, 56, "Hotline: 1900 6789  •  vppmart.vn", ReportFonts.thuong(8.2f), MUTED);
            addLine(LEFT, 80, RIGHT, 80, PRIMARY, 2.2f);
            addLine(LEFT, 84.5f, RIGHT, 84.5f, BORDER, 0.8f);

            float top = 101f;
            Font titleFont = ReportFonts.dam(17.5f);
            drawTopCenter(PAGE_W / 2f, top, doc.getTieuDe(), titleFont, PRIMARY_DARK);
            top += fm(titleFont).getHeight();

            if (doc.getPhuDe() != null && !doc.getPhuDe().isBlank()) {
                top += 3f;
                Font subFont = ReportFonts.thuong(10.2f);
                drawTopCenter(PAGE_W / 2f, top, doc.getPhuDe(), subFont, MUTED);
                top += fm(subFont).getHeight();
            }
            y = top + 12f;
        }

        private void headerNextPage() {
            drawTop(LEFT, 22, "VPP MART", ReportFonts.dam(10.5f), PRIMARY);
            drawTopRight(RIGHT, 25, doc.getTieuDe(), ReportFonts.thuong(8.6f), MUTED);
            addLine(LEFT, 43, RIGHT, 43, BORDER, 0.8f);
            y = 57f;
        }

        private void addFooters() {
            int n = pages.size();
            Font f = ReportFonts.thuong(7.9f);
            float lineY = PAGE_H - 46f;
            float textTop = lineY + 7f;
            int ascent = fm(f).getAscent();
            for (int i = 0; i < n; i++) {
                Page p = pages.get(i);
                p.ops.add(Op.line(LEFT, lineY, RIGHT, lineY, BORDER, 0.8f));
                p.ops.add(Op.text(LEFT, textTop + ascent, "VPP Mart  •  Hệ thống quản lý bán văn phòng phẩm", f, MUTED));
                String center = "In lúc " + printTime;
                p.ops.add(Op.text((PAGE_W - width(center, f)) / 2f, textTop + ascent, center, f, MUTED));
                String right = "Trang " + (i + 1) + " / " + n;
                p.ops.add(Op.text(RIGHT - width(right, f), textTop + ascent, right, f, PRIMARY_DARK));
            }
        }

        // ------------------------------------------------------------- khối thông tin đầu báo cáo

        private void layoutInfo() {
            List<ReportDocument.ThongTin> ds = doc.getThongTin();
            if (ds.isEmpty()) return;
            Font labelFont = ReportFonts.dam(8.2f);
            Font valueFont = ReportFonts.thuong(10.2f);
            float gap = 18f;
            float colW = (CONTENT_W - gap) / 2f;
            float lineH = 14.5f;
            float labelH = fm(labelFont).getHeight();

            for (int i = 0; i < ds.size(); i += 2) {
                ReportDocument.ThongTin a = ds.get(i);
                ReportDocument.ThongTin b = i + 1 < ds.size() ? ds.get(i + 1) : null;
                int linesA = Math.max(1, wrap(a.getGiaTri(), valueFont, colW).size());
                int linesB = b == null ? 0 : Math.max(1, wrap(b.getGiaTri(), valueFont, colW).size());
                int maxLines = Math.max(linesA, linesB);
                float rowH = labelH + 2f + maxLines * lineH + 4f;
                if (y + rowH > CONTENT_BOTTOM) newPage();
                drawInfoEntry(LEFT, y, a, labelFont, valueFont, lineH, colW);
                if (b != null) drawInfoEntry(LEFT + colW + gap, y, b, labelFont, valueFont, lineH, colW);
                y += rowH;
            }
            y += 3f;
            addLine(LEFT, y, RIGHT, y, BORDER, 0.8f);
            y += 10f;
        }

        private void drawInfoEntry(float x, float top, ReportDocument.ThongTin tt, Font labelFont, Font valueFont, float lineH, float colW) {
            drawTop(x, top, tt.getNhan().toUpperCase(), labelFont, MUTED);
            float valueTop = top + fm(labelFont).getHeight() + 2f;
            for (String line : wrap(tt.getGiaTri(), valueFont, colW)) {
                drawTop(x, valueTop, line, valueFont, TEXT);
                valueTop += lineH;
            }
        }

        // ------------------------------------------------------------- đoạn văn

        private void layoutParagraph(ReportParagraph p) {
            String text = p.getNoiDung();
            if (text == null || text.isBlank()) return;
            Font font;
            Color color;
            float lineH;
            float before;
            float after;
            switch (p.getKieu()) {
                case DAM -> { font = ReportFonts.dam(10.2f); color = TEXT; lineH = 15.5f; before = 3f; after = 5f; }
                case TIEU_DE_MUC -> { font = ReportFonts.dam(11.4f); color = PRIMARY_DARK; lineH = 17f; before = 10f; after = 4f; }
                case GHI_CHU -> { font = ReportFonts.thuong(9f); color = MUTED; lineH = 13.5f; before = 2f; after = 4f; }
                default -> { font = ReportFonts.thuong(10.2f); color = TEXT; lineH = 15.5f; before = 2f; after = 5f; }
            }
            List<String> lines = wrap(text, font, CONTENT_W);
            if (lines.isEmpty()) return;
            float total = lines.size() * lineH;
            float canGiu = Math.min(total, lineH * 2f + 0.1f);
            if (y + before + canGiu > CONTENT_BOTTOM) newPage();
            y += before;
            for (String line : lines) {
                if (y + lineH > CONTENT_BOTTOM) newPage();
                drawTop(LEFT, y, line, font, color);
                y += lineH;
            }
            y += after;
        }

        // ------------------------------------------------------------- bảng

        private void layoutTable(ReportTable t) {
            String[] cot = t.getCot();
            int n = cot.length;
            if (n == 0) return;
            float[] colW = tinhDoRongCot(t, n);
            float[] colX = new float[n + 1];
            colX[0] = LEFT;
            for (int i = 0; i < n; i++) colX[i + 1] = colX[i] + colW[i];
            float pad = 5f;

            Font titleFont = ReportFonts.dam(11.2f);
            float titleLH = 16f;
            List<String> titleLines = t.getTieuDe() == null ? List.of() : wrap(t.getTieuDe(), titleFont, CONTENT_W - 4f);
            float titleBlockH = titleLines.isEmpty() ? 0f : titleLines.size() * titleLH + 5f;

            Font headerFont = ReportFonts.dam(8.8f);
            float headerLH = 12.2f;
            List<List<String>> headerLines = cellLines(cot, headerFont, colW, pad);
            float headerH = Math.max(1, maxLines(headerLines)) * headerLH + 10f;

            // Cần đủ chỗ cho tiêu đề bảng + dòng tiêu đề cột + ít nhất một dòng dữ liệu
            if (y + 10f + titleBlockH + headerH + 25f > CONTENT_BOTTOM) newPage();

            drawTableTitle(titleLines, titleFont, titleLH, 10f);
            drawHeaderRow(headerLines, colW, colX, headerFont, headerLH, headerH, t.getCanLe(), pad);
            y += headerH;

            Font rowFont = ReportFonts.thuong(9.2f);
            float rowLH = 12.8f;
            List<String[]> dsDong = t.getDong();
            for (int i = 0; i < dsDong.size(); i++) {
                List<List<String>> lines = cellLines(dsDong.get(i), rowFont, colW, pad);
                int maxL = Math.max(1, maxLines(lines));
                float rowH = maxL * rowLH + 9f;
                if (y + rowH > CONTENT_BOTTOM) {
                    newPage();
                    drawTableContinuation(titleLines, titleFont, titleLH, headerLines, colW, colX, headerFont, headerLH, headerH, t.getCanLe(), pad);
                }
                if (i % 2 == 1) addRectFill(LEFT, y, CONTENT_W, rowH, ALT_ROW);
                drawCells(lines, colW, colX, y, rowH, rowFont, rowLH, TEXT, t.getCanLe(), pad);
                addLine(LEFT, y + rowH, RIGHT, y + rowH, BORDER, 0.7f);
                y += rowH;
            }

            String[] tong = t.getDongTong();
            if (tong != null && tong.length > 0) {
                Font totalFont = ReportFonts.dam(9.4f);
                float totalLH = 13f;
                List<List<String>> lines = cellLines(tong, totalFont, colW, pad);
                int maxL = Math.max(1, maxLines(lines));
                float rowH = maxL * totalLH + 10f;
                if (y + rowH > CONTENT_BOTTOM) {
                    newPage();
                    drawTableContinuation(titleLines, titleFont, titleLH, headerLines, colW, colX, headerFont, headerLH, headerH, t.getCanLe(), pad);
                }
                addRectFill(LEFT, y, CONTENT_W, rowH, TOTAL_BG);
                addLine(LEFT, y, RIGHT, y, PRIMARY, 1.1f);
                drawCells(lines, colW, colX, y, rowH, totalFont, totalLH, PRIMARY_DARK, t.getCanLe(), pad);
                addLine(LEFT, y + rowH, RIGHT, y + rowH, PRIMARY, 1.1f);
                y += rowH;
            }
            y += 8f;
        }

        private float[] tinhDoRongCot(ReportTable t, int n) {
            float[] colW = new float[n];
            int[] w = t.getDoRong();
            boolean hopLe = w != null && w.length == n;
            int tong = 0;
            if (hopLe) {
                for (int x : w) tong += Math.max(0, x);
                if (tong <= 0) hopLe = false;
            }
            if (!hopLe) {
                for (int i = 0; i < n; i++) colW[i] = CONTENT_W / n;
                return colW;
            }
            int lastPositive = -1;
            for (int i = 0; i < n; i++) if (w[i] > 0) lastPositive = i;
            float used = 0f;
            for (int i = 0; i < n; i++) {
                if (i == lastPositive) {
                    colW[i] = CONTENT_W - used;
                } else {
                    colW[i] = w[i] <= 0 ? 0f : CONTENT_W * w[i] / (float) tong;
                    used += colW[i];
                }
            }
            return colW;
        }

        private void drawTableTitle(List<String> titleLines, Font font, float lineH, float spaceBefore) {
            if (titleLines.isEmpty()) return;
            y += spaceBefore;
            for (String line : titleLines) {
                drawTop(LEFT + 2f, y, line, font, PRIMARY_DARK);
                y += lineH;
            }
            y += 5f;
        }

        private void drawTableContinuation(List<String> titleLines, Font titleFont, float titleLH,
                                           List<List<String>> headerLines, float[] colW, float[] colX,
                                           Font headerFont, float headerLH, float headerH,
                                           ReportTable.CanLe[] canLe, float pad) {
            if (!titleLines.isEmpty()) {
                for (String line : titleLines) {
                    drawTop(LEFT + 2f, y, line, titleFont, PRIMARY_DARK);
                    y += titleLH;
                }
                y += 2f;
            }
            drawHeaderRow(headerLines, colW, colX, headerFont, headerLH, headerH, canLe, pad);
            y += headerH;
        }

        private void drawHeaderRow(List<List<String>> lines, float[] colW, float[] colX, Font font, float lh, float rowH,
                                   ReportTable.CanLe[] canLe, float pad) {
            addRectFill(LEFT, y, CONTENT_W, rowH, PRIMARY);
            drawCells(lines, colW, colX, y, rowH, font, lh, Color.WHITE, canLe, pad);
        }

        private List<List<String>> cellLines(String[] values, Font font, float[] colW, float pad) {
            List<List<String>> res = new ArrayList<>();
            for (int i = 0; i < colW.length; i++) {
                String v = (values != null && i < values.length && values[i] != null) ? values[i] : "";
                res.add(wrap(v, font, Math.max(12f, colW[i] - pad * 2f)));
            }
            return res;
        }

        private static int maxLines(List<List<String>> lines) {
            int max = 0;
            for (List<String> l : lines) max = Math.max(max, l.size());
            return max;
        }

        private void drawCells(List<List<String>> lines, float[] colW, float[] colX, float top, float rowH,
                               Font font, float lineH, Color color, ReportTable.CanLe[] canLe, float pad) {
            FontMetrics metrics = fm(font);
            int ascent = metrics.getAscent();
            int fontH = metrics.getHeight();
            for (int i = 0; i < colW.length; i++) {
                if (i >= lines.size()) continue;
                List<String> cell = lines.get(i);
                int nLines = cell.size();
                if (nLines == 0) continue;
                ReportTable.CanLe align = (canLe != null && i < canLe.length && canLe[i] != null) ? canLe[i] : ReportTable.CanLe.TRAI;
                float blockH = (nLines - 1) * lineH + fontH;
                float base0 = top + (rowH - blockH) / 2f + ascent;
                for (int k = 0; k < nLines; k++) {
                    String text = cell.get(k);
                    float textW = width(text, font);
                    float x = switch (align) {
                        case PHAI -> colX[i] + colW[i] - pad - textW;
                        case GIUA -> colX[i] + (colW[i] - textW) / 2f;
                        default -> colX[i] + pad;
                    };
                    page.ops.add(Op.text(x, base0 + k * lineH, text, font, color));
                }
            }
        }

        // ------------------------------------------------------------- chữ ký

        private void layoutSignature() {
            String left = doc.getChuKyTrai();
            String right = doc.getChuKyPhai();
            boolean coTrai = left != null && !left.isBlank();
            boolean coPhai = right != null && !right.isBlank();
            if (!coTrai && !coPhai) return;
            float need = 118f;
            if (y + need > CONTENT_BOTTOM) newPage();
            y += 16f;
            if (coTrai && coPhai) {
                float half = CONTENT_W / 2f;
                drawSignatureBlock(LEFT, half, left);
                drawSignatureBlock(LEFT + half, half, right);
            } else {
                drawSignatureBlock(LEFT, CONTENT_W, coTrai ? left : right);
            }
            y += 100f;
        }

        private void drawSignatureBlock(float x, float w, String nhan) {
            float cx = x + w / 2f;
            Font f = ReportFonts.dam(10.3f);
            drawTopCenter(cx, y, nhan, f, TEXT);
            Font hint = ReportFonts.thuong(8.4f);
            drawTopCenter(cx, y + fm(f).getHeight() + 1f, "(Ký và ghi rõ họ tên)", hint, MUTED);
            float lineY = y + 88f;
            addLine(cx - 72f, lineY, cx + 72f, lineY, new Color(0x9A, 0xA8, 0xA0), 0.9f);
        }

        // ------------------------------------------------------------- ngắt dòng

        private List<String> wrap(String text, Font font, float maxWidth) {
            List<String> lines = new ArrayList<>();
            if (text == null || text.isBlank()) return lines;
            FontMetrics metrics = fm(font);
            for (String para : text.split("\\R")) {
                String trimmed = para.trim();
                if (trimmed.isEmpty()) {
                    lines.add("");
                    continue;
                }
                String[] words = trimmed.split("\\s+");
                StringBuilder cur = new StringBuilder();
                for (String word : words) {
                    String candidate = cur.length() == 0 ? word : cur + " " + word;
                    if (metrics.stringWidth(candidate) <= maxWidth) {
                        cur.setLength(0);
                        cur.append(candidate);
                    } else {
                        if (cur.length() > 0) {
                            lines.add(cur.toString());
                            cur.setLength(0);
                        }
                        if (metrics.stringWidth(word) <= maxWidth) {
                            cur.append(word);
                        } else {
                            String rest = word;
                            while (metrics.stringWidth(rest) > maxWidth && rest.length() > 1) {
                                int cut = rest.length() - 1;
                                while (cut > 1 && metrics.stringWidth(rest.substring(0, cut)) > maxWidth) cut--;
                                lines.add(rest.substring(0, cut));
                                rest = rest.substring(cut);
                            }
                            cur.append(rest);
                        }
                    }
                }
                if (cur.length() > 0) lines.add(cur.toString());
            }
            return lines;
        }
    }
}
