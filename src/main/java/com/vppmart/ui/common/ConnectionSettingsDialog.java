package com.vppmart.ui.common;

import com.vppmart.common.BusinessException;
import com.vppmart.config.DatabaseBootstrap;
import com.vppmart.config.DatabaseConfig;
import com.vppmart.config.DatabaseConfig.AuthMode;
import com.vppmart.config.DatabaseConfig.Mode;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;

/**
 * Hộp thoại cấu hình kết nối CSDL: SQL Server (xác thực SQL / Windows) hoặc H2 Demo (nhúng, không cần cài đặt).
 * Khi lưu sẽ thử kết nối + tự khởi tạo schema/dữ liệu mẫu nếu CSDL trống, rồi ghi vào config/database.properties.
 */
public class ConnectionSettingsDialog extends JDialog {

    private final JRadioButton rbSql = new JRadioButton("SQL Server");
    private final JRadioButton rbH2 = new JRadioButton("H2 Demo (không cần cài đặt)");
    private final JTextField txtHost = Components.plainField("localhost", 250);
    private final JTextField txtPort = Components.plainField("1433", 90);
    private final JTextField txtDb = Components.plainField("QuanLyBanVanPhongPham", 250);
    private final JComboBox<AuthMode> cboAuth = Components.comboBox();
    private final JTextField txtUser = Components.plainField("sa", 180);
    private final JPasswordField txtPass = Components.passwordField("Mật khẩu");
    private final JCheckBox chkEncrypt = new JCheckBox("Mã hóa kết nối (encrypt=true)");
    private final JCheckBox chkTrust = new JCheckBox("Tin cậy chứng chỉ máy chủ (trustServerCertificate=true)");
    private final JTextField txtH2 = Components.plainField("./data/vppmart", 330);
    private final JLabel errorLabel = new JLabel(" ");
    private final JPanel modePanel = new JPanel(new CardLayout());
    private final JButton btnSave = Components.primaryButton("Lưu & Kết nối", "check");
    private final JButton btnH2Quick = Components.softButton("Dùng H2 Demo ngay", "box");
    private boolean ketQua = false;

