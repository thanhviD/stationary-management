package com.vppmart.config;

import com.vppmart.dao.DBConnection;
import com.vppmart.dao.DatabaseInitializer;

/**
 * Cầu nối giữa tầng giao diện và tầng DAO cho việc cấu hình/kết nối CSDL.
 * Nhờ lớp này, UI không cần import trực tiếp com.vppmart.dao (giữ đúng quy tắc kiến trúc phân lớp).
 */
public final class DatabaseBootstrap {

    private DatabaseBootstrap() {
    }

    public static DatabaseConfig currentConfig() {
        return DBConnection.getConfig();
    }

    public static void setConfig(DatabaseConfig config) {
        DBConnection.setConfig(config);
    }

    /** Bảo đảm kết nối được và CSDL đã có schema + dữ liệu mẫu. Trả về true nếu vừa khởi tạo mới. */
    public static boolean ensureSchema() {
        return DatabaseInitializer.ensureSchema() == DatabaseInitializer.InitResult.INITIALIZED;
    }
}
