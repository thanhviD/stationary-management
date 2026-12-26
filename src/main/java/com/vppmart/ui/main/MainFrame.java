package com.vppmart.ui.main;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.config.DatabaseBootstrap;
import com.vppmart.model.NhanVien;
import com.vppmart.ui.common.Avatar;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.ConnectionSettingsDialog;
import com.vppmart.ui.common.DatabaseStructureDialog;
import com.vppmart.ui.common.DoiMatKhauDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.login.LoginFrame;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Cửa sổ chính của ứng dụng: thanh menu, thanh điều hướng bên trái (ẩn mục theo phân quyền),
 * thanh tiêu đề với đồng hồ thời gian thực, cảnh báo tồn kho, menu người dùng và vùng nội dung CardLayout.
 */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String BAN_HANG = "banhang";
    public static final String HOA_DON = "hoadon";
    public static final String NHAP_HANG = "nhaphang";
    public static final String SAN_PHAM = "sanpham";
    public static final String LOAI_SAN_PHAM = "loaisanpham";
    public static final String NHA_CUNG_CAP = "nhacungcap";
    public static final String KHACH_HANG = "khachhang";
    public static final String NHAN_VIEN = "nhanvien";
    public static final String THONG_KE = "thongke";
    public static final String BAO_CAO = "baocao";

    private record PageDef(String key, String group, String icon, String title, String subtitle,
                           boolean managerOnly, Supplier<JComponent> factory) {
    }

    private final NhanVien nguoiDung;
    private final Map<String, PageDef> pageDefs = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JComponent> panels = new LinkedHashMap<>();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JPanel navPanel = new JPanel();

    private final JLabel lblTitle = new JLabel();
    private final JLabel lblSubtitle = new JLabel();
    private final JLabel lblClockTime = new JLabel();
    private final JLabel lblClockDate = new JLabel();
    private final BellButton bellButton = new BellButton();
    private String currentKey;

    public MainFrame(NhanVien nguoiDung) {
        super("VPP Mart — Quản lý bán văn phòng phẩm");
        this.nguoiDung = nguoiDung;
        setIconImage(Icons.logo(64).getImage());
        // Bắt sự kiện đóng cửa sổ (WindowListener) để hỏi xác nhận trước khi thoát chương trình
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                thoat();
            }
        });

        initPageDefs();
        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(UITheme.BG);
        right.add(buildHeader(), BorderLayout.NORTH);
        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setBackground(UITheme.BG);
        contentWrap.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        cards.setBackground(UITheme.BG);
        contentWrap.add(cards, BorderLayout.CENTER);
        right.add(contentWrap, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        // Phím tắt: F5 tải lại dữ liệu, F2 thanh toán nhanh ở màn hình bán hàng
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F5"), "refreshData");
        getRootPane().getActionMap().put("refreshData", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                taiLaiDuLieu();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F2"), "thanhToan");
        getRootPane().getActionMap().put("thanhToan", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JComponent p = panels.get(currentKey);
                if (p instanceof BanHangPanel banHang) banHang.thanhToanNhanh();
            }
        });

        startClock();
        chuyenManHinh(DASHBOARD);
        setSize(1400, 850);
        setMinimumSize(new Dimension(1240, 740));
        setLocationRelativeTo(null);
    }

    public NhanVien getNguoiDung() {
        return nguoiDung;
    }

    /** Dashboard gọi để cập nhật số cảnh báo tồn kho trên chuông thông báo. */
    public void capNhatCanhBao(int soCanhBao) {
        bellButton.setCount(soCanhBao);
    }

    // ================================================================ KHAI BÁO TRANG

    private void initPageDefs() {
        addPage(new PageDef(DASHBOARD, "TỔNG QUAN", "dashboard", "Tổng quan",
                "Bức tranh kinh doanh hôm nay của cửa hàng", false, () -> new DashboardPanel(this)));
        addPage(new PageDef(BAN_HANG, "BÁN HÀNG", "cart", "Bán hàng",
                "Chọn sản phẩm, thêm vào giỏ và thanh toán (F2)", false, () -> new BanHangPanel(this)));
        addPage(new PageDef(HOA_DON, "BÁN HÀNG", "receipt", "Hóa đơn",
                "Tra cứu, xem chi tiết, in ấn và hủy hóa đơn", false, () -> new HoaDonPanel(this)));
        addPage(new PageDef(NHAP_HANG, "BÁN HÀNG", "truck", "Nhập hàng",
                "Quản lý phiếu nhập hàng từ nhà cung cấp", false, () -> new NhapHangPanel(this)));
        addPage(new PageDef(SAN_PHAM, "DANH MỤC", "package", "Sản phẩm",
                "Danh mục sản phẩm theo loại, tồn kho và giá bán", false, () -> new SanPhamPanel(this)));
        addPage(new PageDef(LOAI_SAN_PHAM, "DANH MỤC", "tag", "Loại sản phẩm",
                "Nhóm hàng hóa trong cửa hàng", true, () -> new LoaiSanPhamPanel(this)));
        addPage(new PageDef(NHA_CUNG_CAP, "DANH MỤC", "building", "Nhà cung cấp",
                "Đối tác cung cấp hàng cho cửa hàng", true, () -> new NhaCungCapPanel(this)));
        addPage(new PageDef(KHACH_HANG, "DANH MỤC", "users", "Khách hàng",
                "Thông tin khách hàng và điểm tích lũy", false, () -> new KhachHangPanel(this)));
        addPage(new PageDef(NHAN_VIEN, "DANH MỤC", "user", "Nhân viên",
                "Tài khoản, vai trò và trạng thái làm việc", true, () -> new NhanVienPanel(this)));
        addPage(new PageDef(THONG_KE, "PHÂN TÍCH", "chart", "Thống kê",
                "Doanh thu, sản phẩm bán chạy, khách hàng và tồn kho", false, () -> new ThongKePanel(this)));
        addPage(new PageDef(BAO_CAO, "PHÂN TÍCH", "report", "Báo cáo & in ấn",
                "Xem trước, in và xuất PDF các báo cáo", false, () -> new BaoCaoPanel(this)));
    }

    private void addPage(PageDef def) {
        if (def.managerOnly() && !nguoiDung.isQuanLy()) return;
        pageDefs.put(def.key(), def);
        NavButton btn = new NavButton(def.icon(), def.title());
        btn.addActionListener(e -> chuyenManHinh(def.key()));
        navButtons.put(def.key(), btn);
    }

    // ================================================================ THANH BÊN

    private JComponent buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(224, 0));

        // Logo
        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setBackground(UITheme.SIDEBAR);
        brand.setBorder(BorderFactory.createEmptyBorder(16, 16, 14, 12));
        JLabel logo = new JLabel(Icons.logo(36));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("VPP Mart");
        name.setFont(UITheme.bold(18));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Quản lý văn phòng phẩm");
        sub.setFont(UITheme.regular(10));
        sub.setForeground(UITheme.SIDEBAR_MUTED);
        names.add(name);
        names.add(sub);
        brand.add(logo, BorderLayout.WEST);
        brand.add(names, BorderLayout.CENTER);

        // Danh sách trang theo nhóm
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        String lastGroup = null;
        boolean first = true;
        for (PageDef def : pageDefs.values()) {
            if (!def.group().equals(lastGroup)) {
                if (!first) navPanel.add(Box.createVerticalStrut(8));
                JLabel g = new JLabel(def.group());
                g.setFont(UITheme.bold(10));
                g.setForeground(UITheme.SIDEBAR_MUTED);
                g.setBorder(BorderFactory.createEmptyBorder(0, 8, 5, 0));
                g.setAlignmentX(Component.LEFT_ALIGNMENT);
                g.setPreferredSize(new Dimension(100, 20));
                g.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
                navPanel.add(g);
                lastGroup = def.group();
                first = false;
            }
            NavButton nb = navButtons.get(def.key());
            nb.setAlignmentX(Component.LEFT_ALIGNMENT);
            nb.setPreferredSize(new Dimension(180, 36));
            nb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            navPanel.add(nb);
            navPanel.add(Box.createVerticalStrut(2));
        }
        JScrollPane navScroll = new JScrollPane(navPanel);
        navScroll.setBorder(BorderFactory.createEmptyBorder());
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.getVerticalScrollBar().setUnitIncrement(16);

        // Người dùng đang đăng nhập
        JPanel userPanel = new JPanel(new BorderLayout(9, 0));
        userPanel.setBackground(UITheme.SIDEBAR);
        userPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.SIDEBAR_HOVER),
                BorderFactory.createEmptyBorder(10, 12, 12, 10)));
        userPanel.add(new Avatar(nguoiDung.getTenNV(), 36, UITheme.SIDEBAR_ACTIVE, Color.WHITE), BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel uName = new JLabel(nguoiDung.getTenNV());
        uName.setFont(UITheme.bold(12));
        uName.setForeground(Color.WHITE);
        uName.setToolTipText(nguoiDung.getTenNV() + " — " + nguoiDung.getChucVu());
        JLabel uRole = new JLabel(nguoiDung.getVaiTro().getNhan());
        uRole.setFont(UITheme.regular(11));
        uRole.setForeground(UITheme.SIDEBAR_MUTED);
        info.add(uName);
        info.add(uRole);
        userPanel.add(info, BorderLayout.CENTER);
        JButton logoutBtn = Components.iconButton("logout", "Đăng xuất", UITheme.SIDEBAR_TEXT);
        logoutBtn.addActionListener(e -> dangXuat());
        userPanel.add(logoutBtn, BorderLayout.EAST);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navScroll, BorderLayout.CENTER);
        sidebar.add(userPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    // ================================================================ THANH TIÊU ĐỀ

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(9, 22, 9, 16)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        lblTitle.setFont(UITheme.bold(20));
        lblTitle.setForeground(UITheme.TEXT);
        lblSubtitle.setFont(UITheme.regular(12));
        lblSubtitle.setForeground(UITheme.MUTED);
        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(lblSubtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        // Đồng hồ thời gian thực
        JPanel clock = new JPanel(new BorderLayout(8, 0));
        clock.setOpaque(false);
        clock.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        clock.add(new JLabel(Icons.of("clock", 20, UITheme.PRIMARY)), BorderLayout.WEST);
        JPanel clockText = new JPanel();
        clockText.setOpaque(false);
        clockText.setLayout(new BoxLayout(clockText, BoxLayout.Y_AXIS));
        lblClockTime.setFont(UITheme.bold(14));
        lblClockTime.setForeground(UITheme.TEXT);
        lblClockDate.setFont(UITheme.regular(11));
        lblClockDate.setForeground(UITheme.MUTED);
        clockText.add(lblClockTime);
        clockText.add(Box.createVerticalStrut(1));
        clockText.add(lblClockDate);
        clock.add(clockText, BorderLayout.CENTER);
        right.add(clock);

        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 28));
        sep.setForeground(UITheme.BORDER);
        right.add(sep);

        JButton refresh = Components.iconButton("refresh", "Tải lại dữ liệu (F5)", UITheme.TEXT);
        refresh.addActionListener(e -> taiLaiDuLieu());
        right.add(refresh);

        bellButton.addActionListener(e -> {
            if (pageDefs.containsKey(SAN_PHAM)) {
                chuyenManHinh(SAN_PHAM);
                Toast.info(this, "Xem cột Trạng thái hoặc lọc 'Sắp hết' để nhập thêm hàng.");
            }
        });
        right.add(bellButton);

        // Menu người dùng
        JButton userBtn = new JButton(nguoiDung.getTenNV(),
                Avatar.icon(nguoiDung.getTenNV(), 26, UITheme.PRIMARY_LIGHT, UITheme.PRIMARY_DARK));
        userBtn.setFont(UITheme.bold(12));
        userBtn.setForeground(UITheme.TEXT);
        userBtn.setCursor(Components.HAND);
        userBtn.setFocusPainted(false);
        userBtn.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 12));
        userBtn.setIconTextGap(8);
        userBtn.setToolTipText("Tài khoản: " + nguoiDung.getTenDangNhap() + " (" + nguoiDung.getVaiTro().getNhan() + ")");
        userBtn.putClientProperty(FlatClientProperties.STYLE,
                "background: #F3F6F4; hoverBackground: #E8F1EC; pressedBackground: #D6E7DD; foreground: #1F2A24");
        JPopupMenu popup = new JPopupMenu();
        JMenuItem miDoiMk = new JMenuItem("Đổi mật khẩu...", Icons.of("key", 15, UITheme.MUTED));
        miDoiMk.addActionListener(e -> doiMatKhau());
        JMenuItem miCfg = new JMenuItem("Cấu hình kết nối CSDL...", Icons.of("settings", 15, UITheme.MUTED));
        miCfg.addActionListener(e -> cauHinhCsdl());
        JMenuItem miLogout = new JMenuItem("Đăng xuất", Icons.of("logout", 15, UITheme.MUTED));
        miLogout.addActionListener(e -> dangXuat());
        JMenuItem miExit = new JMenuItem("Thoát chương trình", Icons.of("close", 15, UITheme.MUTED));
        miExit.addActionListener(e -> thoat());
        popup.add(miDoiMk);
        popup.add(miCfg);
        popup.addSeparator();
        popup.add(miLogout);
        popup.add(miExit);
        userBtn.addActionListener(e -> popup.show(userBtn,
                Math.max(0, userBtn.getWidth() - popup.getPreferredSize().width), userBtn.getHeight() + 4));
        right.add(userBtn);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ================================================================ MENU

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        // Mnemonic (Alt + ký tự gạch chân) và accelerator cho các mục menu chính
        JMenu mHeThong = new JMenu("Hệ thống");
        mHeThong.setMnemonic('H');
        JMenuItem iDoiMk = new JMenuItem("Đổi mật khẩu...", Icons.of("key", 15, UITheme.MUTED));
        iDoiMk.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        iDoiMk.addActionListener(e -> doiMatKhau());
        JMenuItem iCfg = new JMenuItem("Cấu hình kết nối CSDL...", Icons.of("settings", 15, UITheme.MUTED));
        iCfg.addActionListener(e -> cauHinhCsdl());
        JMenuItem iSchema = new JMenuItem("Cấu trúc cơ sở dữ liệu...", Icons.of("list", 15, UITheme.MUTED));
        iSchema.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        iSchema.addActionListener(e -> xemCauTrucCsdl());
        JMenuItem iLogout = new JMenuItem("Đăng xuất", Icons.of("logout", 15, UITheme.MUTED));
        iLogout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        iLogout.addActionListener(e -> dangXuat());
        JMenuItem iExit = new JMenuItem("Thoát", Icons.of("close", 15, UITheme.MUTED));
        iExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK));
        iExit.addActionListener(e -> thoat());
        mHeThong.add(iDoiMk);
        mHeThong.add(iCfg);
        mHeThong.add(iSchema);
        mHeThong.addSeparator();
        mHeThong.add(iLogout);
        mHeThong.add(iExit);
        bar.add(mHeThong);

        JMenu mDanhMuc = new JMenu("Danh mục");
        mDanhMuc.setMnemonic('D');
        for (String key : new String[]{SAN_PHAM, LOAI_SAN_PHAM, NHA_CUNG_CAP, KHACH_HANG, NHAN_VIEN}) {
            addNavMenuItem(mDanhMuc, key);
        }
        bar.add(mDanhMuc);

        JMenu mNghiepVu = new JMenu("Nghiệp vụ");
        mNghiepVu.setMnemonic('N');
        for (String key : new String[]{BAN_HANG, HOA_DON, NHAP_HANG}) addNavMenuItem(mNghiepVu, key);
        bar.add(mNghiepVu);

        JMenu mBaoCao = new JMenu("Báo cáo");
        mBaoCao.setMnemonic('B');
        for (String key : new String[]{DASHBOARD, THONG_KE, BAO_CAO}) addNavMenuItem(mBaoCao, key);
        bar.add(mBaoCao);

        JMenu mTroGiup = new JMenu("Trợ giúp");
        mTroGiup.setMnemonic('T');
        JMenuItem iHelp = new JMenuItem("Hướng dẫn sử dụng", Icons.of("info", 15, UITheme.MUTED));
        iHelp.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        iHelp.addActionListener(e -> hienHuongDan());
        JMenuItem iAbout = new JMenuItem("Thông tin phần mềm", Icons.of("shield", 15, UITheme.MUTED));
        iAbout.addActionListener(e -> hienThongTin());
        mTroGiup.add(iHelp);
        mTroGiup.add(iAbout);
        bar.add(mTroGiup);

        return bar;
    }

    private void addNavMenuItem(JMenu menu, String key) {
        PageDef def = pageDefs.get(key);
        if (def == null) return;
        JMenuItem item = new JMenuItem(def.title(), Icons.of(def.icon(), 15, UITheme.MUTED));
        item.addActionListener(e -> chuyenManHinh(key));
        menu.add(item);
    }

    // ================================================================ ĐIỀU HƯỚNG

    public void chuyenManHinh(String key) {
        PageDef def = pageDefs.get(key);
        if (def == null) return;
        JComponent panel = panels.get(key);
        if (panel == null) {
            panel = def.factory().get();
            panels.put(key, panel);
            cards.add(panel, key);
        }
        cardLayout.show(cards, key);
        currentKey = key;
        lblTitle.setText(def.title());
        lblSubtitle.setText(def.subtitle());
        for (Map.Entry<String, NavButton> e : navButtons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
        if (panel instanceof Refreshable refreshable) {
            final JComponent target = panel;
            Components.run(target, refreshable::refreshData);
        }
        cards.revalidate();
        cards.repaint();
    }

    private void taiLaiDuLieu() {
        JComponent panel = panels.get(currentKey);
        if (panel instanceof Refreshable refreshable) {
            Components.run(this, () -> {
                refreshable.refreshData();
                Toast.success(this, "Đã tải lại dữ liệu");
            });
        }
    }

    private void startClock() {
        updateClock();
        Timer timer = new Timer(1000, e -> updateClock());
        timer.setInitialDelay(0);
        timer.start();
    }

    private void updateClock() {
        lblClockTime.setText(LocalTime.now().format(DateUtil.TIME_FMT));
        LocalDate now = LocalDate.now();
        String date = now.format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new Locale("vi", "VN")));
        if (!date.isEmpty()) date = Character.toUpperCase(date.charAt(0)) + date.substring(1);
        lblClockDate.setText(date);
    }

    // ================================================================ HÀNH ĐỘNG HỆ THỐNG

    private void doiMatKhau() {
        if (DoiMatKhauDialog.open(this, nguoiDung)) {
            Toast.success(this, "Đổi mật khẩu thành công!");
        }
    }

    private void cauHinhCsdl() {
        String hienTai = DatabaseBootstrap.currentConfig().getDisplayInfo();
        boolean ok = ConnectionSettingsDialog.showDialog(this, "Cấu hình kết nối cơ sở dữ liệu",
                "Kết nối hiện tại: " + hienTai + ". Chọn SQL Server hoặc H2 Demo, sau đó bấm Lưu & Kết nối.",
                null, true);
        if (!ok) return;
        Toast.success(this, "Đã kết nối CSDL: " + DatabaseBootstrap.currentConfig().getDisplayInfo());
        for (JComponent panel : panels.values()) {
            if (panel instanceof Refreshable refreshable) {
                try {
                    refreshable.refreshData();
                } catch (Exception ignored) {
                    // màn hình sẽ tự báo lỗi khi được mở lại
                }
            }
        }
    }

    /** Hộp thoại xem cấu trúc 9 bảng (đọc bằng ResultSetMetaData của JDBC). */
    private void xemCauTrucCsdl() {
        DatabaseStructureDialog.showDialog(this);
    }

    private void dangXuat() {
        if (!ConfirmDialog.xacNhan(this, "Đăng xuất", "Bạn có chắc muốn đăng xuất khỏi tài khoản "
                + nguoiDung.getTenDangNhap() + " không?")) return;
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }

    private void thoat() {
        if (ConfirmDialog.xacNhan(this, "Thoát chương trình", "Bạn có chắc muốn thoát khỏi VPP Mart không?")) {
            System.exit(0);
        }
    }

    private void hienHuongDan() {
        String html = "<html><body style='width: 560px; line-height: 1.5'>"
                + "<h3 style='margin-bottom:4px'>Hướng dẫn sử dụng nhanh</h3>"
                + "<b>1. Bán hàng:</b> vào mục <i>Bán hàng</i>, bấm vào thẻ sản phẩm để thêm vào giỏ; "
                + "dùng nút <b>−</b> / <b>+</b> để đổi số lượng, chọn khách hàng (hoặc Khách lẻ), nhập giảm giá nếu có, "
                + "nhấn <b>Thanh toán (F2)</b>. Sau khi lưu có thể in hóa đơn ngay.<br>"
                + "<b>2. Nhập hàng:</b> vào <i>Nhập hàng</i> → <b>Tạo phiếu nhập</b>, chọn nhà cung cấp, thêm sản phẩm và đơn giá nhập; "
                + "tồn kho được cộng tự động, giá nhập được cập nhật.<br>"
                + "<b>3. Tìm kiếm nâng cao:</b> ở các màn hình danh mục, bấm <b>Tìm kiếm nâng cao</b> để thêm nhiều điều kiện, "
                + "kết hợp bằng <b>VÀ (AND)</b> / <b>HOẶC (OR)</b>.<br>"
                + "<b>4. Thống kê &amp; báo cáo:</b> mục <i>Thống kê</i> hiển thị biểu đồ doanh thu, sản phẩm bán chạy, khách hàng, tồn kho; "
                + "mục <i>Báo cáo &amp; in ấn</i> cho phép xem trước, in trực tiếp và xuất PDF.<br>"
                + "<b>5. Tài khoản:</b> ở màn hình đăng nhập, bấm <b>Đăng ký tài khoản mới</b> để tạo tài khoản Nhân viên "
                + "(tên đăng nhập không khoảng trắng, không trùng; mật khẩu từ 6 ký tự). Có thể xem <b>Hệ thống → Cấu trúc cơ sở dữ liệu</b> "
                + "để xem 9 bảng và các cột (đọc bằng ResultSetMetaData).<br>"
                + "<b>Phím tắt:</b> F5 – tải lại dữ liệu; F2 – thanh toán ở màn hình bán hàng; F1 – hướng dẫn; "
                + "Alt+F4 – thoát (có xác nhận); Ctrl+P – in và Ctrl+S – xuất PDF trong cửa sổ xem trước báo cáo.<br>"
                + "<b>Phân quyền:</b> <i>Quản lý</i> toàn quyền; <i>Nhân viên</i> bán hàng, nhập hàng, xem sản phẩm, "
                + "quản lý khách hàng, xem thống kê/báo cáo và xuất Excel."
                + "</body></html>";
        JOptionPane.showMessageDialog(this, html, "Hướng dẫn sử dụng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void hienThongTin() {
        String html = "<html><body style='width: 420px; line-height: 1.5'>"
                + "<h3 style='margin-bottom:2px'>VPP Mart — Quản lý bán văn phòng phẩm</h3>"
                + "Phiên bản 1.0<br><br>"
                + "Kiến trúc 3 lớp: <b>UI → BUS → DAO → CSDL quan hệ</b> (SQL Server / H2 tương thích MSSQLServer).<br>"
                + "JDBC: DriverManager, PreparedStatement, CallableStatement (thủ tục <b>sp_DangKyTaiKhoan</b>), "
                + "ResultSetMetaData, transaction (commit/rollback).<br>"
                + "Công nghệ: Java Swing, FlatLaf, JFreeChart 1.5, Apache POI 5.3, OpenPDF, LGoodDatePicker.<br><br>"
                + "Đăng nhập hiện tại: <b>" + nguoiDung.getTenDangNhap() + "</b> — "
                + nguoiDung.getTenNV() + " (" + nguoiDung.getVaiTro().getNhan() + ")<br>"
                + "CSDL: " + DatabaseBootstrap.currentConfig().getDisplayInfo()
                + "</body></html>";
        JOptionPane.showMessageDialog(this, html, "Thông tin phần mềm", JOptionPane.INFORMATION_MESSAGE);
    }

    // ================================================================ NÚT ĐIỀU HƯỚNG TÙY CHỈNH

    private static class NavButton extends JButton {
        private final String iconName;
        private boolean active;

        NavButton(String iconName, String text) {
            super(text);
            this.iconName = iconName;
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Components.HAND);
            setRolloverEnabled(true);
            setActive(false);
        }

        void setActive(boolean active) {
            this.active = active;
            setFont(active ? UITheme.bold(13) : UITheme.regular(13));
            setForeground(active ? Color.WHITE : UITheme.SIDEBAR_TEXT);
            setIcon(Icons.of(iconName, 18, active ? Color.WHITE : UITheme.SIDEBAR_TEXT));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel model = getModel();
            if (active) {
                g2.setColor(UITheme.SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 12, 12);
                g2.setColor(UITheme.ACCENT);
                g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
            } else if (model.isRollover()) {
                g2.setColor(UITheme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ================================================================ CHUÔNG CẢNH BÁO

    private static class BellButton extends JButton {
        private int count;

        BellButton() {
            super(Icons.of("bell", 19, UITheme.TEXT));
            setToolTipText("Không có cảnh báo tồn kho");
            setCursor(Components.HAND);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            setPreferredSize(new Dimension(36, 36));
            putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        }

        void setCount(int count) {
            this.count = Math.max(0, count);
            setToolTipText(this.count > 0
                    ? "Có " + this.count + " sản phẩm sắp hết / hết hàng cần nhập thêm"
                    : "Không có cảnh báo tồn kho");
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (count <= 0) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            String text = count > 99 ? "99+" : String.valueOf(count);
            g2.setFont(UITheme.bold(9));
            FontMetrics fm = g2.getFontMetrics();
            int w = Math.max(16, fm.stringWidth(text) + 8);
            int h = 16;
            int x = getWidth() - w - 1;
            int y = 2;
            g2.setColor(UITheme.DANGER);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(Color.WHITE);
            g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
