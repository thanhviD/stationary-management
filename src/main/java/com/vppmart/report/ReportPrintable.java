package com.vppmart.report;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;

/** Cầu nối giữa {@link ReportLayout} và máy in (java.awt.print): in từng trang báo cáo khổ A4. */
public class ReportPrintable implements Printable {

    private final ReportLayout layout;

    public ReportPrintable(ReportLayout layout) {
        this.layout = layout;
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (layout == null || pageIndex < 0 || pageIndex >= layout.soTrang()) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            double scale = Math.min(pageFormat.getImageableWidth() / ReportLayout.PAGE_W,
                    pageFormat.getImageableHeight() / ReportLayout.PAGE_H);
            double offsetX = pageFormat.getImageableX()
                    + (pageFormat.getImageableWidth() - ReportLayout.PAGE_W * scale) / 2.0;
            double offsetY = pageFormat.getImageableY()
                    + (pageFormat.getImageableHeight() - ReportLayout.PAGE_H * scale) / 2.0;
            g.translate(offsetX, offsetY);
            g.scale(scale, scale);
            g.setColor(Color.BLACK);
            ReportRenderer.render(g, layout.getPages().get(pageIndex));
        } finally {
            g.dispose();
        }
        return PAGE_EXISTS;
    }
}
