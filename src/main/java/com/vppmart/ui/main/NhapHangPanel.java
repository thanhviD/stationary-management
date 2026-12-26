package com.vppmart.ui.main;

import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.bus.ReportBus;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.TrangThaiPhieuNhap;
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
import com.vppmart.ui.dialog.PhieuNhapFormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý nhập hàng: danh sách phiếu nhập (lọc ngày/trạng thái/từ khóa + tìm kiếm nâng cao AND/OR),
 * khung chi tiết, lập phiếu nhập mới, xem trước/in phiếu, hủy phiếu (Quản lý) và xuất Excel.
 */
public class NhapHangPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final PhieuNhapBus bus = new PhieuNhapBus();
    private final ReportBus reportBus = new ReportBus();
    private final boolean quanLy;

    private final JTextField txtSearch = Components.searchField("Tìm theo mã phiếu, nhà cung cấp, nhân viên...");
    private final JComboBox<String> cboTrangThai = Components.comboBox();
    private final DatePickerField dpTu = new DatePickerField(true);
    private final DatePickerField dpDen = new DatePickerField(true);
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao phiếu nhập", SearchFields.PHIEU_NHAP);
    private final JButton btnXemIn = Components.secondaryButton("Xem & in", "print");
    private final JButton btnHuy = Components.dangerOutlineButton("Hủy phiếu", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");

    private final SimpleTableModel model = new SimpleTableModel(
            "Mã PN", "Ngày nhập", "Nhà cung cấp", "Nhân viên", "Tổng tiền nhập", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<PhieuNhap> data = new ArrayList<>();

    private final SimpleTableModel detailModel = new SimpleTableModel("Sản phẩm", "ĐVT", "SL", "Đơn giá nhập", "Thành tiền");
    private final JTable detailTable = Components.makeTable(detailModel);
    private final JLabel lblDetailTitle = Components.sectionTitle("Chi tiết phiếu nhập");
    private final JLabel lblDetailInfo = Components.hint("Chọn một phiếu nhập trong bảng để xem chi tiết.");
    private final JLabel lblDetailTotal = new JLabel("");
    private boolean dangCapNhatBang = false;

    public NhapHangPanel(MainFrame main) {
        this.main = main;
        this.quanLy = main.getNguoiDung().isQuanLy();
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);

        add(buildToolbar(), BorderLayout.NORTH);

        RoundedPanel tableCard = RoundedPanel.card(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Components.sectionTitle("Danh sách phiếu nhập"), BorderLayout.WEST);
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

        Components.widths(table, 88, 128, 230, 170, 125, 105);
        Components.alignCenter(table, 0);
        Components.alignRight(table, 4);
        Components.badgeColumn(table, 5);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this::onChonPhieu);

        detailTable.setRowHeight(30);
        Components.widths(detailTable, 420, 70, 60, 130, 140);
        Components.alignCenter(detailTable, 1, 2);
        Components.alignRight(detailTable, 3, 4);

        Components.onSearch(txtSearch, this::refreshData);
        cboTrangThai.addActionListener(e -> refreshData());
        dpTu.getPicker().addDateChangeListener(e -> refreshData());
        dpDen.getPicker().addDateChangeListener(e -> refreshData());
        advancedBar.setOnChange(conditions -> refreshData());
        btnXemIn.addActionListener(e -> xemIn());
        btnHuy.addActionListener(e -> huyPhieu());
        btnExcel.addActionListener(e -> xuatExcel());
    }

    private JPanel buildToolbar() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(txtSearch);
        cboTrangThai.addItem("Tất cả trạng thái");
        cboTrangThai.addItem(TrangThaiPhieuNhap.DA_NHAP.getNhan());
        cboTrangThai.addItem(TrangThaiPhieuNhap.DA_HUY.getNhan());
        cboTrangThai.setPreferredSize(new Dimension(160, 36));
        left.add(cboTrangThai);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton btnLap = Components.primaryButton("Lập phiếu nhập", "plus");
        btnLap.addActionListener(e -> lapPhieu());
        btnHuy.setEnabled(false);
        right.add(btnLap);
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
            row2.add(Components.hint("Nhân viên được lập phiếu nhập; chỉ Quản lý được hủy phiếu."));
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
        if (rowDangChon >= 0 && rowDangChon < data.size()) maDangChon = data.get(rowDangChon).getMaPN();

        List<PhieuNhap> ds;
        if (advancedBar.hasConditions()) {
            ds = bus.timKiemNangCao(advancedBar.getConditions());
        } else {
            LocalDate tu = dpTu.getDate();
            LocalDate den = dpDen.getDate();
            if (tu != null && den != null && tu.isAfter(den)) {
                lblCount.setText("Khoảng ngày không hợp lệ (Từ ngày sau Đến ngày)");
                return;
            }
            TrangThaiPhieuNhap tt = null;
            int sel = cboTrangThai.getSelectedIndex();
            if (sel == 1) tt = TrangThaiPhieuNhap.DA_NHAP;
            else if (sel == 2) tt = TrangThaiPhieuNhap.DA_HUY;
            String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            ds = bus.timKiem(tu, den, keyword, tt);
        }

        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (PhieuNhap p : ds) {
            rows.add(new String[]{
                    p.getMaHienThi(),
                    DateUtil.formatDateTime(p.getNgayNhap()),
                    p.getTenNhaCungCap() == null ? "" : p.getTenNhaCungCap(),
                    p.getTenNhanVien() == null ? "" : p.getTenNhanVien(),
                    MoneyUtil.formatNumber(p.getTongTien()),
                    p.getTrangThai() == null ? "" : p.getTrangThai().getNhan()
            });
        }

        dangCapNhatBang = true;
        model.setRows(rows);
        table.clearSelection();
        int chon = -1;
        for (int i = 0; i < ds.size(); i++) {
            if (ds.get(i).getMaPN() == maDangChon) {
                chon = i;
                break;
            }
        }
        if (chon < 0 && !ds.isEmpty()) chon = 0;
        if (chon >= 0) table.setRowSelectionInterval(chon, chon);
        dangCapNhatBang = false;

        lblCount.setText("Tổng: " + ds.size() + " phiếu nhập");
        hienThiChiTiet();
    }

    private void onChonPhieu(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || dangCapNhatBang) return;
        hienThiChiTiet();
    }

    private void hienThiChiTiet() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            lblDetailTitle.setText("Chi tiết phiếu nhập");
            lblDetailInfo.setText("Chọn một phiếu nhập trong bảng để xem chi tiết.");
            detailModel.setRows(new ArrayList<>());
            lblDetailTotal.setText("");
            if (quanLy) btnHuy.setEnabled(false);
            return;
        }
        PhieuNhap p = data.get(row);
        if (quanLy) btnHuy.setEnabled(!p.isDaHuy());
        try {
            List<ChiTietPhieuNhap> ct = bus.layChiTiet(p.getMaPN());
            List<String[]> rows = new ArrayList<>();
            for (ChiTietPhieuNhap c : ct) {
                rows.add(new String[]{
                        c.getTenSanPham(),
                        c.getDonViTinh() == null ? "" : c.getDonViTinh(),
                        String.valueOf(c.getSoLuong()),
                        MoneyUtil.formatNumber(c.getDonGiaNhap()),
                        MoneyUtil.formatNumber(c.getThanhTien())
                });
            }
            detailModel.setRows(rows);
            lblDetailTitle.setText("Chi tiết phiếu nhập " + p.getMaHienThi() + (p.isDaHuy() ? "  (Đã hủy)" : ""));
            StringBuilder info = new StringBuilder("<html><body style='width: 1040px'>");
            info.append("<b>Ngày nhập:</b> ").append(DateUtil.formatDateTime(p.getNgayNhap()));
            info.append(" &nbsp;•&nbsp; <b>Nhà cung cấp:</b> ").append(esc(p.getTenNhaCungCap()));
            info.append(" &nbsp;•&nbsp; <b>Nhân viên:</b> ").append(esc(p.getTenNhanVien()));
            if (p.getGhiChu() != null && !p.getGhiChu().isBlank()) {
                info.append(" &nbsp;•&nbsp; <b>Ghi chú:</b> ").append(esc(p.getGhiChu()));
            }
            info.append("</body></html>");
            lblDetailInfo.setText(info.toString());
            lblDetailInfo.setToolTipText(info.toString());
            lblDetailTotal.setText("Tổng tiền nhập: " + MoneyUtil.formatVnd(p.getTongTien()));
        } catch (Exception ex) {
            lblDetailTitle.setText("Chi tiết phiếu nhập " + p.getMaHienThi());
            lblDetailInfo.setText("Không tải được chi tiết: " + ex.getMessage());
            detailModel.setRows(new ArrayList<>());
            lblDetailTotal.setText("");
        }
    }

    private PhieuNhap selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một phiếu nhập trong bảng.");
            return null;
        }
        return data.get(row);
    }

    // ================================================================ THAO TÁC

    private void lapPhieu() {
        int maPN = PhieuNhapFormDialog.open(this, main.getNguoiDung());
        if (maPN <= 0) return;
        refreshData();
        String hienThi = String.format("PN%06d", maPN);
        boolean inAn = ConfirmDialog.show(this, "Lập phiếu nhập thành công",
                "Đã lập phiếu nhập <b>" + hienThi + "</b> thành công!<br>"
                        + "Tồn kho và giá nhập của các sản phẩm đã được cập nhật.<br>"
                        + "Bạn có muốn xem trước và in phiếu nhập ngay không?",
                "Xem & in phiếu", "Đóng", false, "check");
        if (inAn) {
            try {
                ReportDocument doc = reportBus.buildPhieuNhap(maPN);
                ReportPreviewDialog.open(this, doc, "PhieuNhap_" + hienThi + ".pdf");
            } catch (Exception ex) {
                Components.showError(this, "Không tạo được báo cáo phiếu nhập: " + ex.getMessage());
            }
        } else {
            Toast.success(this, "Đã lập phiếu nhập " + hienThi + " thành công");
        }
    }

    private void xemIn() {
        PhieuNhap p = selected();
        if (p == null) return;
        try {
            ReportDocument doc = reportBus.buildPhieuNhap(p.getMaPN());
            ReportPreviewDialog.open(this, doc, "PhieuNhap_" + p.getMaHienThi() + ".pdf");
        } catch (Exception ex) {
            Components.showError(this, "Không tạo được báo cáo phiếu nhập: " + ex.getMessage());
        }
    }

    private void huyPhieu() {
        if (!quanLy) {
            Components.showWarning(this, "Chỉ Quản lý mới được hủy phiếu nhập.");
            return;
        }
        PhieuNhap p = selected();
        if (p == null) return;
        if (p.isDaHuy()) {
            Components.showInfo(this, "Phiếu nhập " + p.getMaHienThi() + " đã bị hủy trước đó.");
            return;
        }
        if (!ConfirmDialog.nguyHiem(this, "Hủy phiếu nhập",
                "Bạn có chắc muốn hủy phiếu nhập <b>" + p.getMaHienThi() + "</b> không?<br>"
                        + "Hệ thống sẽ trừ lại tồn kho các sản phẩm trong phiếu. Chỉ hủy được khi tồn kho hiện tại đủ để trừ. "
                        + "Hành động này không thể hoàn tác.",
                "Hủy phiếu")) return;
        Components.run(this, () -> {
            bus.huyPhieuNhap(p.getMaPN(), main.getNguoiDung());
            loadData();
            Toast.success(this, "Đã hủy phiếu nhập " + p.getMaHienThi());
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách phiếu nhập ra Excel",
                "PhieuNhap_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".xlsx",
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
