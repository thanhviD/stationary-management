package com.vppmart.ui.common;

import com.vppmart.ui.theme.UITheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Panel bo góc có nền, viền mảnh và bóng đổ nhẹ — dùng làm "card" cho giao diện hiện đại. */
public class RoundedPanel extends JPanel {

    private int arc = 16;
    private Color fill = Color.WHITE;
    private Color borderColor = null;
    private boolean shadow = false;

    public RoundedPanel() {
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public RoundedPanel arc(int arc) {
        this.arc = arc;
        return this;
    }

    public RoundedPanel fill(Color fill) {
        this.fill = fill;
        return this;
    }

    public RoundedPanel border(Color borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    public RoundedPanel shadow(boolean shadow) {
        this.shadow = shadow;
        return this;
    }

    public RoundedPanel padded(int top, int left, int bottom, int right) {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(top, left, bottom, right));
        return this;
    }

    public static RoundedPanel card() {
        return new RoundedPanel().fill(UITheme.CARD).border(UITheme.BORDER).shadow(true);
    }

    public static RoundedPanel card(LayoutManager layout) {
        RoundedPanel p = new RoundedPanel(layout);
        p.fill(UITheme.CARD).border(UITheme.BORDER).shadow(true);
        return p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (shadow) {
            g2.setColor(new Color(15, 40, 28, 10));
            g2.fillRoundRect(2, 4, w - 4, h - 5, arc, arc);
            g2.setColor(new Color(15, 40, 28, 8));
            g2.fillRoundRect(1, 2, w - 2, h - 3, arc, arc);
        }
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 2, arc, arc);
        }
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 2, h - 3, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
