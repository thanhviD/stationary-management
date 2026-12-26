package com.vppmart.ui.common;

import com.vppmart.report.ReportDocument;
import com.vppmart.report.ReportLayout;
import com.vppmart.report.ReportPdfExporter;
import com.vppmart.report.ReportPrintable;
import com.vppmart.report.ReportRenderer;
import com.vppmart.ui.theme.UITheme;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterJob;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại xem trước báo cáo: hiển thị từng trang A4 đã dàn trang, hỗ trợ thu phóng, chuyển trang,
 * in trực tiếp qua máy in (PrinterJob) và xuất PDF (OpenPDF, font tiếng Việt nhúng).
 */
public class ReportPreviewDialog extends JDialog {

    private final ReportLayout layout;
    private final ReportDocument document;
    private final String defaultFileName;
    private final JPanel pagesPanel = new JPanel();
    private final JLabel pageLabel = new JLabel();
    private final JLabel zoomLabel = new JLabel();
    private final JScrollPane scroll;
    private final List<PageView> pageViews = new ArrayList<>();
    private double scale = 0.78;
    private int currentPage = 0;

    public static void open(Component parent, ReportDocument doc, String defaultFileName) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        ReportPreviewDialog dialog = new ReportPreviewDialog(owner, doc, defaultFileName);
        dialog.setVisible(true);
    }

    private ReportPreviewDialog(Window owner, ReportDocument doc, String defaultFileName) {
        super(owner, "Xem trước báo cáo", ModalityType.APPLICATION_MODAL);
        this.document = doc;
        this.layout = ReportLayout.of(doc);
        this.defaultFileName = defaultFileName == null ? "BaoCao.pdf" : defaultFileName;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ---------------- Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel title = new JLabel(doc.getTieuDe());
        title.setFont(UITheme.bold(15));
        title.setForeground(UITheme.TEXT);
        pageLabel.setFont(UITheme.regular(12));
        pageLabel.setForeground(UITheme.MUTED);
        left.add(title);
        left.add(pageLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        JButton zoomOut = Components.iconButton("minus", "Thu nhỏ", UITheme.TEXT);
        zoomLabel.setFont(UITheme.bold(12));
        zoomLabel.setForeground(UITheme.TEXT);
        zoomLabel.setPreferredSize(new Dimension(46, 30));
        zoomLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JButton zoomIn = Components.iconButton("plus", "Phóng to", UITheme.TEXT);
        zoomOut.addActionListener(e -> changeScale(-0.12));
        zoomIn.addActionListener(e -> changeScale(0.12));

        JButton prev = Components.iconButton("chevron-left", "Trang trước", UITheme.TEXT);
        JButton next = Components.iconButton("chevron-right", "Trang sau", UITheme.TEXT);
        prev.addActionListener(e -> goToPage(currentPage - 1));
        next.addActionListener(e -> goToPage(currentPage + 1));

        JButton print = Components.secondaryButton("In báo cáo", "print");
        print.addActionListener(e -> printReport());
        JButton pdf = Components.primaryButton("Xuất PDF", "download");
        pdf.addActionListener(e -> exportPdf());
        JButton close = Components.secondaryButton("Đóng");
        close.addActionListener(e -> dispose());

        right.add(zoomOut);
        right.add(zoomLabel);
        right.add(zoomIn);
        right.add(Box.createHorizontalStrut(8));
        right.add(prev);
        right.add(next);
        right.add(Box.createHorizontalStrut(8));
        right.add(print);
        right.add(pdf);
        right.add(close);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        // ---------------- Vùng trang
        pagesPanel.setLayout(new BoxLayout(pagesPanel, BoxLayout.Y_AXIS));
        pagesPanel.setBackground(new Color(0xE6EBE8));
        pagesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 26, 20));
        scroll = new JScrollPane(pagesPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(0xE6EBE8));
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getHorizontalScrollBar().setUnitIncrement(24);

        setLayout(new BorderLayout());
        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        rebuildPages(0);
        updateLabels();
        setSize(1040, 840);
        setMinimumSize(new Dimension(880, 620));
        setLocationRelativeTo(owner);

        // Phím tắt: ESC đóng, Ctrl+P in, Ctrl+S xuất PDF
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ctrl P"), "print");
        getRootPane().getActionMap().put("print", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                printReport();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ctrl S"), "pdf");
        getRootPane().getActionMap().put("pdf", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportPdf();
            }
        });
    }

    private void rebuildPages(int focusPage) {
        double ratio = 0;
        if (scroll != null) {
            javax.swing.JScrollBar bar = scroll.getVerticalScrollBar();
            int max = bar.getMaximum() - bar.getVisibleAmount();
            ratio = max > 0 ? (double) bar.getValue() / max : 0;
        }
        final double keepRatio = ratio;
        pagesPanel.removeAll();
        pageViews.clear();
        for (int i = 0; i < layout.soTrang(); i++) {
            PageView view = new PageView(i, scale);
            pageViews.add(view);
            pagesPanel.add(view);
            if (i < layout.soTrang() - 1) pagesPanel.add(Box.createVerticalStrut(18));
        }
        currentPage = Math.max(0, Math.min(focusPage, layout.soTrang() - 1));
        pagesPanel.revalidate();
        pagesPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            if (focusPage != currentPage) {
                scrollToPage(currentPage);
            } else {
                javax.swing.JScrollBar bar = scroll.getVerticalScrollBar();
                int max = bar.getMaximum() - bar.getVisibleAmount();
                bar.setValue((int) Math.round(keepRatio * Math.max(0, max)));
            }
        });
        updateLabels();
    }

    private void changeScale(double delta) {
        double newScale = Math.max(0.45, Math.min(1.6, Math.round((scale + delta) * 100.0) / 100.0));
        if (Math.abs(newScale - scale) < 0.001) return;
        scale = newScale;
        rebuildPages(currentPage);
    }

    private void goToPage(int page) {
        int target = Math.max(0, Math.min(page, layout.soTrang() - 1));
        if (target == currentPage) return;
        currentPage = target;
        scrollToPage(currentPage);
        updateLabels();
    }

    private void scrollToPage(int page) {
        if (pageViews.isEmpty()) return;
        int y = 20;
        for (int i = 0; i < page && i < pageViews.size(); i++) {
            y += pageViews.get(i).getPreferredSize().height + 18;
        }
        scroll.getVerticalScrollBar().setValue(y);
    }

    private void updateLabels() {
        pageLabel.setText("Trang " + (currentPage + 1) + " / " + layout.soTrang());
        zoomLabel.setText(Math.round(scale * 100) + "%");
    }

    private void printReport() {
        Components.run(this, () -> {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName(document.getTieuDe());
            job.setPrintable(new ReportPrintable(layout));
            if (job.printDialog()) {
                job.print();
                Toast.success(this, "Đã gửi lệnh in báo cáo");
            }
        });
    }

    private void exportPdf() {
        String name = defaultFileName.toLowerCase().endsWith(".pdf") ? defaultFileName : defaultFileName + ".pdf";
        File file = Components.chooseSaveFile(this, "Xuất báo cáo ra PDF", name, "Tệp PDF (*.pdf)", "pdf");
        if (file == null) return;
        Components.run(this, () -> {
            ReportPdfExporter.xuatPdf(layout, file);
            boolean moThuMuc = ConfirmDialog.xacNhan(this, "Xuất PDF thành công",
                    "Đã lưu báo cáo tại:\n" + file.getAbsolutePath() + "\n\nBạn có muốn mở thư mục chứa tệp không?");
            if (moThuMuc) Components.openFolder(file);
        });
    }

    /** Một trang A4 được render sẵn thành ảnh theo mức thu phóng hiện tại. */
    private class PageView extends JComponent {
        private final BufferedImage image;

        PageView(int pageIndex, double scale) {
            this.image = ReportRenderer.renderPage(layout, pageIndex, scale);
            Dimension d = new Dimension(image.getWidth() + 4, image.getHeight() + 6);
            setPreferredSize(d);
            setMaximumSize(d);
            setMinimumSize(d);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 5; i >= 1; i--) {
                g2.setColor(new Color(15, 40, 28, 8));
                g2.fillRoundRect(2, 2 + i, image.getWidth(), image.getHeight(), 6, 6);
            }
            g2.setColor(Color.WHITE);
            g2.fillRect(2, 2, image.getWidth(), image.getHeight());
            g2.drawImage(image, 2, 2, null);
            g2.setColor(UITheme.BORDER);
            g2.drawRect(2, 2, image.getWidth() - 1, image.getHeight() - 1);
            g2.dispose();
        }
    }
}
