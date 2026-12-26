package com.vppmart.ui.common;

import com.vppmart.ui.theme.UITheme;

import java.awt.Color;

/** Ánh xạ nhãn trạng thái (tiếng Việt) → màu chữ/nền cho "pill badge". */
public final class Badges {

    private Badges() {
    }

    public record Badge(String text, Color fg, Color bg) {
    }

    public static Badge green(String text) {
        return new Badge(text, UITheme.SUCCESS_TEXT, UITheme.SUCCESS_BG);
    }

    public static Badge red(String text) {
        return new Badge(text, UITheme.DANGER_TEXT, UITheme.DANGER_BG);
    }

    public static Badge amber(String text) {
        return new Badge(text, UITheme.ACCENT_TEXT, UITheme.ACCENT_BG);
    }

    public static Badge blue(String text) {
        return new Badge(text, UITheme.INFO_TEXT, UITheme.INFO_BG);
    }

    public static Badge primary(String text) {
        return new Badge(text, UITheme.PRIMARY_DARK, UITheme.PRIMARY_LIGHT);
    }

    public static Badge gray(String text) {
        return new Badge(text, UITheme.MUTED, UITheme.GRAY_BG);
    }

    /** Tự nhận diện nhãn trạng thái thường gặp trong hệ thống. */
    public static Badge of(String text) {
        if (text == null) return gray("");
        return switch (text.trim()) {
            case "Hoàn thành", "Đang kinh doanh", "Đang hoạt động", "Đang hợp tác", "Đang làm việc",
                 "Đã nhập", "Ổn định", "Còn hàng", "Đang sử dụng", "Đang bán" -> green(text);
            case "Đã hủy", "Hết hàng", "Ngừng kinh doanh", "Ngừng hoạt động", "Ngừng hợp tác",
                 "Đã khóa", "Ngừng bán", "Ngừng sử dụng" -> red(text);
            case "Sắp hết", "Chậm bán" -> amber(text);
            case "Bán buôn", "Quản lý" -> blue(text);
            case "Bán lẻ", "Nhân viên" -> gray(text);
            default -> gray(text);
        };
    }
}
