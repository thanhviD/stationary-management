package com.vppmart.ui.dialog;

import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.common.BusinessException;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.SanPham;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.FormDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

/** Hộp thoại thêm/sửa sản phẩm: thông tin, giá, tồn kho, ảnh sản phẩm. */
public class SanPhamFormDialog extends FormDialog {

    private final SanPhamBus bus = new SanPhamBus();
    private final LoaiSanPhamBus loaiBus = new LoaiSanPhamBus();
    private final NhaCungCapBus nccBus = new NhaCungCapBus();
    private final SanPham hienTai;

    private final JTextField txtTen = Components.textField("Ví dụ: Bút bi Thiên Long TL-027");
    private final JComboBox<LoaiSanPham> cboLoai = Components.comboBox();
    private final JComboBox<NhaCungCap> cboNCC = Components.comboBox();
    private final JTextField txtDonViTinh = Components.textField("Ví dụ: Cây, Hộp, Quyển...");
    private final JTextField txtViTriKho = Components.textField("Ví dụ: Kệ A1");
    private final JTextField txtGiaNhap = Components.plainField("0", 220);
    private final JTextField txtGiaBan = Components.plainField("0", 220);
    private final JTextField txtSoLuongTon = Components.plainField("0", 220);
    private final JTextField txtMucToiThieu = Components.plainField("5", 220);
    private final JTextArea txtMoTa = Components.textArea("Mô tả đặc điểm, quy cách sản phẩm...", 3);
    private final JCheckBox chkTrangThai = new JCheckBox("Đang kinh doanh");

    private final JLabel lblPreview = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblImagePath = Components.hint("Chưa chọn ảnh");
    private String duongDanAnh;

    public static boolean open(Component parent, SanPham sp) {
        return new SanPhamFormDialog(parent, sp).mo();
    }

