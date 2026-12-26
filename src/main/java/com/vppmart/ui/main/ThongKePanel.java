package com.vppmart.ui.main;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.bus.ReportBus;
import com.vppmart.bus.ThongKeBus;
import com.vppmart.model.dto.DoanhThuKy;
import com.vppmart.model.dto.DoanhThuTheoLoai;
import com.vppmart.model.dto.KhachHangThanhToan;
import com.vppmart.model.dto.SanPhamBanChay;
import com.vppmart.model.dto.ThongKeDoanhThu;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.report.ReportDocument;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.DatePickerField;
import com.vppmart.ui.common.IconBox;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.ReportPreviewDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Trung tâm thống kê – báo cáo: chọn khoảng ngày (kèm nút nhanh Hôm nay / 7 ngày / 30 ngày / Tháng này),
 * 5 thẻ thống kê (Doanh thu, Sản phẩm bán chạy, Theo loại hàng, Khách hàng, Tồn kho) với biểu đồ JFreeChart,
 * xuất Excel theo thẻ đang xem và in báo cáo doanh thu (PDF).
 */
public class ThongKePanel extends JPanel implements Refreshable {

    private static final Color[] PIE_COLORS = {
            UITheme.PRIMARY, new Color(0x3B82F6), UITheme.ACCENT, new Color(0x8B5CF6), new Color(0xEC4899),
            new Color(0x14B8A6), new Color(0xF97316), new Color(0x6366F1), new Color(0x64748B), new Color(0x0EA5E9)
    };

    private final MainFrame main;
    private final ThongKeBus thongKeBus = new ThongKeBus();
    private final ReportBus reportBus = new ReportBus();

    private final DatePickerField dpTu = new DatePickerField(false);
    private final DatePickerField dpDen = new DatePickerField(false);
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final JButton btnPrint = Components.secondaryButton("In báo cáo", "print");
    private boolean dangChinhNgay = false;

    private final JTabbedPane tabs = new JTabbedPane();

    // Tab Doanh thu
    private final StatCard statRev = new StatCard("Doanh thu thuần", "money", UITheme.PRIMARY, UITheme.PRIMARY_LIGHT);
    private final StatCard statHD = new StatCard("Số hóa đơn", "receipt", UITheme.INFO, UITheme.INFO_BG);
    private final StatCard statTB = new StatCard("Trung bình / hóa đơn", "trending-up", new Color(0x7C3AED), new Color(0xEDE9FE));
    private final StatCard statGiam = new StatCard("Giảm giá đã áp dụng", "tag", UITheme.ACCENT_TEXT, UITheme.ACCENT_BG);
    private final SimpleTableModel revModel = new SimpleTableModel("Kỳ", "Số HĐ", "Tổng tiền hàng", "Giảm giá", "Doanh thu thuần");
    private final JTable revTable = Components.makeTable(revModel);
    private final JPanel revChartHolder = new JPanel(new BorderLayout());

    // Tab Sản phẩm bán chạy
    private final SimpleTableModel prodModel = new SimpleTableModel("Hạng", "Mã", "Sản phẩm", "Loại", "ĐVT", "SL bán", "Doanh thu", "Lợi nhuận");
    private final JTable prodTable = Components.makeTable(prodModel);
    private final JLabel lblProdPill = pillLabel("Top 10");

    // Tab Theo loại hàng
    private final SimpleTableModel catModel = new SimpleTableModel("Loại hàng", "SL bán", "Doanh thu", "Tỷ trọng");
    private final JTable catTable = Components.makeTable(catModel);
    private final JPanel pieChartHolder = new JPanel(new BorderLayout());
    private final JLabel lblCatPill = pillLabel("0 loại hàng");

    // Tab Khách hàng
    private final SimpleTableModel cusModel = new SimpleTableModel("Hạng", "Mã KH", "Khách hàng", "Điện thoại", "Số hóa đơn", "Tổng chi tiêu", "Điểm tích lũy");
    private final JTable cusTable = Components.makeTable(cusModel);
    private final JLabel lblCusPill = pillLabel("Top 10");

