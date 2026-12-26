package com.vppmart.ui.common;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.components.DatePickerSettings.DateArea;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Ô chọn ngày (LGoodDatePicker) đã Việt hóa định dạng dd/MM/yyyy và đồng bộ màu thương hiệu. */
public class DatePickerField extends JPanel {

    private final DatePicker picker;

    public DatePickerField() {
        this(true);
    }

    public DatePickerField(boolean allowEmpty) {
        super(new BorderLayout());
        setOpaque(false);
        DatePickerSettings s = new DatePickerSettings(new Locale("vi", "VN"));
        s.setFormatForDatesCommonEra(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        s.setAllowEmptyDates(allowEmpty);
        s.setFontValidDate(UITheme.regular(13));
        s.setFontInvalidDate(UITheme.regular(13));
        s.setFontVetoedDate(UITheme.regular(13));
        s.setFontCalendarDateLabels(UITheme.regular(13));
        s.setFontCalendarWeekdayLabels(UITheme.bold(12));
        s.setFontCalendarWeekNumberLabels(UITheme.regular(12));
        s.setFontMonthAndYearMenuLabels(UITheme.bold(13));
        s.setFontMonthAndYearNavigationButtons(UITheme.bold(13));
        s.setFontTodayLabel(UITheme.bold(13));
        s.setFontClearLabel(UITheme.regular(13));
        s.setColor(DateArea.TextFieldBackgroundValidDate, Color.WHITE);
        s.setColor(DateArea.TextFieldBackgroundInvalidDate, new Color(0xFFF1F1));
        s.setColor(DateArea.TextFieldBackgroundVetoedDate, new Color(0xF3F6F4));
        s.setColor(DateArea.DatePickerTextValidDate, UITheme.TEXT);
        s.setColor(DateArea.DatePickerTextInvalidDate, UITheme.DANGER);
        s.setColor(DateArea.CalendarBackgroundSelectedDate, UITheme.PRIMARY);
        s.setColor(DateArea.CalendarDefaultBackgroundHighlightedDates, UITheme.PRIMARY_LIGHT);
        s.setColor(DateArea.CalendarDefaultTextHighlightedDates, UITheme.PRIMARY_DARK);
        s.setColor(DateArea.CalendarBorderSelectedDate, UITheme.PRIMARY);
        s.setColor(DateArea.CalendarTextNormalDates, UITheme.TEXT);
        s.setColor(DateArea.CalendarTextWeekdays, UITheme.MUTED);
        s.setColor(DateArea.CalendarTextWeekNumbers, UITheme.FAINT);
        s.setColor(DateArea.BackgroundOverallCalendarPanel, Color.WHITE);
        s.setColor(DateArea.BackgroundMonthAndYearMenuLabels, UITheme.PRIMARY_LIGHT);
        s.setColor(DateArea.TextMonthAndYearMenuLabels, UITheme.PRIMARY_DARK);
        s.setColor(DateArea.BackgroundMonthAndYearNavigationButtons, UITheme.PRIMARY_LIGHT);
        s.setColor(DateArea.TextMonthAndYearNavigationButtons, UITheme.PRIMARY_DARK);
        s.setColor(DateArea.BackgroundTodayLabel, UITheme.PRIMARY_LIGHT);
        s.setColor(DateArea.TextTodayLabel, UITheme.PRIMARY_DARK);
        s.setColor(DateArea.BackgroundClearLabel, UITheme.GRAY_BG);
        s.setColor(DateArea.TextClearLabel, UITheme.MUTED);
        s.setColor(DateArea.BackgroundCalendarPanelLabelsOnHover, UITheme.PRIMARY_SOFT);
        s.setColor(DateArea.TextCalendarPanelLabelsOnHover, UITheme.PRIMARY_DARK);
        s.setVisibleClearButton(allowEmpty);
        s.setVisibleTodayButton(true);
        s.setSizeTextFieldMinimumWidth(110);

        picker = new DatePicker(s);
        javax.swing.JTextField tf = picker.getComponentDateTextField();
        tf.setOpaque(false);
        tf.setFont(UITheme.regular(13));
        tf.setPreferredSize(new Dimension(104, 34));
        tf.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 4));
        tf.putClientProperty(com.formdev.flatlaf.FlatClientProperties.PLACEHOLDER_TEXT, "dd/MM/yyyy");
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                repaint();
            }
        });
        javax.swing.JButton toggle = picker.getComponentToggleCalendarButton();
        toggle.setText("");
        toggle.setIcon(com.vppmart.ui.theme.Icons.of("calendar", 16, UITheme.PRIMARY));
        toggle.setToolTipText("Chọn ngày từ lịch");
        toggle.setCursor(Components.HAND);
        toggle.setFocusPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        toggle.setPreferredSize(new Dimension(32, 34));
        picker.setOpaque(false);
        picker.setPreferredSize(new Dimension(140, 36));
        add(picker, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        try {
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            boolean focus = picker.getComponentDateTextField().hasFocus();
            g2.setColor(focus ? UITheme.PRIMARY : UITheme.BORDER);
            g2.setStroke(new java.awt.BasicStroke(focus ? 1.5f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    public LocalDate getDate() {
        return picker.getDate();
    }

    public void setDate(LocalDate date) {
        picker.setDate(date);
    }

    public void clear() {
        picker.clear();
    }

    public DatePicker getPicker() {
        return picker;
    }
}
