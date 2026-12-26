package com.vppmart.report;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** Vẽ một trang của {@link ReportLayout} lên Graphics2D (dùng cho xem trước trên màn hình và máy in). */
public final class ReportRenderer {

    private ReportRenderer() {
    }

    public static void render(Graphics2D g, ReportLayout.Page page) {
        if (g == null || page == null) return;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        for (ReportLayout.Op op : page.getOps()) {
            switch (op.getLoai()) {
                case TEXT -> {
                    g.setFont(op.getFont());
                    g.setColor(op.getColor());
                    g.drawString(op.getText(), op.getX(), op.getY());
                }
                case LINE -> {
                    g.setColor(op.getColor());
                    g.setStroke(new BasicStroke(Math.max(0.1f, op.getNet()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Line2D.Float(op.getX(), op.getY(), op.getX() + op.getW(), op.getY() + op.getH()));
                }
                case RECT_FILL -> {
                    g.setColor(op.getColor());
                    g.fill(new Rectangle2D.Float(op.getX(), op.getY(), op.getW(), op.getH()));
                }
                case RECT_STROKE -> {
                    g.setColor(op.getColor());
                    g.setStroke(new BasicStroke(Math.max(0.1f, op.getNet())));
                    g.draw(new Rectangle2D.Float(op.getX(), op.getY(), op.getW(), op.getH()));
                }
            }
        }
    }

    /** Vẽ một trang ra ảnh (chủ yếu cho test / xuất ảnh xem trước). */
    public static BufferedImage renderPage(ReportLayout layout, int pageIndex, double scale) {
        if (layout == null || pageIndex < 0 || pageIndex >= layout.soTrang()) {
            throw new IllegalArgumentException("Trang cần vẽ không hợp lệ.");
        }
        int w = (int) Math.ceil(ReportLayout.PAGE_W * scale);
        int h = (int) Math.ceil(ReportLayout.PAGE_H * scale);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.scale(scale, scale);
            render(g, layout.getPages().get(pageIndex));
        } finally {
            g.dispose();
        }
        return img;
    }
}