    // Tab Tồn kho
    private final SimpleTableModel stockModel = new SimpleTableModel(
            "Mã", "Sản phẩm", "Loại", "ĐVT", "Tồn", "Tối thiểu", "Giá nhập", "Giá trị tồn", "Bán 30 ngày", "Trạng thái");
    private final JTable stockTable = Components.makeTable(stockModel);
    private final JLabel lblStockPill = pillLabel("0 sản phẩm");

    // Dữ liệu hiện tại
    private ThongKeDoanhThu tk;
    private List<SanPhamBanChay> dsSP = new ArrayList<>();
    private List<DoanhThuTheoLoai> dsLoai = new ArrayList<>();
    private List<KhachHangThanhToan> dsKH = new ArrayList<>();
    private List<TonKhoItem> dsTon = new ArrayList<>();

    public ThongKePanel(MainFrame main) {
        this.main = main;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);

        // Mặc định: 30 ngày gần nhất
        dpTu.setDate(LocalDate.now().minusDays(29));
        dpDen.setDate(LocalDate.now());

        add(buildToolbar(), BorderLayout.NORTH);
        buildTabs();
        add(tabs, BorderLayout.CENTER);

        dpTu.getPicker().addDateChangeListener(e -> onNgayThayDoi(true));
        dpDen.getPicker().addDateChangeListener(e -> onNgayThayDoi(false));
        btnExcel.addActionListener(e -> xuatExcel());
        btnPrint.addActionListener(e -> inBaoCao());
    }

    // ================================================================ THANH CÔNG CỤ

    private JComponent buildToolbar() {
        JPanel wrap = new JPanel(new BorderLayout(10, 0));
        wrap.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(Components.label("Từ ngày", UITheme.regular(12), UITheme.MUTED));
        dpTu.setPreferredSize(new Dimension(142, 36));
        left.add(dpTu);
        left.add(Components.label("Đến ngày", UITheme.regular(12), UITheme.MUTED));
        dpDen.setPreferredSize(new Dimension(142, 36));
        left.add(dpDen);
        left.add(Box.createHorizontalStrut(4));
        left.add(quickButton("Hôm nay", 0));
        left.add(quickButton("7 ngày", 6));
        left.add(quickButton("30 ngày", 29));
        left.add(quickButton("Tháng này", -1));
        wrap.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(btnPrint);
        right.add(btnExcel);
        JButton btnRefresh = Components.iconButton("refresh", "Tải lại (F5)", UITheme.TEXT);
        btnRefresh.addActionListener(e -> refreshData());
        right.add(btnRefresh);
        wrap.add(right, BorderLayout.EAST);
        return wrap;
    }

    /** soNgay >= 0: lùi soNgay so với hôm nay; -1: từ đầu tháng đến hôm nay. */
    private JButton quickButton(String text, int soNgay) {
        JButton b = Components.softButton(text, null);
        b.addActionListener(e -> apDungKhoang(soNgay));
        return b;
    }

    private void apDungKhoang(int soNgay) {
        LocalDate now = LocalDate.now();
        LocalDate tu = soNgay < 0 ? now.withDayOfMonth(1) : now.minusDays(soNgay);
        dangChinhNgay = true;
        try {
            dpTu.setDate(tu);
            dpDen.setDate(now);
        } finally {
            dangChinhNgay = false;
        }
        refreshData();
    }

    private void onNgayThayDoi(boolean tuThayDoi) {
        if (dangChinhNgay) return;
        LocalDate tu = dpTu.getDate();
        LocalDate den = dpDen.getDate();
        if (tu == null || den == null) return;
        dangChinhNgay = true;
        try {
            if (tu.isAfter(den)) {
                if (tuThayDoi) dpDen.setDate(tu);
                else dpTu.setDate(den);
            }
        } finally {
            dangChinhNgay = false;
        }
        refreshData();
    }

    // ================================================================ CÁC THẺ

    private void buildTabs() {
        tabs.setOpaque(false);
        tabs.setBorder(null);
        tabs.setFont(UITheme.bold(13));
        tabs.putClientProperty(FlatClientProperties.STYLE,
                "tabHeight: 42; tabArc: 10; tabSelectionHeight: 3; tabSelectionArc: 2; showTabSeparators: false; "
                        + "underlineColor: #2F6B4F; inactiveUnderlineColor: #DDE5E0; tabInsets: 6,14,6,14; "
                        + "selectedForeground: #1F5138; hoverColor: #E8F1EC");

        // ---------- Tab 0: Doanh thu
        JPanel revTab = tabPanel();
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(statRev);
        kpiRow.add(statHD);
        kpiRow.add(statTB);
        kpiRow.add(statGiam);
        revTab.add(kpiRow, BorderLayout.NORTH);

        RoundedPanel revChartCard = card("Biểu đồ doanh thu theo kỳ", "Doanh thu thuần (sau giảm giá) theo từng ngày hoặc từng tháng", null);
        revChartHolder.setOpaque(false);
        revChartCard.add(revChartHolder, BorderLayout.CENTER);

        RoundedPanel revTableCard = card("Bảng doanh thu theo kỳ", "Chi tiết từng kỳ trong khoảng đã chọn", null);
        revTable.setRowHeight(32);
        Components.widths(revTable, 74, 48, 96, 74, 96);
        Components.alignCenter(revTable, 0, 1);
        Components.alignRight(revTable, 2, 3, 4);
        revTableCard.add(Components.scroll(revTable), BorderLayout.CENTER);

        revTab.add(split(revChartCard, revTableCard, 0.62), BorderLayout.CENTER);
        tabs.addTab("Doanh thu", Icons.of("chart", 16, UITheme.PRIMARY), revTab);

        // ---------- Tab 1: Sản phẩm bán chạy
        JPanel prodTab = tabPanel();
        RoundedPanel prodCard = card("Top sản phẩm bán chạy", "Xếp hạng theo số lượng bán trong khoảng ngày đã chọn (tối đa 10 sản phẩm)", lblProdPill);
        Components.widths(prodTable, 54, 64, 280, 135, 60, 70, 130, 130);
        Components.alignCenter(prodTable, 0, 1, 4, 5);
        Components.alignRight(prodTable, 6, 7);
        prodCard.add(Components.scroll(prodTable), BorderLayout.CENTER);
        prodTab.add(prodCard, BorderLayout.CENTER);
        tabs.addTab("Sản phẩm bán chạy", Icons.of("award", 16, UITheme.PRIMARY), prodTab);

        // ---------- Tab 2: Theo loại hàng
        JPanel catTab = tabPanel();
        RoundedPanel pieCard = card("Tỷ trọng doanh thu theo loại hàng", "Biểu đồ tròn theo doanh thu thuần trong khoảng đã chọn", null);
        pieChartHolder.setOpaque(false);
        pieCard.add(pieChartHolder, BorderLayout.CENTER);

        RoundedPanel catTableCard = card("Chi tiết theo loại hàng", "Số lượng bán, doanh thu và tỷ trọng từng loại", lblCatPill);
        catTable.setRowHeight(32);
        Components.widths(catTable, 150, 60, 112, 72);
        Components.alignCenter(catTable, 1);
        Components.alignRight(catTable, 2, 3);
        catTableCard.add(Components.scroll(catTable), BorderLayout.CENTER);
        catTab.add(split(pieCard, catTableCard, 0.5), BorderLayout.CENTER);
        tabs.addTab("Theo loại hàng", Icons.of("tag", 16, UITheme.PRIMARY), catTab);

        // ---------- Tab 3: Khách hàng
        JPanel cusTab = tabPanel();
        RoundedPanel cusCard = card("Top khách hàng chi tiêu nhiều nhất", "Tổng chi tiêu theo hóa đơn hoàn thành trong khoảng đã chọn (tối đa 10 khách hàng)", lblCusPill);
        Components.widths(cusTable, 54, 70, 240, 112, 92, 145, 100);
        Components.alignCenter(cusTable, 0, 1, 4, 6);
        Components.alignRight(cusTable, 5);
        cusCard.add(Components.scroll(cusTable), BorderLayout.CENTER);
        cusTab.add(cusCard, BorderLayout.CENTER);
        tabs.addTab("Khách hàng", Icons.of("users", 16, UITheme.PRIMARY), cusTab);

        // ---------- Tab 4: Tồn kho
        JPanel stockTab = tabPanel();
        RoundedPanel stockCard = card("Báo cáo tồn kho", "Toàn bộ sản phẩm kèm giá trị tồn và số lượng bán 30 ngày gần nhất (không phụ thuộc khoảng ngày)", lblStockPill);
        Components.widths(stockTable, 64, 220, 120, 56, 50, 66, 96, 116, 86, 106);
        Components.alignCenter(stockTable, 0, 3, 4, 5, 8);
        Components.alignRight(stockTable, 6, 7);
        Components.badgeColumn(stockTable, 9);
        stockCard.add(Components.scroll(stockTable), BorderLayout.CENTER);
        stockTab.add(stockCard, BorderLayout.CENTER);
        tabs.addTab("Tồn kho", Icons.of("package", 16, UITheme.PRIMARY), stockTab);
    }

    private static JPanel tabPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        return p;
    }

    private static JSplitPane split(JComponent left, JComponent right, double weight) {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        sp.setResizeWeight(weight);
        sp.setDividerSize(12);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.setContinuousLayout(true);
        return sp;
    }

    private static RoundedPanel card(String title, String hint, JComponent right) {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(Components.label(title, UITheme.bold(14), UITheme.TEXT));
        texts.add(Box.createVerticalStrut(2));
        texts.add(Components.label(hint, UITheme.regular(11), UITheme.MUTED));
        head.add(texts, BorderLayout.CENTER);
        if (right != null) {
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(false);
            wrapper.add(right);
            head.add(wrapper, BorderLayout.EAST);
        }
        card.add(head, BorderLayout.NORTH);
        return card;
    }

    private static JLabel pillLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.bold(11));
        l.setForeground(UITheme.PRIMARY_DARK);
        l.setOpaque(true);
        l.setBackground(UITheme.PRIMARY_LIGHT);
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return l;
    }

    // ================================================================ DỮ LIỆU

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        LocalDate tu = dpTu.getDate();
        LocalDate den = dpDen.getDate();
        if (tu == null || den == null) return;
        if (tu.isAfter(den)) return;

        tk = thongKeBus.thongKeDoanhThu(tu, den);
        dsSP = thongKeBus.topSanPhamBanChay(tu, den, 10);
        dsLoai = thongKeBus.doanhThuTheoLoai(tu, den);
        dsKH = thongKeBus.topKhachHang(tu, den, 10);
        dsTon = thongKeBus.baoCaoTonKho();

        capNhatDoanhThu();
        capNhatSanPham();
        capNhatTheoLoai();
        capNhatKhachHang();
        capNhatTonKho();
    }

    // ---------------------------------------------------------------- Doanh thu

    private void capNhatDoanhThu() {
        statRev.set(MoneyUtil.formatVnd(tk.getTongThanhTien()),
                "Tổng tiền hàng: " + MoneyUtil.formatShort(tk.getTongTien()) + " ₫");
        statHD.set(String.valueOf(tk.getTongHoaDon()), "Hóa đơn hoàn thành trong kỳ");
        statTB.set(MoneyUtil.formatVnd(tk.getTrungBinhHoaDon()), "Doanh thu thuần / hóa đơn");
        statGiam.set(MoneyUtil.formatVnd(tk.getTongGiamGia()), "Giảm giá đã áp dụng");

        List<String[]> rows = new ArrayList<>();
        for (DoanhThuKy k : tk.getDsTheoKy()) {
            rows.add(new String[]{
                    k.getNhan(),
                    String.valueOf(k.getSoHoaDon()),
                    MoneyUtil.formatNumber(k.getTongTien()),
                    MoneyUtil.formatNumber(k.getGiamGia()),
                    MoneyUtil.formatNumber(k.getThanhTien())
            });
        }
        revModel.setRows(rows);

        revChartHolder.removeAll();
        if (tk.getTongHoaDon() == 0) {
            revChartHolder.add(emptyState("chart", "Không có doanh thu trong khoảng ngày đã chọn", UITheme.MUTED), BorderLayout.CENTER);
        } else {
            revChartHolder.add(barChart(tk), BorderLayout.CENTER);
        }
        revChartHolder.revalidate();
        revChartHolder.repaint();
    }

    private ChartPanel barChart(ThongKeDoanhThu tk) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (DoanhThuKy k : tk.getDsTheoKy()) {
            double v = k.getThanhTien() == null ? 0 : k.getThanhTien().doubleValue();
            ds.addValue(v, "Doanh thu thuần", k.getNhan());
        }
        JFreeChart chart = ChartFactory.createBarChart(null, null, null, ds, PlotOrientation.VERTICAL,
                false, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setPadding(new RectangleInsets(4, 2, 2, 6));
        chart.setBorderVisible(false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(UITheme.BORDER_SOFT);
        plot.setRangeGridlineStroke(new BasicStroke(1f));
        plot.setDomainGridlinesVisible(false);
        plot.setAxisOffset(new RectangleInsets(0, 0, 0, 0));

        int soCot = ds.getColumnCount();
        CategoryAxis domain = plot.getDomainAxis();
        domain.setTickLabelFont(UITheme.regular(soCot > 16 ? 9 : 11));
        domain.setTickLabelPaint(UITheme.MUTED);
        domain.setTickMarksVisible(false);
        domain.setAxisLinePaint(UITheme.BORDER);
        domain.setLowerMargin(0.02);
        domain.setUpperMargin(0.02);
        domain.setCategoryMargin(0.22);
        if (soCot > 10) domain.setCategoryLabelPositions(CategoryLabelPositions.UP_90);

        NumberAxis range = (NumberAxis) plot.getRangeAxis();
        range.setTickLabelFont(UITheme.regular(11));
        range.setTickLabelPaint(UITheme.MUTED);
        range.setAxisLineVisible(false);
        range.setTickMarksVisible(false);
        range.setAutoRangeIncludesZero(true);
        range.setNumberFormatOverride(new DecimalFormat("#,##0"));
        range.setUpperMargin(0.20);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setDrawBarOutline(false);
        renderer.setSeriesPaint(0, UITheme.PRIMARY);
        renderer.setMaximumBarWidth(0.06);
        renderer.setItemMargin(0.20);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("#,##0")) {
            @Override
            public String generateLabel(CategoryDataset dataset, int row, int column) {
                Number n = dataset.getValue(row, column);
                return n == null || n.doubleValue() == 0 ? "" : MoneyUtil.formatShort(BigDecimal.valueOf(n.doubleValue()));
            }
        });
        boolean hienNhan = soCot <= 12;
        renderer.setDefaultItemLabelsVisible(hienNhan);
        renderer.setDefaultItemLabelFont(UITheme.bold(10));
        renderer.setDefaultItemLabelPaint(UITheme.PRIMARY_DARK);
        renderer.setDefaultPositiveItemLabelPosition(new ItemLabelPosition(
                ItemLabelAnchor.OUTSIDE12, TextAnchor.BOTTOM_CENTER, TextAnchor.BOTTOM_CENTER, 0.0));

        return chartPanel(chart);
    }

    // ---------------------------------------------------------------- Sản phẩm bán chạy

    private void capNhatSanPham() {
        List<String[]> rows = new ArrayList<>();
        int hang = 1;
        for (SanPhamBanChay s : dsSP) {
            rows.add(new String[]{
                    String.valueOf(hang++),
                    String.format("SP%04d", s.getMaSP()),
                    s.getTenSP(),
                    s.getTenLoai() == null ? "" : s.getTenLoai(),
                    s.getDonViTinh() == null ? "" : s.getDonViTinh(),
                    String.valueOf(s.getSoLuongBan()),
                    MoneyUtil.formatNumber(s.getDoanhThu()),
                    MoneyUtil.formatNumber(s.getLoiNhuan())
            });
        }
        prodModel.setRows(rows);
        lblProdPill.setText(dsSP.isEmpty() ? "Chưa có dữ liệu bán trong kỳ" : "Top " + dsSP.size() + " sản phẩm");
    }

    // ---------------------------------------------------------------- Theo loại hàng

    private void capNhatTheoLoai() {
        List<String[]> rows = new ArrayList<>();
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        int idx = 0;
        BigDecimal tong = BigDecimal.ZERO;
        for (DoanhThuTheoLoai l : dsLoai) {
            rows.add(new String[]{
                    l.getTenLoai(),
                    String.valueOf(l.getSoLuongBan()),
                    MoneyUtil.formatNumber(l.getDoanhThu()),
                    MoneyUtil.formatPercent(l.getTyTrong())
            });
            tong = tong.add(l.getDoanhThu());
        }
        catModel.setRows(rows);
        lblCatPill.setText(dsLoai.size() + " loại hàng");

        pieChartHolder.removeAll();
        if (dsLoai.isEmpty() || tong.signum() == 0) {
            pieChartHolder.add(emptyState("tag", "Chưa có doanh thu theo loại hàng trong kỳ", UITheme.MUTED), BorderLayout.CENTER);
        } else {
            for (DoanhThuTheoLoai l : dsLoai) {
                ds.setValue(l.getTenLoai(), l.getDoanhThu().doubleValue());
            }
            JFreeChart chart = ChartFactory.createPieChart(null, ds, false, true, false);
            chart.setBackgroundPaint(Color.WHITE);
            chart.setPadding(new RectangleInsets(2, 2, 2, 2));
            chart.setBorderVisible(false);
            PiePlot plot = (PiePlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setShadowPaint(null);
            plot.setInteriorGap(0.03);
            plot.setLabelFont(UITheme.regular(11));
            plot.setLabelPaint(UITheme.TEXT);
            plot.setLabelBackgroundPaint(Color.WHITE);
            plot.setLabelOutlinePaint(null);
            plot.setLabelShadowPaint(null);
            plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0} ({2})",
                    new DecimalFormat("#,##0"), new DecimalFormat("0.0%")));
            int i = 0;
            for (DoanhThuTheoLoai l : dsLoai) {
                plot.setSectionPaint(l.getTenLoai(), PIE_COLORS[i % PIE_COLORS.length]);
                i++;
            }
            pieChartHolder.add(chartPanel(chart), BorderLayout.CENTER);
        }
        pieChartHolder.revalidate();
        pieChartHolder.repaint();
    }

    // ---------------------------------------------------------------- Khách hàng

    private void capNhatKhachHang() {
        List<String[]> rows = new ArrayList<>();
        int hang = 1;
        for (KhachHangThanhToan k : dsKH) {
            rows.add(new String[]{
                    String.valueOf(hang++),
                    String.format("KH%04d", k.getMaKH()),
                    k.getTenKH(),
                    k.getDienThoai() == null ? "" : k.getDienThoai(),
                    String.valueOf(k.getSoHoaDon()),
                    MoneyUtil.formatNumber(k.getTongChiTieu()),
                    String.valueOf(k.getDiemTichLuy())
            });
        }
        cusModel.setRows(rows);
        lblCusPill.setText(dsKH.isEmpty() ? "Chưa có dữ liệu trong kỳ" : "Top " + dsKH.size() + " khách hàng");
    }

    // ---------------------------------------------------------------- Tồn kho

    private void capNhatTonKho() {
        List<String[]> rows = new ArrayList<>();
        BigDecimal tongGiaTri = BigDecimal.ZERO;
        for (TonKhoItem t : dsTon) {
            if (t.getGiaTriTon() != null) tongGiaTri = tongGiaTri.add(t.getGiaTriTon());
            rows.add(new String[]{
                    String.format("SP%04d", t.getMaSP()),
                    t.getTenSP(),
                    t.getTenLoai() == null ? "" : t.getTenLoai(),
                    t.getDonViTinh() == null ? "" : t.getDonViTinh(),
                    String.valueOf(t.getSoLuongTon()),
                    String.valueOf(t.getMucToiThieu()),
                    MoneyUtil.formatNumber(t.getGiaNhap()),
                    MoneyUtil.formatNumber(t.getGiaTriTon()),
                    String.valueOf(t.getSoLuongBan30Ngay()),
                    t.getNhanTrangThai()
            });
        }
        stockModel.setRows(rows);
        lblStockPill.setText(dsTon.size() + " sản phẩm • Giá trị tồn: " + MoneyUtil.formatShort(tongGiaTri) + " ₫");
    }

    // ================================================================ TIỆN ÍCH BIỂU ĐỒ

    private static ChartPanel chartPanel(JFreeChart chart) {
        ChartPanel chartPanel = new ChartPanel(chart, false);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setOpaque(false);
        chartPanel.setPreferredSize(new Dimension(300, 200));
        chartPanel.setMinimumSize(new Dimension(100, 100));
        chartPanel.setBorder(BorderFactory.createEmptyBorder());
        chartPanel.setMouseWheelEnabled(false);
        chartPanel.setDomainZoomable(false);
        chartPanel.setRangeZoomable(false);
        chartPanel.setPopupMenu(null);
        return chartPanel;
    }

    private static JComponent emptyState(String icon, String text, Color color) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(Icons.of(icon, 36, color), SwingConstants.CENTER);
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

    // ================================================================ XUẤT EXCEL / IN BÁO CÁO

    private void xuatExcel() {
        if (tk == null) {
            Components.showWarning(this, "Chưa có dữ liệu thống kê để xuất Excel.");
            return;
        }
        int idx = tabs.getSelectedIndex();
        String stamp = LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT);
        String tenFile = switch (idx) {
            case 0 -> "ThongKeDoanhThu_";
            case 1 -> "SanPhamBanChay_";
            case 2 -> "DoanhThuTheoLoai_";
            case 3 -> "TopKhachHang_";
            default -> "BaoCaoTonKho_";
        } + stamp + ".xlsx";
        File file = Components.chooseSaveFile(this, "Xuất Excel thống kê", tenFile, "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            switch (idx) {
                case 0 -> thongKeBus.xuatExcelDoanhThu(tk, file);
                case 1 -> thongKeBus.xuatExcelSanPhamBanChay(new ArrayList<>(dsSP), file);
                case 2 -> thongKeBus.xuatExcelDoanhThuTheoLoai(new ArrayList<>(dsLoai), file);
                case 3 -> thongKeBus.xuatExcelKhachHang(new ArrayList<>(dsKH), file);
                default -> thongKeBus.xuatExcelTonKho(new ArrayList<>(dsTon), file);
            }
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }

    private void inBaoCao() {
        LocalDate tu = dpTu.getDate();
        LocalDate den = dpDen.getDate();
        if (tu == null || den == null || tu.isAfter(den)) {
            Components.showWarning(this, "Vui lòng chọn khoảng ngày hợp lệ (Từ ngày ≤ Đến ngày).");
            return;
        }
        try {
            ReportDocument doc = reportBus.buildBaoCaoDoanhThu(tu, den);
            ReportPreviewDialog.open(this, doc, "BaoCaoDoanhThu_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".pdf");
        } catch (Exception ex) {
            Components.showError(this, "Không tạo được báo cáo doanh thu: " + ex.getMessage());
        }
    }

    // ================================================================ LỚP PHỤ TRỢ

    /** Thẻ KPI nhỏ trong thẻ Doanh thu. */
    private static class StatCard extends RoundedPanel {
        private final JLabel lblValue = new JLabel("0");
        private final JLabel lblSub = new JLabel(" ");

        StatCard(String title, String icon, Color color, Color soft) {
            super(new BorderLayout(10, 0));
            fill(UITheme.CARD).border(UITheme.BORDER).shadow(true);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
            add(new IconBox(icon, 40, color, soft), BorderLayout.WEST);
            JPanel texts = new JPanel();
            texts.setOpaque(false);
            texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
            JLabel lTitle = Components.label(title, UITheme.regular(11), UITheme.MUTED);
            lblValue.setFont(UITheme.bold(17));
            lblValue.setForeground(UITheme.TEXT);
            lblSub.setFont(UITheme.regular(11));
            lblSub.setForeground(UITheme.MUTED);
            for (JLabel l : new JLabel[]{lTitle, lblValue, lblSub}) l.setAlignmentX(Component.LEFT_ALIGNMENT);
            texts.add(lTitle);
            texts.add(Box.createVerticalStrut(1));
            texts.add(lblValue);
            texts.add(Box.createVerticalStrut(2));
            texts.add(lblSub);
            add(texts, BorderLayout.CENTER);
        }

        void set(String value, String sub) {
            lblValue.setText(value);
            lblValue.setToolTipText(value);
            lblSub.setText(sub);
            lblSub.setToolTipText(sub);
        }
    }
}
