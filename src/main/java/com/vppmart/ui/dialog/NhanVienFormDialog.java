package com.vppmart.ui.dialog;

import com.vppmart.bus.NhanVienBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.NhanVien;
import com.vppmart.model.VaiTro;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.DatePickerField;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;

/** Hộp thoại thêm/sửa nhân viên (dùng cho Quản lý). */
public class NhanVienFormDialog extends FormDialog {

    private final NhanVienBus bus = new NhanVienBus();
    private final NhanVien hienTai;
    private final NhanVien nguoiThucHien;

    private final JTextField txtTen = Components.textField("Ví dụ: Nguyễn Văn An");
    private final JComboBox<String> cboGioiTinh = Components.comboBox();
    private final DatePickerField dpNgaySinh = new DatePickerField(true);
    private final JTextField txtDienThoai = Components.textField("09xx xxx xxx");
    private final JTextField txtEmail = Components.textField("email@vppmart.vn");
    private final JTextField txtDiaChi = Components.textField("Số nhà, đường, phường, quận, tỉnh/thành");
    private final JTextField txtChucVu = Components.textField("Ví dụ: Nhân viên bán hàng");
    private final DatePickerField dpNgayVaoLam = new DatePickerField(true);
    private final JTextField txtTenDangNhap = Components.textField("Ví dụ: nv06 (không dấu, không khoảng trắng)");
    private final JComboBox<VaiTro> cboVaiTro = Components.comboBox();
    private final JPasswordField txtMatKhau = Components.passwordField("Tối thiểu 6 ký tự");
    private final JCheckBox chkTrangThai = new JCheckBox("Đang làm việc");

    public static boolean open(Component parent, NhanVien nv, NhanVien nguoiThucHien) {
        return new NhanVienFormDialog(parent, nv, nguoiThucHien).mo();
    }

