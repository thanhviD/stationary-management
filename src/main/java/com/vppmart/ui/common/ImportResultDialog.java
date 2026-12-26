package com.vppmart.ui.common;

import com.vppmart.model.dto.ImportResult;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Window;

/** Hộp thoại hiển thị kết quả nhập dữ liệu từ Excel: số dòng thành công và danh sách lỗi (nếu có). */
public final class ImportResultDialog {

    private ImportResultDialog() {
    }

    public static void show(Component parent, String tieuDe, ImportResult result) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        JDialog dialog = new JDialog(owner, tieuDe, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // bỏ qua
        }
        boolean ok = result.isThanhCongHoanToan();
        Color accent = ok ? UITheme.SUCCESS : (result.getThanhCong() > 0 ? UITheme.ACCENT_TEXT : UITheme.DANGER);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12)).fill(Color.WHITE).border(UITheme.BORDER).arc(18);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        JPanel iconCircle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ok ? UITheme.SUCCESS_BG : (result.getThanhCong() > 0 ? UITheme.ACCENT_BG : UITheme.DANGER_BG));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(44, 44));
        iconCircle.add(new JLabel(Icons.of(ok ? "check" : "alert", 22, accent)));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(tieuDe);
        title.setFont(UITheme.bold(17));
        title.setForeground(UITheme.TEXT);
        JLabel summary = new JLabel("Thành công " + result.getThanhCong() + "/" + result.getTongSo()
                + " dòng" + (result.getLoi().isEmpty() ? " — không có lỗi nào." : " — còn " + result.getLoi().size() + " dòng lỗi."));
        summary.setFont(UITheme.regular(13));
        summary.setForeground(UITheme.MUTED);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(summary);
        head.add(iconCircle, BorderLayout.WEST);
        head.add(titleBox, BorderLayout.CENTER);

        card.add(head, BorderLayout.NORTH);

        if (!result.getLoi().isEmpty()) {
            JTextArea area = new JTextArea();
            area.setEditable(false);
            area.setFont(UITheme.regular(12));
            area.setForeground(UITheme.DANGER_TEXT);
            area.setBackground(new Color(0xFFF8F8));
            area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            StringBuilder sb = new StringBuilder();
            int max = Math.min(result.getLoi().size(), 60);
            for (int i = 0; i < max; i++) {
                sb.append("• ").append(result.getLoi().get(i)).append('\n');
            }
            if (result.getLoi().size() > max) {
                sb.append("... và ").append(result.getLoi().size() - max).append(" lỗi khác.");
            }
            area.setText(sb.toString());
            area.setCaretPosition(0);
            JScrollPane sp = new JScrollPane(area);
            sp.setBorder(BorderFactory.createLineBorder(new Color(0xF3C6C6)));
            sp.setPreferredSize(new Dimension(560, 220));
            sp.getVerticalScrollBar().setUnitIncrement(14);
            card.add(sp, BorderLayout.CENTER);
        } else {
            JLabel note = new JLabel("<html><body style='width: 420px'>Dữ liệu đã được ghi vào cơ sở dữ liệu và sẵn sàng sử dụng.</body></html>");
            note.setFont(UITheme.regular(13));
            note.setForeground(UITheme.MUTED);
            note.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            card.add(note, BorderLayout.CENTER);
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        JButton close = Components.primaryButton("Đóng", "check");
        close.addActionListener(e -> dialog.dispose());
        buttons.add(close);
        card.add(buttons, BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        dialog.setContentPane(outer);
        dialog.getRootPane().setDefaultButton(close);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
