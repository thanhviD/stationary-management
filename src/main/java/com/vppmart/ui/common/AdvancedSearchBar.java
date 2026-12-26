package com.vppmart.ui.common;

import com.vppmart.dao.SearchQueryBuilder;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchCondition.Logic;
import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Thanh công cụ tìm kiếm nâng cao: nút mở hộp thoại + "chip" hiển thị số điều kiện đang áp dụng
 * (bấm vào chip để sửa, bấm X để xóa nhanh bộ lọc nâng cao).
 */
public class AdvancedSearchBar extends JPanel {

    private final String tieuDe;
    private final SearchQueryBuilder.SearchColumns columns;
    private final JButton openBtn;
    private final RoundedPanel chip;
    private final JLabel chipLabel;
    private List<SearchCondition> conditions = List.of();
    private Consumer<List<SearchCondition>> onChange = c -> {
    };

    public AdvancedSearchBar(String tieuDe, SearchQueryBuilder.SearchColumns columns) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 0));
        this.tieuDe = tieuDe;
        this.columns = columns;
        setOpaque(false);

        openBtn = Components.secondaryButton("Tìm kiếm nâng cao", "filter");
        openBtn.addActionListener(e -> openDialog());
        add(openBtn);

        chip = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)).fill(UITheme.PRIMARY_LIGHT).arc(16);
        chip.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        chip.setCursor(Components.HAND);
        chip.setToolTipText("Bấm để sửa bộ lọc nâng cao");
        JLabel icon = new JLabel(Icons.of("filter", 13, UITheme.PRIMARY_DARK));
        chipLabel = new JLabel();
        chipLabel.setFont(UITheme.bold(12));
        chipLabel.setForeground(UITheme.PRIMARY_DARK);
        JButton clear = new JButton(Icons.of("close", 11, UITheme.PRIMARY_DARK));
        clear.setToolTipText("Xóa bộ lọc nâng cao");
        clear.setCursor(Components.HAND);
        clear.setFocusPainted(false);
        clear.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        clear.setContentAreaFilled(false);
        clear.setPreferredSize(new Dimension(20, 20));
        clear.addActionListener(e -> clear());
        chip.add(icon);
        chip.add(chipLabel);
        chip.add(clear);

        MouseAdapter openOnClick = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDialog();
            }
        };
        chip.addMouseListener(openOnClick);
        chipLabel.addMouseListener(openOnClick);
        icon.addMouseListener(openOnClick);

        chip.setVisible(false);
        add(chip);
    }

    public void setOnChange(Consumer<List<SearchCondition>> listener) {
        this.onChange = listener == null ? c -> {
        } : listener;
    }

    public List<SearchCondition> getConditions() {
        return conditions;
    }

    public boolean hasConditions() {
        return !conditions.isEmpty();
    }

    /** Xóa bộ lọc nâng cao (không mở hộp thoại) và báo cho màn hình tải lại dữ liệu. */
    public void clear() {
        if (conditions.isEmpty()) return;
        conditions = List.of();
        updateChip();
        onChange.accept(conditions);
    }

    /** Đặt bộ lọc nâng cao từ bên ngoài (không gọi onChange). */
    public void setConditions(List<SearchCondition> ds) {
        conditions = ds == null ? List.of() : List.copyOf(ds);
        updateChip();
    }

    private void openDialog() {
        List<SearchCondition> ketQua = AdvancedSearchDialog.showDialog(this, tieuDe, columns, conditions);
        if (ketQua == null) return; // hủy bỏ
        conditions = List.copyOf(ketQua);
        updateChip();
        onChange.accept(conditions);
    }

    private void updateChip() {
        boolean active = !conditions.isEmpty();
        chip.setVisible(active);
        openBtn.setText(active ? "Sửa bộ lọc nâng cao" : "Tìm kiếm nâng cao");
        if (active) {
            chipLabel.setText("Đang lọc nâng cao (" + conditions.size() + " điều kiện)");
            chip.setToolTipText("<html><body style='width: 360px'>" + describeHtml(conditions) + "</body></html>");
        }
        revalidate();
        repaint();
    }

    private String describeHtml(List<SearchCondition> ds) {
        StringBuilder sb = new StringBuilder("<b>Bộ lọc đang áp dụng:</b><br>");
        for (int i = 0; i < ds.size(); i++) {
            SearchCondition c = ds.get(i);
            if (i > 0) {
                sb.append("<span style='color:#2F6B4F'><b>").append(c.getLogic() == Logic.OR ? "HOẶC" : "VÀ").append("</b></span> ");
            }
            sb.append(escape(pretty(c.moTa(columns.labelOf(c.getFieldKey()))))).append("<br>");
        }
        return sb.toString();
    }

    /** Mô tả dạng văn bản các điều kiện (dùng cho tooltip hoặc báo cáo). */
    public static String describe(List<SearchCondition> ds, SearchQueryBuilder.SearchColumns columns) {
        if (ds == null || ds.isEmpty()) return "Không có điều kiện nâng cao";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ds.size(); i++) {
            SearchCondition c = ds.get(i);
            if (i > 0) sb.append(c.getLogic() == Logic.OR ? " HOẶC " : " VÀ ");
            sb.append(pretty(c.moTa(columns.labelOf(c.getFieldKey()))));
        }
        return sb.toString();
    }

    private static String pretty(String text) {
        if (text == null) return "";
        return text.replaceAll("(\\d{4})-(\\d{2})-(\\d{2})", "$3/$2/$1");
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
