package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.config.DatabaseConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Khởi tạo CSDL: tạo 9 bảng + nạp dữ liệu mẫu (schema.sql, data.template.sql)
 * khi CSDL chưa có bảng SanPham. Hoạt động với cả SQL Server và H2.
 */
public final class DatabaseInitializer {

    public enum InitResult {
        ALREADY_INITIALIZED,
        INITIALIZED
    }

    private static final Pattern TOKEN = Pattern.compile(
            "\\{\\{(TODAY_MINUS_MINUTES|NOW_MINUS_MINUTES|NOW_MINUS_HOURS|NOW_MINUS_DAYS|DATE_MINUS_DAYS):(\\d+)\\}\\}");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DatabaseInitializer() {
    }

    /**
     * Bảo đảm CSDL đã có bảng; nếu chưa thì tự tạo schema + nạp dữ liệu mẫu.
     * Sau đó luôn cập nhật thủ tục lưu trữ sp_DangKyTaiKhoan theo loại CSDL đang dùng (SQL Server / H2).
     */
    public static InitResult ensureSchema() {
        try (Connection conn = DBConnection.getConnection()) {
            InitResult result = InitResult.ALREADY_INITIALIZED;
            if (!isInitialized(conn)) {
                runScript(conn, "/db/schema.sql", false);
                runScript(conn, "/db/data.template.sql", true);
                result = InitResult.INITIALIZED;
            }
            ensureProcedures(conn);
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Không kiểm tra/khởi tạo được CSDL: " + e.getMessage(), e);
        }
    }

    /**
     * Cài đặt/cập nhật thủ tục lưu trữ dùng cho đăng ký tài khoản (CallableStatement):
     * SQL Server dùng script T-SQL, H2 Demo dùng CREATE ALIAS trỏ tới lớp Java StoredProcedures.
     */
    private static void ensureProcedures(Connection conn) {
        String script = DBConnection.getConfig().getMode() == DatabaseConfig.Mode.H2_DEMO
                ? "/db/procedures_h2.sql"
                : "/db/procedures_sqlserver.sql";
        runScript(conn, script, false);
    }

    /** Kiểm tra bảng SanPham đã tồn tại trong CSDL hay chưa. */
    public static boolean isInitialized(Connection conn) {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_NAME) = 'SANPHAM'";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Không đọc được thông tin schema: " + e.getMessage(), e);
        }
    }

    private static void runScript(Connection conn, String resource, boolean replaceTokens) {
        String script = readResource(resource);
        if (replaceTokens) {
            script = applyTokens(script, LocalDateTime.now());
        }
        List<String> statements = SqlScriptRunner.splitStatements(script);
        SQLException firstError = null;
        try (Statement st = conn.createStatement()) {
            for (String sql : statements) {
                try {
                    st.execute(sql);
                } catch (SQLException e) {
                    if (firstError == null) firstError = e;
                    // Tiếp tục với các câu còn lại để CSDL không bị dở dang nếu chỉ 1 câu lỗi tạm thời
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi chạy script " + resource + ": " + e.getMessage(), e);
        }
        if (firstError != null) {
            throw new DataAccessException("Lỗi khi chạy script " + resource + ": " + firstError.getMessage(), firstError);
        }
    }

    private static String readResource(String resource) {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) throw new DataAccessException("Không tìm thấy tài nguyên: " + resource);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Không đọc được tài nguyên: " + resource, e);
        }
    }

    /** Thay token ngày giờ tương đối trong data.template.sql bằng giá trị cụ thể tại thời điểm chạy. */
    public static String applyTokens(String text, LocalDateTime now) {
        Matcher m = TOKEN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String kind = m.group(1);
            int n = Integer.parseInt(m.group(2));
            String replacement;
            if (kind.equals("DATE_MINUS_DAYS")) {
                replacement = "'" + now.minusDays(n).format(DATE_FMT) + "'";
            } else {
                LocalDateTime value = switch (kind) {
                    case "TODAY_MINUS_MINUTES" -> todayMinusMinutes(now, n);
                    case "NOW_MINUS_MINUTES" -> now.minusMinutes(n);
                    case "NOW_MINUS_HOURS" -> now.minusHours(n);
                    default -> now.minusDays(n);
                };
                replacement = "'" + value.format(DATE_TIME_FMT) + "'";
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Mốc thời gian của các hóa đơn "hôm nay": bình thường là now - n phút; nếu phép trừ vượt qua nửa đêm
     * (CSDL được nạp lúc rạng sáng) thì co về trong khoảng đã trôi qua của ngày hôm nay theo tỷ lệ 60/(60+n),
     * bảo đảm mọi hóa đơn "hôm nay" luôn nằm trong ngày hiện tại và không ở tương lai.
     */
    static LocalDateTime todayMinusMinutes(LocalDateTime now, int n) {
        LocalDateTime normal = now.minusMinutes(n);
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        if (!normal.isBefore(startOfDay)) {
            return normal;
        }
        long elapsedSeconds = java.time.Duration.between(startOfDay, now).getSeconds();
        long scaled = (long) (elapsedSeconds * 60.0 / (60.0 + n));
        return startOfDay.plusSeconds(Math.max(0L, Math.min(elapsedSeconds, scaled)));
    }
}
