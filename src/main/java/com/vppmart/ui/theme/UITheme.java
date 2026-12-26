package com.vppmart.ui.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Bảng màu, phông chữ và thiết lập giao diện chung (FlatLaf) cho toàn bộ ứng dụng VPP Mart.
 * Tông xanh lá: PRIMARY #2F6B4F, nền #F3F6F4, sidebar tối #0E2A1E, điểm nhấn #F59E0B.
 */
public final class UITheme {

    private UITheme() {
    }

    // ---------------------------------------------------------------- màu sắc
    public static final Color PRIMARY = new Color(0x2F6B4F);
    public static final Color PRIMARY_DARK = new Color(0x1F5138);
    public static final Color PRIMARY_DARKER = new Color(0x163D2A);
    public static final Color PRIMARY_LIGHT = new Color(0xE8F1EC);
    public static final Color PRIMARY_SOFT = new Color(0xD3E6DB);

    public static final Color SIDEBAR = new Color(0x0E2A1E);
    public static final Color SIDEBAR_HOVER = new Color(0x173D2C);
    public static final Color SIDEBAR_ACTIVE = new Color(0x1F5138);
    public static final Color SIDEBAR_TEXT = new Color(0xC9D8CF);
    public static final Color SIDEBAR_MUTED = new Color(0x86A092);

