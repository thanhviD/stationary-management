package com.vppmart.ui.main;

import com.vppmart.bus.KhachHangBus;
import com.vppmart.model.KhachHang;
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
import com.vppmart.ui.dialog.KhachHangFormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;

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

/**
 * Quản lý khách hàng: CRUD + tìm kiếm thường/nâng cao + nhập/xuất Excel.
 * Quản lý được xóa, nhập Excel, tải file mẫu; Nhân viên chỉ được thêm/sửa và xuất Excel.
 */
public class KhachHangPanel extends JPanel implements Refreshable {

    private final MainFrame main;
    private final KhachHangBus bus = new KhachHangBus();
    private final boolean quanLy;
    private final JTextField txtSearch = Components.searchField("Tìm theo tên, điện thoại, email...");
    private final AdvancedSearchBar advancedBar = new AdvancedSearchBar("Tìm kiếm nâng cao khách hàng", SearchFields.KHACH_HANG);
    private final JButton btnEdit = Components.secondaryButton("Sửa", "edit");
    private final JButton btnDelete = Components.dangerOutlineButton("Xóa", "trash");
    private final JButton btnImport = Components.secondaryButton("Nhập Excel", "upload");
    private final JButton btnTemplate = Components.secondaryButton("Tải file mẫu", "download");
    private final JButton btnExcel = Components.secondaryButton("Xuất Excel", "excel");
    private final SimpleTableModel model = new SimpleTableModel(
            "Mã", "Tên khách hàng", "Điện thoại", "Email", "Địa chỉ", "Loại KH", "Điểm", "Trạng thái");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblCount = Components.hint("");
    private final List<KhachHang> data = new ArrayList<>();

    public KhachHangPanel(MainFrame main) {
        this.main = main;
        this.quanLy = main.getNguoiDung().isQuanLy();
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        add(buildToolbar(), BorderLayout.NORTH);

        Components.widths(table, 50, 180, 100, 170, 190, 82, 65, 135);
        Components.alignCenter(table, 0, 5, 6);
        Components.badgeColumn(table, 5);
        Components.badgeColumn(table, 7);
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
        head.add(Components.sectionTitle("Danh sách khách hàng"), BorderLayout.WEST);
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
        JButton btnAdd = Components.primaryButton("Thêm khách hàng", "plus");
        btnAdd.addActionListener(e -> them());
        btnEdit.addActionListener(e -> sua());
        btnDelete.addActionListener(e -> xoa());
        left.add(txtSearch);
        left.add(btnAdd);
        left.add(btnEdit);
        left.add(btnDelete);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        btnImport.addActionListener(e -> nhapExcel());
        btnTemplate.addActionListener(e -> taiFileMau());
        btnExcel.addActionListener(e -> xuatExcel());
        JButton btnRefresh = Components.iconButton("refresh", "Tải lại (F5)", UITheme.TEXT);
        btnRefresh.addActionListener(e -> refreshData());
        if (quanLy) {
            right.add(btnImport);
            right.add(btnTemplate);
        }
        right.add(btnExcel);
        right.add(btnRefresh);
        row1.add(left, BorderLayout.WEST);
        row1.add(right, BorderLayout.EAST);
        wrap.add(row1);
        wrap.add(Box.createVerticalStrut(8));

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.add(advancedBar);
        if (!quanLy) {
            JLabel note = Components.hint("Nhân viên được thêm/sửa khách hàng, không được xóa hoặc nhập Excel.");
            row2.add(note);
        }
        wrap.add(row2);
        return wrap;
    }

    @Override
    public void refreshData() {
        Components.run(this, this::loadData);
    }

    private void loadData() throws Exception {
        List<KhachHang> ds = advancedBar.hasConditions()
                ? bus.timKiemNangCao(advancedBar.getConditions())
                : bus.timKiem(txtSearch.getText() == null ? "" : txtSearch.getText().trim());
        data.clear();
        data.addAll(ds);
        List<String[]> rows = new ArrayList<>();
        for (KhachHang k : ds) {
            rows.add(new String[]{
                    String.valueOf(k.getMaKH()),
                    k.getTenKH(),
                    k.getDienThoai() == null ? "" : k.getDienThoai(),
                    k.getEmail() == null ? "" : k.getEmail(),
                    k.getDiaChi() == null ? "" : k.getDiaChi(),
                    k.getLoaiKH() == null ? "" : k.getLoaiKH().getNhan(),
                    MoneyUtil.formatInteger(k.getDiemTichLuy()),
                    k.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động"
            });
        }
        model.setRows(rows);
        lblCount.setText("Tổng: " + ds.size() + " khách hàng");
    }

    private KhachHang selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            Components.showWarning(this, "Vui lòng chọn một khách hàng trong bảng.");
            return null;
        }
        return data.get(row);
    }

    private void them() {
        if (KhachHangFormDialog.open(this, null)) {
            refreshData();
            Toast.success(this, "Đã thêm khách hàng mới");
        }
    }

    private void sua() {
        KhachHang sel = selected();
        if (sel == null) return;
        if (KhachHangFormDialog.open(this, sel)) {
            refreshData();
            Toast.success(this, "Đã cập nhật khách hàng");
        }
    }

    private void xoa() {
        if (!quanLy) {
            Components.showWarning(this, "Chỉ Quản lý mới có quyền xóa khách hàng.");
            return;
        }
        KhachHang sel = selected();
        if (sel == null) return;
        if (!ConfirmDialog.xoa(this, "Xóa khách hàng",
                "Bạn có chắc muốn xóa khách hàng \"" + sel.getTenKH() + "\" (mã " + sel.getMaKH() + ") không?\n"
                        + "Lưu ý: không thể xóa khách hàng đã có hóa đơn.")) return;
        Components.run(this, () -> {
            bus.xoa(sel.getMaKH());
            loadData();
            Toast.success(this, "Đã xóa khách hàng \"" + sel.getTenKH() + "\"");
        });
    }

    private void nhapExcel() {
        if (!quanLy) {
            Components.showWarning(this, "Chỉ Quản lý mới có quyền nhập Excel khách hàng.");
            return;
        }
        File file = Components.chooseOpenFile(this, "Chọn file Excel khách hàng",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            ImportResult result = bus.nhapExcel(file);
            loadData();
            ImportResultDialog.show(this, "Kết quả nhập khách hàng từ Excel", result);
        });
    }

    private void taiFileMau() {
        File file = Components.chooseSaveFile(this, "Lưu file Excel mẫu nhập khách hàng",
                "MauNhapKhachHang.xlsx", "Excel Workbook (*.xlsx)", "xlsx");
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
        File file = Components.chooseSaveFile(this, "Xuất danh sách khách hàng ra Excel",
                "KhachHang_" + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".xlsx",
                "Excel Workbook (*.xlsx)", "xlsx");
        if (file == null) return;
        Components.run(this, () -> {
            bus.xuatExcel(new ArrayList<>(data), file);
            Toast.success(this, "Đã xuất Excel: " + file.getName());
        });
    }
}
