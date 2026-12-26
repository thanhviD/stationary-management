package com.vppmart.ui.common;

import com.formdev.flatlaf.FlatClientProperties;
import com.vppmart.common.BusinessException;
import com.vppmart.common.DataAccessException;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Các hàm tiện ích dùng chung cho tầng giao diện (nút, ô nhập, bảng, hộp thoại, file...). */
public final class Components {

    private Components() {
    }

    public static final Cursor HAND = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);

    // ================================================================ NÚT

    // Lưu ý: FlatLaf chỉ áp dụng style màu (background, foreground, hover/pressed/disabled...) khi nút có border riêng;
    // viền bo góc và khoảng đệm được xử lý bởi RoundedBorder / EmptyBorder để không xung đột với style của FlatLaf.
    private static final String STYLE_PRIMARY = "background: #2F6B4F; foreground: #FFFFFF; hoverBackground: #285D45; pressedBackground: #1F4A36; "
            + "disabledBackground: #A9C3B6; disabledText: #F3F6F4";
    private static final String STYLE_SECONDARY = "background: #FFFFFF; foreground: #1F2A24; hoverBackground: #F3F6F4; pressedBackground: #E5EDE8; "
            + "disabledBackground: #F7F9F8; disabledText: #A0ADA6";
    private static final String STYLE_DANGER = "background: #DC2626; foreground: #FFFFFF; hoverBackground: #B91C1C; pressedBackground: #991B1B; "
            + "disabledBackground: #F3C4C4; disabledText: #FFFFFF";
    private static final String STYLE_DANGER_OUTLINE = "background: #FFFFFF; foreground: #B91C1C; hoverBackground: #FEF2F2; pressedBackground: #FEE2E2; "
            + "disabledBackground: #FFFFFF; disabledText: #E5B4B4";
    private static final String STYLE_ACCENT = "background: #F59E0B; foreground: #FFFFFF; hoverBackground: #D98A06; pressedBackground: #B77705; "
            + "disabledBackground: #F6D9A2; disabledText: #FFFFFF";
    private static final String STYLE_SOFT = "background: #E8F1EC; foreground: #1F5138; hoverBackground: #D6E7DD; pressedBackground: #C3DACD; "
            + "disabledBackground: #F3F6F4; disabledText: #A0ADA6";

    private static final javax.swing.border.Border PAD_BUTTON = BorderFactory.createEmptyBorder(9, 16, 9, 16);
    private static final javax.swing.border.Border PAD_SECONDARY = new RoundedBorder(new Color(0xD5DFD9), 10, 8, 15, 8, 15);
    private static final javax.swing.border.Border PAD_DANGER_OUTLINE = new RoundedBorder(new Color(0xF0B4B4), 10, 8, 15, 8, 15);

    private static JButton button(String text, String iconName, int iconSize, Color iconColor, String style,
                                  javax.swing.border.Border border) {
        JButton b = new JButton(text);
        b.setFont(UITheme.bold(13));
        b.setCursor(HAND);
        b.setFocusPainted(false);
        b.setBorder(border);
        b.putClientProperty(FlatClientProperties.STYLE, style);
        if (iconName != null) {
            b.setIcon(Icons.of(iconName, iconSize, iconColor));
            b.setIconTextGap(8);
        }
        b.setHorizontalAlignment(SwingConstants.CENTER);
        return b;
    }

    public static JButton primaryButton(String text) {
        return primaryButton(text, null);
    }

    public static JButton primaryButton(String text, String iconName) {
        return button(text, iconName, 16, Color.WHITE, STYLE_PRIMARY, PAD_BUTTON);
    }

    public static JButton secondaryButton(String text) {
        return secondaryButton(text, null);
    }

    public static JButton secondaryButton(String text, String iconName) {
        return button(text, iconName, 16, UITheme.TEXT, STYLE_SECONDARY, PAD_SECONDARY);
    }

    public static JButton dangerButton(String text) {
        return dangerButton(text, null);
    }

    public static JButton dangerButton(String text, String iconName) {
        return button(text, iconName, 16, Color.WHITE, STYLE_DANGER, PAD_BUTTON);
    }

    public static JButton dangerOutlineButton(String text, String iconName) {
        return button(text, iconName, 16, UITheme.DANGER_TEXT, STYLE_DANGER_OUTLINE, PAD_DANGER_OUTLINE);
    }

    public static JButton accentButton(String text, String iconName) {
        return button(text, iconName, 16, Color.WHITE, STYLE_ACCENT, PAD_BUTTON);
    }

    public static JButton softButton(String text, String iconName) {
        return button(text, iconName, 16, UITheme.PRIMARY_DARK, STYLE_SOFT, PAD_BUTTON);
    }

    public static JButton iconButton(String iconName, String tooltip, Color fg) {
        JButton b = new JButton(Icons.of(iconName, 18, fg));
        b.setToolTipText(tooltip);
        b.setCursor(HAND);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        b.setPreferredSize(new Dimension(36, 36));
        b.setRolloverEnabled(true);
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        return b;
    }

    /** Nút chỉ có icon trên nền màu (dùng cho stepper, xóa dòng...). */
    public static JButton miniIconButton(String iconName, String tooltip, Color bg, Color fg) {
        JButton b = new JButton(Icons.of(iconName, 14, fg));
        b.setToolTipText(tooltip);
        b.setCursor(HAND);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        b.setPreferredSize(new Dimension(26, 26));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background: #" + hex(bg) + "; foreground: #" + hex(fg) + "; hoverBackground: #D6E7DD; pressedBackground: #C3DACD");
        return b;
    }

    private static String hex(Color c) {
        return String.format("%06X", c.getRGB() & 0xFFFFFF);
    }

    // ================================================================ NHẬP LIỆU

    public static JTextField textField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(UITheme.regular(13));
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        f.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        f.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        f.setPreferredSize(new Dimension(220, 36));
        return f;
    }

    public static JTextField searchField(String placeholder) {
        JTextField f = textField(placeholder);
        f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("search", 16, UITheme.MUTED));
        f.setPreferredSize(new Dimension(260, 36));
        return f;
    }

    public static JTextField plainField(String placeholder, int width) {
        JTextField f = new JTextField();
        f.setFont(UITheme.regular(13));
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        f.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        f.setPreferredSize(new Dimension(width, 36));
        return f;
    }

    public static JPasswordField passwordField(String placeholder) {
        JPasswordField f = new JPasswordField();
        f.setFont(UITheme.regular(13));
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        f.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; arc: 10");
        f.setPreferredSize(new Dimension(220, 36));
        return f;
    }

    public static JTextArea textArea(String placeholder, int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(UITheme.regular(13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        area.setBackground(Color.WHITE);
        if (placeholder != null) area.setToolTipText(placeholder);
        return area;
    }

    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(UITheme.regular(13));
        c.setPreferredSize(new Dimension(200, 36));
        c.setCursor(HAND);
        return c;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel sectionTitle(String text) {
        return label(text, UITheme.bold(15), UITheme.TEXT);
    }

    public static JLabel hint(String text) {
        return label(text, UITheme.regular(12), UITheme.MUTED);
    }

    public static JPanel row(int gap, Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : comps) p.add(c);
        return p;
    }

    /** Hàng biểu mẫu chia đều cột và giãn hết chiều ngang (dùng cho các fieldGroup trong dialog). */
    public static JPanel formRow(Component... comps) {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridy = 0;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.weighty = 0.0;
        gc.anchor = java.awt.GridBagConstraints.NORTHWEST;
        for (int i = 0; i < comps.length; i++) {
            gc.gridx = i;
            gc.insets = new java.awt.Insets(0, 0, 0, i < comps.length - 1 ? 12 : 0);
            p.add(comps[i], gc);
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    public static JPanel vbox(int gap, Component... comps) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < comps.length; i++) {
            p.add(comps[i]);
            if (i < comps.length - 1) p.add(Box.createVerticalStrut(gap));
        }
        return p;
    }

    public static JPanel borderPanel(Border border) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(border);
        return p;
    }

    /** Nhãn nhỏ bo tròn (pill) hiển thị số lượng / trạng thái ngắn. */
    public static JPanel pill(String text, Color fg, Color bg) {
        RoundedPanel p = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)).fill(bg).arc(20);
        p.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        JLabel l = new JLabel(text);
        l.setFont(UITheme.bold(11));
        l.setForeground(fg);
        p.add(l);
        return p;
    }

    /** Nhóm nhãn + ô nhập xếp dọc (dùng trong biểu mẫu dialog). */
    public static JPanel fieldGroup(String label, Component field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.bold(12));
        l.setForeground(UITheme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (field instanceof javax.swing.JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Nhóm nhãn + ô nhập cao (vùng văn bản nhiều dòng) xếp dọc. */
    public static JPanel fieldGroupTall(String label, JComponent field, int height) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.bold(12));
        l.setForeground(UITheme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(200, height));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** Gắn tìm kiếm tức thời (trễ 280ms sau khi ngừng gõ) cho ô tìm kiếm. */
    public static void onSearch(JTextField field, Runnable action) {
        javax.swing.Timer timer = new javax.swing.Timer(280, e -> action.run());
        timer.setRepeats(false);
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }
        });
    }

    /** Hộp văn bản nhiều dòng có viền + thanh cuộn, dùng cho mô tả / ghi chú. */
    public static JScrollPane textAreaScroll(JTextArea area, int height) {
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        sp.setPreferredSize(new Dimension(200, height));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        sp.getVerticalScrollBar().setUnitIncrement(14);
        return sp;
    }

    /** Nhãn nhãn nhỏ (chip) có icon phía trước. */
    public static JPanel chip(String iconName, String text, Color fg, Color bg) {
        RoundedPanel p = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)).fill(bg).arc(20);
        p.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        p.add(new JLabel(Icons.of(iconName, 13, fg)));
        JLabel l = new JLabel(text);
        l.setFont(UITheme.bold(11));
        l.setForeground(fg);
        p.add(l);
        return p;
    }

    // ================================================================ BẢNG

    public static void styleTable(JTable table) {
        table.setFont(UITheme.regular(13));
        table.setRowHeight(42);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(UITheme.BORDER_SOFT);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(UITheme.SELECTION);
        table.setSelectionForeground(UITheme.TEXT);
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(null);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.setFocusable(false);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, cell);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                l.setBackground(UITheme.TABLE_HEADER);
                l.setForeground(UITheme.MUTED);
                l.setFont(UITheme.bold(12));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        };
        header.setDefaultRenderer(headerRenderer);
    }

    public static DefaultTableCellRenderer rightRenderer() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        r.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return r;
    }

    public static DefaultTableCellRenderer centerRenderer() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        r.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return r;
    }

    public static void alignRight(JTable table, int... columns) {
        for (int c : columns) {
            if (c < table.getColumnCount()) table.getColumnModel().getColumn(c).setCellRenderer(rightRenderer());
        }
    }

    public static void alignCenter(JTable table, int... columns) {
        for (int c : columns) {
            if (c < table.getColumnCount()) table.getColumnModel().getColumn(c).setCellRenderer(centerRenderer());
        }
    }

    public static void badgeColumn(JTable table, int column) {
        badgeColumn(table, column, false);
    }

    public static void badgeColumn(JTable table, int column, boolean center) {
        if (column < table.getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new BadgeRenderer(center));
        }
    }

    public static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Bảng chỉ đọc gắn với SimpleTableModel, đã style sẵn và bọc trong JScrollPane. */
    public static JTable makeTable(SimpleTableModel model) {
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    /** Bỏ hiệu ứng viền tiêu điểm mặc định khi bấm nút. */
    public static void noFocus(JComponent c) {
        c.setFocusable(false);
    }

    /** Gắn sự kiện nhấn Enter vào ô nhập. */
    public static void onEnter(JTextField field, Runnable action) {
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) action.run();
            }
        });
    }

    // ================================================================ HỘP THOẠI

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    /** Thực thi một thao tác nghiệp vụ, tự bắt lỗi và hiển thị hộp thoại thân thiện. */
    public static void run(Component parent, Action action) {
        try {
            action.run();
        } catch (BusinessException | DataAccessException e) {
            showError(parent, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError(parent, "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
        }
    }

    // ================================================================ FILE

    public static File chooseOpenFile(Component parent, String title, String description, String... extensions) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(title);
        fc.setAcceptAllFileFilterUsed(false);
        if (extensions != null && extensions.length > 0) {
            fc.setFileFilter(new FileNameExtensionFilter(description, extensions));
        }
        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        return fc.getSelectedFile();
    }

    public static File chooseSaveFile(Component parent, String title, String defaultName, String description,
                                      String... extensions) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(title);
        fc.setAcceptAllFileFilterUsed(false);
        String ext = (extensions != null && extensions.length > 0) ? extensions[0] : null;
        if (ext != null) fc.setFileFilter(new FileNameExtensionFilter(description, extensions));
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (ext != null) {
            String lower = f.getName().toLowerCase(Locale.ROOT);
            if (!lower.endsWith("." + ext.toLowerCase(Locale.ROOT))) {
                f = new File(f.getParentFile(), f.getName() + "." + ext);
            }
        }
        return f;
    }

    /** Mở thư mục chứa file trong Windows Explorer (dùng sau khi lưu báo cáo). */
    public static void openFolder(File file) {
        try {
            File dir = file.isDirectory() ? file : file.getParentFile();
            if (dir != null && dir.exists() && java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(dir);
            }
        } catch (Exception ignored) {
            // không bắt buộc
        }
    }

    // ================================================================ MODEL BẢNG

    /** Model bảng đơn giản: mọi ô là chuỗi đã định dạng sẵn. */
    public static class SimpleTableModel extends AbstractTableModel {
        private final String[] columns;
        private List<String[]> rows = new ArrayList<>();

        public SimpleTableModel(String... columns) {
            this.columns = columns;
        }

        public void setRows(List<String[]> newRows) {
            this.rows = new ArrayList<>(newRows);
            fireTableDataChanged();
        }

        public String[] getRow(int modelRow) {
            return rows.get(modelRow);
        }

        public List<String[]> getRows() {
            return rows;
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex)[columnIndex];
        }
    }

    /** Ô bảng dạng combo box (dùng cho bảng nhập liệu tùy chỉnh nếu cần). */
    public static <T> void comboColumn(JTable table, int column, T[] items) {
        table.getColumnModel().getColumn(column).setCellEditor(new DefaultCellEditor(new JComboBox<>(items)));
    }

    public static Icon smallIcon(String name) {
        return Icons.of(name, 16, UITheme.MUTED);
    }
}
