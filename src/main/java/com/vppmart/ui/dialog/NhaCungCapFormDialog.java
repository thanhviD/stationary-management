package com.vppmart.ui.dialog;

import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.NhaCungCap;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JTextField;
import java.awt.Component;

/** Hộp thoại thêm/sửa nhà cung cấp. */
public class NhaCungCapFormDialog extends FormDialog {

    private final NhaCungCapBus bus = new NhaCungCapBus();
    private final NhaCungCap hienTai;
    private final JTextField txtTen = Components.textField("Ví dụ: Công ty CP Văn phòng phẩm Hồng Hà");
    private final JTextField txtNguoiLienHe = Components.textField("Họ tên người liên hệ");
    private final JTextField txtDienThoai = Components.textField("09xx xxx xxx");
    private final JTextField txtEmail = Components.textField("email@congty.vn");
    private final JTextField txtDiaChi = Components.textField("Số nhà, đường, phường, quận, tỉnh/thành");
    private final JCheckBox chkTrangThai = new JCheckBox("Đang hợp tác");

    public static boolean open(Component parent, NhaCungCap ncc) {
        return new NhaCungCapFormDialog(parent, ncc).mo();
    }

    private NhaCungCapFormDialog(Component parent, NhaCungCap ncc) {
        super(parent, ncc == null ? "Thêm nhà cung cấp" : "Sửa nhà cung cấp",
                ncc == null ? "Thêm đối tác cung cấp hàng cho cửa hàng" : "Cập nhật thông tin \"" + ncc.getTenNCC() + "\"",
                ncc == null ? "Thêm nhà cung cấp" : "Lưu thay đổi", "save", 580, 610);
        this.hienTai = ncc;
        getBody().setLayout(new BoxLayout(getBody(), BoxLayout.Y_AXIS));

        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(UITheme.regular(13));
        chkTrangThai.setForeground(UITheme.TEXT);
        chkTrangThai.setFocusPainted(false);
        chkTrangThai.setCursor(Components.HAND);
        chkTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (ncc != null) {
            txtTen.setText(ncc.getTenNCC());
            txtNguoiLienHe.setText(ncc.getNguoiLienHe() == null ? "" : ncc.getNguoiLienHe());
            txtDienThoai.setText(ncc.getDienThoai() == null ? "" : ncc.getDienThoai());
            txtEmail.setText(ncc.getEmail() == null ? "" : ncc.getEmail());
            txtDiaChi.setText(ncc.getDiaChi() == null ? "" : ncc.getDiaChi());
            chkTrangThai.setSelected(ncc.isTrangThai());
        } else {
            chkTrangThai.setSelected(true);
        }

        getBody().add(Components.fieldGroup("Tên nhà cung cấp *", txtTen));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.formRow(
                Components.fieldGroup("Người liên hệ", txtNguoiLienHe),
                Components.fieldGroup("Điện thoại", txtDienThoai)));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.fieldGroup("Email", txtEmail));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.fieldGroup("Địa chỉ", txtDiaChi));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(chkTrangThai);
        getBody().add(Box.createVerticalGlue());
    }

    @Override
    protected void onSave() throws Exception {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        if (ten.isEmpty()) throw new BusinessException("Vui lòng nhập tên nhà cung cấp.");
        NhaCungCap ncc = hienTai == null ? new NhaCungCap() : hienTai;
        ncc.setTenNCC(ten);
        ncc.setNguoiLienHe(txtNguoiLienHe.getText() == null ? "" : txtNguoiLienHe.getText().trim());
        ncc.setDienThoai(txtDienThoai.getText() == null ? "" : txtDienThoai.getText().trim());
        ncc.setEmail(txtEmail.getText() == null ? "" : txtEmail.getText().trim());
        ncc.setDiaChi(txtDiaChi.getText() == null ? "" : txtDiaChi.getText().trim());
        ncc.setTrangThai(chkTrangThai.isSelected());
        if (hienTai == null) {
            bus.them(ncc);
        } else {
            bus.capNhat(ncc);
        }
        markSaved();
    }
}
