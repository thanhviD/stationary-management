package com.vppmart.ui.dialog;

import com.vppmart.bus.SanPhamBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.SanPham;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/** Hộp thoại chọn một sản phẩm kèm số lượng và đơn giá nhập để thêm vào phiếu nhập hàng. */
public class ProductPickerDialog extends FormDialog {

    private final SanPhamBus bus = new SanPhamBus();
    private final JTextField txtSearch = Components.searchField("Tìm theo mã hoặc tên sản phẩm...");
    private final SimpleTableModel model = new SimpleTableModel(
            "Mã", "Tên sản phẩm", "Loại", "ĐVT", "Tồn kho", "Giá nhập", "Giá bán");
    private final JTable table = Components.makeTable(model);
    private final JTextField txtSoLuong = Components.plainField("1", 80);
    private final JTextField txtDonGiaNhap = Components.plainField("0", 130);
    private final JLabel lblGoiY = Components.hint("Chọn một sản phẩm trong bảng để nhập số lượng và đơn giá nhập.");
    private final List<SanPham> tatCa = new ArrayList<>();
    private List<SanPham> hienThi = new ArrayList<>();
    private ChiTietPhieuNhap ketQua;

    /** Mở hộp thoại; trả về dòng hàng đã chọn hoặc null nếu người dùng hủy. */
    public static ChiTietPhieuNhap open(Component parent) {
        ProductPickerDialog dialog = new ProductPickerDialog(parent);
        return dialog.mo() ? dialog.ketQua : null;
    }

    private ProductPickerDialog(Component parent) {
        super(parent, "Chọn sản phẩm nhập kho",
                "Tìm và chọn sản phẩm, nhập số lượng và đơn giá nhập",
                "Thêm vào phiếu", "plus", 900, 640);
        getBody().setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(420, 36));
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(txtSearch);
        top.add(searchWrap, BorderLayout.WEST);
        getBody().add(top, BorderLayout.NORTH);

        Components.widths(table, 60, 270, 120, 56, 74, 100, 100);
        Components.alignCenter(table, 0, 3, 4);
        Components.alignRight(table, 5, 6);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            capNhatGoiY();
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    JButton def = getRootPane().getDefaultButton();
                    if (def != null) def.doClick();
                }
            }
        });
        getBody().add(Components.scroll(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new javax.swing.BoxLayout(bottom, javax.swing.BoxLayout.Y_AXIS));
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fields.setOpaque(false);
        txtSoLuong.setPreferredSize(new Dimension(80, 36));
        txtDonGiaNhap.setPreferredSize(new Dimension(130, 36));
        fields.add(Components.fieldGroup("Số lượng *", txtSoLuong));
        fields.add(Components.fieldGroup("Đơn giá nhập (₫) *", txtDonGiaNhap));
        bottom.add(fields);
        bottom.add(javax.swing.Box.createVerticalStrut(6));
        lblGoiY.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblGoiY.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));
        bottom.add(lblGoiY);
        getBody().add(bottom, BorderLayout.SOUTH);

        Components.onSearch(txtSearch, this::locVaHienThi);
        napDuLieu();
    }

    private void napDuLieu() {
        try {
            tatCa.clear();
            tatCa.addAll(bus.timKiem("", null, null, null));
            locVaHienThi();
        } catch (Exception ex) {
            setError("Không tải được danh sách sản phẩm: " + ex.getMessage());
        }
    }

    private void locVaHienThi() {
        String kw = chuanHoa(txtSearch.getText());
        hienThi = new ArrayList<>();
        for (SanPham sp : tatCa) {
            if (kw.isEmpty() || chuanHoa(sp.getTenSP()).contains(kw) || chuanHoa(sp.getMaHienThi()).contains(kw)
                    || chuanHoa(sp.getTenLoai()).contains(kw)) {
                hienThi.add(sp);
            }
        }
        List<String[]> rows = new ArrayList<>();
        for (SanPham sp : hienThi) {
            rows.add(new String[]{
                    sp.getMaHienThi(),
                    sp.getTenSP() + (sp.isTrangThai() ? "" : "  (Ngừng kinh doanh)"),
                    sp.getTenLoai() == null ? "" : sp.getTenLoai(),
                    sp.getDonViTinh() == null ? "" : sp.getDonViTinh(),
                    String.valueOf(sp.getSoLuongTon()),
                    MoneyUtil.formatNumber(sp.getGiaNhap()),
                    MoneyUtil.formatNumber(sp.getGiaBan())
            });
        }
        model.setRows(rows);
        table.clearSelection();
        capNhatGoiY();
    }

    private SanPham selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= hienThi.size()) return null;
        return hienThi.get(row);
    }

    private void capNhatGoiY() {
        SanPham sp = selected();
        if (sp == null) {
            lblGoiY.setText("Chọn một sản phẩm trong bảng để nhập số lượng và đơn giá nhập.");
            return;
        }
        txtDonGiaNhap.setText(MoneyUtil.formatNumber(sp.getGiaNhap()));
        txtSoLuong.setText("1");
        lblGoiY.setText("<html><body style='width: 820px'>Đang chọn: <b>" + esc(sp.getTenSP()) + "</b> — tồn kho hiện tại: <b>"
                + sp.getSoLuongTon() + " " + esc(sp.getDonViTinh()) + "</b>; giá bán hiện tại: <b>"
                + MoneyUtil.formatVnd(sp.getGiaBan()) + "</b>. Sau khi nhập kho, giá nhập mới sẽ được cập nhật vào sản phẩm.</body></html>");
        table.requestFocusInWindow();
        txtSoLuong.requestFocusInWindow();
    }

    @Override
    protected void onSave() throws Exception {
        SanPham sp = selected();
        if (sp == null) throw new BusinessException("Vui lòng chọn một sản phẩm trong bảng.");
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuong.getText() == null ? "" : txtSoLuong.getText().trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("Số lượng nhập phải là số nguyên dương.");
        }
        if (soLuong <= 0) throw new BusinessException("Số lượng nhập phải lớn hơn 0.");
        java.math.BigDecimal donGia = MoneyUtil.parseVnd(txtDonGiaNhap.getText(), "đơn giá nhập");
        if (donGia.signum() <= 0) throw new BusinessException("Đơn giá nhập phải lớn hơn 0.");
        ketQua = new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), soLuong, donGia);
        markSaved();
    }

    private static String chuanHoa(String s) {
        if (s == null) return "";
        String tmp = Normalizer.normalize(s.toLowerCase().trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return tmp.replace('đ', 'd');
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
