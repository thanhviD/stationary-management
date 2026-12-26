package com.vppmart.ui.dialog;

import com.vppmart.bus.KhachHangBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiKhachHang;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.MoneyUtil;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;

/** Hộp thoại thêm/sửa khách hàng. */
public class KhachHangFormDialog extends FormDialog {

    private final KhachHangBus bus = new KhachHangBus();
    private final KhachHang hienTai;
    private final JTextField txtTen = Components.textField("Ví dụ: Nguyễn Văn An");
    private final JTextField txtDienThoai = Components.textField("09xx xxx xxx");
    private final JTextField txtEmail = Components.textField("email@example.com");
    private final JTextField txtDiaChi = Components.textField("Số nhà, đường, phường, quận, tỉnh/thành");
    private final JComboBox<LoaiKhachHang> cboLoai = Components.comboBox();
    private final JCheckBox chkTrangThai = new JCheckBox("Đang hoạt động");

    public static boolean open(Component parent, KhachHang kh) {
        return new KhachHangFormDialog(parent, kh).mo();
    }

    private KhachHangFormDialog(Component parent, KhachHang kh) {
        super(parent, kh == null ? "Thêm khách hàng" : "Sửa khách hàng",
                kh == null ? "Lưu thông tin khách hàng mới để tích điểm và chăm sóc" : "Cập nhật thông tin \"" + kh.getTenKH() + "\"",
                kh == null ? "Thêm khách hàng" : "Lưu thay đổi", "save", 580, 640);
        this.hienTai = kh;
        getBody().setLayout(new BoxLayout(getBody(), BoxLayout.Y_AXIS));

        cboLoai.setPreferredSize(new java.awt.Dimension(230, 36));
        cboLoai.setMaximumSize(new java.awt.Dimension(230, 36));
        for (LoaiKhachHang l : LoaiKhachHang.values()) cboLoai.addItem(l);

        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(UITheme.regular(13));
        chkTrangThai.setForeground(UITheme.TEXT);
        chkTrangThai.setFocusPainted(false);
        chkTrangThai.setCursor(Components.HAND);
        chkTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (kh != null) {
            txtTen.setText(kh.getTenKH());
            txtDienThoai.setText(kh.getDienThoai() == null ? "" : kh.getDienThoai());
            txtEmail.setText(kh.getEmail() == null ? "" : kh.getEmail());
            txtDiaChi.setText(kh.getDiaChi() == null ? "" : kh.getDiaChi());
            cboLoai.setSelectedItem(kh.getLoaiKH() == null ? LoaiKhachHang.BAN_LE : kh.getLoaiKH());
            chkTrangThai.setSelected(kh.isTrangThai());
        } else {
            cboLoai.setSelectedItem(LoaiKhachHang.BAN_LE);
            chkTrangThai.setSelected(true);
        }

        getBody().add(Components.fieldGroup("Tên khách hàng *", txtTen));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.formRow(
                Components.fieldGroup("Điện thoại", txtDienThoai),
                Components.fieldGroup("Email", txtEmail)));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.fieldGroup("Địa chỉ", txtDiaChi));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.formRow(
                Components.fieldGroup("Loại khách hàng", cboLoai),
                Components.fieldGroup("Trạng thái", chkTrangThai)));

        if (kh != null) {
            getBody().add(Box.createVerticalStrut(12));
            JLabel diem = new JLabel("Điểm tích lũy hiện tại: " + MoneyUtil.formatInteger(kh.getDiemTichLuy())
                    + " điểm  (tự động cộng khi mua hàng, trừ khi hủy hóa đơn)");
            diem.setFont(UITheme.regular(12));
            diem.setForeground(UITheme.MUTED);
            diem.setAlignmentX(Component.LEFT_ALIGNMENT);
            getBody().add(diem);
        }
        getBody().add(Box.createVerticalGlue());
    }

    @Override
    protected void onSave() throws Exception {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        if (ten.isEmpty()) throw new BusinessException("Vui lòng nhập tên khách hàng.");
        KhachHang kh = hienTai == null ? new KhachHang() : hienTai;
        kh.setTenKH(ten);
        kh.setDienThoai(txtDienThoai.getText() == null ? "" : txtDienThoai.getText().trim());
        kh.setEmail(txtEmail.getText() == null ? "" : txtEmail.getText().trim());
        kh.setDiaChi(txtDiaChi.getText() == null ? "" : txtDiaChi.getText().trim());
        kh.setLoaiKH((LoaiKhachHang) cboLoai.getSelectedItem());
        kh.setTrangThai(chkTrangThai.isSelected());
        if (hienTai == null) {
            bus.them(kh);
        } else {
            bus.capNhat(kh);
        }
        markSaved();
    }
}
