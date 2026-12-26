package com.vppmart.ui.common;

import com.vppmart.common.BusinessException;
import com.vppmart.common.DataAccessException;
import com.vppmart.ui.theme.UITheme;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;

/**
 * Lớp cơ sở cho các hộp thoại thêm/sửa: đầu đề gradient, vùng biểu mẫu, dòng lỗi và hai nút Hủy bỏ / Lưu.
 * Lớp con chỉ cần dựng giao diện vào {@link #getBody()} và cài đặt {@link #onSave()}.
 */
public abstract class FormDialog extends JDialog {

    private final JLabel errorLabel = new JLabel(" ");
    private final JButton btnSave;
    private final JButton btnCancel;
    private final JPanel body = new JPanel();
    private boolean saved = false;

    protected FormDialog(Component parent, String title, String subtitle, String saveText, String saveIcon,
                         int width, int height) {
        super(ownerOf(parent), title, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // bỏ qua
        }

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        RoundedPanel card = new RoundedPanel(new BorderLayout()).fill(Color.WHITE).border(UITheme.BORDER).arc(18);

        // ---------------- Đầu đề
        JPanel header = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 150, -80, 240, 240);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 12));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.bold(17));
        lblTitle.setForeground(Color.WHITE);
        titles.add(lblTitle);
        if (subtitle != null && !subtitle.isBlank()) {
            titles.add(Box.createVerticalStrut(3));
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(UITheme.regular(12));
            lblSub.setForeground(new Color(0xD3E4DA));
            titles.add(lblSub);
        }
        JButton close = Components.iconButton("close", "Đóng", Color.WHITE);
        close.addActionListener(e -> dispose());
        header.add(titles, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);

        // ---------------- Vùng biểu mẫu
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(16, 22, 6, 22));

        // ---------------- Chân hộp thoại
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(10, 22, 12, 22)));
        errorLabel.setFont(UITheme.regular(12));
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setVerticalAlignment(JLabel.CENTER);
        btnCancel = Components.secondaryButton("Hủy bỏ");
        btnCancel.addActionListener(e -> dispose());
        btnSave = Components.primaryButton(saveText, saveIcon);
        btnSave.addActionListener(e -> handleSave());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnSave);
        footer.add(errorLabel, BorderLayout.CENTER);
        footer.add(buttons, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        setContentPane(outer);
        getRootPane().setDefaultButton(btnSave);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "closeDialog");
        getRootPane().getActionMap().put("closeDialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setSize(width, height);
        setLocationRelativeTo(ownerOf(parent));
    }

    /** Vùng biểu mẫu (nền trắng, đã có padding) để lớp con thêm thành phần. */
    protected JPanel getBody() {
        return body;
    }

    protected void setError(String message) {
        if (message == null || message.isBlank()) {
            errorLabel.setText(" ");
        } else {
            int w = Math.max(220, getWidth() - 300);
            errorLabel.setText("<html><body style='width: " + w + "px'>" + escape(message) + "</body></html>");
        }
    }

    protected void markSaved() {
        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    /** Mở hộp thoại (modal) và trả về true nếu đã lưu thành công. */
    public boolean mo() {
        setVisible(true);
        return saved;
    }

    private void handleSave() {
        try {
            setError(null);
            onSave();
        } catch (BusinessException | DataAccessException ex) {
            setError(ex.getMessage());
        } catch (Exception ex) {
            setError("Đã xảy ra lỗi: " + ex.getMessage());
        }
    }

    /** Lưu dữ liệu; gọi {@link #markSaved()} khi thành công, ném ngoại lệ để hiển thị lỗi. */
    protected abstract void onSave() throws Exception;

    /** Chạy tác vụ nền (nếu cần) rồi cập nhật giao diện — tiện cho việc chọn ảnh, kiểm tra trùng... */
    protected void runInBackground(Runnable onDone) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                return null;
            }

            @Override
            protected void done() {
                onDone.run();
            }
        };
        worker.execute();
    }

    protected static Window ownerOf(Component parent) {
        if (parent == null) return null;
        if (parent instanceof Window w) return w;
        return SwingUtilities.getWindowAncestor(parent);
    }

    protected static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
