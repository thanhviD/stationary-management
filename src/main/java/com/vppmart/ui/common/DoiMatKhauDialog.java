package com.vppmart.ui.common;

import com.vppmart.bus.AuthBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.NhanVien;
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
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;

/** Hộp thoại đổi mật khẩu cho người dùng đang đăng nhập. */
public class DoiMatKhauDialog extends JDialog {

    private final NhanVien nguoiDung;
    private final JPasswordField txtCu = Components.passwordField("Nhập mật khẩu hiện tại");
    private final JPasswordField txtMoi = Components.passwordField("Tối thiểu 6 ký tự");
    private final JPasswordField txtXacNhan = Components.passwordField("Nhập lại mật khẩu mới");
    private final JLabel errorLabel = new JLabel(" ");
    private boolean thanhCong = false;

    public static boolean open(Component parent, NhanVien nguoiDung) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        DoiMatKhauDialog dialog = new DoiMatKhauDialog(owner, nguoiDung);
        dialog.setVisible(true);
        return dialog.thanhCong;
    }

    private DoiMatKhauDialog(Window owner, NhanVien nguoiDung) {
        super(owner, "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);
        this.nguoiDung = nguoiDung;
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

        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 120, -60, 190, 190);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Đổi mật khẩu");
        title.setFont(UITheme.bold(17));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Tài khoản: " + nguoiDung.getTenDangNhap() + "  •  " + nguoiDung.getTenNV());
        sub.setFont(UITheme.regular(12));
        sub.setForeground(new Color(0xD3E4DA));
        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(sub);
        header.add(titles, BorderLayout.CENTER);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));
        form.add(fieldBlock("Mật khẩu hiện tại", txtCu));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldBlock("Mật khẩu mới", txtMoi));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldBlock("Xác nhận mật khẩu mới", txtXacNhan));
        form.add(Box.createVerticalStrut(10));
        errorLabel.setFont(UITheme.regular(12));
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(12, 22, 14, 22)));
        JLabel hint = Components.hint("Mã hóa SHA-256 khi lưu");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JButton cancel = Components.secondaryButton("Hủy bỏ");
        cancel.addActionListener(e -> dispose());
        JButton save = Components.primaryButton("Đổi mật khẩu", "save");
        save.addActionListener(e -> submit());
        right.add(cancel);
        right.add(save);
        footer.add(hint, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        setContentPane(outer);
        getRootPane().setDefaultButton(save);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setSize(480, 470);
        setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(txtCu::requestFocusInWindow);
    }

    private static JPanel fieldBlock(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = Components.label(label, UITheme.bold(12), UITheme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(360, 36));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        return p;
    }

    private void submit() {
        try {
            String cu = new String(txtCu.getPassword());
            String moi = new String(txtMoi.getPassword());
            String xacNhan = new String(txtXacNhan.getPassword());
            new AuthBus().doiMatKhau(nguoiDung, cu, moi, xacNhan);
            thanhCong = true;
            dispose();
        } catch (BusinessException ex) {
            errorLabel.setText("<html>" + ex.getMessage() + "</html>");
        } catch (Exception ex) {
            errorLabel.setText("Đã xảy ra lỗi: " + ex.getMessage());
        }
    }
}
