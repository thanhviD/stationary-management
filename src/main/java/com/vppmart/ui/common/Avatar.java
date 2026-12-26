package com.vppmart.ui.common;

import com.vppmart.ui.theme.UITheme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Ảnh đại diện hình tròn hiển thị chữ cái đầu của họ tên. */
public class Avatar extends JComponent {

    private final String initials;
    private final Color background;
    private final Color foreground;
    private final int size;

    public Avatar(String name, int size, Color background, Color foreground) {
        this.initials = initialsOf(name);
        this.size = size;
        this.background = background;
        this.foreground = foreground;
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    public static Avatar primary(String name, int size) {
        return new Avatar(name, size, UITheme.PRIMARY_LIGHT, UITheme.PRIMARY_DARK);
    }

    /** Tạo ảnh đại diện dạng ImageIcon để gắn vào nút/menu. */
    public static javax.swing.ImageIcon icon(String name, int size, Color background, Color foreground) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        paintAvatar(g2, initialsOf(name), size, background, foreground);
        g2.dispose();
        return new javax.swing.ImageIcon(img);
    }

    private static void paintAvatar(Graphics2D g2, String initials, int size, Color background, Color foreground) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillOval(0, 0, size, size);
        g2.setColor(foreground);
        g2.setFont(UITheme.bold(Math.max(10f, size * 0.36f)));
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(initials)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initials, x, y);
    }

    private static String initialsOf(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            String s = parts[0];
            return (s.length() >= 2 ? s.substring(0, 2) : s).toUpperCase();
        }
        String last = parts[parts.length - 1];
        String prev = parts[parts.length - 2];
        return (prev.substring(0, 1) + last.substring(0, 1)).toUpperCase();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        paintAvatar(g2, initials, size, background, foreground);
        g2.dispose();
    }
}
