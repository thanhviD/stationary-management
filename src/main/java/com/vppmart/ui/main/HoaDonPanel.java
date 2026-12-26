package com.vppmart.ui.main;

import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.ReportBus;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.HoaDon;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.search.SearchFields;
import com.vppmart.report.ReportDocument;
import com.vppmart.ui.common.AdvancedSearchBar;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.DatePickerField;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.ReportPreviewDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Danh sách hóa đơn: tìm theo từ khóa, lọc khoảng ngày + trạng thái, tìm kiếm nâng cao AND/OR,
 * bảng trạng thái có badge, khung chi tiết bên dưới, xem trước/in hóa đơn, hủy hóa đơn (Quản lý) và xuất Excel.
 */
public class HoaDonPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final HoaDonBus bus = new HoaDonBus();
    private final ReportBus reportBus = new ReportBus();
    private final boolean quanLy;

    private final JTextField txtSearch = Components.searchField("Tìm theo mã HĐ, khách hàng, nhân viên...");
    private final JComboBox<String> cboTrangThai = Components.comboBox();
    private final DatePickerField dpTu = new DatePickerField(true);
    private final DatePickerField dpDen = new DatePickerField(true);
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao hóa đơn", SearchFields.HOA_DON);
    private final JButton btnXemIn = Components.secondaryButton("Xem & in", "print");
    private final JButton btnHuy = Components.dangerOutlineButton("Hủy hóa đơn", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");

    private final SimpleTableModel model = new SimpleTableModel(
            "Mã HĐ", "Ngày lập", "Khách hàng", "Nhân viên", "Tổng tiền hàng", "Giảm giá", "Thành tiền", "PT thanh toán", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<HoaDon> data = new ArrayList<>();

    private final SimpleTableModel detailModel = new SimpleTableModel("Sản phẩm", "ĐVT", "SL", "Đơn giá", "Thành tiền");
    private final JTable detailTable = Components.makeTable(detailModel);
    private final JLabel lblDetailTitle = Components.sectionTitle("Chi tiết hóa đơn");
    private final JLabel lblDetailInfo = Components.hint("Chọn một hóa đơn trong bảng để xem chi tiết.");
    private final JLabel lblDetailTotal = new JLabel("");
    private boolean dangCapNhatBang = false;

    public HoaDonPanel(MainFrame main) {
        this.main = main;
        this.quanLy = main.getNguoiDung().isQuanLy();
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);

        add(buildToolbar(), BorderLayout.NORTH);

        // Bảng danh sách + khung chi tiết
        RoundedPanel tableCard = RoundedPanel.card(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Components.sectionTitle("Danh sách hóa đơn"), BorderLayout.WEST);
        head.add(lblCount, BorderLayout.EAST);
        tableCard.add(head, BorderLayout.NORTH);
        tableCard.add(Components.scroll(table), BorderLayout.CENTER);

        RoundedPanel detailCard = RoundedPanel.card(new BorderLayout(0, 8));
        detailCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        JPanel detailHead = new JPanel();
        detailHead.setOpaque(false);
        detailHead.setLayout(new BoxLayout(detailHead, BoxLayout.Y_AXIS));
        lblDetailTitle.setAlignmentX(LEFT_ALIGNMENT);
        detailHead.add(lblDetailTitle);
        detailHead.add(Box.createVerticalStrut(4));
        lblDetailInfo.setAlignmentX(LEFT_ALIGNMENT);
        detailHead.add(lblDetailInfo);
        detailCard.add(detailHead, BorderLayout.NORTH);
        detailCard.add(Components.scroll(detailTable), BorderLayout.CENTER);
        JPanel detailFoot = new JPanel(new BorderLayout());
        detailFoot.setOpaque(false);
        lblDetailTotal.setFont(UITheme.bold(13));
        lblDetailTotal.setForeground(UITheme.PRIMARY_DARK);
        detailFoot.add(lblDetailTotal, BorderLayout.EAST);
        detailCard.add(detailFoot, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableCard, detailCard);
        split.setResizeWeight(0.62);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        split.setContinuousLayout(true);
        add(split, BorderLayout.CENTER);

        // Bảng chính
        Components.widths(table, 82, 118, 150, 130, 100, 82, 110, 98, 96);
        Components.alignCenter(table, 0);
        Components.alignRight(table, 4, 5, 6);
        Components.badgeColumn(table, 8);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this::onChonHoaDon);

        // Bảng chi tiết
        detailTable.setRowHeight(30);
        Components.widths(detailTable, 420, 70, 60, 130, 140);
        Components.alignCenter(detailTable, 1, 2);
        Components.alignRight(detailTable, 3, 4);

        // Sự kiện bộ lọc
        Components.onSearch(txtSearch, this::refreshData);
        cboTrangThai.addActionListener(e -> refreshData());
        dpTu.getPicker().addDateChangeListener(e -> refreshData());
        dpDen.getPicker().addDateChangeListener(e -> refreshData());
        advancedBar.setOnChange(conditions -> refreshData());
        btnXemIn.addActionListener(e -> xemIn());
        btnHuy.addActionListener(e -> huyHoaDon());
        btnExcel.addActionListener(e -> xuatExcel());
    }

    private JPanel buildToolbar() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        // Dòng 1: từ khóa + trạng thái | nút thao tác
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(txtSearch);
        cboTrangThai.addItem("Tất cả trạng thái");
        cboTrangThai.addItem(TrangThaiHoaDon.HOAN_THANH.getNhan());
        cboTrangThai.addItem(TrangThaiHoaDon.DA_HUY.getNhan());
        cboTrangThai.setPreferredSize(new Dimension(160, 36));
        left.add(cboTrangThai);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        btnHuy.setEnabled(false);
        right.add(btnXemIn);
        if (quanLy) right.add(btnHuy);
        right.add(btnExcel);
        JButton btnRefresh = Components.iconButton("refresh", "Tải lại (F5)", UITheme.TEXT);
        btnRefresh.addActionListener(e -> refreshData());
        right.add(btnRefresh);

        row1.add(left, BorderLayout.WEST);
        row1.add(right, BorderLayout.EAST);
        wrap.add(row1);
        wrap.add(Box.createVerticalStrut(8));

        // Dòng 2: khoảng ngày + tìm kiếm nâng cao
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.add(Components.label("Từ ngày", UITheme.regular(12), UITheme.MUTED));
        dpTu.setPreferredSize(new Dimension(150, 36));
        row2.add(dpTu);
        row2.add(Components.label("Đến ngày", UITheme.regular(12), UITheme.MUTED));
        dpDen.setPreferredSize(new Dimension(150, 36));
        row2.add(dpDen);
        row2.add(Box.createHorizontalStrut(6));
        row2.add(advancedBar);
        if (!quanLy) {
            row2.add(Components.hint("Chỉ Quản lý được hủy hóa đơn."));
        }
        wrap.add(row2);
        return wrap;
    }

    // ================================================================ DỮ LIỆU

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        int maDangChon = -1;
        int rowDangChon = table.getSelectedRow();
        if (rowDangChon >= 0 && rowDangChon < data.size()) maDangChon = data.get(rowDangChon).getMaHD();

        List<HoaDon> ds;
        if (advancedBar.hasConditions()) {
            ds = bus.timKiemNangCao(advancedBar.getConditions());
        } else {
            LocalDate tu = dpTu.getDate();
            LocalDate den = dpDen.getDate();
            if (tu != null && den != null && tu.isAfter(den)) {
                lblCount.setText("Khoảng ngày không hợp lệ (Từ ngày sau Đến ngày)");
                return;
            }
            TrangThaiHoaDon tt = null;
            int sel = cboTrangThai.getSelectedIndex();
            if (sel == 1) tt = TrangThaiHoaDon.HOAN_THANH;
            else if (sel == 2) tt = TrangThaiHoaDon.DA_HUY;
            String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            ds = bus.timKiem(tu, den, keyword, tt);
        }

        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (HoaDon h : ds) {
            rows.add(new String[]{
                    h.getMaHienThi(),
                    DateUtil.formatDateTime(h.getNgayLap()),
                    h.getTenKhachHangHienThi(),
                    h.getTenNhanVien() == null ? "" : h.getTenNhanVien(),
                    MoneyUtil.formatNumber(h.getTongTien()),
                    MoneyUtil.formatNumber(h.getSoTienGiam()),
                    MoneyUtil.formatNumber(h.getThanhTien()),
                    h.getPhuongThucTT() == null ? "" : h.getPhuongThucTT().getNhan(),
                    h.getTrangThai() == null ? "" : h.getTrangThai().getNhan()
            });
        }

        dangCapNhatBang = true;
        model.setRows(rows);
        table.clearSelection();
        int chon = -1;
        for (int i = 0; i < ds.size(); i++) {
            if (ds.get(i).getMaHD() == maDangChon) {
                chon = i;
                break;
            }
        }
        if (chon < 0 && !ds.isEmpty()) chon = 0;
        if (chon >= 0) table.setRowSelectionInterval(chon, chon);
        dangCapNhatBang = false;

        lblCount.setText("Tổng: " + ds.size() + " hóa đơn");
        hienThiChiTiet();
    }

    private void onChonHoaDon(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || dangCapNhatBang) return;
        hienThiChiTiet();
    }

    private void hienThiChiTiet() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            lblDetailTitle.setText("Chi tiết hóa đơn");
            lblDetailInfo.setText("Chọn một hóa đơn trong bảng để xem chi tiết.");
            detailModel.setRows(new ArrayList<>());
            lblDetailTotal.setText("");
            if (quanLy) btnHuy.setEnabled(false);
            return;
        }
        HoaDon h = data.get(row);
        if (quanLy) btnHuy.setEnabled(!h.isDaHuy());
        try {
            List<ChiTietHoaDon> ct = bus.layChiTiet(h.getMaHD());
            List<String[]> rows = new ArrayList<>();
            for (ChiTietHoaDon c : ct) {
                rows.add(new String[]{
                        c.getTenSanPham(),
                        c.getDonViTinh() == null ? "" : c.getDonViTinh(),
                        String.valueOf(c.getSoLuong()),
                        MoneyUtil.formatNumber(c.getDonGia()),
                        MoneyUtil.formatNumber(c.getThanhTien())
                });
            }
            detailModel.setRows(rows);
            lblDetailTitle.setText("Chi tiết hóa đơn " + h.getMaHienThi() + (h.isDaHuy() ? "  (Đã hủy)" : ""));
            StringBuilder info = new StringBuilder("<html><body style='width: 1040px'>");
            info.append("<b>Ngày lập:</b> ").append(DateUtil.formatDateTime(h.getNgayLap()));
            info.append(" &nbsp;•&nbsp; <b>Khách hàng:</b> ").append(esc(h.getTenKhachHangHienThi()));
            info.append(" &nbsp;•&nbsp; <b>Nhân viên:</b> ").append(esc(h.getTenNhanVien()));
            info.append(" &nbsp;•&nbsp; <b>Thanh toán:</b> ").append(h.getPhuongThucTT() == null ? "" : esc(h.getPhuongThucTT().getNhan()));
            if (h.getGhiChu() != null && !h.getGhiChu().isBlank()) {
                info.append(" &nbsp;•&nbsp; <b>Ghi chú:</b> ").append(esc(h.getGhiChu()));
            }
            info.append("</body></html>");
            lblDetailInfo.setText(info.toString());
            lblDetailInfo.setToolTipText(info.toString());
            lblDetailTotal.setText("Tổng tiền hàng: " + MoneyUtil.formatVnd(h.getTongTien())
                    + "    |    Giảm giá: " + MoneyUtil.formatVnd(h.getSoTienGiam())
                    + "    |    Thành tiền: " + MoneyUtil.formatVnd(h.getThanhTien()));
        } catch (Exception ex) {
            lblDetailTitle.setText("Chi tiết hóa đơn " + h.getMaHienThi());
            lblDetailInfo.setText("Không tải được chi tiết: " + ex.getMessage());
            detailModel.setRows(new ArrayList<>());
            lblDetailTotal.setText("");
        }
    }

    private HoaDon selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một hóa đơn trong bảng.");
            return null;
        }
        return data.get(row);
    }

    // ================================================================ THAO TÁC

    private void xemIn() {
        HoaDon h = selected();
        if (h == null) return;
        try {
            ReportDocument doc = reportBus.buildHoaDon(h.getMaHD());
            ReportPreviewDialog.open(this, doc, "HoaDon_" + h.getMaHienThi() + ".pdf");
        } catch (Exception ex) {
            Components.showError(this, "Không tạo được báo cáo hóa đơn: " + ex.getMessage());
        }
    }

    private void huyHoaDon() {
        if (!quanLy) {
            Components.showWarning(this, "Chỉ Quản lý mới được hủy hóa đơn.");
            return;
        }
        HoaDon h = selected();
        if (h == null) return;
        if (h.isDaHuy()) {
            Components.showInfo(this, "Hóa đơn " + h.getMaHienThi() + " đã bị hủy trước đó.");
            return;
        }
        if (!ConfirmDialog.nguyHiem(this, "Hủy hóa đơn",
                "Bạn có chắc muốn hủy hóa đơn <b>" + h.getMaHienThi() + "</b> không?<br>"
                        + "Hệ thống sẽ hoàn lại tồn kho cho các sản phẩm trong hóa đơn và trừ điểm tích lũy "
                        + "của khách hàng (nếu có). Hành động này không thể hoàn tác.",
                "Hủy hóa đơn")) return;
        Components.run(this, () -> {
            bus.huyHoaDon(h.getMaHD(), main.getNguoiDung());
            loadData();
            Toast.success(this, "Đã hủy hóa đơn " + h.getMaHienThi());
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách hóa đơn ra Excel",
                "HoaDon_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
