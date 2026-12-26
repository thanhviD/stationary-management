package com.vppmart.ui.common;

import com.vppmart.dao.SearchQueryBuilder;
import com.vppmart.model.search.FieldDef;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchCondition.Logic;
import com.vppmart.model.search.SearchOperator;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại tìm kiếm nâng cao: người dùng thêm nhiều điều kiện, chọn logic VÀ (AND) / HOẶC (OR),
 * trường dữ liệu, toán tử và giá trị (văn bản / số / ngày / lựa chọn). Các điều kiện được kết hợp
 * tuần tự từ trên xuống: ((ĐK1 logic ĐK2) logic ĐK3)...
 */
public class AdvancedSearchDialog extends JDialog {

    private final SearchQueryBuilder.SearchColumns columns;
    private final List<FieldDef> fields;
    private final JPanel rowsPanel = new JPanel();
    private final JLabel errorLabel = new JLabel(" ");
    private final List<Row> rows = new ArrayList<>();
    private List<SearchCondition> result;

    /** Mở hộp thoại; trả về danh sách điều kiện mới (rỗng = xóa lọc) hoặc null nếu người dùng hủy. */
    public static List<SearchCondition> showDialog(Component parent, String tieuDe,
                                                   SearchQueryBuilder.SearchColumns columns,
                                                   List<SearchCondition> initial) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        AdvancedSearchDialog dialog = new AdvancedSearchDialog(owner, tieuDe, columns, initial);
        dialog.setVisible(true);
        return dialog.result;
    }

    private AdvancedSearchDialog(Window owner, String tieuDe, SearchQueryBuilder.SearchColumns columns,
                                 List<SearchCondition> initial) {
        super(owner, tieuDe, ModalityType.APPLICATION_MODAL);
        this.columns = columns;
        this.fields = columns.fieldDefs();
        setUndecorated(true);
        try {
            setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
            // bỏ qua
        }

        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(0xE2EAE5), 1));

        // ---------------- Header gradient
        JPanel header = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(getWidth() - 130, -70, 220, 220);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 12));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(tieuDe);
        title.setFont(UITheme.bold(17));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Kết hợp nhiều điều kiện bằng VÀ (AND) / HOẶC (OR) — áp dụng lần lượt từ trên xuống");
        subtitle.setFont(UITheme.regular(12));
        subtitle.setForeground(new Color(0xCFE2D7));
        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);
        JButton close = Components.iconButton("close", "Đóng", Color.WHITE);
        close.addActionListener(e -> dispose());
        header.add(titles, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);

        // ---------------- Danh sách điều kiện
        rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));
        rowsPanel.setBackground(Color.WHITE);
        rowsPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JScrollPane scroll = Components.scroll(rowsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        if (initial == null || initial.isEmpty()) {
            addRow(new SearchCondition(Logic.AND, fields.get(0).getKey(), SearchOperator.CONTAINS, "", null));
        } else {
            for (SearchCondition c : initial) addRow(c);
        }

        // ---------------- Footer
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(10, 16, 12, 16)));
        errorLabel.setFont(UITheme.regular(12));
        errorLabel.setForeground(UITheme.DANGER);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JButton clearAll = Components.softButton("Xóa tất cả điều kiện", "refresh");
        clearAll.addActionListener(e -> {
            rows.clear();
            rowsPanel.removeAll();
            errorLabel.setText(" ");
            addRow(new SearchCondition(Logic.AND, fields.get(0).getKey(), SearchOperator.CONTAINS, "", null));
            reindex();
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JButton cancel = Components.secondaryButton("Hủy bỏ");
        cancel.addActionListener(e -> dispose());
        JButton apply = Components.primaryButton("Áp dụng tìm kiếm", "check");
        apply.addActionListener(e -> apply());
        right.add(cancel);
        right.add(apply);
        actions.add(clearAll, BorderLayout.WEST);
        actions.add(right, BorderLayout.EAST);
        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        setContentPane(outer);
        getRootPane().setDefaultButton(apply);

        int soDong = Math.max(1, Math.min(rows.size(), 4));
        int height = 210 + soDong * 64 + (rows.size() > 4 ? 24 : 0);
        setSize(960, Math.min(640, Math.max(360, height)));
        setLocationRelativeTo(owner);
    }

    private void addRow(SearchCondition initial) {
        Row row = new Row(initial);
        rows.add(row);
        reindex();
    }

    private void removeRow(Row row) {
        if (rows.size() == 1) {
            // còn 1 dòng: xóa trắng thay vì bỏ dòng
            rows.clear();
            rowsPanel.removeAll();
            addRow(new SearchCondition(Logic.AND, fields.get(0).getKey(), SearchOperator.CONTAINS, "", null));
            return;
        }
        rows.remove(row);
        rowsPanel.remove(row.panel);
        reindex();
    }

    private void reindex() {
        rowsPanel.removeAll();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            r.indexLabel.setText("ĐK " + (i + 1));
            r.logicCombo.setEnabled(i > 0);
            r.logicCombo.setToolTipText(i == 0 ? "Điều kiện đầu tiên của chuỗi" : "Kết hợp với điều kiện phía trên");
            if (i == 0) r.logicCombo.setSelectedItem(Logic.AND);
            rowsPanel.add(r.panel);
            if (i < rows.size() - 1) rowsPanel.add(Box.createVerticalStrut(10));
        }
        rowsPanel.revalidate();
        rowsPanel.repaint();
    }

    private void apply() {
        List<SearchCondition> list = new ArrayList<>();
        int effective = 0;
        for (Row r : rows) {
            try {
                SearchCondition c = r.toCondition(effective);
                if (c != null) {
                    list.add(c);
                    effective++;
                }
            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
                return;
            }
        }
        result = list;
        dispose();
    }

    // ================================================================ DÒNG ĐIỀU KIỆN

    private class Row {
        final JPanel panel;
        final JLabel indexLabel = new JLabel("ĐK 1", SwingConstants.CENTER);
        final JComboBox<Logic> logicCombo = new JComboBox<>(Logic.values());
        final JComboBox<FieldDef> fieldCombo = new JComboBox<>();
        final JComboBox<SearchOperator> opCombo = new JComboBox<>();
        final JPanel valuesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        final JButton removeBtn;
        JComponent valueComp;
        JComponent value2Comp;
        JLabel denLabel;
        boolean building = true;

        Row(SearchCondition initial) {
            panel = new RoundedPanel(new BorderLayout(8, 0)).fill(new Color(0xF8FAF9)).border(UITheme.BORDER_SOFT).arc(12);
            panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 6));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

            indexLabel.setFont(UITheme.bold(12));
            indexLabel.setForeground(UITheme.PRIMARY_DARK);
            indexLabel.setPreferredSize(new Dimension(42, 36));

            logicCombo.setFont(UITheme.regular(12));
            logicCombo.setPreferredSize(new Dimension(118, 36));
            logicCombo.setCursor(Components.HAND);

            fieldCombo.setFont(UITheme.regular(13));
            fieldCombo.setPreferredSize(new Dimension(190, 36));
            fieldCombo.setCursor(Components.HAND);
            for (FieldDef d : fields) fieldCombo.addItem(d);
            fieldCombo.setSelectedItem(fields.get(0));

            opCombo.setFont(UITheme.regular(13));
            opCombo.setPreferredSize(new Dimension(165, 36));
            opCombo.setCursor(Components.HAND);

            valuesPanel.setOpaque(false);
            removeBtn = Components.iconButton("close", "Xóa điều kiện này", UITheme.MUTED);
            removeBtn.setPreferredSize(new Dimension(32, 32));
            removeBtn.addActionListener(e -> removeRow(this));

            JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            center.setOpaque(false);
            center.add(fieldCombo);
            center.add(opCombo);
            center.add(valuesPanel);

            panel.add(indexLabel, BorderLayout.WEST);
            panel.add(center, BorderLayout.CENTER);
            panel.add(removeBtn, BorderLayout.EAST);

            if (initial != null) {
                FieldDef found = fields.stream().filter(f -> f.getKey().equals(initial.getFieldKey())).findFirst().orElse(null);
                if (found != null) fieldCombo.setSelectedItem(found);
                if (initial.getLogic() == Logic.OR) logicCombo.setSelectedItem(Logic.OR);
            }
            buildForField((FieldDef) fieldCombo.getSelectedItem(), initial);

            fieldCombo.addActionListener(e -> {
                if (building) return;
                errorLabel.setText(" ");
                buildForField((FieldDef) fieldCombo.getSelectedItem(), null);
            });
            opCombo.addActionListener(e -> {
                if (building) return;
                errorLabel.setText(" ");
                rebuildValuesPanel();
            });
        }

        private void buildForField(FieldDef def, SearchCondition init) {
            if (def == null) return;
            building = true;
            SearchOperator wanted = init != null && init.getOperator() != null && init.getOperator().supports(def.getType())
                    ? init.getOperator() : null;
            List<SearchOperator> ops = SearchOperator.forType(def.getType());
            opCombo.setModel(new DefaultComboBoxModel<>(ops.toArray(new SearchOperator[0])));
            if (wanted != null) opCombo.setSelectedItem(wanted);

            valueComp = createValueComponent(def, false);
            if (init != null) setValue(valueComp, init.getValue());
            denLabel = Components.label("đến", UITheme.regular(12), UITheme.MUTED);
            value2Comp = createValueComponent(def, true);
            if (init != null && init.getValue2() != null) setValue(value2Comp, init.getValue2());
            building = false;
            rebuildValuesPanel();
        }

        private void rebuildValuesPanel() {
            valuesPanel.removeAll();
            if (valueComp != null) valuesPanel.add(valueComp);
            boolean second = opCombo.getSelectedItem() instanceof SearchOperator op && op.needsSecondValue();
            if (second && value2Comp != null) {
                valuesPanel.add(denLabel);
                valuesPanel.add(value2Comp);
            }
            valuesPanel.revalidate();
            valuesPanel.repaint();
            panel.revalidate();
            panel.repaint();
        }

        /** Trả về điều kiện; nếu cả hai ô giá trị đều trống thì bỏ qua dòng (trả về null). */
        SearchCondition toCondition(int effectiveIndex) {
            FieldDef def = (FieldDef) fieldCombo.getSelectedItem();
            SearchOperator op = (SearchOperator) opCombo.getSelectedItem();
            if (def == null || op == null) return null;
            String v = valueOf(valueComp);
            boolean second = op.needsSecondValue();
            String v2 = second ? valueOf(value2Comp) : null;
            boolean firstBlank = v == null || v.isBlank();
            boolean secondBlank = !second || v2 == null || v2.isBlank();
            if (firstBlank && secondBlank) return null;
            if (firstBlank) {
                throw new IllegalArgumentException("Điều kiện thứ " + (effectiveIndex + 1) + ": vui lòng nhập giá trị cho \"" + def.getLabel() + "\".");
            }
            if (second && secondBlank) {
                throw new IllegalArgumentException("Điều kiện thứ " + (effectiveIndex + 1) + ": vui lòng nhập giá trị thứ hai (\"đến\") cho \"" + def.getLabel() + "\".");
            }
            Logic logic = effectiveIndex == 0 ? Logic.AND : (Logic) logicCombo.getSelectedItem();
            return new SearchCondition(logic, def.getKey(), op, v.trim(), second ? v2.trim() : null);
        }
    }

    private static JComponent createValueComponent(FieldDef def, boolean second) {
        switch (def.getType()) {
            case NUMBER: {
                JTextField f = Components.plainField(second ? "Đến..." : "Nhập số...", 125);
                return f;
            }
            case DATE: {
                DatePickerField dp = new DatePickerField(false);
                dp.setPreferredSize(new Dimension(152, 36));
                return dp;
            }
            case CHOICE: {
                JComboBox<String> cb = new JComboBox<>(def.getChoices().toArray(new String[0]));
                cb.setFont(UITheme.regular(13));
                cb.setPreferredSize(new Dimension(170, 36));
                cb.setCursor(Components.HAND);
                return cb;
            }
            case TEXT:
            default: {
                return Components.plainField(second ? "Giá trị thứ hai..." : "Nhập giá trị...", 175);
            }
        }
    }

    private static void setValue(JComponent comp, String value) {
        if (value == null) return;
        if (comp instanceof JTextField tf) {
            tf.setText(value);
        } else if (comp instanceof JComboBox<?> cb) {
            cb.setSelectedItem(value);
        } else if (comp instanceof DatePickerField dp) {
            try {
                dp.setDate(LocalDate.parse(value.length() >= 10 ? value.substring(0, 10) : value));
            } catch (Exception ignored) {
                // giá trị cũ không hợp lệ → để trống
            }
        }
    }

    private static String valueOf(JComponent comp) {
        if (comp instanceof JTextField tf) return tf.getText();
        if (comp instanceof JComboBox<?> cb) return cb.getSelectedItem() == null ? "" : cb.getSelectedItem().toString();
        if (comp instanceof DatePickerField dp) return dp.getDate() == null ? "" : dp.getDate().toString();
        return "";
    }
}
