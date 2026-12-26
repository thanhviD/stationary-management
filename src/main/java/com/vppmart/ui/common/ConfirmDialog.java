package com.vppmart.ui.common;

import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;

/** Hộp thoại xác nhận (đồng bộ, modal) với giao diện bo góc thống nhất. */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    public static boolean xacNhan(Component parent, String tieuDe, String thongDiep) {
        return show(parent, tieuDe, thongDiep, "Xác nhận", "Hủy bỏ", false, "info");
    }

    public static boolean xoa(Component parent, String tieuDe, String thongDiep) {
        return show(parent, tieuDe, thongDiep, "Xóa", "Hủy bỏ", true, "trash");
    }

    public static boolean nguyHiem(Component parent, String tieuDe, String thongDiep, String okText) {
        return show(parent, tieuDe, thongDiep, okText, "Hủy bỏ", true, "warning");
    }

    public static boolean show(Component parent, String tieuDe, String thongDiep, String okText, String cancelText,
                               boolean nguyHiem, String iconName) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        JDialog dialog = new JDialog(owner, tieuDe, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // bỏ qua nếu nền tảng không hỗ trợ
        }

        final boolean[] result = {false};
        Color accent = nguyHiem ? UITheme.DANGER : UITheme.PRIMARY;

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12)).fill(Color.WHITE).border(UITheme.BORDER).arc(18);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        // Tiêu đề + icon
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(nguyHiem ? UITheme.DANGER_BG : UITheme.PRIMARY_LIGHT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(42, 42));
        iconCircle.setLayout(new BorderLayout());
        JLabel ic = new JLabel(Icons.of(iconName, 22, accent), JLabel.CENTER);
        iconCircle.add(ic, BorderLayout.CENTER);
        JLabel title = new JLabel(tieuDe);
        title.setFont(UITheme.bold(16));
        title.setForeground(UITheme.TEXT);
        header.add(iconCircle, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        JLabel msg = new JLabel("<html><body style='width: 330px; line-height: 1.35'>" + toHtml(thongDiep) + "</body></html>");
        msg.setFont(UITheme.regular(13));
        msg.setForeground(UITheme.MUTED);
        msg.setBorder(BorderFactory.createEmptyBorder(0, 54, 0, 0));

        // Nút
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancel = Components.secondaryButton(cancelText);
        JButton ok = nguyHiem ? Components.dangerButton(okText) : Components.primaryButton(okText);
        cancel.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        buttons.add(cancel);
        buttons.add(ok);

        card.add(header, BorderLayout.NORTH);
        card.add(msg, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        dialog.setContentPane(outer);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        dialog.getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(ok::requestFocusInWindow);
        dialog.setVisible(true);
        return result[0];
    }

    /** Chuyển thông điệp (có thể chứa <br>, <b>...) thành HTML an toàn cho JLabel. */
    private static String toHtml(String s) {
        if (s == null) return "";
        String t = s.replaceAll("(?i)<br\\s*/?>", "\n").replaceAll("<[^>]+>", "");
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
