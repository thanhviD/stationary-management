package com.vppmart.ui.common;

import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.function.Function;

/** Renderer hiển thị cột trạng thái dưới dạng nhãn màu bo tròn (pill badge). */
public class BadgeRenderer extends JPanel implements TableCellRenderer {

    private final PillLabel label = new PillLabel();
    private final Function<String, Badges.Badge> mapper;

    public BadgeRenderer() {
        this(Badges::of, false);
    }

    public BadgeRenderer(boolean center) {
        this(Badges::of, center);
    }

    public BadgeRenderer(Function<String, Badges.Badge> mapper) {
        this(mapper, false);
    }

    public BadgeRenderer(Function<String, Badges.Badge> mapper, boolean center) {
        super(new GridBagLayout());
        this.mapper = mapper;
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = center ? GridBagConstraints.CENTER : GridBagConstraints.WEST;
        gc.weightx = 1;
        gc.insets = new Insets(0, 4, 0, 4);
        add(label, gc);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        String text = value == null ? "" : value.toString();
        setBackground(isSelected ? table.getSelectionBackground()
                : (row % 2 == 0 ? Color.WHITE : UITheme.TABLE_ALT));
        Badges.Badge badge = mapper.apply(text);
        if (badge == null || text.isBlank()) {
            label.setText("");
            label.setVisible(false);
        } else {
            label.setVisible(true);
            label.setText(badge.text());
            label.setForeground(badge.fg());
            label.setBackground(badge.bg());
        }
        return this;
    }

    /** Nhãn bo tròn tự vẽ nền. */
    private static class PillLabel extends JLabel {
        PillLabel() {
            setOpaque(false);
            setFont(UITheme.bold(11));
            setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            setHorizontalAlignment(CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getText() != null && !getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
