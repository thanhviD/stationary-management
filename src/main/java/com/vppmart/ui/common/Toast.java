package com.vppmart.ui.common;

import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Thông báo nổi (toast) tự ẩn ở góc dưới bên phải cửa sổ sau vài giây. */
public final class Toast {

    private Toast() {
    }

    public static void success(Component parent, String message) {
        show(parent, message, UITheme.SUCCESS, "check");
    }

    public static void info(Component parent, String message) {
        show(parent, message, UITheme.PRIMARY, "info");
    }

    public static void error(Component parent, String message) {
        show(parent, message, UITheme.DANGER, "alert");
    }

    private static void show(Component parent, String message, Color color, String iconName) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        JWindow window = owner != null ? new JWindow(owner) : new JWindow();
        try {
            window.setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // một số môi trường không hỗ trợ cửa sổ trong suốt
        }
        JPanel content = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 40, 30, 30));
                g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 4, 14, 14);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 14, 14);
                g2.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 14, 20));
        JLabel icon = new JLabel(Icons.of(iconName, 20, Color.WHITE));
        JLabel text = new JLabel(message);
        text.setFont(UITheme.bold(13));
        text.setForeground(Color.WHITE);
        content.add(icon, BorderLayout.WEST);
        content.add(text, BorderLayout.CENTER);
        window.setContentPane(content);
        window.pack();
        Dimension size = window.getSize();
        int x;
        int y;
        try {
            if (owner != null && owner.isShowing()) {
                Point p = owner.getLocationOnScreen();
                x = p.x + owner.getWidth() - size.width - 28;
                y = p.y + owner.getHeight() - size.height - 32;
            } else {
                java.awt.Rectangle screen = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                x = screen.x + screen.width - size.width - 28;
                y = screen.y + screen.height - size.height - 28;
            }
        } catch (Exception e) {
            x = 100;
            y = 100;
        }
        window.setLocation(Math.max(0, x), Math.max(0, y));
        window.setAlwaysOnTop(true);
        window.setFocusableWindowState(false);
        content.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                window.dispose();
            }
        });
        window.setVisible(true);
        Timer timer = new Timer(2800, e -> window.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
