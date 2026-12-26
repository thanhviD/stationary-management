package com.vppmart.ui.dialog;

import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.NhanVien;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.Components.SimpleTableModel;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Hộp thoại lập phiếu nhập hàng: chọn nhà cung cấp, thêm dòng sản phẩm (số lượng, đơn giá nhập), ghi chú. */
public class PhieuNhapFormDialog extends FormDialog {

    private final PhieuNhapBus bus = new PhieuNhapBus();
    private final NhaCungCapBus nccBus = new NhaCungCapBus();
    private final NhanVien nguoiDung;

    private final JComboBox<NhaCungCap> cboNCC = Components.comboBox();
    private final JTextField txtGhiChu = Components.textField("Ghi chú cho phiếu nhập (không bắt buộc)");
    private final SimpleTableModel model = new SimpleTableModel("Mã", "Sản phẩm", "ĐVT", "Số lượng", "Đơn giá nhập", "Thành tiền");
    private final JTable table = Components.makeTable(model);
    private final JLabel lblTong = new JLabel("Tổng tiền nhập: 0 ₫");
    private final List<ChiTietPhieuNhap> lines = new ArrayList<>();
    private int maPhieuMoi = -1;

    /** Mở hộp thoại lập phiếu nhập; trả về mã phiếu vừa tạo hoặc -1 nếu hủy. */
    public static int open(Component parent, NhanVien nguoiDung) {
        PhieuNhapFormDialog dialog = new PhieuNhapFormDialog(parent, nguoiDung);
        return dialog.mo() ? dialog.maPhieuMoi : -1;
    }