    private NhanVienFormDialog(Component parent, NhanVien nv, NhanVien nguoiThucHien) {
        super(parent, nv == null ? "Thêm nhân viên" : "Sửa nhân viên",
                nv == null ? "Tạo tài khoản nhân viên mới" : "Cập nhật thông tin \"" + nv.getTenNV() + "\" (" + nv.getTenDangNhap() + ")",
                nv == null ? "Thêm nhân viên" : "Lưu thay đổi", "save", 780, 700);
        this.hienTai = nv;
        this.nguoiThucHien = nguoiThucHien;
        getBody().setLayout(new BoxLayout(getBody(), BoxLayout.Y_AXIS));

        cboGioiTinh.addItem("Nam");
        cboGioiTinh.addItem("Nữ");
        cboGioiTinh.addItem("Khác");
        cboGioiTinh.setPreferredSize(new Dimension(220, 36));
        cboGioiTinh.setMaximumSize(new Dimension(220, 36));

        for (VaiTro v : VaiTro.values()) cboVaiTro.addItem(v);
        cboVaiTro.setPreferredSize(new Dimension(220, 36));
        cboVaiTro.setMaximumSize(new Dimension(220, 36));

        for (DatePickerField dp : new DatePickerField[]{dpNgaySinh, dpNgayVaoLam}) {
            dp.setPreferredSize(new Dimension(220, 36));
            dp.setMaximumSize(new Dimension(220, 36));
        }

        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(UITheme.regular(13));
        chkTrangThai.setForeground(UITheme.TEXT);
        chkTrangThai.setFocusPainted(false);
        chkTrangThai.setCursor(Components.HAND);
        chkTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (nv != null) {
            txtTen.setText(nv.getTenNV());
            cboGioiTinh.setSelectedItem(nv.getGioiTinh() == null || nv.getGioiTinh().isBlank() ? "Nam" : nv.getGioiTinh());
            dpNgaySinh.setDate(nv.getNgaySinh());
            txtDienThoai.setText(nv.getDienThoai() == null ? "" : nv.getDienThoai());
            txtEmail.setText(nv.getEmail() == null ? "" : nv.getEmail());
            txtDiaChi.setText(nv.getDiaChi() == null ? "" : nv.getDiaChi());
            txtChucVu.setText(nv.getChucVu() == null ? "" : nv.getChucVu());
            dpNgayVaoLam.setDate(nv.getNgayVaoLam());
            txtTenDangNhap.setText(nv.getTenDangNhap());
            cboVaiTro.setSelectedItem(nv.getVaiTro() == null ? VaiTro.NHAN_VIEN : nv.getVaiTro());
            chkTrangThai.setSelected(nv.isTrangThai());
            txtMatKhau.putClientProperty("JTextField.placeholderText", "Để trống nếu không đổi mật khẩu");
        } else {
            cboGioiTinh.setSelectedItem("Nam");
            txtChucVu.setText("Nhân viên bán hàng");
            dpNgayVaoLam.setDate(LocalDate.now());
            cboVaiTro.setSelectedItem(VaiTro.NHAN_VIEN);
            chkTrangThai.setSelected(true);
        }

        getBody().add(Components.fieldGroup("Họ và tên *", txtTen));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.formRow(
                Components.fieldGroup("Giới tính", cboGioiTinh),
                Components.fieldGroup("Ngày sinh", dpNgaySinh)));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.formRow(
                Components.fieldGroup("Điện thoại", txtDienThoai),
                Components.fieldGroup("Email", txtEmail)));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.fieldGroup("Địa chỉ", txtDiaChi));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.formRow(
                Components.fieldGroup("Chức vụ", txtChucVu),
                Components.fieldGroup("Ngày vào làm", dpNgayVaoLam)));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.formRow(
                Components.fieldGroup("Tên đăng nhập *", txtTenDangNhap),
                Components.fieldGroup("Vai trò", cboVaiTro)));
        getBody().add(Box.createVerticalStrut(10));
        getBody().add(Components.formRow(
                Components.fieldGroup("Mật khẩu " + (nv == null ? "*" : "mới"), txtMatKhau),
                Components.fieldGroup("Trạng thái", chkTrangThai)));
        getBody().add(Box.createVerticalStrut(8));
        getBody().add(Components.hint("Ghi chú: Quản lý không thể tự hạ quyền, tự khóa hoặc tự xóa chính mình; "
                + "hệ thống luôn giữ ít nhất một Quản lý đang làm việc."));
        getBody().add(Box.createVerticalGlue());
    }

    @Override
    protected void onSave() throws Exception {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        if (ten.isEmpty()) throw new BusinessException("Vui lòng nhập họ và tên nhân viên.");
        String tenDangNhap = txtTenDangNhap.getText() == null ? "" : txtTenDangNhap.getText().trim();
        if (tenDangNhap.isEmpty()) throw new BusinessException("Vui lòng nhập tên đăng nhập.");
        String matKhau = new String(txtMatKhau.getPassword());
        if (hienTai == null && matKhau.isEmpty()) {
            throw new BusinessException("Vui lòng nhập mật khẩu cho nhân viên mới (tối thiểu 6 ký tự).");
        }

        NhanVien nv = hienTai == null ? new NhanVien() : hienTai;
        nv.setTenNV(ten);
        nv.setGioiTinh((String) cboGioiTinh.getSelectedItem());
        nv.setNgaySinh(dpNgaySinh.getDate());
        nv.setDienThoai(txtDienThoai.getText() == null ? "" : txtDienThoai.getText().trim());
        nv.setEmail(txtEmail.getText() == null ? "" : txtEmail.getText().trim());
        nv.setDiaChi(txtDiaChi.getText() == null ? "" : txtDiaChi.getText().trim());
        nv.setChucVu(txtChucVu.getText() == null ? "" : txtChucVu.getText().trim());
        nv.setNgayVaoLam(dpNgayVaoLam.getDate());
        nv.setTenDangNhap(tenDangNhap);
        nv.setVaiTro((VaiTro) cboVaiTro.getSelectedItem());
        nv.setTrangThai(chkTrangThai.isSelected());

        if (hienTai == null) {
            bus.them(nv, matKhau, nguoiThucHien);
        } else {
            bus.capNhat(nv, matKhau.isEmpty() ? null : matKhau, nguoiThucHien);
        }
        markSaved();
    }
}