    public static final Color BG = new Color(0xF3F6F4);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xDDE5E0);
    public static final Color BORDER_SOFT = new Color(0xEBF0ED);
    public static final Color TEXT = new Color(0x1F2A24);
    public static final Color MUTED = new Color(0x6B7C73);
    public static final Color FAINT = new Color(0x9AA9A1);

    public static final Color ACCENT = new Color(0xF59E0B);
    public static final Color ACCENT_BG = new Color(0xFEF3C7);
    public static final Color ACCENT_TEXT = new Color(0xB45309);

    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_BG = new Color(0xFEE2E2);
    public static final Color DANGER_TEXT = new Color(0xB91C1C);

    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_BG = new Color(0xDCFCE7);
    public static final Color SUCCESS_TEXT = new Color(0x166534);

    public static final Color INFO = new Color(0x1D4ED8);
    public static final Color INFO_BG = new Color(0xDBEAFE);
    public static final Color INFO_TEXT = new Color(0x1E40AF);

    public static final Color GRAY_BG = new Color(0xF1F5F3);
    public static final Color TABLE_HEADER = new Color(0xF4F7F5);
    public static final Color TABLE_ALT = new Color(0xFAFCFB);
    public static final Color SELECTION = new Color(0xE3F0E8);

    public static final String FONT_FAMILY = "Segoe UI";

    // ---------------------------------------------------------------- phông chữ
    public static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, Math.round(size));
    }

    public static Font regular(float size) {
        return font(Font.PLAIN, size);
    }

    public static Font bold(float size) {
        return font(Font.BOLD, size);
    }

    /** Thiết lập FlatLaf + các thiết lập mặc định. Gọi một lần khi khởi động ứng dụng. */
    public static void setup() {
        // Font mặc định (đặt trước khi setup để FlatLaf áp dụng cho toàn bộ component)
        UIManager.put("defaultFont", new FontUIResource(font(Font.PLAIN, 13)));

        FlatLightLaf.setup();

        // Bo góc + thông số chung
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.focusColor", new ColorUIResource(PRIMARY));
        UIManager.put("Component.borderColor", new ColorUIResource(BORDER));
        UIManager.put("Component.disabledBorderColor", new ColorUIResource(BORDER_SOFT));
        UIManager.put("Component.accentColor", new ColorUIResource(PRIMARY));
        UIManager.put("Component.focusedBorderColor", new ColorUIResource(PRIMARY));
        UIManager.put("Component.linkColor", new ColorUIResource(PRIMARY));

        // Panel / Label / Button
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("Label.disabledForeground", new ColorUIResource(FAINT));
        UIManager.put("Button.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Button.disabledText", new ColorUIResource(FAINT));
        UIManager.put("ToggleButton.font", new FontUIResource(font(Font.PLAIN, 13)));

        // Nhập liệu
        UIManager.put("TextField.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", new ColorUIResource(TEXT));
        UIManager.put("TextField.placeholderForeground", new ColorUIResource(FAINT));
        UIManager.put("PasswordField.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("TextArea.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("FormattedTextField.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("ComboBox.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(PRIMARY_LIGHT));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("CheckBox.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("CheckBox.background", new ColorUIResource(CARD));
        UIManager.put("RadioButton.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Spinner.font", new FontUIResource(font(Font.PLAIN, 13)));

        // Bảng
        UIManager.put("Table.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Table.rowHeight", 42);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.gridColor", new ColorUIResource(BORDER_SOFT));
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.alternateRowColor", new ColorUIResource(TABLE_ALT));
        UIManager.put("Table.selectionBackground", new ColorUIResource(SELECTION));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("Table.focusCellHighlightBorder", null);
        UIManager.put("TableHeader.background", new ColorUIResource(TABLE_HEADER));
        UIManager.put("TableHeader.foreground", new ColorUIResource(MUTED));
        UIManager.put("TableHeader.font", new FontUIResource(font(Font.BOLD, 12)));
        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.separatorColor", new ColorUIResource(BORDER_SOFT));
        UIManager.put("TableHeader.bottomSeparatorColor", new ColorUIResource(BORDER));

        // Thanh cuộn
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 10);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", new ColorUIResource(0xF1F5F2));
        UIManager.put("ScrollBar.thumb", new ColorUIResource(0xC7D3CC));
        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("ScrollPane.borderColor", new ColorUIResource(BORDER_SOFT));

        // Tab
        UIManager.put("TabbedPane.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("TabbedPane.background", new ColorUIResource(GRAY_BG));
        UIManager.put("TabbedPane.underlineColor", new ColorUIResource(PRIMARY));
        UIManager.put("TabbedPane.focusColor", new ColorUIResource(PRIMARY));
        UIManager.put("TabbedPane.tabHeight", 42);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("TabbedPane.tabSeparatorsFullHeight", true);
        UIManager.put("TabbedPane.hasFullBorder", false);

        // Menu
        UIManager.put("MenuBar.background", Color.WHITE);
        UIManager.put("MenuBar.borderColor", new ColorUIResource(BORDER));
        UIManager.put("MenuBar.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Menu.selectionBackground", new ColorUIResource(PRIMARY_LIGHT));
        UIManager.put("Menu.selectionForeground", new ColorUIResource(PRIMARY_DARK));
        UIManager.put("Menu.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("MenuItem.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(PRIMARY_LIGHT));
        UIManager.put("MenuItem.selectionForeground", new ColorUIResource(PRIMARY_DARK));
        UIManager.put("PopupMenu.borderColor", new ColorUIResource(BORDER));
        UIManager.put("PopupMenu.background", Color.WHITE);

        // Hộp thoại / thông báo
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("OptionPane.messageFont", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(font(Font.BOLD, 13)));
        UIManager.put("OptionPane.buttonPadding", 14);
        UIManager.put("OptionPane.okButtonText", "Đồng ý");
        UIManager.put("OptionPane.cancelButtonText", "Hủy bỏ");
        UIManager.put("OptionPane.yesButtonText", "Có");
        UIManager.put("OptionPane.noButtonText", "Không");
        UIManager.put("OptionPane.titleText", "Thông báo");
        UIManager.put("OptionPane.messageDialogTitle", "Thông báo");
        UIManager.put("OptionPane.inputDialogTitle", "Nhập liệu");
        UIManager.put("OptionPane.errorIcon", UIManager.getIcon("OptionPane.errorIcon"));
        UIManager.put("FileChooser.openButtonText", "Chọn");
        UIManager.put("FileChooser.saveButtonText", "Lưu");
        UIManager.put("FileChooser.cancelButtonText", "Hủy bỏ");
        UIManager.put("FileChooser.openDialogTitleText", "Mở tệp");
        UIManager.put("FileChooser.saveDialogTitleText", "Lưu tệp");
        UIManager.put("FileChooser.fileNameLabelText", "Tên tệp:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Kiểu tệp:");
        UIManager.put("FileChooser.lookInLabelText", "Thư mục:");
        UIManager.put("FileChooser.acceptAllFileFilterText", "Tất cả tệp");
        UIManager.put("FileChooser.openButtonToolTipText", "Mở tệp đã chọn");
        UIManager.put("FileChooser.cancelButtonToolTipText", "Đóng hộp thoại");
        UIManager.put("FileChooser.newFolderButtonText", "Tạo thư mục");
        UIManager.put("FileChooser.upFolderToolTipText", "Lên thư mục cha");
        UIManager.put("FileChooser.homeFolderToolTipText", "Thư mục người dùng");
        UIManager.put("FileChooser.listViewButtonToolTipText", "Dạng danh sách");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "Dạng chi tiết");

        // Tooltip
        UIManager.put("ToolTip.background", new ColorUIResource(0x1F2A24));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", new FontUIResource(font(Font.PLAIN, 12)));

        // Tree
        UIManager.put("Tree.font", new FontUIResource(font(Font.PLAIN, 13)));
        UIManager.put("Tree.rowHeight", 32);
        UIManager.put("Tree.selectionBackground", new ColorUIResource(PRIMARY_LIGHT));
        UIManager.put("Tree.selectionForeground", new ColorUIResource(PRIMARY_DARK));
        UIManager.put("Tree.background", Color.WHITE);
        UIManager.put("Tree.selectionBorderColor", new ColorUIResource(PRIMARY_LIGHT));

        // TitledBorder / Separator
        UIManager.put("Separator.foreground", new ColorUIResource(BORDER_SOFT));
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(MUTED));
    }
}
