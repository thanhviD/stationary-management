package com.vppmart.ui.login;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.bus.AuthBus;
import com.vppmart.common.BusinessException;
import com.vppmart.config.DatabaseBootstrap;
import com.vppmart.model.NhanVien;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.ConnectionSettingsDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.main.MainFrame;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Màn hình đăng nhập: bên trái là phần giới thiệu thương hiệu, bên phải là biểu mẫu đăng nhập. */
public class LoginFrame extends JFrame {

    private final AuthBus authBus = new AuthBus();
    private final JTextField txtUser = Components.textField("Nhập tên đăng nhập");
    private final JPasswordField txtPass = Components.passwordField("Nhập mật khẩu");
    private final JLabel lblError = new JLabel(" ");
    private final JLabel lblDbStatus = new JLabel();
    private final JButton btnLogin = Components.primaryButton("Đăng nhập", "logout");

    public LoginFrame() {
        this(null);
    }

    /** @param tenDangNhapGoiY tên đăng nhập được điền sẵn (ví dụ sau khi đăng ký thành công); null nếu không có */
    public LoginFrame(String tenDangNhapGoiY) {
        super("VPP Mart — Đăng nhập hệ thống");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Icons.logo(64).getImage());
        setLayout(new BorderLayout());
        add(AuthBrandingPanel.create(), BorderLayout.WEST);
        add(buildForm(), BorderLayout.CENTER);
        setSize(1060, 680);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        updateDbStatus();
        getRootPane().setDefaultButton(btnLogin);
        if (tenDangNhapGoiY != null && !tenDangNhapGoiY.isBlank()) {
            txtUser.setText(tenDangNhapGoiY.trim());
            lblError.setText(" ");
            SwingUtilities.invokeLater(txtPass::requestFocusInWindow);
        }
    }

    // ================================================================ BIỂU MẪU ĐĂNG NHẬP

    private JPanel buildForm() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Đăng nhập");
        title.setFont(UITheme.bold(26));
        title.setForeground(UITheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(6));
        JLabel subtitle = new JLabel("Chào mừng bạn quay lại với VPP Mart.");
        subtitle.setFont(UITheme.regular(13));
        subtitle.setForeground(UITheme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(subtitle);
        form.add(Box.createVerticalStrut(26));

        // Tên đăng nhập
        txtUser.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("user", 16, UITheme.MUTED));
        txtUser.setMaximumSize(new Dimension(400, 40));
        txtUser.setPreferredSize(new Dimension(400, 40));
        form.add(fieldLabel("Tên đăng nhập"));
        form.add(Box.createVerticalStrut(6));
        form.add(txtUser);
        form.add(Box.createVerticalStrut(16));

        // Mật khẩu
        txtPass.setMaximumSize(new Dimension(400, 40));
        txtPass.setPreferredSize(new Dimension(400, 40));
        form.add(fieldLabel("Mật khẩu"));
        form.add(Box.createVerticalStrut(6));
        form.add(txtPass);
        form.add(Box.createVerticalStrut(6));

        lblError.setFont(UITheme.regular(12));
        lblError.setForeground(UITheme.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setMaximumSize(new Dimension(400, 34));
        form.add(lblError);
        form.add(Box.createVerticalStrut(4));

        // Nút đăng nhập
        btnLogin.setFont(UITheme.bold(14));
        btnLogin.setIconTextGap(10);
        btnLogin.setMaximumSize(new Dimension(400, 44));
        btnLogin.setPreferredSize(new Dimension(400, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> dangNhap());
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(10));

        // Nút đăng ký tài khoản mới (mở RegisterFrame)
        JButton btnRegister = Components.secondaryButton("Đăng ký tài khoản mới", "user-plus");
        btnRegister.setFont(UITheme.bold(13));
        btnRegister.setIconTextGap(10);
        btnRegister.setMaximumSize(new Dimension(400, 42));
        btnRegister.setPreferredSize(new Dimension(400, 42));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> moDangKy());
        form.add(btnRegister);
        form.add(Box.createVerticalStrut(18));

        // Phân cách
        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setLayout(new BoxLayout(divider, BoxLayout.X_AXIS));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(400, 20));
        JSeparator s1 = new JSeparator();
        s1.setForeground(UITheme.BORDER);
        JSeparator s2 = new JSeparator();
        s2.setForeground(UITheme.BORDER);
        JLabel demoLabel = new JLabel("  TÀI KHOẢN DEMO  ");
        demoLabel.setFont(UITheme.bold(10));
        demoLabel.setForeground(UITheme.FAINT);
        divider.add(s1);
        divider.add(demoLabel);
        divider.add(s2);
        form.add(divider);
        form.add(Box.createVerticalStrut(12));

        // Chip tài khoản demo
        JPanel chips = new JPanel(new GridLayout(1, 2, 10, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(400, 56));
        chips.add(demoChip("Quản lý", "admin / 123456", "admin"));
        chips.add(demoChip("Nhân viên", "nv01 / 123456", "nv01"));
        form.add(chips);
        form.add(Box.createVerticalStrut(24));

        lblDbStatus.setFont(UITheme.regular(11));
        lblDbStatus.setForeground(UITheme.MUTED);
        lblDbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblDbStatus);
        form.add(Box.createVerticalStrut(8));

        // Liên kết cấu hình CSDL / thoát
        JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        links.setOpaque(false);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.setMaximumSize(new Dimension(400, 30));
        JButton cfg = linkButton("Cấu hình kết nối CSDL", "settings");
        cfg.addActionListener(e -> moCauHinhCsdl());
        JButton thoat = linkButton("Thoát", "logout");
        thoat.addActionListener(e -> System.exit(0));
        links.add(cfg);
        links.add(thoat);
        form.add(links);

        bg.add(form);
        return bg;
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.bold(12));
        l.setForeground(UITheme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent demoChip(String role, String credential, String username) {
        RoundedPanel chip = new RoundedPanel(new BorderLayout(0, 1)).fill(UITheme.PRIMARY_LIGHT).arc(12);
        chip.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        chip.setCursor(Components.HAND);
        chip.setToolTipText("Bấm để điền nhanh tài khoản " + username + " / 123456");
        JLabel l1 = new JLabel(role);
        l1.setFont(UITheme.bold(12));
        l1.setForeground(UITheme.PRIMARY_DARK);
        JLabel l2 = new JLabel(credential);
        l2.setFont(UITheme.regular(11));
        l2.setForeground(UITheme.MUTED);
        chip.add(l1, BorderLayout.NORTH);
        chip.add(l2, BorderLayout.SOUTH);
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                txtUser.setText(username);
                txtPass.setText("123456");
                lblError.setText(" ");
                btnLogin.requestFocusInWindow();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                chip.fill(UITheme.PRIMARY_SOFT);
                chip.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                chip.fill(UITheme.PRIMARY_LIGHT);
                chip.repaint();
            }
        });
        return chip;
    }

    private static JButton linkButton(String text, String iconName) {
        JButton b = new JButton(text, Icons.of(iconName, 14, UITheme.PRIMARY));
        b.setFont(UITheme.bold(12));
        b.setForeground(UITheme.PRIMARY);
        b.setCursor(Components.HAND);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        b.setIconTextGap(6);
        return b;
    }

    // ================================================================ XỬ LÝ

    private void updateDbStatus() {
        String info = DatabaseBootstrap.currentConfig().getDisplayInfo();
        lblDbStatus.setText("<html><span style='color:#15803D'>●</span> &nbsp;CSDL: <b>" + escape(info) + "</b></html>");
    }

    private void moCauHinhCsdl() {
        boolean ok = ConnectionSettingsDialog.showDialog(this, "Cấu hình kết nối cơ sở dữ liệu",
                "Chọn SQL Server (khuyến nghị khi nộp bài, cơ sở dữ liệu QuanLyBanVanPhongPham) hoặc H2 Demo để chạy ngay mà không cần cài đặt.",
                null, true);
        if (ok) {
            updateDbStatus();
            lblError.setText(" ");
            Toast.success(this, "Đã kết nối CSDL: " + DatabaseBootstrap.currentConfig().getDisplayInfo());
        }
    }

    /** Mở màn hình Đăng ký tài khoản (ẩn màn hình đăng nhập); điền sẵn tên đăng nhập đang nhập dở nếu có. */
    private void moDangKy() {
        String user = txtUser.getText() == null ? "" : txtUser.getText().trim();
        dispose();
        SwingUtilities.invokeLater(() -> new RegisterFrame(user).setVisible(true));
    }

    private void dangNhap() {
        String user = txtUser.getText() == null ? "" : txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty()) {
            lblError.setText("Vui lòng nhập tên đăng nhập.");
            txtUser.requestFocusInWindow();
            return;
        }
        if (pass.isEmpty()) {
            lblError.setText("Vui lòng nhập mật khẩu.");
            txtPass.requestFocusInWindow();
            return;
        }
        try {
            NhanVien nv = authBus.dangNhap(user, pass);
            dispose();
            MainFrame main = new MainFrame(nv);
            main.setVisible(true);
            SwingUtilities.invokeLater(() -> Toast.success(main,
                    "Xin chào " + nv.getTenNV() + " (" + nv.getVaiTro().getNhan() + ")!"));
        } catch (BusinessException ex) {
            lblError.setText("<html>" + escape(ex.getMessage()) + "</html>");
            txtPass.selectAll();
            txtPass.requestFocusInWindow();
        } catch (Exception ex) {
            lblError.setText("Không thể đăng nhập: " + escape(ex.getMessage()));
            txtPass.selectAll();
            txtPass.requestFocusInWindow();
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
