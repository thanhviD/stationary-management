package com.vppmart.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

/** Tiện ích dùng chung cho các lớp DAO (ánh xạ kiểu dữ liệu, LIKE pattern, khóa tự sinh). */
final class DaoSupport {

    private DaoSupport() {
    }

    /** Tạo mẫu LIKE '%TỪ KHÓA%' đã escape ký tự đại diện và chuyển chữ hoa. */
    static String likePattern(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toUpperCase(Locale.ROOT);
        String escaped = kw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
        return "%" + escaped + "%";
    }

    static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    static int generatedKey(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
            throw new SQLException("Không lấy được khóa tự sinh sau khi INSERT.");
        }
    }

    static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static LocalDate getLocalDate(ResultSet rs, String column) throws SQLException {
        java.sql.Date d = rs.getDate(column);
        return d == null ? null : d.toLocalDate();
    }

    static LocalDateTime getLocalDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts == null ? null : ts.toLocalDateTime();
    }

    static Object dbDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }

    static Object dbDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : Timestamp.valueOf(dateTime);
    }
}
