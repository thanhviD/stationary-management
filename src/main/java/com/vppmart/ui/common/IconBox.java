package com.vppmart.ui.common;

import com.vppmart.ui.theme.Icons;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Ô vuông bo góc có nền màu nhạt chứa icon — dùng cho thẻ KPI, tiêu đề báo cáo, menu... */
public class IconBox extends JPanel {

    private final Color background;
    private final Color border;
    private final int arc;

    public IconBox(String iconName, int size, Color iconColor, Color background) {
        this(iconName, size, iconColor, background, (Color) null);
    }

    public IconBox(String iconName, int size, Color iconColor, Color background, Color border) {
        super(new BorderLayout());
        this.background = background;
        this.border = border;
        this.arc = Math.max(8, size / 4);
        setOpaque(false);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        int iconSize = Math.max(14, Math.round(size * 0.5f));
        add(new JLabel(Icons.of(iconName, iconSize, iconColor), JLabel.CENTER), BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (background != null) {
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        }
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
