package com.vppmart.ui.main;

import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.SanPham;
import com.vppmart.model.dto.ImportResult;
import com.vppmart.model.search.SearchFields;
import com.vppmart.ui.common.AdvancedSearchBar;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.ImportResultDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.dialog.SanPhamFormDialog;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Danh mục sản phẩm: cây lọc bên trái (tất cả, đang/ngừng kinh doanh, sắp hết, theo loại),
 * tìm kiếm thường + nâng cao AND/OR, bảng có ảnh thu nhỏ, CRUD và nhập/xuất Excel.
 * Nhân viên chỉ được xem/tìm kiếm/xuất Excel; Quản lý có toàn quyền.
 */
public class SanPhamPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final SanPhamBus bus = new SanPhamBus();
    private final LoaiSanPhamBus loaiBus = new LoaiSanPhamBus();
    private final boolean quanLy;

    private final JTextField txtSearch = Components.searchField("Tìm theo tên, mô tả, loại hàng...");
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao sản phẩm", SearchFields.SAN_PHAM);
    private final JButton btnEdit = Components.secondaryButton("Sửa", "edit");
    private final JButton btnDelete = Components.dangerOutlineButton("Xóa", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final SimpleTableModel model = new SimpleTableModel(
            "Ảnh", "Mã", "Tên sản phẩm", "Loại", "ĐVT", "Giá nhập", "Giá bán", "Tồn", "Tối thiểu", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<SanPham> data = new ArrayList<>();

    private JTree tree;
    private FilterNode selectedFilter = new FilterNode("Tất cả sản phẩm", "list", null, null, null);
    private boolean suppressTreeEvent = false;

    public SanPhamPanel(MainFrame main) {
        this.main = main;
        this.quanLy = main.getNguoiDung().isQuanLy();
        setLayout(new BorderLayout(12, 0));
        setBackground(UITheme.BG);

        add(buildTreeCard(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);
        right.add(buildToolbar(), BorderLayout.NORTH);
        right.add(buildTableCard(), BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        Components.onSearch(txtSearch, this::refreshData);
        advancedBar.setOnChange(conditions -> refreshData());
    }

    // ================================================================ CÂY LỌC

    private JComponent buildTreeCard() {
        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));
        card.setPreferredSize(new Dimension(240, 0));
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(Components.sectionTitle("Bộ lọc nhanh"));
        head.add(Box.createVerticalStrut(2));
        head.add(Components.hint("Chọn nhóm hàng để lọc danh sách"));
        card.add(head, BorderLayout.NORTH);

        DefaultMutableTreeNode root = new DefaultMutableTreeNode();
        DefaultMutableTreeNode quick = new DefaultMutableTreeNode(new FilterNode("Tất cả sản phẩm", "list", null, null, null));
        root.add(quick);
        root.add(new DefaultMutableTreeNode(new FilterNode("Đang kinh doanh", "check", null, true, null)));
        root.add(new DefaultMutableTreeNode(new FilterNode("Ngừng kinh doanh", "lock", null, false, null)));
        root.add(new DefaultMutableTreeNode(new FilterNode("Sắp hết hàng", "warning", null, null, true)));
        try {
            for (LoaiSanPham l : loaiBus.layTatCa()) {
                String label = l.getTenLoai() + (l.getSoLuongSanPham() > 0 ? "  (" + l.getSoLuongSanPham() + ")" : "");
                root.add(new DefaultMutableTreeNode(new FilterNode(label, "tag", l.getMaLoai(), null, null)));
            }
        } catch (Exception ex) {
            Components.showError(this, "Không tải được loại sản phẩm: " + ex.getMessage());
        }

        tree = new JTree(new DefaultTreeModel(root));
        tree.setRootVisible(false);
        tree.setShowsRootHandles(false);
        tree.setRowHeight(34);
        tree.setBackground(Color.WHITE);
        tree.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        tree.setCellRenderer(new FilterRenderer());
        tree.setToggleClickCount(0);
        tree.expandRow(0);
        for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i);

        tree.addTreeSelectionListener(e -> {
            if (suppressTreeEvent) return;
            Object last = tree.getLastSelectedPathComponent();
            if (!(last instanceof DefaultMutableTreeNode node)) return;
            Object uo = node.getUserObject();
            if (!(uo instanceof FilterNode fn)) return;
            selectedFilter = fn;
            if (advancedBar.hasConditions()) {
                advancedBar.clear();
            } else {
                refreshData();
            }
        });

        suppressTreeEvent = true;
        tree.setSelectionRow(0);
        suppressTreeEvent = false;

        JScrollPane sp = Components.scroll(tree);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ================================================================ THANH CÔNG CỤ

    private JPanel buildToolbar() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton btnAdd = Components.primaryButton("Thêm sản phẩm", "plus");
        btnAdd.addActionListener(e -> them());
        btnEdit.addActionListener(e -> sua());
        btnDelete.addActionListener(e -> xoa());
        left.add(txtSearch);
        if (quanLy) {
            left.add(btnAdd);
            left.add(btnEdit);
            left.add(btnDelete);
        }
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton btnRefresh = Components.iconButton("refresh", "Tải lại (F5)", UITheme.TEXT);
        btnRefresh.addActionListener(e -> refreshData());
        right.add(btnRefresh);
        row1.add(left, BorderLayout.WEST);
        row1.add(right, BorderLayout.EAST);
        wrap.add(row1);
        wrap.add(Box.createVerticalStrut(8));

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.add(advancedBar);
        JButton btnImport = Components.secondaryButton("Nhập Excel", "upload");
        btnImport.addActionListener(e -> nhapExcel());
        JButton btnTemplate = Components.secondaryButton("Tải file mẫu", "download");
        btnTemplate.addActionListener(e -> taiFileMau());
        btnExcel.addActionListener(e -> xuatExcel());
        if (quanLy) {
            row2.add(btnImport);
            row2.add(btnTemplate);
        }
        row2.add(btnExcel);
        if (!quanLy) {
            row2.add(Components.hint("Nhân viên chỉ được xem, tìm kiếm và xuất Excel sản phẩm."));
        }
        wrap.add(row2);
        return wrap;
    }

    private JComponent buildTableCard() {
        Components.widths(table, 42, 58, 190, 104, 48, 78, 70, 46, 78, 98);
        Components.alignRight(table, 5, 6);
        Components.alignCenter(table, 1, 4, 7, 8);
        Components.badgeColumn(table, 9);
        table.getColumnModel().getColumn(0).setCellRenderer(new ProductImageRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && quanLy) sua();
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < data.size()) {
                    SanPham sp = data.get(row);
                    table.setToolTipText("<html><body style='width: 320px'><b>" + esc(sp.getTenSP()) + "</b><br>"
                            + "Nhà cung cấp: " + esc(rong(sp.getTenNhaCungCap(), "Chưa có")) + "<br>"
                            + "Vị trí kho: " + esc(rong(sp.getViTriKho(), "—")) + "<br>"
                            + "Mô tả: " + esc(rong(sp.getMoTa(), "—")) + "</body></html>");
                } else {
                    table.setToolTipText(null);
                }
            }
        });

        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Components.sectionTitle("Danh sách sản phẩm"), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(lblCount);
        head.add(right, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(Components.scroll(table), BorderLayout.CENTER);
        return card;
    }

    // ================================================================ DỮ LIỆU

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        List<SanPham> ds;
        if (advancedBar.hasConditions()) {
            ds = bus.timKiemNangCao(advancedBar.getConditions());
        } else {
            String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
            ds = bus.timKiem(keyword, selectedFilter.maLoai, selectedFilter.dangKinhDoanh, selectedFilter.sapHet);
        }
        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (SanPham sp : ds) {
            rows.add(new String[]{
                    "",
                    sp.getMaHienThi(),
                    sp.getTenSP(),
                    sp.getTenLoai() == null ? "" : sp.getTenLoai(),
                    sp.getDonViTinh() == null ? "" : sp.getDonViTinh(),
                    MoneyUtil.formatNumber(sp.getGiaNhap()),
                    MoneyUtil.formatNumber(sp.getGiaBan()),
                    String.valueOf(sp.getSoLuongTon()),
                    String.valueOf(sp.getMucToiThieu()),
                    trangThai(sp)
            });
        }
        model.setRows(rows);
        lblCount.setText("Tổng: " + ds.size() + " sản phẩm");
    }

    private static String trangThai(SanPham sp) {
        if (!sp.isTrangThai()) return "Ngừng bán";
        if (sp.isHetHang()) return "Hết hàng";
        if (sp.isSapHet()) return "Sắp hết";
        return "Còn hàng";
    }

    private static String rong(String s, String macDinh) {
        return s == null || s.isBlank() ? macDinh : s.trim();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private SanPham selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một sản phẩm trong bảng.");
            return null;
        }
        return data.get(row);
    }

    private void them() {
        if (!quanLy) return;
        if (SanPhamFormDialog.open(this, null)) {
            refreshData();
            Toast.success(this, "Đã thêm sản phẩm mới");
        }
    }

    private void sua() {
        if (!quanLy) return;
        SanPham sel = selected();
        if (sel == null) return;
        if (SanPhamFormDialog.open(this, sel)) {
            refreshData();
            Toast.success(this, "Đã cập nhật sản phẩm");
        }
    }

    private void xoa() {
        if (!quanLy) return;
        SanPham sel = selected();
        if (sel == null) return;
        if (!ConfirmDialog.xoa(this, "Xóa sản phẩm",
                "Bạn có chắc muốn xóa sản phẩm \"" + sel.getTenSP() + "\" (" + sel.getMaHienThi() + ") không?\\n"
                        + "Lưu ý: không thể xóa nếu sản phẩm đã phát sinh hóa đơn hoặc phiếu nhập; hãy chuyển sang Ngừng kinh doanh.")) return;
        Components.run(this, () -> {
            bus.xoaSanPham(sel.getMaSP());
            loadData();
            Toast.success(this, "Đã xóa sản phẩm \"" + sel.getTenSP() + "\"");
        });
    }

    private void nhapExcel() {
        if (!quanLy) return;
        File file = Components.chooseOpenFile(this, "Chọn file Excel sản phẩm",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            ImportResult result = bus.nhapExcel(file);
            loadData();
            ImportResultDialog.show(this, "Kết quả nhập sản phẩm từ Excel", result);
        });
    }

    private void taiFileMau() {
        if (!quanLy) return;
        File file = Components.chooseSaveFile(this, "Lưu file Excel mẫu nhập sản phẩm",
                "MauNhapSanPham.xlsx", "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatFileMau(file);
            Toast.success(this, "Đã tạo file mẫu: " + file.getName());
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách sản phẩm ra Excel",
                "SanPham_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }

    // ================================================================ LỚP PHỤ TRỢ

    /** Nút cây: nhãn + icon + điều kiện lọc tương ứng. */
    private static class FilterNode {
        final String label;
        final String icon;
        final Integer maLoai;
        final Boolean dangKinhDoanh;
        final Boolean sapHet;

        FilterNode(String label, String icon, Integer maLoai, Boolean dangKinhDoanh, Boolean sapHet) {
            this.label = label;
            this.icon = icon;
            this.maLoai = maLoai;
            this.dangKinhDoanh = dangKinhDoanh;
            this.sapHet = sapHet;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class FilterRenderer extends DefaultTreeCellRenderer {
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                                                      boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, false);
            setFont(sel ? UITheme.bold(13) : UITheme.regular(13));
            setBackgroundSelectionColor(UITheme.PRIMARY_LIGHT);
            setTextSelectionColor(UITheme.PRIMARY_DARK);
            setBorderSelectionColor(null);
            setBackgroundNonSelectionColor(Color.WHITE);
            setTextNonSelectionColor(UITheme.TEXT);
            setIconTextGap(8);
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            if (value instanceof DefaultMutableTreeNode node && node.getUserObject() instanceof FilterNode fn) {
                setIcon(Icons.of(fn.icon, 16, sel ? UITheme.PRIMARY : UITheme.MUTED));
            }
            return this;
        }
    }

    /** Hiển thị ảnh sản phẩm 36×36 trong cột đầu tiên. */
    private class ProductImageRenderer extends JLabel implements TableCellRenderer {
        ProductImageRenderer() {
            setHorizontalAlignment(CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? UITheme.SELECTION : (row % 2 == 1 ? UITheme.TABLE_ALT : Color.WHITE));
            if (row >= 0 && row < data.size()) {
                ImageIcon icon = Icons.productImage(data.get(row).getHinhAnh(), 36, 36);
                setIcon(icon != null ? icon : Icons.placeholder(36, 36));
            } else {
                setIcon(null);
            }
            setText("");
            return this;
        }
    }
}
