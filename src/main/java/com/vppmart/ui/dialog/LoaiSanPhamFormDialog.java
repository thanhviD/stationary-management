package com.vppmart.ui.dialog;

import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;

/** Hộp thoại thêm/sửa loại sản phẩm. */
public class LoaiSanPhamFormDialog extends FormDialog {

    private final LoaiSanPhamBus bus = new LoaiSanPhamBus();
    private final LoaiSanPham hienTai;
    private final JTextField txtTen = Components.textField("Ví dụ: Bút viết");
    private final JTextArea txtMoTa = Components.textArea("Mô tả ngắn về nhóm hàng này...", 3);
    private final JCheckBox chkTrangThai = new JCheckBox("Đang sử dụng");

    public static boolean open(Component parent, LoaiSanPham loai) {
        LoaiSanPhamFormDialog dialog = new LoaiSanPhamFormDialog(parent, loai);
        return dialog.mo();
    }

    private LoaiSanPhamFormDialog(Component parent, LoaiSanPham loai) {
        super(parent, loai == null ? "Thêm loại sản phẩm" : "Sửa loại sản phẩm",
                loai == null ? "Tạo nhóm hàng mới để phân loại sản phẩm" : "Cập nhật thông tin loại \"" + loai.getTenLoai() + "\"",
                loai == null ? "Thêm loại" : "Lưu thay đổi", "save", 500, 430);
        this.hienTai = loai;
        getBody().setLayout(new BoxLayout(getBody(), BoxLayout.Y_AXIS));

        txtTen.setPreferredSize(new Dimension(420, 38));
        txtTen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JScrollPane scrollMoTa = Components.textAreaScroll(txtMoTa, 86);

        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(UITheme.regular(13));
        chkTrangThai.setForeground(UITheme.TEXT);
        chkTrangThai.setFocusPainted(false);
        chkTrangThai.setCursor(Components.HAND);
        chkTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (loai != null) {
            txtTen.setText(loai.getTenLoai());
            txtMoTa.setText(loai.getMoTa() == null ? "" : loai.getMoTa());
            chkTrangThai.setSelected(loai.isTrangThai());
        } else {
            chkTrangThai.setSelected(true);
        }

        getBody().add(Components.fieldGroup("Tên loại sản phẩm *", txtTen));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(Components.fieldGroupTall("Mô tả", scrollMoTa, 86));
        getBody().add(Box.createVerticalStrut(12));
        getBody().add(chkTrangThai);
        getBody().add(Box.createVerticalGlue());
    }

    @Override
    protected void onSave() throws Exception {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        if (ten.isEmpty()) throw new BusinessException("Vui lòng nhập tên loại sản phẩm.");
        LoaiSanPham loai = hienTai == null ? new LoaiSanPham() : hienTai;
        loai.setTenLoai(ten);
        loai.setMoTa(txtMoTa.getText() == null ? "" : txtMoTa.getText().trim());
        loai.setTrangThai(chkTrangThai.isSelected());
        if (hienTai == null) {
            bus.them(loai);
        } else {
            bus.capNhat(loai);
        }
        markSaved();
    }
}
