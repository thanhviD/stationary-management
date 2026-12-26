package com.vppmart.ui.main;

import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.search.SearchFields;
import com.vppmart.ui.common.AdvancedSearchBar;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.dialog.NhaCungCapFormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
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

/** Quản lý nhà cung cấp (chỉ Quản lý): CRUD, tìm kiếm thường + nâng cao AND/OR, xuất Excel. */
public class NhaCungCapPanel extends JPanel implements Refreshable {

    private final NhaCungCapBus bus = new NhaCungCapBus();
    private final JTextField txtSearch = Components.searchField("Tìm theo tên, người liên hệ, điện thoại...");
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao nhà cung cấp", SearchFields.NHA_CUNG_CAP);
    private final JButton btnEdit = Components.secondaryButton("Sửa", "edit");
    private final JButton btnDelete = Components.dangerOutlineButton("Xóa", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final SimpleTableModel model = new SimpleTableModel(
            "Mã", "Tên nhà cung cấp", "Người liên hệ", "Điện thoại", "Email", "Địa chỉ", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<NhaCungCap> data = new ArrayList<>();

    public NhaCungCapPanel(MainFrame main) {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        add(buildToolbar(), BorderLayout.NORTH);

        Components.widths(table, 50, 190, 125, 95, 170, 200, 105);
        Components.alignCenter(table, 0);
        Components.badgeColumn(table, 6);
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
        head.add(Components.sectionTitle("Danh sách nhà cung cấp"), BorderLayout.WEST);
        head.add(lblCount, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(Components.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        Components.onSearch(txtSearch, this::refreshData);
        advancedBar.setOnChange(conditions -> refreshData());
    }

    private JPanel buildToolbar() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton btnAdd = Components.primaryButton("Thêm nhà cung cấp", "plus");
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
        row1.add(left, BorderLayout.WEST);
        row1.add(right, BorderLayout.EAST);
        wrap.add(row1);
        wrap.add(javax.swing.Box.createVerticalStrut(8));

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.add(advancedBar);
        wrap.add(row2);
        return wrap;
    }

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        List<NhaCungCap> ds = advancedBar.hasConditions()
                ? bus.timKiemNangCao(advancedBar.getConditions())
                : bus.timKiem(txtSearch.getText() == null ? "" : txtSearch.getText().trim());
        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (NhaCungCap n : ds) {
            rows.add(new String[]{
                    String.valueOf(n.getMaNCC()),
                    n.getTenNCC(),
                    n.getNguoiLienHe() == null ? "" : n.getNguoiLienHe(),
                    n.getDienThoai() == null ? "" : n.getDienThoai(),
                    n.getEmail() == null ? "" : n.getEmail(),
                    n.getDiaChi() == null ? "" : n.getDiaChi(),
                    n.isTrangThai() ? "Đang hợp tác" : "Ngừng hợp tác"
            });
        }
        model.setRows(rows);
        lblCount.setText("Tổng: " + ds.size() + " nhà cung cấp");
    }

    private NhaCungCap selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một nhà cung cấp trong bảng.");
            return null;
        }
        return data.get(row);
    }

    private void them() {
        if (NhaCungCapFormDialog.open(this, null)) {
            refreshData();
            Toast.success(this, "Đã thêm nhà cung cấp mới");
        }
    }

    private void sua() {
        NhaCungCap sel = selected();
        if (sel == null) return;
        if (NhaCungCapFormDialog.open(this, sel)) {
            refreshData();
            Toast.success(this, "Đã cập nhật nhà cung cấp");
        }
    }

    private void xoa() {
        NhaCungCap sel = selected();
        if (sel == null) return;
        if (!ConfirmDialog.xoa(this, "Xóa nhà cung cấp",
                "Bạn có chắc muốn xóa nhà cung cấp \"" + sel.getTenNCC() + "\" (mã " + sel.getMaNCC() + ") không?\n"
                        + "Lưu ý: không thể xóa nếu nhà cung cấp đang được sản phẩm hoặc phiếu nhập tham chiếu.")) return;
        Components.run(this, () -> {
            bus.xoa(sel.getMaNCC());
            loadData();
            Toast.success(this, "Đã xóa nhà cung cấp \"" + sel.getTenNCC() + "\"");
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách nhà cung cấp ra Excel",
                "NhaCungCap_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }
}
