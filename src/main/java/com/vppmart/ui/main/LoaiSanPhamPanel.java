package com.vppmart.ui.main;

import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.dialog.LoaiSanPhamFormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Quản lý loại sản phẩm (chỉ Quản lý): thêm / sửa / xóa / tìm kiếm / xuất Excel. */
public class LoaiSanPhamPanel extends JPanel implements Refreshable {

    private final LoaiSanPhamBus bus = new LoaiSanPhamBus();
    private final JTextField txtSearch = Components.searchField("Tìm theo tên hoặc mô tả...");
    private final JButton btnEdit = Components.secondaryButton("Sửa", "edit");
    private final JButton btnDelete = Components.dangerOutlineButton("Xóa", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final SimpleTableModel model = new SimpleTableModel("Mã", "Tên loại", "Mô tả", "Số sản phẩm", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<LoaiSanPham> data = new ArrayList<>();

    public LoaiSanPhamPanel(MainFrame main) {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);

        // Thanh công cụ
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton btnAdd = Components.primaryButton("Thêm loại", "plus");
        btnAdd.addActionListener(e -> them());
        btnEdit.addActionListener(e -> sua());
        btnDelete.addActionListener(e -> xoa());
        left.add(txtSearch);
        left.add(btnAdd);
        left.add(btnEdit);
        left.add(btnDelete);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        btnExcel.addActionListener(e -> xuatExcel());
        JButton btnRefresh = Components.iconButton("refresh", "Tải lại (F5)", UITheme.TEXT);
        btnRefresh.addActionListener(e -> refreshData());
        right.add(btnExcel);
        right.add(btnRefresh);
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Bảng
        Components.widths(table, 60, 210, 340, 100, 140);
        Components.alignCenter(table, 0, 3);
        Components.badgeColumn(table, 4);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                // có thể bật/tắt nút theo lựa chọn nếu cần
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) sua();
            }
        });

        RoundedPanel card = RoundedPanel.card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Components.sectionTitle("Danh sách loại sản phẩm"), BorderLayout.WEST);
        head.add(lblCount, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        JScrollPane scroll = Components.scroll(table);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        Components.onSearch(txtSearch, this::refreshData);
    }

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        List<LoaiSanPham> ds = bus.timKiem(txtSearch.getText() == null ? "" : txtSearch.getText().trim());
        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (LoaiSanPham l : ds) {
            rows.add(new String[]{
                    String.valueOf(l.getMaLoai()),
                    l.getTenLoai(),
                    l.getMoTa() == null ? "" : l.getMoTa(),
                    String.valueOf(l.getSoLuongSanPham()),
                    l.isTrangThai() ? "Đang sử dụng" : "Ngừng sử dụng"
            });
        }
        model.setRows(rows);
        lblCount.setText("Tổng: " + ds.size() + " loại sản phẩm");
    }

    private LoaiSanPham selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một loại sản phẩm trong bảng.");
            return null;
        }
        return data.get(row);
    }

    private void them() {
        if (LoaiSanPhamFormDialog.open(this, null)) {
            refreshData();
            Toast.success(this, "Đã thêm loại sản phẩm mới");
        }
    }

    private void sua() {
        LoaiSanPham sel = selected();
        if (sel == null) return;
        if (LoaiSanPhamFormDialog.open(this, sel)) {
            refreshData();
            Toast.success(this, "Đã cập nhật loại sản phẩm");
        }
    }

    private void xoa() {
        LoaiSanPham sel = selected();
        if (sel == null) return;
        if (!ConfirmDialog.xoa(this, "Xóa loại sản phẩm",
                "Bạn có chắc muốn xóa loại \"" + sel.getTenLoai() + "\" (mã " + sel.getMaLoai() + ") không?\n"
                        + "Lưu ý: không thể xóa nếu đang có sản phẩm thuộc loại này.")) return;
        Components.run(this, () -> {
            bus.xoa(sel.getMaLoai());
            loadData();
            Toast.success(this, "Đã xóa loại sản phẩm \"" + sel.getTenLoai() + "\"");
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách loại sản phẩm ra Excel",
                "LoaiSanPham_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }
}