    public static boolean showDialog(Component parent, String tieuDe, String phuDe, String loiBanDau, boolean choPhepHuy) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        ConnectionSettingsDialog dialog = new ConnectionSettingsDialog(owner, tieuDe, phuDe, loiBanDau, choPhepHuy);
        dialog.setVisible(true);
        return dialog.ketQua;
    }

    private ConnectionSettingsDialog(Window owner, String tieuDe, String phuDe, String loiBanDau, boolean choPhepHuy) {
        super(owner, tieuDe, ModalityType.APPLICATION_MODAL);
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

        // ---------------- Header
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
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 14));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new javax.swing.BoxLayout(titles, javax.swing.BoxLayout.Y_AXIS));
        JLabel title = new JLabel(tieuDe);
        title.setFont(UITheme.bold(18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("<html><body style='width: 520px'>" + escape(phuDe) + "</body></html>");
        sub.setFont(UITheme.regular(12));
        sub.setForeground(new Color(0xD3E4DA));
        titles.add(title);
        titles.add(javax.swing.Box.createVerticalStrut(4));
        titles.add(sub);
        JButton close = Components.iconButton("close", "Đóng", Color.WHITE);
        close.addActionListener(e -> dispose());
        header.add(titles, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);

        // ---------------- Body
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 22));

        // Chọn chế độ
        ButtonGroup group = new ButtonGroup();
        group.add(rbSql);
        group.add(rbH2);
        for (JRadioButton rb : new JRadioButton[]{rbSql, rbH2}) {
            rb.setOpaque(false);
            rb.setFont(UITheme.bold(13));
            rb.setForeground(UITheme.TEXT);
            rb.setCursor(Components.HAND);
            rb.setFocusPainted(false);
        }
        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        modeRow.setOpaque(false);
        JLabel modeLbl = Components.label("Kiểu kết nối:", UITheme.regular(13), UITheme.MUTED);
        modeRow.add(modeLbl);
        modeRow.add(rbSql);
        modeRow.add(rbH2);

        // Panel SQL Server
        JPanel sqlPanel = new RoundedPanel(new GridBagLayout()).fill(new Color(0xF8FAF9)).border(UITheme.BORDER_SOFT).arc(12);
        sqlPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 4, 5, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(sqlPanel, gc, 0, "Máy chủ (host)", txtHost);
        // Cổng nằm cùng dòng bên phải host
        gc.gridx = 2;
        gc.gridy = 0;
        gc.weightx = 0;
        sqlPanel.add(Components.label("Cổng", UITheme.regular(12), UITheme.MUTED), gc);
        gc.gridx = 3;
        gc.weightx = 0.2;
        sqlPanel.add(txtPort, gc);
        // reset weight của cột 1 (đã set ở addField)
        gc.gridx = 4;
        gc.gridy = 0;
        gc.weightx = 0;
        sqlPanel.add(new JLabel(""), gc);

        addWideField(sqlPanel, gc, 1, "Tên cơ sở dữ liệu", txtDb);
        addWideField(sqlPanel, gc, 2, "Xác thực", cboAuth);
        addWideField(sqlPanel, gc, 3, "Tài khoản", txtUser);
        addWideField(sqlPanel, gc, 4, "Mật khẩu", txtPass);

        for (JCheckBox cb : new JCheckBox[]{chkEncrypt, chkTrust}) {
            cb.setOpaque(false);
            cb.setFont(UITheme.regular(12));
            cb.setForeground(UITheme.TEXT);
            cb.setFocusPainted(false);
            cb.setCursor(Components.HAND);
        }
        chkEncrypt.setToolTipText("Nên bật với SQL Server 2019+ (mặc định driver dùng mã hóa)");
        chkTrust.setToolTipText("Bỏ chọn nếu máy chủ có chứng chỉ hợp lệ");
        GridBagConstraints gcb = new GridBagConstraints();
        gcb.gridx = 0;
        gcb.gridy = 5;
        gcb.gridwidth = 5;
        gcb.anchor = GridBagConstraints.WEST;
        gcb.insets = new Insets(6, 4, 2, 4);
        sqlPanel.add(chkEncrypt, gcb);
        gcb.gridy = 6;
        sqlPanel.add(chkTrust, gcb);

        // Panel H2
        JPanel h2Panel = new RoundedPanel(new GridBagLayout()).fill(new Color(0xF8FAF9)).border(UITheme.BORDER_SOFT).arc(12);
        h2Panel.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));
        GridBagConstraints gh = new GridBagConstraints();
        gh.insets = new Insets(6, 4, 6, 8);
        gh.anchor = GridBagConstraints.WEST;
        gh.gridx = 0;
        gh.gridy = 0;
        h2Panel.add(Components.label("Thư mục lưu dữ liệu H2", UITheme.bold(12), UITheme.TEXT), gh);
        gh.gridy = 1;
        gh.fill = GridBagConstraints.HORIZONTAL;
        gh.weightx = 1;
        h2Panel.add(txtH2, gh);
        gh.gridy = 2;
        gh.weightx = 0;
        JLabel note = new JLabel("<html><body style='width: 520px; line-height: 1.5'>"
                + "<b>H2 Demo</b> là CSDL quan hệ nhúng (chế độ tương thích <code>MODE=MSSQLServer</code>), cùng cấu trúc 9 bảng với SQL Server.<br>"
                + "Lần đầu kết nối, hệ thống tự tạo bảng và nạp dữ liệu mẫu (8 loại, 40 sản phẩm, 50 hóa đơn, 12 phiếu nhập...).<br>"
                + "Dữ liệu được lưu bền trên đĩa tại thư mục trên (mặc định <b>./data/vppmart</b>).</body></html>");
        note.setFont(UITheme.regular(12));
        note.setForeground(UITheme.MUTED);
        h2Panel.add(note, gh);

        modePanel.add(sqlPanel, "SQL");
        modePanel.add(h2Panel, "H2");
        modePanel.setOpaque(false);

        errorLabel.setFont(UITheme.regular(12));
        errorLabel.setForeground(UITheme.DANGER);

        body.add(modeRow, BorderLayout.NORTH);
        body.add(modePanel, BorderLayout.CENTER);
        body.add(errorLabel, BorderLayout.SOUTH);

        // ---------------- Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(12, 22, 14, 22)));
        JButton btnCancel = Components.secondaryButton(choPhepHuy ? "Hủy bỏ" : "Thoát");
        btnCancel.addActionListener(e -> dispose());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(btnCancel);
        right.add(btnSave);
        footer.add(btnH2Quick, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        setContentPane(outer);
        getRootPane().setDefaultButton(btnSave);

        // ---------------- Nạp cấu hình hiện tại
        DatabaseConfig cfg = DatabaseBootstrap.currentConfig().copy();
        rbSql.setSelected(cfg.getMode() == Mode.SQL_SERVER);
        rbH2.setSelected(cfg.getMode() == Mode.H2_DEMO);
        txtHost.setText(cfg.getHost());
        txtPort.setText(String.valueOf(cfg.getPort()));
        txtDb.setText(cfg.getDatabaseName());
        cboAuth.addItem(AuthMode.SQL);
        cboAuth.addItem(AuthMode.WINDOWS);
        cboAuth.setSelectedItem(cfg.getAuthMode());
        txtUser.setText(cfg.getUsername());
        txtPass.setText(cfg.getPassword());
        chkEncrypt.setSelected(cfg.isEncrypt());
        chkTrust.setSelected(cfg.isTrustServerCertificate());
        txtH2.setText(cfg.getH2Path());
        ((CardLayout) modePanel.getLayout()).show(modePanel, cfg.getMode() == Mode.H2_DEMO ? "H2" : "SQL");
        updateAuthFields();

        rbSql.addActionListener(e -> {
            ((CardLayout) modePanel.getLayout()).show(modePanel, "SQL");
            errorLabel.setText(" ");
        });
        rbH2.addActionListener(e -> {
            ((CardLayout) modePanel.getLayout()).show(modePanel, "H2");
            errorLabel.setText(" ");
        });
        cboAuth.addActionListener(e -> updateAuthFields());
        btnSave.addActionListener(e -> connectAndSave());
        btnH2Quick.addActionListener(e -> {
            rbH2.setSelected(true);
            ((CardLayout) modePanel.getLayout()).show(modePanel, "H2");
            if (txtH2.getText().isBlank()) txtH2.setText("./data/vppmart");
            connectAndSave();
        });
        if (loiBanDau != null && !loiBanDau.isBlank()) {
            errorLabel.setText("<html><b>Kết nối hiện tại thất bại:</b> " + escape(loiBanDau) + "</html>");
        }

        setSize(700, 640);
        setMinimumSize(new Dimension(660, 600));
        setLocationRelativeTo(owner);
    }

    private static void addField(JPanel panel, GridBagConstraints gc, int row, String label, Component field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        panel.add(Components.label(label, UITheme.regular(12), UITheme.MUTED), gc);
        gc.gridx = 1;
        gc.weightx = 0.8;
        panel.add(field, gc);
    }

    private static void addWideField(JPanel panel, GridBagConstraints gc, int row, String label, Component field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        panel.add(Components.label(label, UITheme.regular(12), UITheme.MUTED), gc);
        gc.gridx = 1;
        gc.gridwidth = 4;
        gc.weightx = 1;
        panel.add(field, gc);
    }

    private void updateAuthFields() {
        boolean sqlAuth = cboAuth.getSelectedItem() == AuthMode.SQL;
        txtUser.setEnabled(sqlAuth);
        txtPass.setEnabled(sqlAuth);
        txtUser.setToolTipText(sqlAuth ? null : "Windows Authentication dùng tài khoản Windows hiện tại (cần thư viện mssql-jdbc_auth)");
    }

    private DatabaseConfig buildConfig() {
        DatabaseConfig c = DatabaseBootstrap.currentConfig().copy();
        if (rbH2.isSelected()) {
            String path = txtH2.getText().trim();
            if (path.isEmpty()) throw new BusinessException("Vui lòng nhập thư mục lưu dữ liệu H2 Demo (vd ./data/vppmart).");
            c.setMode(Mode.H2_DEMO);
            c.setH2Path(path);
        } else {
            String host = txtHost.getText().trim();
            if (host.isEmpty()) throw new BusinessException("Vui lòng nhập địa chỉ máy chủ SQL Server (vd localhost hoặc .\\SQLEXPRESS).");
            int port;
            try {
                port = Integer.parseInt(txtPort.getText().trim());
            } catch (NumberFormatException e) {
                throw new BusinessException("Cổng kết nối phải là số (mặc định 1433).");
            }
            if (port < 1 || port > 65535) throw new BusinessException("Cổng kết nối không hợp lệ (phải trong khoảng 1–65535).");
            String db = txtDb.getText().trim();
            if (db.isEmpty()) throw new BusinessException("Vui lòng nhập tên cơ sở dữ liệu (vd QuanLyBanVanPhongPham).");
            AuthMode auth = (AuthMode) cboAuth.getSelectedItem();
            c.setMode(Mode.SQL_SERVER);
            c.setHost(host);
            c.setPort(port);
            c.setDatabaseName(db);
            c.setAuthMode(auth == null ? AuthMode.SQL : auth);
            c.setUsername(txtUser.getText().trim());
            c.setPassword(new String(txtPass.getPassword()));
            c.setEncrypt(chkEncrypt.isSelected());
            c.setTrustServerCertificate(chkTrust.isSelected());
        }
        return c;
    }

    private void connectAndSave() {
        DatabaseConfig old = DatabaseBootstrap.currentConfig();
        try {
            DatabaseConfig candidate = buildConfig();
            errorLabel.setText(" ");
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            DatabaseBootstrap.setConfig(candidate);
            DatabaseBootstrap.ensureSchema();
            try {
                candidate.save();
            } catch (Exception saveEx) {
                System.err.println("Không ghi được file cấu hình: " + saveEx.getMessage());
            }
            ketQua = true;
            dispose();
        } catch (Exception ex) {
            DatabaseBootstrap.setConfig(old);
            String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            if (msg.length() > 450) msg = msg.substring(0, 450) + "...";
            errorLabel.setText("<html><body style='width: 600px'><b>Kết nối thất bại:</b> " + escape(msg)
                    + "<br>Gợi ý: kiểm tra lại thông tin đăng nhập / dịch vụ SQL Server, hoặc bấm <b>Dùng H2 Demo ngay</b> để chạy thử ngay lập tức.</body></html>");
            errorLabel.setToolTipText(msg);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
