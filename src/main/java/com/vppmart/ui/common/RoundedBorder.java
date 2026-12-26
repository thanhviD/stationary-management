package com.vppmart.ui.common;

import javax.swing.border.Border;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Viền bo góc tự vẽ (dùng cho các nút có nền tùy chỉnh).
 * FlatLaf chỉ áp dụng style màu nền/chữ khi nút dùng border tự tạo — viền bo góc được vẽ tại đây.
 */
public class RoundedBorder implements Border {

    private final Color color;
    private final int arc;
    private final Insets insets;

    public RoundedBorder(Color color, int arc, int top, int left, int bottom, int right) {
        this.color = color;
        this.arc = arc;
        this.insets = new Insets(top, left, bottom, right);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(insets.top, insets.left, insets.bottom, insets.right);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        if (color == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
        } finally {
            g2.dispose();
        }
    }
}