    private SanPhamFormDialog(Component parent, SanPham sp) {
        super(parent, sp == null ? "Thêm sản phẩm" : "Sửa sản phẩm",
                sp == null ? "Nhập thông tin sản phẩm mới vào danh mục" : "Cập nhật \"" + sp.getTenSP() + "\" (" + sp.getMaHienThi() + ")",
                sp == null ? "Thêm sản phẩm" : "Lưu thay đổi", "save", 880, 730);
        this.hienTai = sp;
        getBody().setLayout(new BorderLayout(0, 0));

        // ---------------- Cột trái: ảnh sản phẩm
        getBody().add(buildImagePanel(), BorderLayout.WEST);

        // ---------------- Cột phải: biểu mẫu (cuộn được)
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 8));

        cboLoai.setPreferredSize(new Dimension(220, 36));
        cboLoai.setMaximumSize(new Dimension(220, 36));
        cboNCC.setPreferredSize(new Dimension(220, 36));
        cboNCC.setMaximumSize(new Dimension(220, 36));

        chkTrangThai.setOpaque(false);
        chkTrangThai.setFont(UITheme.regular(13));
        chkTrangThai.setForeground(UITheme.TEXT);
        chkTrangThai.setFocusPainted(false);
        chkTrangThai.setCursor(Components.HAND);
        chkTrangThai.setAlignmentX(Component.LEFT_ALIGNMENT);

        try {
            loadCombos();
        } catch (Exception ex) {
            Components.showError(this, "Không tải được danh mục loại sản phẩm / nhà cung cấp: " + ex.getMessage());
        }

        if (sp != null) {
            txtTen.setText(sp.getTenSP());
            for (int i = 0; i < cboLoai.getItemCount(); i++) {
                if (cboLoai.getItemAt(i).getMaLoai() == sp.getMaLoai()) {
                    cboLoai.setSelectedIndex(i);
                    break;
                }
            }
            if (sp.getMaNCC() != null) {
                for (int i = 0; i < cboNCC.getItemCount(); i++) {
                    if (cboNCC.getItemAt(i).getMaNCC() == sp.getMaNCC()) {
                        cboNCC.setSelectedIndex(i);
                        break;
                    }
                }
            }
            txtDonViTinh.setText(sp.getDonViTinh() == null ? "" : sp.getDonViTinh());
            txtViTriKho.setText(sp.getViTriKho() == null ? "" : sp.getViTriKho());
            txtGiaNhap.setText(MoneyUtil.formatNumber(sp.getGiaNhap()));
            txtGiaBan.setText(MoneyUtil.formatNumber(sp.getGiaBan()));
            txtSoLuongTon.setText(String.valueOf(sp.getSoLuongTon()));
            txtMucToiThieu.setText(String.valueOf(sp.getMucToiThieu()));
            txtMoTa.setText(sp.getMoTa() == null ? "" : sp.getMoTa());
            chkTrangThai.setSelected(sp.isTrangThai());
            duongDanAnh = sp.getHinhAnh();
        } else {
            chkTrangThai.setSelected(true);
            txtMucToiThieu.setText("5");
            txtSoLuongTon.setText("0");
        }
        capNhatPreview();

        form.add(Components.fieldGroup("Tên sản phẩm *", txtTen));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.formRow(
                Components.fieldGroup("Loại sản phẩm *", cboLoai),
                Components.fieldGroup("Nhà cung cấp", cboNCC)));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.formRow(
                Components.fieldGroup("Đơn vị tính *", txtDonViTinh),
                Components.fieldGroup("Vị trí kho", txtViTriKho)));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.formRow(
                Components.fieldGroup("Giá nhập (₫) *", txtGiaNhap),
                Components.fieldGroup("Giá bán (₫) *", txtGiaBan)));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.formRow(
                Components.fieldGroup("Số lượng tồn", txtSoLuongTon),
                Components.fieldGroup("Mức tối thiểu (cảnh báo)", txtMucToiThieu)));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.fieldGroupTall("Mô tả", Components.textAreaScroll(txtMoTa, 78), 78));
        form.add(Box.createVerticalStrut(11));
        form.add(Components.row(12, chkTrangThai,
                Components.hint("Giá bán phải lớn hơn hoặc bằng giá nhập; tồn kho tự cộng khi nhập hàng.")));
        form.add(Box.createVerticalGlue());

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        getBody().add(formScroll, BorderLayout.CENTER);
    }

    private JPanel buildImagePanel() {
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        left.setPreferredSize(new Dimension(210, 0));

        JLabel title = Components.label("Ảnh sản phẩm", UITheme.bold(12), UITheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title);
        left.add(Box.createVerticalStrut(6));

        RoundedPanel previewBox = new RoundedPanel(new BorderLayout()).fill(UITheme.PRIMARY_LIGHT).arc(14);
        previewBox.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        previewBox.setPreferredSize(new Dimension(196, 196));
        previewBox.setMinimumSize(new Dimension(196, 196));
        previewBox.setMaximumSize(new Dimension(196, 196));
        previewBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);
        previewBox.add(lblPreview, BorderLayout.CENTER);
        left.add(previewBox);
        left.add(Box.createVerticalStrut(10));

        JButton btnChoose = Components.secondaryButton("Chọn ảnh...", "image");
        btnChoose.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnChoose.setMaximumSize(new Dimension(196, 36));
        btnChoose.setPreferredSize(new Dimension(196, 36));
        btnChoose.addActionListener(e -> chonAnh());
        left.add(btnChoose);
        left.add(Box.createVerticalStrut(6));

        JButton btnRemove = Components.secondaryButton("Bỏ ảnh", "trash");
        btnRemove.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRemove.setMaximumSize(new Dimension(196, 36));
        btnRemove.setPreferredSize(new Dimension(196, 36));
        btnRemove.addActionListener(e -> {
            duongDanAnh = null;
            capNhatPreview();
        });
        left.add(btnRemove);
        left.add(Box.createVerticalStrut(8));

        lblImagePath.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblImagePath);
        left.add(Box.createVerticalGlue());
        return left;
    }

    private void loadCombos() {
        cboLoai.removeAllItems();
        List<LoaiSanPham> dsLoai = loaiBus.layDangSuDung();
        for (LoaiSanPham l : dsLoai) cboLoai.addItem(l);
        if (hienTai != null) {
            boolean found = false;
            for (LoaiSanPham l : dsLoai) {
                if (l.getMaLoai() == hienTai.getMaLoai()) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                LoaiSanPham cur = loaiBus.layTheoMa(hienTai.getMaLoai());
                if (cur != null) cboLoai.addItem(cur);
            }
        }

        cboNCC.removeAllItems();
        cboNCC.addItem(new NhaCungCap(0, "— Không chọn —"));
        List<NhaCungCap> dsNCC = nccBus.layHoatDong();
        for (NhaCungCap n : dsNCC) cboNCC.addItem(n);
        if (hienTai != null && hienTai.getMaNCC() != null) {
            boolean found = false;
            for (NhaCungCap n : dsNCC) {
                if (n.getMaNCC() == hienTai.getMaNCC()) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                NhaCungCap cur = nccBus.timTheoMa(hienTai.getMaNCC());
                if (cur != null) cboNCC.addItem(cur);
            }
        } else {
            cboNCC.setSelectedIndex(0);
        }
    }

    private void capNhatPreview() {
        ImageIcon icon = duongDanAnh == null || duongDanAnh.isBlank() ? null : Icons.productImage(duongDanAnh, 180, 180);
        lblPreview.setIcon(icon != null ? icon : Icons.placeholder(180, 180));
        if (duongDanAnh == null || duongDanAnh.isBlank()) {
            lblImagePath.setText("<html><body style='width: 180px'>Chưa chọn ảnh — hệ thống dùng ảnh giữ chỗ.</body></html>");
        } else {
            String safe = duongDanAnh.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            lblImagePath.setText("<html><body style='width: 180px'><b>Đường dẫn:</b><br>" + safe + "</body></html>");
        }
    }

    private void chonAnh() {
        File file = Components.chooseOpenFile(this, "Chọn ảnh sản phẩm",
                "Ảnh (*.png, *.jpg, *.jpeg, *.gif, *.bmp)", "png", "jpg", "jpeg", "gif", "bmp");
        if (file == null) return;
        try {
            duongDanAnh = copyImageToData(file);
            capNhatPreview();
            setError(null);
        } catch (Exception ex) {
            setError("Không thể lưu ảnh: " + ex.getMessage());
        }
    }

    /** Sao chép ảnh người dùng chọn vào thư mục data/images và trả về đường dẫn tương đối lưu CSDL. */
    private static String copyImageToData(File src) throws IOException {
        String name = src.getName();
        int dot = name.lastIndexOf('.');
        String ext = dot >= 0 ? name.substring(dot).toLowerCase(Locale.ROOT) : ".png";
        if (!List.of(".png", ".jpg", ".jpeg", ".gif", ".bmp").contains(ext)) ext = ".png";
        String base = (dot >= 0 ? name.substring(0, dot) : name).replaceAll("[^a-zA-Z0-9_-]", "_");
        if (base.length() > 30) base = base.substring(0, 30);
        File dir = new File("data/images");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("không tạo được thư mục data/images");
        String fileName = "sp_" + System.currentTimeMillis() + "_" + base + ext;
        File dest = new File(dir, fileName);
        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return "data/images/" + fileName;
    }

    private static int parseSoNguyen(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessException("Vui lòng nhập " + fieldName + ".");
        }
        try {
            return Integer.parseInt(text.trim().replace(".", "").replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new BusinessException(fieldName + " phải là số nguyên không âm.");
        }
    }

    @Override
    protected void onSave() throws Exception {
        String ten = txtTen.getText() == null ? "" : txtTen.getText().trim();
        if (ten.isEmpty()) throw new BusinessException("Vui lòng nhập tên sản phẩm.");
        LoaiSanPham loai = (LoaiSanPham) cboLoai.getSelectedItem();
        if (loai == null) throw new BusinessException("Vui lòng chọn loại sản phẩm.");
        BigDecimal giaNhap = SanPhamBus.parseTien(txtGiaNhap.getText(), "giá nhập");
        BigDecimal giaBan = SanPhamBus.parseTien(txtGiaBan.getText(), "giá bán");
        int soLuongTon = parseSoNguyen(txtSoLuongTon.getText(), "số lượng tồn");
        int mucToiThieu = parseSoNguyen(txtMucToiThieu.getText(), "mức tối thiểu");

        SanPham sp = hienTai == null ? new SanPham() : hienTai;
        sp.setTenSP(ten);
        sp.setMaLoai(loai.getMaLoai());
        NhaCungCap ncc = (NhaCungCap) cboNCC.getSelectedItem();
        sp.setMaNCC(ncc == null || ncc.getMaNCC() == 0 ? null : ncc.getMaNCC());
        sp.setDonViTinh(txtDonViTinh.getText() == null ? "" : txtDonViTinh.getText().trim());
        sp.setViTriKho(txtViTriKho.getText() == null ? "" : txtViTriKho.getText().trim());
        sp.setGiaNhap(giaNhap);
        sp.setGiaBan(giaBan);
        sp.setSoLuongTon(soLuongTon);
        sp.setMucToiThieu(mucToiThieu);
        sp.setMoTa(txtMoTa.getText() == null ? "" : txtMoTa.getText().trim());
        sp.setHinhAnh(duongDanAnh == null ? "" : duongDanAnh);
        sp.setTrangThai(chkTrangThai.isSelected());

        if (hienTai == null) {
            bus.themSanPham(sp);
        } else {
            bus.capNhatSanPham(sp);
        }
        markSaved();
    }
}