    private PhieuNhapFormDialog(Component parent, NhanVien nguoiDung) {
        super(parent, "Lập phiếu nhập hàng", "Nhập hàng từ nhà cung cấp — tồn kho và giá nhập được cập nhật sau khi lưu",
                "Lưu phiếu nhập", "save", 920, 660);
        this.nguoiDung = nguoiDung;
        getBody().setLayout(new BorderLayout(0, 10));

        // ---------------- Thông tin phiếu
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        cboNCC.setPreferredSize(new Dimension(320, 36));
        txtGhiChu.setPreferredSize(new Dimension(420, 36));
        JPanel fields = Components.formRow(
                Components.fieldGroup("Nhà cung cấp *", cboNCC),
                Components.fieldGroup("Ghi chú", txtGhiChu));
        fields.setAlignmentX(LEFT_ALIGNMENT);
        top.add(fields);
        top.add(Box.createVerticalStrut(6));
        JLabel hintNCC = Components.hint("Chỉ hiển thị nhà cung cấp đang hoạt động. Giá nhập mới sẽ thay thế giá nhập cũ của sản phẩm (nếu không vượt quá giá bán).");
        hintNCC.setAlignmentX(LEFT_ALIGNMENT);
        top.add(hintNCC);
        getBody().add(top, BorderLayout.NORTH);

        try {
            cboNCC.removeAllItems();
            for (NhaCungCap n : nccBus.layHoatDong()) cboNCC.addItem(n);
        } catch (Exception ex) {
            Components.showError(this, "Không tải được nhà cung cấp: " + ex.getMessage());
        }
        if (cboNCC.getItemCount() == 0) {
            cboNCC.addItem(new NhaCungCap(0, "— Chưa có nhà cung cấp —"));
        }

        // ---------------- Bảng dòng hàng
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8)).fill(UITheme.CARD).border(UITheme.BORDER).arc(12);
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel lineBar = new JPanel(new BorderLayout());
        lineBar.setOpaque(false);
        JPanel lineButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lineButtons.setOpaque(false);
        JButton btnAdd = Components.primaryButton("Thêm sản phẩm", "plus");
        btnAdd.addActionListener(e -> themDong());
        JButton btnRemove = Components.dangerOutlineButton("Xóa dòng", "trash");
        btnRemove.addActionListener(e -> xoaDong());
        lineButtons.add(btnAdd);
        lineButtons.add(btnRemove);
        lineButtons.add(Components.hint("Nháy đúp vào dòng để xóa nhanh"));
        lineBar.add(lineButtons, BorderLayout.WEST);
        lblTong.setFont(UITheme.bold(13));
        lblTong.setForeground(UITheme.PRIMARY_DARK);
        lineBar.add(lblTong, BorderLayout.EAST);
        card.add(lineBar, BorderLayout.NORTH);

        Components.widths(table, 66, 330, 66, 90, 130, 140);
        Components.alignCenter(table, 0, 2, 3);
        Components.alignRight(table, 4, 5);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) xoaDong();
            }
        });
        card.add(Components.scroll(table), BorderLayout.CENTER);
        getBody().add(card, BorderLayout.CENTER);

        JLabel hint = Components.hint("Sau khi lưu phiếu: tồn kho được cộng thêm; nhân viên lập phiếu là tài khoản đang đăng nhập.");
        getBody().add(hint, BorderLayout.SOUTH);

        capNhatBang();
    }

    private void themDong() {
        ChiTietPhieuNhap ct = ProductPickerDialog.open(this);
        if (ct == null) return;
        ChiTietPhieuNhap daCo = null;
        for (ChiTietPhieuNhap l : lines) {
            if (l.getMaSP() == ct.getMaSP()) {
                daCo = l;
                break;
            }
        }
        if (daCo != null) {
            int soLuongMoi = daCo.getSoLuong() + ct.getSoLuong();
            lines.remove(daCo);
            lines.add(new ChiTietPhieuNhap(ct.getMaSP(), ct.getTenSanPham(), ct.getDonViTinh(), soLuongMoi, ct.getDonGiaNhap()));
        } else {
            lines.add(ct);
        }
        capNhatBang();
    }

    private void xoaDong() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= lines.size()) {
            Components.showWarning(this, "Vui lòng chọn một dòng hàng cần xóa.");
            return;
        }
        lines.remove(row);
        capNhatBang();
    }

    private void capNhatBang() {
        List<String[]> rows = new ArrayList<>();
        BigDecimal tong = BigDecimal.ZERO;
        int tongSoLuong = 0;
        for (ChiTietPhieuNhap ct : lines) {
            BigDecimal thanhTien = ct.getThanhTien();
            if (thanhTien == null) thanhTien = ct.tinhThanhTien();
            tong = tong.add(thanhTien);
            tongSoLuong += ct.getSoLuong();
            rows.add(new String[]{
                    String.format("SP%04d", ct.getMaSP()),
                    ct.getTenSanPham(),
                    ct.getDonViTinh() == null ? "" : ct.getDonViTinh(),
                    String.valueOf(ct.getSoLuong()),
                    MoneyUtil.formatNumber(ct.getDonGiaNhap()),
                    MoneyUtil.formatNumber(thanhTien)
            });
        }
        model.setRows(rows);
        lblTong.setText("Tổng tiền nhập: " + MoneyUtil.formatVnd(tong) + "  (" + lines.size() + " sản phẩm, " + tongSoLuong + " đơn vị)");
    }

    @Override
    protected void onSave() throws Exception {
        if (cboNCC.getSelectedItem() == null) throw new BusinessException("Vui lòng chọn nhà cung cấp.");
        NhaCungCap ncc = (NhaCungCap) cboNCC.getSelectedItem();
        if (ncc.getMaNCC() <= 0) throw new BusinessException("Vui lòng chọn nhà cung cấp hợp lệ.");
        if (lines.isEmpty()) throw new BusinessException("Phiếu nhập phải có ít nhất một dòng sản phẩm.");
        maPhieuMoi = bus.lapPhieuNhap(nguoiDung, ncc, new ArrayList<>(lines), txtGhiChu.getText());
        markSaved();
    }
}
