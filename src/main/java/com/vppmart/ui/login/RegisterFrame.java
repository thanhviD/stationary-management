package com.vppmart.ui.login;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.bus.AuthBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.NhanVien;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

/**
 * Màn hình đăng ký tài khoản nhân viên mới (mở từ nút "Đăng ký tài khoản mới" ở màn hình đăng nhập).
 * Quy tắc kiểm tra: tên đăng nhập không khoảng trắng, không trùng, 3-30 ký tự; mật khẩu tối thiểu 6 ký tự và khớp xác nhận.
 * Tài khoản được ghi vào CSDL qua thủ tục lưu trữ sp_DangKyTaiKhoan (CallableStatement), sau đó quay về màn hình đăng nhập.
 */
public class RegisterFrame extends JFrame {

    private final AuthBus authBus = new AuthBus();
    private final JTextField txtTen = Components.textField("Ví dụ: Nguyễn Văn An");
    private final JTextField txtUser = Components.textField("3-30 ký tự, không dấu, không khoảng trắng");
    private final JPasswordField txtPass = Components.passwordField("Ít nhất 6 ký tự");
    private final JPasswordField txtConfirm = Components.passwordField("Nhập lại mật khẩu");
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnRegister = Components.primaryButton("Đăng ký", "user-plus");

    public RegisterFrame() {
        this(null);
    }

    public RegisterFrame(String tenDangNhapGoiY) {
        super("VPP Mart — Đăng ký tài khoản");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Icons.logo(64).getImage());
        setLayout(new BorderLayout());
        add(AuthBrandingPanel.create(), BorderLayout.WEST);
        add(buildForm(), BorderLayout.CENTER);
        setSize(1060, 680);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnRegister);
        if (tenDangNhapGoiY != null && !tenDangNhapGoiY.isBlank()) {
            txtUser.setText(tenDangNhapGoiY.trim());
            SwingUtilities.invokeLater(txtTen::requestFocusInWindow);
        } else {
            SwingUtilities.invokeLater(txtTen::requestFocusInWindow);
        }
    }

    // ================================================================ BIỂU MẪU ĐĂNG KÝ

    private JPanel buildForm() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Đăng ký tài khoản");
        title.setFont(UITheme.bold(26));
        title.setForeground(UITheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(6));
        JLabel subtitle = new JLabel("Tạo tài khoản nhân viên mới để bắt đầu sử dụng VPP Mart.");
        subtitle.setFont(UITheme.regular(13));
        subtitle.setForeground(UITheme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(subtitle);
        form.add(Box.createVerticalStrut(22));

        txtTen.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("user", 16, UITheme.MUTED));
        form.add(fieldLabel("Họ và tên"));
        form.add(Box.createVerticalStrut(6));
        form.add(field(txtTen));
        form.add(Box.createVerticalStrut(12));

        txtUser.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("key", 16, UITheme.MUTED));
        form.add(fieldLabel("Tên đăng nhập"));
        form.add(Box.createVerticalStrut(6));
        form.add(field(txtUser));
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Mật khẩu"));
        form.add(Box.createVerticalStrut(6));
        form.add(field(txtPass));
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Xác nhận mật khẩu"));
        form.add(Box.createVerticalStrut(6));
        form.add(field(txtConfirm));

        lblError.setFont(UITheme.regular(12));
        lblError.setForeground(UITheme.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setMaximumSize(new Dimension(400, 34));
        form.add(Box.createVerticalStrut(8));
        form.add(lblError);
        form.add(Box.createVerticalStrut(4));

        btnRegister.setFont(UITheme.bold(14));
        btnRegister.setIconTextGap(10);
        btnRegister.setMaximumSize(new Dimension(400, 44));
        btnRegister.setPreferredSize(new Dimension(400, 44));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> dangKy());
        form.add(btnRegister);
        form.add(Box.createVerticalStrut(16));

        // Quay lại đăng nhập
        JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        links.setOpaque(false);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.setMaximumSize(new Dimension(400, 30));
        JButton back = new JButton("Đã có tài khoản? Quay lại đăng nhập", Icons.of("chevron-left", 14, UITheme.PRIMARY));
        back.setFont(UITheme.bold(12));
        back.setForeground(UITheme.PRIMARY);
        back.setCursor(Components.HAND);
        back.setFocusPainted(false);
        back.setContentAreaFilled(false);
        back.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        back.setIconTextGap(6);
        back.addActionListener(e -> moDangNhap(txtUser.getText()));
        links.add(back);
        form.add(links);
        form.add(Box.createVerticalStrut(10));

        JLabel note = new JLabel("<html><body style='width: 390px; color: #6B7C73'>"
                + "Tài khoản tự đăng ký có vai trò <b>Nhân viên</b> và được lưu bằng thủ tục lưu trữ "
                + "<b>sp_DangKyTaiKhoan</b>. Mật khẩu được mã hóa SHA-256 trước khi lưu.</body></html>");
        note.setFont(UITheme.regular(11));
        note.setForeground(UITheme.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(note);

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

    private static JComponent field(JComponent f) {
        f.setMaximumSize(new Dimension(400, 40));
        f.setPreferredSize(new Dimension(400, 40));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    // ================================================================ XỬ LÝ

    private void dangKy() {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        String user = txtUser.getText() == null ? "" : txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (ten.isEmpty()) {
            baoLoi("Vui lòng nhập họ và tên.", txtTen);
            return;
        }
        if (ten.length() < 2) {
            baoLoi("Họ tên phải có ít nhất 2 ký tự.", txtTen);
            return;
        }
        if (user.isEmpty()) {
            baoLoi("Vui lòng nhập tên đăng nhập.", txtUser);
            return;
        }
        if (user.chars().anyMatch(Character::isWhitespace)) {
            baoLoi("Tên đăng nhập không được chứa khoảng trắng.", txtUser);
            return;
        }
        if (pass.isEmpty()) {
            baoLoi("Vui lòng nhập mật khẩu.", txtPass);
            return;
        }
        if (pass.length() < 6) {
            baoLoi("Mật khẩu phải có ít nhất 6 ký tự.", txtPass);
            return;
        }
        if (!pass.equals(confirm)) {
            baoLoi("Mật khẩu xác nhận không khớp.", txtConfirm);
            return;
        }

        try {
            NhanVien nv = authBus.dangKy(ten, user, pass, confirm);
            JOptionPane.showMessageDialog(this,
                    "Đăng ký thành công tài khoản \"" + nv.getTenDangNhap() + "\" ("
                            + nv.getVaiTro().getNhan() + ").\nBạn có thể đăng nhập ngay bằng tài khoản vừa tạo.",
                    "Đăng ký thành công", JOptionPane.INFORMATION_MESSAGE);
            moDangNhap(nv.getTenDangNhap());
        } catch (BusinessException ex) {
            lblError.setText("<html>" + escape(ex.getMessage()) + "</html>");
            txtUser.requestFocusInWindow();
        } catch (Exception ex) {
            lblError.setText("Không thể đăng ký: " + escape(ex.getMessage()));
        }
    }

    private void baoLoi(String thongDiep, JComponent focus) {
        lblError.setText(thongDiep);
        focus.requestFocusInWindow();
        if (focus instanceof JTextField tf) tf.selectAll();
    }

    private void moDangNhap(String tenDangNhapGoiY) {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(tenDangNhapGoiY);
            login.setVisible(true);
        });
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
