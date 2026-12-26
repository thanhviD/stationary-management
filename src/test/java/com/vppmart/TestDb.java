package com.vppmart;

import com.vppmart.config.DatabaseConfig;
import com.vppmart.dao.DBConnection;
import com.vppmart.dao.DatabaseInitializer;

/** Tiện ích test: tạo CSDL H2 trong bộ nhớ (chế độ MSSQLServer) + nạp schema/dữ liệu mẫu. */
public final class TestDb {

    private static int counter = 0;

    private TestDb() {
    }

    /** Tạo một CSDL H2 in-memory mới hoàn toàn và khởi tạo schema + seed. */
    public static void reset() {
        DatabaseConfig cfg = DatabaseConfig.defaults();
        cfg.setMode(DatabaseConfig.Mode.H2_DEMO);
        cfg.setH2Path("mem:vpp_test_" + (++counter) + ";DB_CLOSE_DELAY=-1");
        DBConnection.setConfig(cfg);
        DatabaseInitializer.ensureSchema();
    }
}
