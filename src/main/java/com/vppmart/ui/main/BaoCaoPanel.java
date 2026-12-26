package com.vppmart.ui.main;

import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.bus.ReportBus;
import com.vppmart.model.HoaDon;
import com.vppmart.model.PhieuNhap;
import com.vppmart.report.ReportDocument;
import com.vppmart.ui.common.Components;
import com.vppmart.ui.common.DatePickerField;
import com.vppmart.ui.common.IconBox;
import com.vppmart.ui.common.Refreshable;
import com.vppmart.ui.common.ReportPreviewDialog;
import com.vppmart.ui.common.RoundedPanel;
import com.vppmart.ui.theme.UITheme;
import com.vppmart.util.DateUtil;
import com.vppmart.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Trung tâm báo cáo: 4 loại báo cáo (tồn kho, doanh thu theo khoảng ngày, hóa đơn bán hàng, phiếu nhập hàng).
 * Mỗi báo cáo mở trong cửa sổ xem trước A4, hỗ trợ in trực tiếp và lưu PDF.
 */
public class BaoCaoPanel extends JPanel implements Refreshable {

    private static final String HINT_HTML = "<html><body style='width: 430px'>%s</body></html>";

    private final MainFrame main;
    private final ReportBus reportBus = new ReportBus();
    private final HoaDonBus hoaDonBus = new HoaDonBus();
    private final PhieuNhapBus phieuNhapBus = new PhieuNhapBus();

    private final DatePickerField dpTu = new DatePickerField(false);
    private final DatePickerField dpDen = new DatePickerField(false);
    private final JComboBox<HoaDon> cboHoaDon = Components.comboBox();
    private final JComboBox<PhieuNhap> cboPhieuNhap = Components.comboBox();
    private boolean daNapDanhSach = false;

    public BaoCaoPanel(MainFrame main) {
        this.main = main;
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG);

        // Mặc định: 30 ngày gần nhất
        dpTu.setDate(LocalDate.now().minusDays(29));
        dpDen.setDate(LocalDate.now());

