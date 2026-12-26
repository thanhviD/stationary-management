package com.vppmart.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Băm / kiểm tra mật khẩu bằng SHA-256 (lưu dạng hex 64 ký tự trong cột MatKhau). */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((rawPassword == null ? "" : rawPassword).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thiếu thuật toán SHA-256", e);
        }
    }

    public static boolean verify(String rawPassword, String storedHash) {
        if (storedHash == null || rawPassword == null) return false;
        byte[] a = hash(rawPassword).getBytes(StandardCharsets.UTF_8);
        byte[] b = storedHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
}
