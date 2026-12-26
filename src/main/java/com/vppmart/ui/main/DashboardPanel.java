package com.vppmart.ui.main;

import com.vppmart.bus.ThongKeBus;
import com.vppmart.model.HoaDon;
import com.vppmart.model.dto.DoanhThuKy;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.model.dto.TongQuan;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.IconBox;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình Tổng quan: 4 thẻ KPI, biểu đồ doanh thu 7 ngày (JFreeChart), cảnh báo tồn kho,
 * hóa đơn gần đây và sản phẩm chậm bán.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final ThongKeBus thongKeBus = new ThongKeBus();

    public DashboardPanel(MainFrame main) {
        this.main = main;
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG);
    }

    @Override
    public void refreshData() {
        TongQuan tq = thongKeBus.layTongQuan();
        removeAll();
        add(buildKpiRow(tq), BorderLayout.NORTH);
        add(buildBody(tq), BorderLayout.CENTER);
        revalidate();
        repaint();
        main.capNhatCanhBao(tq.getSanPhamSapHet() + tq.getSanPhamHetHang());
    }

    // ================================================================ KPI

    private JComponent buildKpiRow(TongQuan tq) {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.add(kpiCard("Doanh thu hôm nay", MoneyUtil.formatVnd(tq.getDoanhThuHomNay()),
                tq.getSoHoaDonHomNay() + " hóa đơn • TB " + MoneyUtil.formatShort(tq.getTrungBinhHomNay()) + " ₫/HĐ",
                "money", UITheme.PRIMARY, UITheme.PRIMARY_LIGHT));
        row.add(kpiCard("Hóa đơn hôm nay", String.valueOf(tq.getSoHoaDonHomNay()),
                "Trung bình " + MoneyUtil.formatShort(tq.getTrungBinhHomNay()) + " ₫ mỗi hóa đơn",
                "receipt", UITheme.INFO, UITheme.INFO_BG));
        row.add(kpiCard("Cảnh báo tồn kho", tq.getSanPhamSapHet() + " sắp hết",
                tq.getSanPhamHetHang() + " hết hàng • " + tq.getSanPhamChamBan() + " chậm bán",
                "warning", UITheme.ACCENT_TEXT, UITheme.ACCENT_BG));
        row.add(kpiCard("Giá trị tồn kho", MoneyUtil.formatVnd(tq.getTongGiaTriTon()),
                tq.getTongSanPhamKinhDoanh() + " sản phẩm đang kinh doanh",
                "package", new Color(0x6D28D9), new Color(0xEDE9FE)));
        return row;
    }

    private static RoundedPanel kpiCard(String title, String value, String sub, String icon, Color color, Color soft) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 0)).fill(UITheme.CARD).border(UITheme.BORDER).shadow(true);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 12));
        card.add(new IconBox(icon, 46, color, soft), BorderLayout.WEST);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel lTitle = Components.label(title, UITheme.regular(12), UITheme.MUTED);
        JLabel lValue = Components.label(value, UITheme.bold(20), UITheme.TEXT);
        lValue.setToolTipText(value);
        JLabel lSub = Components.label(sub, UITheme.regular(11), UITheme.MUTED);
        for (JLabel l : new JLabel[]{lTitle, lValue, lSub}) l.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(lTitle);
        texts.add(Box.createVerticalStrut(2));
        texts.add(lValue);
        texts.add(Box.createVerticalStrut(3));
        texts.add(lSub);
        card.add(texts, BorderLayout.CENTER);
        return card;
    }

    // ================================================================ THÂN TRANG

    private JComponent buildBody(TongQuan tq) {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();

        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 0.58;
        gc.weighty = 0.55;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new java.awt.Insets(0, 0, 14, 14);
        body.add(fixed(buildChartCard(tq)), gc);

        gc.gridx = 1;
        gc.weightx = 0.42;
        gc.insets = new java.awt.Insets(0, 0, 14, 0);
        body.add(fixed(buildWarningCard(tq)), gc);

        gc.gridx = 0;
        gc.gridy = 1;
        gc.weightx = 0.58;
        gc.weighty = 0.45;
        gc.insets = new java.awt.Insets(0, 0, 0, 14);
        body.add(fixed(buildRecentCard(tq)), gc);

        gc.gridx = 1;
        gc.weightx = 0.42;
        gc.insets = new java.awt.Insets(0, 0, 0, 0);
        body.add(fixed(buildSlowCard(tq)), gc);
        return body;
    }

    /** Đặt kích thước ưu tiên nhỏ để GridBagLayout chia không gian đúng theo trọng số. */
    private static JComponent fixed(JComponent c) {
        c.setPreferredSize(new Dimension(100, 100));
        return c;
    }

    private static JPanel cardHeader(String title, String hint, JComponent right) {
        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel t = Components.label(title, UITheme.bold(14), UITheme.TEXT);
        JLabel h = Components.label(hint, UITheme.regular(11), UITheme.MUTED);
        left.add(t);
        left.add(Box.createVerticalStrut(2));
        left.add(h);
        head.add(left, BorderLayout.CENTER);
        if (right != null) {
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(false);
            wrapper.add(right);
            head.add(wrapper, BorderLayout.EAST);
        }
        return head;
    }

    private JButton linkTo(String text, String pageKey) {
        JButton b = new JButton(text + "  →");
        b.setFont(UITheme.bold(12));
        b.setForeground(UITheme.PRIMARY);
        b.setCursor(Components.HAND);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 2));
        b.addActionListener(e -> main.chuyenManHinh(pageKey));
        return b;
    }

    // ================================================================ BIỂU ĐỒ 7 NGÀY

    private JComponent buildChartCard(TongQuan tq) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        BigDecimal tong7 = BigDecimal.ZERO;
        for (DoanhThuKy k : tq.getDsDoanhThu7Ngay()) {
            if (k.getThanhTien() != null) tong7 = tong7.add(k.getThanhTien());
        }
        card.add(cardHeader("Doanh thu 7 ngày gần nhất", "Thanh toán thực tế sau giảm giá, theo từng ngày",
                Components.pill("Tổng: " + MoneyUtil.formatVnd(tong7), UITheme.PRIMARY_DARK, UITheme.PRIMARY_LIGHT)),
                BorderLayout.NORTH);
        card.add(createChartPanel(tq), BorderLayout.CENTER);
        return card;
    }

    private JComponent createChartPanel(TongQuan tq) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (DoanhThuKy k : tq.getDsDoanhThu7Ngay()) {
            double value = k.getThanhTien() == null ? 0 : k.getThanhTien().doubleValue();
            ds.addValue(value, "Doanh thu", k.getNhan());
        }
        JFreeChart chart = ChartFactory.createBarChart(null, null, null, ds, PlotOrientation.VERTICAL,
                false, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setPadding(new RectangleInsets(2, 2, 2, 2));
        chart.setBorderVisible(false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(UITheme.BORDER_SOFT);
        plot.setRangeGridlineStroke(new BasicStroke(1f));
        plot.setDomainGridlinesVisible(false);
        plot.setAxisOffset(new RectangleInsets(0, 0, 0, 0));

        CategoryAxis domain = plot.getDomainAxis();
        domain.setTickLabelFont(UITheme.regular(11));
        domain.setTickLabelPaint(UITheme.MUTED);
        domain.setTickMarksVisible(false);
        domain.setAxisLinePaint(UITheme.BORDER);
        domain.setLowerMargin(0.02);
        domain.setUpperMargin(0.02);
        domain.setCategoryMargin(0.22);

        NumberAxis range = (NumberAxis) plot.getRangeAxis();
        range.setTickLabelFont(UITheme.regular(11));
        range.setTickLabelPaint(UITheme.MUTED);
        range.setAxisLineVisible(false);
        range.setTickMarksVisible(false);
        range.setAutoRangeIncludesZero(true);
        range.setNumberFormatOverride(new DecimalFormat("#,##0"));
        range.setUpperMargin(0.18);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setDrawBarOutline(false);
        renderer.setSeriesPaint(0, UITheme.PRIMARY);
        renderer.setMaximumBarWidth(0.09);
        renderer.setItemMargin(0.18);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("#,##0")) {
            @Override
            public String generateLabel(CategoryDataset dataset, int row, int column) {
                Number n = dataset.getValue(row, column);
                return n == null ? "" : MoneyUtil.formatShort(BigDecimal.valueOf(n.doubleValue()));
            }
        });
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(UITheme.bold(10));
        renderer.setDefaultItemLabelPaint(UITheme.PRIMARY_DARK);
        renderer.setDefaultPositiveItemLabelPosition(new ItemLabelPosition(
                ItemLabelAnchor.OUTSIDE12, TextAnchor.BOTTOM_CENTER, TextAnchor.BOTTOM_CENTER, 0.0));

        ChartPanel chartPanel = new ChartPanel(chart, false);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setOpaque(false);
        chartPanel.setPreferredSize(new Dimension(300, 180));
        chartPanel.setMinimumSize(new Dimension(100, 100));
        chartPanel.setBorder(BorderFactory.createEmptyBorder());
        chartPanel.setMouseWheelEnabled(false);
        chartPanel.setDomainZoomable(false);
        chartPanel.setRangeZoomable(false);
        chartPanel.setPopupMenu(null);
        return chartPanel;
    }

    // ================================================================ CẢNH BÁO TỒN KHO

    private JComponent buildWarningCard(TongQuan tq) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        List<TonKhoItem> ds = tq.getDsSapHet();
        boolean coHetHang = tq.getSanPhamHetHang() > 0;
        JComponent right = ds.isEmpty() ? null
                : Components.pill(ds.size() + " sản phẩm",
                coHetHang ? UITheme.DANGER_TEXT : UITheme.ACCENT_TEXT,
                coHetHang ? UITheme.DANGER_BG : UITheme.ACCENT_BG);
        card.add(cardHeader("Cảnh báo tồn kho", "Sản phẩm sắp hết / hết hàng cần nhập thêm", right), BorderLayout.NORTH);

        if (ds.isEmpty()) {
            card.add(emptyState("check", "Tất cả sản phẩm đều đủ hàng", UITheme.SUCCESS), BorderLayout.CENTER);
        } else {
            SimpleTableModel model = new SimpleTableModel("Sản phẩm", "Tồn", "Tối thiểu", "Trạng thái");
            List<String[]> rows = new ArrayList<>();
            for (TonKhoItem t : ds) {
                rows.add(new String[]{t.getTenSP(), String.valueOf(t.getSoLuongTon()),
                        String.valueOf(t.getMucToiThieu()), t.getNhanTrangThai()});
            }
            model.setRows(rows);
            JTable table = miniTable(model);
            Components.widths(table, 190, 46, 66, 96);
            Components.alignCenter(table, 1, 2);
            Components.badgeColumn(table, 3);
            card.add(Components.scroll(table), BorderLayout.CENTER);
        }
        return card;
    }

    // ================================================================ HÓA ĐƠN GẦN ĐÂY

    private JComponent buildRecentCard(TongQuan tq) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        card.add(cardHeader("Hóa đơn gần đây", "Những hóa đơn được lập mới nhất", linkTo("Xem tất cả", MainFrame.HOA_DON)),
                BorderLayout.NORTH);

        List<HoaDon> ds = tq.getHoaDonGanDay();
        if (ds == null || ds.isEmpty()) {
            card.add(emptyState("receipt", "Chưa có hóa đơn nào", UITheme.MUTED), BorderLayout.CENTER);
        } else {
            SimpleTableModel model = new SimpleTableModel("Mã HĐ", "Khách hàng", "Thời gian", "Thành tiền", "Trạng thái");
            List<String[]> rows = new ArrayList<>();
            for (HoaDon h : ds) {
                rows.add(new String[]{
                        h.getMaHienThi(),
                        h.getTenKhachHangHienThi(),
                        h.getNgayLap() == null ? "" : DateUtil.formatDateTime(h.getNgayLap()),
                        MoneyUtil.formatVnd(h.getThanhTien()),
                        h.getTrangThai() == null ? "" : h.getTrangThai().getNhan()
                });
            }
            model.setRows(rows);
            JTable table = miniTable(model);
            Components.widths(table, 84, 150, 112, 104, 100);
            Components.alignRight(table, 3);
            Components.badgeColumn(table, 4);
            card.add(Components.scroll(table), BorderLayout.CENTER);
        }
        return card;
    }

    // ================================================================ SẢN PHẨM CHẬM BÁN

    private JComponent buildSlowCard(TongQuan tq) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        List<TonKhoItem> ds = tq.getDsChamBan();
        JComponent right = ds == null || ds.isEmpty() ? null
                : Components.pill(ds.size() + " sản phẩm", UITheme.ACCENT_TEXT, UITheme.ACCENT_BG);
        card.add(cardHeader("Sản phẩm chậm bán (30 ngày)", "Tồn nhiều nhưng bán chậm – nên cân nhắc khuyến mãi", right),
                BorderLayout.NORTH);

        if (ds == null || ds.isEmpty()) {
            card.add(emptyState("info", "Không có sản phẩm chậm bán", UITheme.MUTED), BorderLayout.CENTER);
        } else {
            SimpleTableModel model = new SimpleTableModel("Sản phẩm", "Tồn", "Bán 30 ngày", "Trạng thái");
            List<String[]> rows = new ArrayList<>();
            for (TonKhoItem t : ds) {
                rows.add(new String[]{t.getTenSP(), String.valueOf(t.getSoLuongTon()),
                        String.valueOf(t.getSoLuongBan30Ngay()), t.getNhanTrangThai()});
            }
            model.setRows(rows);
            JTable table = miniTable(model);
            Components.widths(table, 180, 50, 88, 90);
            Components.alignCenter(table, 1, 2);
            Components.badgeColumn(table, 3);
            card.add(Components.scroll(table), BorderLayout.CENTER);
        }
        return card;
    }

    // ================================================================ TIỆN ÍCH

    private static JTable miniTable(SimpleTableModel model) {
        JTable table = Components.makeTable(model);
        table.setRowHeight(36);
        return table;
    }

    private static JComponent emptyState(String icon, String text, Color color) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(Icons.of(icon, 34, color), SwingConstants.CENTER);
        ic.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l = new JLabel(text);
        l.setFont(UITheme.regular(12));
        l.setForeground(UITheme.MUTED);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(ic);
        box.add(Box.createVerticalStrut(8));
        box.add(l);
        p.add(box);
        return p;
    }
}