        add(buildBanner(), BorderLayout.NORTH);
        add(buildCards(), BorderLayout.CENTER);
    }

    private JComponent buildBanner() {
        RoundedPanel banner = new RoundedPanel(new BorderLayout(12, 0)).fill(UITheme.PRIMARY_LIGHT).arc(14);
        banner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel ic = new JLabel(com.vppmart.ui.theme.Icons.of("info", 20, UITheme.PRIMARY_DARK));
        banner.add(ic, BorderLayout.WEST);
        JLabel text = new JLabel("<html><body>Mọi báo cáo đều được xem trước trên khổ <b>A4</b>, hỗ trợ <b>in trực tiếp (Ctrl+P)</b>, "
                + "<b>lưu PDF (Ctrl+S)</b> và phóng to / thu nhỏ. Dữ liệu lấy trực tiếp từ CSDL tại thời điểm xem.</body></html>");
        text.setFont(UITheme.regular(12));
        text.setForeground(UITheme.PRIMARY_DARK);
        banner.add(text, BorderLayout.CENTER);
        return banner;
    }

    private JComponent buildCards() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(buildStockCard());
        grid.add(buildRevenueCard());
        grid.add(buildInvoiceCard());
        grid.add(buildReceiptCard());
        return grid;
    }

    // ================================================================ THẺ BÁO CÁO

    private RoundedPanel buildStockCard() {
        RoundedPanel card = baseCard("Báo cáo tồn kho",
                "Danh sách toàn bộ sản phẩm kèm loại hàng, đơn vị tính, số lượng tồn, mức tối thiểu, giá nhập, "
                        + "giá trị tồn và trạng thái (Còn hàng / Sắp hết / Hết hàng / Ngừng kinh doanh).",
                "package", UITheme.PRIMARY, UITheme.PRIMARY_LIGHT);
        JLabel note = Components.hint("Báo cáo không phụ thuộc khoảng ngày — luôn phản ánh tồn kho hiện tại.");
        note.setAlignmentX(LEFT_ALIGNMENT);
        JButton btn = Components.primaryButton("Xem trước & in báo cáo", "print");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(260, 40));
        btn.addActionListener(e -> moBaoCao(() -> reportBus.buildBaoCaoTonKho(), "BaoCaoTonKho_"));
        card.add(note);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(12));
        card.add(btn);
        return card;
    }

    private RoundedPanel buildRevenueCard() {
        RoundedPanel card = baseCard("Báo cáo doanh thu",
                "Tổng hợp doanh thu theo khoảng ngày: tổng số hóa đơn, tổng tiền hàng, giảm giá, doanh thu thuần, "
                        + "doanh thu trung bình mỗi hóa đơn, bảng theo kỳ và top sản phẩm bán chạy.",
                "chart", UITheme.INFO, UITheme.INFO_BG);
        dpTu.setPreferredSize(new Dimension(210, 36));
        dpDen.setPreferredSize(new Dimension(210, 36));
        JPanel dates = Components.row(12,
                Components.fieldGroup("Từ ngày *", dpTu),
                Components.fieldGroup("Đến ngày *", dpDen));
        dates.setAlignmentX(LEFT_ALIGNMENT);
        card.add(dates);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));
        JButton btn = Components.primaryButton("Xem trước & in báo cáo", "print");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(260, 40));
        btn.addActionListener(e -> {
            LocalDate tu = dpTu.getDate();
            LocalDate den = dpDen.getDate();
            if (tu == null || den == null || tu.isAfter(den)) {
                Components.showWarning(this, "Vui lòng chọn khoảng ngày hợp lệ (Từ ngày ≤ Đến ngày).");
                return;
            }
            moBaoCao(() -> reportBus.buildBaoCaoDoanhThu(tu, den), "BaoCaoDoanhThu_");
        });
        card.add(btn);
        return card;
    }

    private RoundedPanel buildInvoiceCard() {
        RoundedPanel card = baseCard("Hóa đơn bán hàng",
                "In lại hóa đơn bán hàng theo mẫu A4: thông tin cửa hàng, mã hóa đơn, khách hàng, nhân viên lập, "
                        + "bảng sản phẩm, giảm giá, thành tiền và số tiền bằng chữ.",
                "receipt", UITheme.ACCENT_TEXT, UITheme.ACCENT_BG);
        cboHoaDon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cboHoaDon.setPreferredSize(new Dimension(380, 36));
        cboHoaDon.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof HoaDon h) {
                    setText(h.getMaHienThi() + " — " + h.getTenKhachHangHienThi() + " — " + DateUtil.formatDate(h.getNgayLap())
                            + " — " + MoneyUtil.formatVnd(h.getThanhTien()) + (h.isDaHuy() ? "  (Đã hủy)" : ""));
                } else {
                    setText("— Chọn hóa đơn —");
                }
                return this;
            }
        });
        JPanel comboGroup = Components.fieldGroup("Chọn hóa đơn cần in *", cboHoaDon);
        comboGroup.setAlignmentX(LEFT_ALIGNMENT);
        card.add(comboGroup);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));
        JButton btn = Components.primaryButton("Xem trước & in hóa đơn", "print");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(260, 40));
        btn.addActionListener(e -> {
            HoaDon h = (HoaDon) cboHoaDon.getSelectedItem();
            if (h == null) {
                Components.showWarning(this, "Vui lòng chọn một hóa đơn để in.");
                return;
            }
            moBaoCao(() -> reportBus.buildHoaDon(h.getMaHD()), "HoaDon_" + h.getMaHienThi() + "_");
        });
        card.add(btn);
        return card;
    }

    private RoundedPanel buildReceiptCard() {
        RoundedPanel card = baseCard("Phiếu nhập hàng",
                "In lại phiếu nhập hàng theo mẫu A4: nhà cung cấp, nhân viên lập, ngày nhập, bảng sản phẩm nhập, "
                        + "đơn giá nhập, tổng tiền và ghi chú.",
                "truck", new Color(0x7C3AED), new Color(0xEDE9FE));
        cboPhieuNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cboPhieuNhap.setPreferredSize(new Dimension(380, 36));
        cboPhieuNhap.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PhieuNhap p) {
                    setText(p.getMaHienThi() + " — " + (p.getTenNhaCungCap() == null ? "" : p.getTenNhaCungCap())
                            + " — " + DateUtil.formatDate(p.getNgayNhap()) + " — " + MoneyUtil.formatVnd(p.getTongTien())
                            + (p.isDaHuy() ? "  (Đã hủy)" : ""));
                } else {
                    setText("— Chọn phiếu nhập —");
                }
                return this;
            }
        });
        JPanel comboGroup = Components.fieldGroup("Chọn phiếu nhập cần in *", cboPhieuNhap);
        comboGroup.setAlignmentX(LEFT_ALIGNMENT);
        card.add(comboGroup);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));
        JButton btn = Components.primaryButton("Xem trước & in phiếu nhập", "print");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(260, 40));
        btn.addActionListener(e -> {
            PhieuNhap p = (PhieuNhap) cboPhieuNhap.getSelectedItem();
            if (p == null) {
                Components.showWarning(this, "Vui lòng chọn một phiếu nhập để in.");
                return;
            }
            moBaoCao(() -> reportBus.buildPhieuNhap(p.getMaPN()), "PhieuNhap_" + p.getMaHienThi() + "_");
        });
        card.add(btn);
        return card;
    }

    private RoundedPanel baseCard(String title, String description, String icon, Color color, Color soft) {
        RoundedPanel card = RoundedPanel.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        IconBox iconBox = new IconBox(icon, 46, color, soft);
        iconBox.setAlignmentX(LEFT_ALIGNMENT);
        card.add(iconBox);
        card.add(Box.createVerticalStrut(10));

        JLabel lblTitle = Components.label(title, UITheme.bold(16), UITheme.TEXT);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));

        JLabel lblDesc = Components.label(String.format(HINT_HTML, description), UITheme.regular(12), UITheme.MUTED);
        lblDesc.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblDesc);
        card.add(Box.createVerticalStrut(12));
        return card;
    }

    // ================================================================ XỬ LÝ

    @FunctionalInterface
    private interface DocSupplier {
        ReportDocument get() throws Exception;
    }

    private void moBaoCao(DocSupplier supplier, String prefix) {
        try {
            ReportDocument doc = supplier.get();
            String fileName = prefix + LocalDateTime.now().format(DateUtil.FILE_STAMP_FMT) + ".pdf";
            ReportPreviewDialog.open(this, doc, fileName);
        } catch (Exception ex) {
            Components.showError(this, "Không tạo được báo cáo: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        Components.run(this, () -> {
            if (!daNapDanhSach) {
                List<HoaDon> dsHD = hoaDonBus.timKiem(null, null, null, null);
                cboHoaDon.removeAllItems();
                for (HoaDon h : dsHD) cboHoaDon.addItem(h);
                List<PhieuNhap> dsPN = phieuNhapBus.timKiem(null, null, null, null);
                cboPhieuNhap.removeAllItems();
                for (PhieuNhap p : dsPN) cboPhieuNhap.addItem(p);
                daNapDanhSach = true;
            } else {
                // Làm mới danh sách nhưng giữ lựa chọn hiện tại nếu còn tồn tại
                HoaDon chonHD = (HoaDon) cboHoaDon.getSelectedItem();
                PhieuNhap chonPN = (PhieuNhap) cboPhieuNhap.getSelectedItem();
                int maHD = chonHD == null ? -1 : chonHD.getMaHD();
                int maPN = chonPN == null ? -1 : chonPN.getMaPN();

                cboHoaDon.removeAllItems();
                for (HoaDon h : hoaDonBus.timKiem(null, null, null, null)) cboHoaDon.addItem(h);
                for (int i = 0; i < cboHoaDon.getItemCount(); i++) {
                    if (cboHoaDon.getItemAt(i).getMaHD() == maHD) {
                        cboHoaDon.setSelectedIndex(i);
                        break;
                    }
                }
                cboPhieuNhap.removeAllItems();
                for (PhieuNhap p : phieuNhapBus.timKiem(null, null, null, null)) cboPhieuNhap.addItem(p);
                for (int i = 0; i < cboPhieuNhap.getItemCount(); i++) {
                    if (cboPhieuNhap.getItemAt(i).getMaPN() == maPN) {
                        cboPhieuNhap.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
    }
}
