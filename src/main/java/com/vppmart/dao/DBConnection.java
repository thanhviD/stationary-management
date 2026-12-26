package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Điểm truy cập JDBC duy nhất của tầng DAO.
 * Giữ cấu hình kết nối hiện hành (DatabaseConfig) và mở connection cho từng thao tác.
 */
public final class DBConnection {

    private static volatile DatabaseConfig config = DatabaseConfig.load();

    private DBConnection() {
    }

    public static DatabaseConfig getConfig() {
        return config;
    }

    public static void setConfig(DatabaseConfig newConfig) {
        config = newConfig;
    }

    public static void reloadConfig() {
        config = DatabaseConfig.load();
    }

    /** Mở một kết nối mới theo cấu hình hiện hành. Ném DataAccessException nếu không kết nối được. */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(config.getJdbcUrl(), config.getJdbcUser(), config.getJdbcPassword());
        } catch (SQLException e) {
            throw new DataAccessException("Không kết nối được cơ sở dữ liệu: " + e.getMessage(), e);
        }
    }

    public static void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
                // bỏ qua
            }
        }
    }
}
