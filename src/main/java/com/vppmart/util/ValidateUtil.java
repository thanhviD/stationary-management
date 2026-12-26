package com.vppmart.util;

import com.vppmart.common.BusinessException;

import java.util.regex.Pattern;

/** Các hàm kiểm tra dữ liệu đầu vào dùng chung cho tầng BUS. */
public final class ValidateUtil {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHARS = Pattern.compile("^[0-9+().\\- ]+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._]{3,30}$");

    private ValidateUtil() {
    }

    /** Bắt buộc có nội dung; trả về chuỗi đã trim. */
    public static String requireText(String value, String fieldName, int maxLen) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException("Vui lòng nhập " + fieldName + ".");
        }
        String v = value.trim();
        if (v.length() > maxLen) {
            throw new BusinessException(capitalize(fieldName) + " không được vượt quá " + maxLen + " ký tự.");
        }
        return v;
    }

    /** Không bắt buộc; rỗng -> null. */
    public static String optionalText(String value, String fieldName, int maxLen) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        if (v.length() > maxLen) {
            throw new BusinessException(capitalize(fieldName) + " không được vượt quá " + maxLen + " ký tự.");
        }
        return v;
    }

    public static String phone(String value, boolean required, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            if (required) throw new BusinessException("Vui lòng nhập " + fieldName + ".");
            return null;
        }
        String v = value.trim();
        if (v.length() > 20 || !PHONE_CHARS.matcher(v).matches()) {
            throw new BusinessException(capitalize(fieldName) + " không hợp lệ (chỉ gồm số, dấu chấm, khoảng trắng, dấu +).");
        }
        long digits = v.chars().filter(Character::isDigit).count();
        if (digits < 9 || digits > 12) {
            throw new BusinessException(capitalize(fieldName) + " phải có từ 9 đến 12 chữ số.");
        }
        return v;
    }

    /** Email không bắt buộc; nếu nhập thì phải đúng định dạng. */
    public static String email(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        String v = value.trim();
        if (v.length() > 100 || !EMAIL.matcher(v).matches()) {
            throw new BusinessException("Email không hợp lệ (ví dụ: ten@domain.com).");
        }
        return v;
    }

    /** Tên đăng nhập: 3-30 ký tự, chữ không dấu, số, dấu chấm hoặc gạch dưới. */
    public static String username(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException("Vui lòng nhập tên đăng nhập.");
        }
        String v = value.trim();
        if (!USERNAME.matcher(v).matches()) {
            throw new BusinessException("Tên đăng nhập phải dài 3-30 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới.");
        }
        return v;
    }

    public static String password(String value, boolean required, String fieldName) {
        if (value == null || value.isEmpty()) {
            if (required) throw new BusinessException("Vui lòng nhập " + fieldName + ".");
            return null;
        }
        if (value.length() < 6) {
            throw new BusinessException(capitalize(fieldName) + " phải có ít nhất 6 ký tự.");
        }
        if (value.length() > 50) {
            throw new BusinessException(capitalize(fieldName) + " không được vượt quá 50 ký tự.");
        }
        return value;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
