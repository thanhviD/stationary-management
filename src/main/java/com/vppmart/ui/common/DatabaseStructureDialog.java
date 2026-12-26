package com.vppmart.ui.common;

import com.vppmart.bus.SchemaInfoBus;
import com.vppmart.config.DatabaseBootstrap;
import com.vppmart.model.dto.TableSchemaInfo;
import com.vppmart.model.dto.TableSchemaInfo.ColumnSchemaInfo;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại "Cấu trúc cơ sở dữ liệu": đọc trực tiếp metadata của 9 bảng bằng ResultSetMetaData (JDBC).
 * Bên trái là danh sách bảng (tên bảng, mô tả, số cột, số dòng); bên phải là chi tiết từng cột của bảng đang chọn.
 */
public final class DatabaseStructureDialog {

    private DatabaseStructureDialog() {
    }

    public static void showDialog(Component parent) {
        List<TableSchemaInfo> danhSach;
        try {
            danhSach = new SchemaInfoBus().docCauTruc();
        } catch (RuntimeException ex) {
            Components.showError(parent, "Không đọc được cấu trúc cơ sở dữ liệu: " + ex.getMessage());
            return;
        }
        if (danhSach.isEmpty()) {
            Components.showWarning(parent, "Cơ sở dữ liệu chưa có bảng nào.");
            return;
        }

        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        JDialog dialog = new JDialog(owner, "Cấu trúc cơ sở dữ liệu", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // bỏ qua nếu nền tảng không hỗ trợ nền trong suốt
        }

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12)).fill(Color.WHITE).border(UITheme.BORDER).arc(18);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));

        // ---------------------------------------------------------------- tiêu đề
        int tongCot = 0;
        int tongDong = 0;
        for (TableSchemaInfo t : danhSach) {
            tongCot += t.soCot();
            tongDong += t.soDong();
        }
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        JPanel iconCircle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY_LIGHT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(44, 44));
        iconCircle.add(new JLabel(Icons.of("list", 22, UITheme.PRIMARY)));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Cấu trúc cơ sở dữ liệu");
        title.setFont(UITheme.bold(17));
        title.setForeground(UITheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Đọc bằng ResultSetMetaData (JDBC): " + danhSach.size() + " bảng • "
                + tongCot + " cột • " + tongDong + " dòng — " + DatabaseBootstrap.currentConfig().getDisplayInfo());
        subtitle.setFont(UITheme.regular(12));
        subtitle.setForeground(UITheme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);
        head.add(iconCircle, BorderLayout.WEST);
        head.add(titleBox, BorderLayout.CENTER);

        // ---------------------------------------------------------------- danh sách bảng (trái)
        JList<TableSchemaInfo> listBang = new JList<>(danhSach.toArray(new TableSchemaInfo[0]));
        listBang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listBang.setFixedCellHeight(48);
        listBang.setBackground(Color.WHITE);
        listBang.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, false, false);
                TableSchemaInfo t = (TableSchemaInfo) value;
                String mau = isSelected ? "#1F5138" : "#6B7C73";
                lbl.setText("<html><b style='font-size:12px'>" + escape(t.tenBang()) + "</b>"
                        + " <span style='font-size:11px;color:" + mau + "'>— " + escape(t.moTa()) + "</span><br>"
                        + "<span style='font-size:11px;color:" + mau + "'>" + t.soCot() + " cột • " + t.soDong() + " dòng</span></html>");
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                lbl.setBackground(isSelected ? UITheme.SELECTION : Color.WHITE);
                lbl.setOpaque(true);
                return lbl;
            }
        });
        JScrollPane scrollBang = Components.scroll(listBang);
        scrollBang.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollBang.setPreferredSize(new Dimension(304, 442));
        scrollBang.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollBang.getVerticalScrollBar().setUnitIncrement(18);

        // ---------------------------------------------------------------- bảng cột (phải)
        Components.SimpleTableModel cotModel = new Components.SimpleTableModel(
                "STT", "Tên cột", "Kiểu dữ liệu", "Kích thước", "Cho phép NULL");
        JTable bangCot = Components.makeTable(cotModel);
        Components.widths(bangCot, 44, 176, 190, 88, 122);
        Components.alignCenter(bangCot, 0, 3, 4);
        JScrollPane scrollCot = Components.scroll(bangCot);
        scrollCot.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JLabel lblBang = new JLabel(" ");
        lblBang.setFont(UITheme.bold(14));
        lblBang.setForeground(UITheme.PRIMARY_DARK);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setOpaque(false);
        right.add(lblBang, BorderLayout.NORTH);
        right.add(scrollCot, BorderLayout.CENTER);

        final Runnable[] capNhat = new Runnable[1];
        capNhat[0] = () -> {
            int idx = listBang.getSelectedIndex();
            if (idx < 0) return;
            TableSchemaInfo t = danhSach.get(idx);
            List<String[]> rows = new ArrayList<>();
            for (ColumnSchemaInfo c : t.cot()) {
                rows.add(new String[]{
                        String.valueOf(c.thuTu()),
                        c.tenCot(),
                        c.kieuDuLieu(),
                        c.kichThuoc(),
                        c.choPhepNull() ? "Có" : "Không"
                });
            }
            cotModel.setRows(rows);
            lblBang.setText("Cột của bảng " + t.tenBang() + " — " + t.moTa() + "  (" + t.soCot() + " cột)");
        };
        listBang.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) capNhat[0].run();
        });
        listBang.setSelectedIndex(0);
        capNhat[0].run();

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.add(scrollBang, BorderLayout.WEST);
        body.add(right, BorderLayout.CENTER);

        // ---------------------------------------------------------------- chân hộp thoại
        JLabel hint = new JLabel("Kỹ thuật: ResultSetMetaData — getColumnCount(), getColumnName(), "
                + "getColumnTypeName(), getPrecision(), isNullable()");
        hint.setFont(UITheme.regular(11));
        hint.setForeground(UITheme.MUTED);
        JButton close = Components.primaryButton("Đóng", "check");
        close.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(hint, BorderLayout.CENTER);
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(close);
        footer.add(btnWrap, BorderLayout.EAST);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        dialog.setContentPane(outer);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        dialog.getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.setSize(1010, 650);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
