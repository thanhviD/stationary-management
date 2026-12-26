package com.vppmart.ui.main;

import com.vppmart.bus.NhanVienBus;
import com.vppmart.model.NhanVien;
import com.vppmart.model.search.SearchFields;
import com.vppmart.ui.common.AdvancedSearchBar;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.ConfirmDialog;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.common.Toast;
import com.vppmart.ui.dialog.NhanVienFormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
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

/** Quản lý nhân viên (chỉ Quản lý): CRUD, tìm kiếm thường/nâng cao, xuất Excel. */
public class NhanVienPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final NhanVienBus bus = new NhanVienBus();
    private final JTextField txtSearch = Components.searchField("Tìm theo họ tên, tài khoản, điện thoại...");
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao nhân viên", SearchFields.NHAN_VIEN);
    private final JButton btnEdit = Components.secondaryButton("Sửa", "edit");
    private final JButton btnDelete = Components.dangerOutlineButton("Xóa", "trash");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final SimpleTableModel model = new SimpleTableModel(
            "Mã", "Họ tên", "Giới tính", "Ngày sinh", "Điện thoại", "Email", "Chức vụ", "Tài khoản", "Vai trò", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<NhanVien> data = new ArrayList<>();

    public NhanVienPanel(MainFrame main) {
        this.main = main;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        add(buildToolbar(), BorderLayout.NORTH);

        Components.widths(table, 42, 155, 62, 86, 96, 160, 115, 90, 82, 108);
        Components.alignCenter(table, 0, 2, 3, 8);
        Components.badgeColumn(table, 8);
        Components.badgeColumn(table, 9);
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
        head.add(Components.sectionTitle("Danh sách nhân viên"), BorderLayout.WEST);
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
        JButton btnAdd = Components.primaryButton("Thêm nhân viên", "plus");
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
        wrap.add(Box.createVerticalStrut(8));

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
        List<NhanVien> ds = advancedBar.hasConditions()
                ? bus.timKiemNangCao(advancedBar.getConditions())
                : bus.timKiem(txtSearch.getText() == null ? "" : txtSearch.getText().trim());
        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (NhanVien n : ds) {
            rows.add(new String[]{
                    String.valueOf(n.getMaNV()),
                    n.getTenNV(),
                    n.getGioiTinh() == null ? "" : n.getGioiTinh(),
                    n.getNgaySinh() == null ? "" : DateUtil.formatDate(n.getNgaySinh()),
                    n.getDienThoai() == null ? "" : n.getDienThoai(),
                    n.getEmail() == null ? "" : n.getEmail(),
                    n.getChucVu() == null ? "" : n.getChucVu(),
                    n.getTenDangNhap(),
                    n.getVaiTro() == null ? "" : n.getVaiTro().getNhan(),
                    n.isTrangThai() ? "Đang làm việc" : "Đã khóa"
            });
        }
        model.setRows(rows);
        lblCount.setText("Tổng: " + ds.size() + " nhân viên");
    }

    private NhanVien selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một nhân viên trong bảng.");
            return null;
        }
        return data.get(row);
    }

    private void them() {
        if (NhanVienFormDialog.open(this, null, main.getNguoiDung())) {
            refreshData();
            Toast.success(this, "Đã thêm nhân viên mới");
        }
    }

    private void sua() {
        NhanVien sel = selected();
        if (sel == null) return;
        if (NhanVienFormDialog.open(this, sel, main.getNguoiDung())) {
            refreshData();
            Toast.success(this, "Đã cập nhật nhân viên");
        }
    }

    private void xoa() {
        NhanVien sel = selected();
        if (sel == null) return;
        if (!ConfirmDialog.nguyHiem(this, "Xóa nhân viên",
                "Bạn có chắc muốn xóa nhân viên \"" + sel.getTenNV() + "\" (tài khoản " + sel.getTenDangNhap() + ") không?\\n"
                        + "Lưu ý: không thể xóa nếu nhân viên đã lập hóa đơn / phiếu nhập; hãy khóa tài khoản thay thế.",
                "Xóa nhân viên")) return;
        Components.run(this, () -> {
            bus.xoa(sel.getMaNV(), main.getNguoiDung());
            loadData();
            Toast.success(this, "Đã xóa nhân viên \"" + sel.getTenNV() + "\"");
        });
    }

    private void xuatExcel() {
        if (data.isEmpty()) {
            Components.showWarning(this, "Không có dữ liệu để xuất Excel.");
            return;
        }
        File file = Components.chooseSaveFile(this, "Xuất danh sách nhân viên ra Excel",
                "NhanVien_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }
}
