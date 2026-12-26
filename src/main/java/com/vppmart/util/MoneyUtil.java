package com.vppmart.util;

import com.vppmart.common.BusinessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Định dạng và phân tích số tiền (VND) theo kiểu Việt Nam: 1.250.000 ₫. */
public final class MoneyUtil {

    private static final DecimalFormat NUMBER_FMT;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        symbols.setGroupingSeparator('.');
        NUMBER_FMT = new DecimalFormat("#,##0", symbols);
    }

    private MoneyUtil() {
    }

    public static String formatNumber(BigDecimal value) {
        if (value == null) return "0";
        return NUMBER_FMT.format(value.setScale(0, RoundingMode.HALF_UP));
    }

    public static String formatVnd(BigDecimal value) {
        return formatNumber(value) + " ₫";
    }

    /** Rút gọn cho trục biểu đồ: 1,2 tr / 850 k / 2,5 tỷ. */
    public static String formatShort(BigDecimal value) {
        if (value == null) return "0";
        BigDecimal abs = value.abs();
        BigDecimal thousand = BigDecimal.valueOf(1_000);
        BigDecimal million = BigDecimal.valueOf(1_000_000);
        BigDecimal billion = BigDecimal.valueOf(1_000_000_000);
        if (abs.compareTo(billion) >= 0) return trim(value.divide(billion, 1, RoundingMode.HALF_UP)) + " tỷ";
        if (abs.compareTo(million) >= 0) return trim(value.divide(million, 1, RoundingMode.HALF_UP)) + " tr";
        if (abs.compareTo(thousand) >= 0) return trim(value.divide(thousand, 0, RoundingMode.HALF_UP)) + " k";
        return formatNumber(value);
    }

    private static String trim(BigDecimal v) {
        String s = v.stripTrailingZeros().toPlainString();
        return s.replace('.', ',');
    }

    public static String formatInteger(long value) {
        return NUMBER_FMT.format(value);
    }

    /**
     * Phân tích chuỗi tiền người dùng nhập (vd "35.000" / "35000" / "35,000") -> BigDecimal nguyên dương/không âm.
     */
    public static BigDecimal parseVnd(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessException("Vui lòng nhập " + fieldName + ".");
        }
        String cleaned = text.trim()
                .replace("₫", "")
                .replace("đ", "")
                .replace("Đ", "")
                .replaceAll("(?i)vnd", "")
                .replaceAll("[\\s.,]", "");
        if (cleaned.isEmpty() || !cleaned.matches("\\d+")) {
            throw new BusinessException(capitalize(fieldName) + " phải là số nguyên không âm (ví dụ: 35000).");
        }
        try {
            BigDecimal value = new BigDecimal(cleaned).setScale(0, RoundingMode.HALF_UP);
            if (value.compareTo(new BigDecimal("999999999999")) > 0) {
                throw new BusinessException(capitalize(fieldName) + " quá lớn.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BusinessException(capitalize(fieldName) + " không hợp lệ.");
        }
    }

    /** Chuyển số thực từ Excel thành tiền VND (làm tròn về đồng). */
    public static BigDecimal fromExcelNumber(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new BusinessException(capitalize(fieldName) + " không hợp lệ.");
        }
        return BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP);
    }

    public static String formatPercent(BigDecimal percent) {
        if (percent == null) return "0%";
        return percent.stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }

    public static String formatPercent(double percent) {
        return String.format(Locale.US, "%.1f%%", percent).replace('.', ',');
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
