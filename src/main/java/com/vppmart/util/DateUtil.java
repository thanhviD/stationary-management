package com.vppmart.util;

import com.vppmart.common.BusinessException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Các hàm định dạng / phân tích ngày giờ thống nhất toàn ứng dụng. */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final DateTimeFormatter FULL_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy");
    public static final DateTimeFormatter FILE_STAMP_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
    public static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");

    private DateUtil() {
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    public static String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.toLocalDate().format(DATE_FMT);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_FMT);
    }

    public static String formatShortDate(LocalDate date) {
        return date == null ? "" : date.format(SHORT_DATE_FMT);
    }

    /** Chấp nhận dd/MM/yyyy hoặc yyyy-MM-dd. */
    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessException("Vui lòng nhập ngày (định dạng dd/MM/yyyy).");
        }
        String v = text.trim();
        try {
            if (v.matches("\\d{4}-\\d{2}-\\d{2}")) return LocalDate.parse(v);
            return LocalDate.parse(v, DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Ngày không hợp lệ (định dạng dd/MM/yyyy): " + v);
        }
    }
}
