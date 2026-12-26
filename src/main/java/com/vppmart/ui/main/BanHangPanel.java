package com.vppmart.ui.main;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.KhachHangBus;
import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.bus.ReportBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.PhuongThucThanhToan;
import com.vppmart.model.SanPham;
import com.vppmart.report.ReportDocument;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.ReportPreviewDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.common.WrapLayout;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Màn hình bán hàng (POS): lưới thẻ sản phẩm kèm ảnh, lọc theo loại + tìm kiếm tức thời,
 * giỏ hàng với nút tăng/giảm, giảm giá %, phương thức thanh toán, ghi chú và in hóa đơn sau khi lưu.
 */
public class BanHangPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final SanPhamBus sanPhamBus = new SanPhamBus();
    private final LoaiSanPhamBus loaiBus = new LoaiSanPhamBus();
    private final KhachHangBus khachHangBus = new KhachHangBus();
    private final HoaDonBus hoaDonBus = new HoaDonBus();
    private final ReportBus reportBus = new ReportBus();

    // Khu vực sản phẩm
    private final JTextField txtSearch = Components.searchField("Tìm sản phẩm theo tên, loại, mã...");
    private final JPanel chipsPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
    private final JPanel productsPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
    private final JScrollPane productScroll;
    private final List<LoaiSanPham> loaiList = new ArrayList<>();
    private final List<ChipRef> chipRefs = new ArrayList<>();
    private List<SanPham> dsSanPham = new ArrayList<>();
    private Integer activeMaLoai = null;
    private boolean daNapLoai = false;

    // Khu vực giỏ hàng
    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();
    private final JPanel cartItemsPanel = new JPanel();
    private final JPanel cartCenter = new JPanel(new BorderLayout());
    private JScrollPane cartScroll;
    private final JComboBox<KhachHang> cboKhachHang = Components.comboBox();
    private final JTextField txtDiscount = Components.plainField("0", 64);
    private final JTextField txtGhiChu = Components.textField("Ghi chú cho hóa đơn (không bắt buộc)");
    private final JComboBox<PhuongThucThanhToan> cboPTTT = Components.comboBox();
    private final JLabel lblTongTien = new JLabel("0 ₫");
    private final JLabel lblGiamGia = new JLabel("0 ₫");
    private final JLabel lblThanhTien = new JLabel("0 ₫");
    private final JLabel lblCartCount = new JLabel("0 sản phẩm");
    private final JButton btnThanhToan = Components.primaryButton("Thanh toán (F2)", "credit-card");

    public BanHangPanel(MainFrame main) {
        this.main = main;
        setLayout(new BorderLayout(12, 0));
        setBackground(UITheme.BG);

        productsPanel.setOpaque(false);
        productsPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 2));
        productScroll = Components.scroll(productsPanel);
        productScroll.getVerticalScrollBar().setUnitIncrement(18);

        add(buildLeft(), BorderLayout.CENTER);
        add(buildCart(), BorderLayout.EAST);

        Components.onSearch(txtSearch, () -> {
            renderProducts();
            cuonLenDau();
        });
        capNhatGio();
    }

    // ================================================================ KHU VỰC SẢN PHẨM

    private JComponent buildLeft() {
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(310, 36));
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(txtSearch);
        row1.add(searchWrap, BorderLayout.WEST);
        JPanel tipWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        tipWrap.setOpaque(false);
        tipWrap.add(Components.hint("Nhấn vào sản phẩm để thêm nhanh vào giỏ hàng"));
        row1.add(tipWrap, BorderLayout.EAST);
        top.add(row1);
        top.add(Box.createVerticalStrut(8));

        chipsPanel.setOpaque(false);
        JScrollPane chipsScroll = new JScrollPane(chipsPanel);
        chipsScroll.setBorder(BorderFactory.createEmptyBorder());
        chipsScroll.setOpaque(false);
        chipsScroll.getViewport().setOpaque(false);
        chipsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chipsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        chipsScroll.setPreferredSize(new Dimension(100, 74));
        chipsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        top.add(chipsScroll);

        left.add(top, BorderLayout.NORTH);
        left.add(productScroll, BorderLayout.CENTER);
        return left;
    }

    private void buildChips() {
        chipsPanel.removeAll();
        chipRefs.clear();
        chipsPanel.add(taoChip("Tất cả", null));
        for (LoaiSanPham l : loaiList) {
            chipsPanel.add(taoChip(l.getTenLoai(), l.getMaLoai()));
        }
        capNhatKieuChip();
        chipsPanel.revalidate();
        chipsPanel.repaint();
    }

    private JButton taoChip(String text, Integer maLoai) {
        JButton b = new JButton(text);
        b.setFont(UITheme.bold(11));
        b.setCursor(Components.HAND);
        b.setFocusPainted(false);
        b.addActionListener(e -> {
            activeMaLoai = maLoai;
            capNhatKieuChip();
            renderProducts();
            cuonLenDau();
        });
        chipRefs.add(new ChipRef(maLoai, b));
        return b;
    }

    private void capNhatKieuChip() {
        for (ChipRef ref : chipRefs) {
            boolean active = activeMaLoai == null ? ref.maLoai == null : activeMaLoai.equals(ref.maLoai);
            ref.button.setBorder(new com.vppmart.ui.common.RoundedBorder(
                    active ? UITheme.PRIMARY : UITheme.BORDER, 10, 5, 12, 5, 12));
            ref.button.putClientProperty(FlatClientProperties.STYLE, active
                    ? "background: #2F6B4F; foreground: #FFFFFF; hoverBackground: #285D45; pressedBackground: #1F4A36"
                    : "background: #FFFFFF; foreground: #1F2A24; hoverBackground: #F3F6F4; pressedBackground: #E5EDE8");
            ref.button.repaint();
        }
    }

    private void cuonLenDau() {
        productScroll.getVerticalScrollBar().setValue(0);
    }

    private void renderProducts() {
        String kw = chuanHoa(txtSearch.getText());
        productsPanel.removeAll();
        int count = 0;
        for (SanPham sp : dsSanPham) {
            if (activeMaLoai != null && sp.getMaLoai() != activeMaLoai) continue;
            if (!kw.isEmpty() && !khop(sp, kw)) continue;
            productsPanel.add(new ProductCard(sp));
            count++;
        }
        if (count == 0) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            empty.setPreferredSize(new Dimension(560, 220));
            JPanel box = new JPanel();
            box.setOpaque(false);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            JLabel ic = new JLabel(Icons.of("search", 38, UITheme.FAINT), SwingConstants.CENTER);
            ic.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel l1 = new JLabel("Không tìm thấy sản phẩm phù hợp");
            l1.setFont(UITheme.bold(14));
            l1.setForeground(UITheme.TEXT);
            l1.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel l2 = new JLabel("Thử từ khóa khác hoặc chọn nhóm hàng \"Tất cả\".");
            l2.setFont(UITheme.regular(12));
            l2.setForeground(UITheme.MUTED);
            l2.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(ic);
            box.add(Box.createVerticalStrut(10));
            box.add(l1);
            box.add(Box.createVerticalStrut(4));
            box.add(l2);
            empty.add(box);
            productsPanel.add(empty);
        }
        productsPanel.revalidate();
        productsPanel.repaint();
    }

    private static String chuanHoa(String s) {
        if (s == null) return "";
        String tmp = Normalizer.normalize(s.toLowerCase().trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return tmp.replace('đ', 'd');
    }

    private static boolean khop(SanPham sp, String kw) {
        return chuanHoa(sp.getTenSP()).contains(kw)
                || chuanHoa(sp.getTenLoai()).contains(kw)
                || chuanHoa(sp.getMaHienThi()).contains(kw)
                || chuanHoa(sp.getDonViTinh()).contains(kw);
    }

    // ================================================================ KHU VỰC GIỎ HÀNG

    private JComponent buildCart() {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 12, 14));
        card.setPreferredSize(new Dimension(400, 0));

        // Đầu: tiêu đề + khách hàng
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Components.sectionTitle("Giỏ hàng"), BorderLayout.WEST);
        lblCartCount.setFont(UITheme.bold(12));
        lblCartCount.setForeground(UITheme.MUTED);
        titleRow.add(lblCartCount, BorderLayout.EAST);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        head.add(titleRow);
        head.add(Box.createVerticalStrut(10));

        JLabel khLabel = Components.label("Khách hàng", UITheme.bold(12), UITheme.TEXT);
        khLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(khLabel);
        head.add(Box.createVerticalStrut(5));
        cboKhachHang.setPreferredSize(new Dimension(300, 36));
        cboKhachHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cboKhachHang.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(cboKhachHang);
        card.add(head, BorderLayout.NORTH);

        // Giữa: danh sách sản phẩm trong giỏ
        cartItemsPanel.setLayout(new BoxLayout(cartItemsPanel, BoxLayout.Y_AXIS));
        cartItemsPanel.setOpaque(false);
        cartScroll = Components.scroll(cartItemsPanel);
        cartCenter.setOpaque(false);
        card.add(cartCenter, BorderLayout.CENTER);

        // Cuối: tổng tiền, giảm giá, thanh toán
        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));

        JPanel rowTong = new JPanel(new BorderLayout());
        rowTong.setOpaque(false);
        rowTong.add(Components.label("Tổng tiền hàng", UITheme.regular(12), UITheme.MUTED), BorderLayout.WEST);
        lblTongTien.setFont(UITheme.bold(13));
        lblTongTien.setForeground(UITheme.TEXT);
        rowTong.add(lblTongTien, BorderLayout.EAST);
        rowTong.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowTong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        summary.add(rowTong);
        summary.add(Box.createVerticalStrut(8));

        JPanel rowGiam = new JPanel(new BorderLayout(8, 0));
        rowGiam.setOpaque(false);
        JPanel giamLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        giamLeft.setOpaque(false);
        giamLeft.add(Components.label("Giảm giá (%)", UITheme.regular(12), UITheme.MUTED));
        txtDiscount.setPreferredSize(new Dimension(58, 32));
        txtDiscount.setMinimumSize(new Dimension(58, 32));
        txtDiscount.setHorizontalAlignment(SwingConstants.RIGHT);
        txtDiscount.setToolTipText("Nhập phần trăm giảm giá từ 0 đến 100 (ví dụ: 5 hoặc 7.5)");
        txtDiscount.setText("0");
        txtDiscount.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                capNhatGio();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                capNhatGio();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                capNhatGio();
            }
        });
        giamLeft.add(txtDiscount);
        rowGiam.add(giamLeft, BorderLayout.WEST);
        lblGiamGia.setFont(UITheme.regular(13));
        lblGiamGia.setForeground(UITheme.MUTED);
        rowGiam.add(lblGiamGia, BorderLayout.EAST);
        rowGiam.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowGiam.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        summary.add(rowGiam);
        summary.add(Box.createVerticalStrut(8));

        JPanel line = new JPanel();
        line.setBackground(UITheme.BORDER_SOFT);
        line.setPreferredSize(new Dimension(10, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.add(line);
        summary.add(Box.createVerticalStrut(10));

        JPanel rowThanhTien = new JPanel(new BorderLayout());
        rowThanhTien.setOpaque(false);
        rowThanhTien.add(Components.label("Thành tiền", UITheme.bold(14), UITheme.TEXT), BorderLayout.WEST);
        lblThanhTien.setFont(UITheme.bold(19));
        lblThanhTien.setForeground(UITheme.PRIMARY_DARK);
        rowThanhTien.add(lblThanhTien, BorderLayout.EAST);
        rowThanhTien.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowThanhTien.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        summary.add(rowThanhTien);
        summary.add(Box.createVerticalStrut(12));

        JLabel ptLabel = Components.label("Phương thức thanh toán", UITheme.bold(12), UITheme.TEXT);
        ptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.add(ptLabel);
        summary.add(Box.createVerticalStrut(5));
        for (PhuongThucThanhToan p : PhuongThucThanhToan.values()) cboPTTT.addItem(p);
        cboPTTT.setPreferredSize(new Dimension(300, 36));
        cboPTTT.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cboPTTT.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.add(cboPTTT);
        summary.add(Box.createVerticalStrut(10));

        txtGhiChu.setPreferredSize(new Dimension(300, 36));
        txtGhiChu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtGhiChu.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.add(txtGhiChu);
        summary.add(Box.createVerticalStrut(12));

        btnThanhToan.setFont(UITheme.bold(14));
        btnThanhToan.setIconTextGap(10);
        btnThanhToan.setPreferredSize(new Dimension(300, 46));
        btnThanhToan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnThanhToan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnThanhToan.addActionListener(e -> thanhToan());
        summary.add(btnThanhToan);
        summary.add(Box.createVerticalStrut(8));

        JLabel auto = Components.hint("<html><div style='text-align:center'>Tồn kho &amp; điểm tích lũy tự động cập nhật sau khi thanh toán.</div></html>");
        auto.setAlignmentX(Component.CENTER_ALIGNMENT);
        summary.add(auto);

        card.add(summary, BorderLayout.SOUTH);
        return card;
    }

    private JComponent emptyCartState() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(Icons.of("cart", 44, UITheme.FAINT), SwingConstants.CENTER);
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l1 = new JLabel("Giỏ hàng đang trống");
        l1.setFont(UITheme.bold(14));
        l1.setForeground(UITheme.TEXT);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l2 = new JLabel("Chọn sản phẩm bên trái để thêm vào giỏ");
        l2.setFont(UITheme.regular(12));
        l2.setForeground(UITheme.MUTED);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(ic);
        box.add(Box.createVerticalStrut(10));
        box.add(l1);
        box.add(Box.createVerticalStrut(4));
        box.add(l2);
        p.add(box);
        return p;
    }

    private void themVaoGio(SanPham sp) {
        if (sp.getSoLuongTon() <= 0) {
            Toast.info(this, "\"" + sp.getTenSP() + "\" đã hết hàng.");
            return;
        }
        CartItem item = cart.get(sp.getMaSP());
        int hienCo = item == null ? 0 : item.soLuong;
        if (hienCo + 1 > sp.getSoLuongTon()) {
            Toast.info(this, "Sản phẩm \"" + sp.getTenSP() + "\" chỉ còn " + sp.getSoLuongTon()
                    + (sp.getDonViTinh() == null ? "" : " " + sp.getDonViTinh()) + " trong kho.");
            return;
        }
        if (item == null) {
            cart.put(sp.getMaSP(), new CartItem(sp, 1));
        } else {
            item.sp = sp;
            item.soLuong++;
        }
        capNhatGio();
    }

    private void capNhatGio() {
        cartItemsPanel.removeAll();
        int tongSoLuong = 0;
        BigDecimal tongTien = BigDecimal.ZERO;
        for (CartItem item : cart.values()) {
            tongSoLuong += item.soLuong;
            tongTien = tongTien.add(item.sp.getGiaBan().multiply(BigDecimal.valueOf(item.soLuong)));
            cartItemsPanel.add(buildCartRow(item));
        }
        BigDecimal pct = parsePctLenient();
        BigDecimal giam = tongTien.multiply(pct).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        BigDecimal thanhTien = tongTien.subtract(giam);

        lblTongTien.setText(MoneyUtil.formatVnd(tongTien));
        lblGiamGia.setText(pct.signum() > 0 ? "− " + MoneyUtil.formatVnd(giam) : "0 ₫");
        lblThanhTien.setText(MoneyUtil.formatVnd(thanhTien));
        lblCartCount.setText(tongSoLuong + " sản phẩm");
        lblCartCount.setForeground(tongSoLuong > 0 ? UITheme.PRIMARY_DARK : UITheme.MUTED);
        btnThanhToan.setEnabled(!cart.isEmpty());

        cartCenter.removeAll();
        if (cart.isEmpty()) {
            cartCenter.add(emptyCartState(), BorderLayout.CENTER);
        } else {
            cartCenter.add(cartScroll, BorderLayout.CENTER);
        }
        cartCenter.revalidate();
        cartCenter.repaint();
        cartItemsPanel.revalidate();
        cartItemsPanel.repaint();
    }

    private JPanel buildCartRow(CartItem item) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(8, 2, 8, 2)));

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.setOpaque(false);
        JLabel name = new JLabel(item.sp.getTenSP());
        name.setFont(UITheme.bold(12));
        name.setForeground(UITheme.TEXT);
        name.setToolTipText(item.sp.getTenSP() + " — " + MoneyUtil.formatVnd(item.sp.getGiaBan()) + "/" + item.sp.getDonViTinh());
        top.add(name, BorderLayout.CENTER);
        JButton del = Components.miniIconButton("close", "Xóa khỏi giỏ", UITheme.DANGER_BG, UITheme.DANGER_TEXT);
        del.addActionListener(e -> {
            cart.remove(item.sp.getMaSP());
            capNhatGio();
        });
        top.add(del, BorderLayout.EAST);
        row.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        stepper.setOpaque(false);
        JButton minus = Components.miniIconButton("minus", "Giảm số lượng", UITheme.GRAY_BG, UITheme.TEXT);
        minus.setEnabled(item.soLuong > 1);
        minus.addActionListener(e -> {
            if (item.soLuong > 1) {
                item.soLuong--;
                capNhatGio();
            }
        });
        JLabel qty = new JLabel(String.valueOf(item.soLuong), SwingConstants.CENTER);
        qty.setFont(UITheme.bold(13));
        qty.setForeground(UITheme.TEXT);
        qty.setPreferredSize(new Dimension(30, 26));
        JButton plus = Components.miniIconButton("plus", "Tăng số lượng", UITheme.PRIMARY_LIGHT, UITheme.PRIMARY_DARK);
        plus.addActionListener(e -> {
            if (item.soLuong + 1 > item.sp.getSoLuongTon()) {
                Toast.info(this, "Sản phẩm \"" + item.sp.getTenSP() + "\" chỉ còn " + item.sp.getSoLuongTon() + " trong kho.");
                return;
            }
            item.soLuong++;
            capNhatGio();
        });
        stepper.add(minus);
        stepper.add(qty);
        stepper.add(plus);
        bottom.add(stepper, BorderLayout.WEST);

        JLabel lineTotal = new JLabel(MoneyUtil.formatVnd(item.sp.getGiaBan().multiply(BigDecimal.valueOf(item.soLuong))));
        lineTotal.setFont(UITheme.bold(13));
        lineTotal.setForeground(UITheme.PRIMARY_DARK);
        bottom.add(lineTotal, BorderLayout.EAST);
        row.add(bottom, BorderLayout.CENTER);

        Dimension pref = row.getPreferredSize();
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
        return row;
    }

    private BigDecimal parsePctLenient() {
        String s = txtDiscount.getText();
        if (s == null) return BigDecimal.ZERO;
        s = s.trim().replace("%", "").replace(',', '.').replace(" ", "");
        if (s.isEmpty()) return BigDecimal.ZERO;
        try {
            BigDecimal v = new BigDecimal(s);
            if (v.signum() < 0 || v.compareTo(BigDecimal.valueOf(100)) > 0) return BigDecimal.ZERO;
            return v;
        } catch (Exception ex) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal parsePctStrict() {
        String s = txtDiscount.getText();
        if (s == null || s.trim().isEmpty()) return BigDecimal.ZERO;
        s = s.trim().replace("%", "").replace(',', '.').replace(" ", "");
        try {
            BigDecimal v = new BigDecimal(s);
            if (v.signum() < 0 || v.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BusinessException("Giảm giá phải nằm trong khoảng từ 0% đến 100%.");
            }
            return v;
        } catch (NumberFormatException ex) {
            throw new BusinessException("Giảm giá không hợp lệ. Vui lòng nhập số từ 0 đến 100 (ví dụ: 5 hoặc 7.5).");
        }
    }

    // ================================================================ DỮ LIỆU

    @Override
    public void refreshData() {
        Components.run(this, () -> {
            if (!daNapLoai) {
                loaiList.clear();
                loaiList.addAll(loaiBus.layDangSuDung());
                buildChips();
                daNapLoai = true;
            }
            dsSanPham = sanPhamBus.layDangKinhDoanh();
            dongBoTonKhoGio();
            loadCustomers();
            renderProducts();
            capNhatGio();
        });
    }

    /** Cập nhật lại tồn kho mới nhất cho các sản phẩm đang có trong giỏ. */
    private void dongBoTonKhoGio() {
        if (cart.isEmpty()) return;
        Map<Integer, SanPham> moi = new LinkedHashMap<>();
        for (SanPham sp : dsSanPham) moi.put(sp.getMaSP(), sp);
        for (CartItem item : cart.values()) {
            SanPham fresh = moi.get(item.sp.getMaSP());
            if (fresh != null) item.sp = fresh;
        }
    }

    private void loadCustomers() {
        int prevId = 0;
        Object prev = cboKhachHang.getSelectedItem();
        if (prev instanceof KhachHang k) prevId = k.getMaKH();
        cboKhachHang.removeAllItems();
        cboKhachHang.addItem(new KhachHang(0, "Khách lẻ"));
        for (KhachHang k : khachHangBus.layHoatDong()) cboKhachHang.addItem(k);
        int chon = 0;
        for (int i = 0; i < cboKhachHang.getItemCount(); i++) {
            if (cboKhachHang.getItemAt(i).getMaKH() == prevId) {
                chon = i;
                break;
            }
        }
        cboKhachHang.setSelectedIndex(chon);
    }

    // ================================================================ THANH TOÁN

    /** Gọi từ phím tắt F2 ở MainFrame. */
    public void thanhToanNhanh() {
        thanhToan();
    }

    private void thanhToan() {
        if (cart.isEmpty()) {
            Components.showWarning(this, "Giỏ hàng đang trống. Hãy chọn sản phẩm trước khi thanh toán.");
            return;
        }
        final BigDecimal pct;
        try {
            pct = parsePctStrict();
        } catch (BusinessException ex) {
            Components.showError(this, ex.getMessage());
            txtDiscount.requestFocusInWindow();
            return;
        }
        final KhachHang kh = cboKhachHang.getSelectedItem() instanceof KhachHang k && k.getMaKH() != 0 ? k : null;
        final PhuongThucThanhToan pttt = (PhuongThucThanhToan) cboPTTT.getSelectedItem();
        final String ghiChu = txtGhiChu.getText();

        final List<ChiTietHoaDon> gio = new ArrayList<>();
        for (CartItem item : cart.values()) {
            gio.add(new ChiTietHoaDon(item.sp.getMaSP(), item.sp.getTenSP(), item.sp.getDonViTinh(), item.soLuong, item.sp.getGiaBan()));
        }

        Components.run(this, () -> {
            int maHD = hoaDonBus.lapHoaDon(main.getNguoiDung(), kh, gio, pct, pttt, ghiChu);
            cart.clear();
            txtDiscount.setText("0");
            txtGhiChu.setText("");
            cboKhachHang.setSelectedIndex(0);
            refreshData();

            String hienThi = String.format("HD%06d", maHD);
            boolean inAn = ConfirmDialog.show(this, "Thanh toán thành công",
                    "Đã lập hóa đơn <b>" + hienThi + "</b> thành công!<br>"
                            + "Khách hàng: <b>" + (kh == null ? "Khách lẻ" : escape(kh.getTenKH())) + "</b><br>"
                            + "Bạn có muốn xem trước và in hóa đơn ngay không?",
                    "Xem & in hóa đơn", "Đóng", false, "check");
            if (inAn) {
                ReportDocument doc = reportBus.buildHoaDon(maHD);
                ReportPreviewDialog.open(this, doc, "HoaDon_" + hienThi + ".pdf");
            } else {
                Toast.success(this, "Đã lập hóa đơn " + hienThi + " thành công");
            }
        });
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ================================================================ LỚP PHỤ TRỢ

    private static class CartItem {
        SanPham sp;
        int soLuong;

        CartItem(SanPham sp, int soLuong) {
            this.sp = sp;
            this.soLuong = soLuong;
        }
    }

    private record ChipRef(Integer maLoai, JButton button) {
    }

    /** Thẻ sản phẩm trong lưới bán hàng: ảnh, tên, giá, tồn kho và nút thêm nhanh. */
    private class ProductCard extends RoundedPanel {
        ProductCard(SanPham sp) {
            super(new BorderLayout(0, 6));
            fill(Color.WHITE).border(UITheme.BORDER).arc(14);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            setPreferredSize(new Dimension(166, 186));
            boolean het = sp.getSoLuongTon() <= 0;
            setCursor(het ? java.awt.Cursor.getDefaultCursor() : Components.HAND);
            setToolTipText("<html><b>" + escape(sp.getTenSP()) + "</b><br>Giá bán: " + MoneyUtil.formatVnd(sp.getGiaBan())
                    + "<br>Tồn kho: " + sp.getSoLuongTon() + " " + escape(sp.getDonViTinh())
                    + (het ? " — Hết hàng" : "") + "</html>");

            RoundedPanel imgBox = new RoundedPanel(new BorderLayout()).fill(UITheme.PRIMARY_LIGHT).arc(10);
            imgBox.setPreferredSize(new Dimension(150, 92));
            imgBox.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            ImageIcon icon = Icons.productImage(sp.getHinhAnh(), 84, 84);
            JLabel img = new JLabel(icon != null ? icon : Icons.placeholder(84, 84), SwingConstants.CENTER);
            imgBox.add(img, BorderLayout.CENTER);
            add(imgBox, BorderLayout.NORTH);

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel name = new JLabel(sp.getTenSP());
            name.setFont(UITheme.bold(12));
            name.setForeground(het ? UITheme.MUTED : UITheme.TEXT);
            JLabel price = new JLabel(MoneyUtil.formatVnd(sp.getGiaBan()));
            price.setFont(UITheme.bold(13));
            price.setForeground(het ? UITheme.MUTED : UITheme.PRIMARY_DARK);
            info.add(name);
            info.add(Box.createVerticalStrut(2));
            info.add(price);
            add(info, BorderLayout.CENTER);

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);
            String stockText = het ? "Hết hàng" : "Tồn: " + sp.getSoLuongTon()
                    + (sp.getDonViTinh() == null ? "" : " " + sp.getDonViTinh());
            JLabel stock = new JLabel(stockText);
            stock.setFont(UITheme.regular(11));
            stock.setForeground(het ? UITheme.DANGER : (sp.isSapHet() ? UITheme.ACCENT_TEXT : UITheme.MUTED));
            bottom.add(stock, BorderLayout.WEST);
            JButton addBtn = Components.miniIconButton("plus", "Thêm vào giỏ",
                    het ? UITheme.GRAY_BG : UITheme.PRIMARY_LIGHT, het ? UITheme.FAINT : UITheme.PRIMARY_DARK);
            addBtn.setEnabled(!het);
            addBtn.addActionListener(e -> themVaoGio(sp));
            bottom.add(addBtn, BorderLayout.EAST);
            add(bottom, BorderLayout.SOUTH);

            MouseAdapter click = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) themVaoGio(sp);
                }
            };
            addMouseListener(click);
            for (Component c : new Component[]{imgBox, img, info, name, price, bottom, stock}) {
                c.addMouseListener(click);
                if (c != stock) c.setCursor(het ? java.awt.Cursor.getDefaultCursor() : Components.HAND);
            }
        }
    }
}
