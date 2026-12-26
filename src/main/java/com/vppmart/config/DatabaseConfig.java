package com.vppmart.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Cấu hình kết nối CSDL của ứng dụng.
 * Thứ tự ưu tiên: file config/database.properties (người dùng) > database.properties (mặc định trong jar).
 */
public class DatabaseConfig {

    public enum Mode {
        SQL_SERVER("SQL Server"),
        H2_DEMO("H2 Demo (không cần cài đặt)");

        private final String nhan;

        Mode(String nhan) {
            this.nhan = nhan;
        }

        public String getNhan() {
            return nhan;
        }

        @Override
        public String toString() {
            return nhan;
        }
    }

    public enum AuthMode {
        SQL("SQL Server Authentication"),
        WINDOWS("Windows Authentication");

        private final String nhan;

        AuthMode(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String toString() {
            return nhan;
        }
    }

    public static final String DEFAULT_FILE = "config/database.properties";

    private Mode mode = Mode.SQL_SERVER;
    private String host = "localhost";
    private int port = 1433;
    private String databaseName = "QuanLyBanVanPhongPham";
    private String username = "sa";
    private String password = "123456";
    private AuthMode authMode = AuthMode.SQL;
    private boolean encrypt = true;
    private boolean trustServerCertificate = true;

    /** Đường dẫn tương đối/thư mục chứa file H2 demo. */
    private String h2Path = "./data/vppmart";

    public static DatabaseConfig defaults() {
        return new DatabaseConfig();
    }

    /** Đọc cấu hình: mặc định trong classpath, sau đó ghi đè bởi file người dùng (nếu có). */
    public static DatabaseConfig load() {
        DatabaseConfig cfg = new DatabaseConfig();
        Properties props = new Properties();
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/database.properties")) {
            if (in != null) props.load(in);
        } catch (IOException ignored) {
            // dùng mặc định
        }
        Path file = Paths.get(DEFAULT_FILE);
        if (Files.isReadable(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            } catch (IOException ignored) {
                // dùng classpath
            }
        }
        cfg.read(props);
        return cfg;
    }

    public void save() {
        try {
            Path file = Paths.get(DEFAULT_FILE);
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                toProperties().store(out, "VPP Mart - cau hinh ket noi CSDL");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không ghi được file cấu hình: " + e.getMessage(), e);
        }
    }

    public Properties toProperties() {
        Properties p = new Properties();
        p.setProperty("app.db.mode", mode.name());
        p.setProperty("app.db.host", host);
        p.setProperty("app.db.port", String.valueOf(port));
        p.setProperty("app.db.name", databaseName);
        p.setProperty("app.db.user", username);
        p.setProperty("app.db.password", password);
        p.setProperty("app.db.auth", authMode.name());
        p.setProperty("app.db.encrypt", String.valueOf(encrypt));
        p.setProperty("app.db.trustServerCertificate", String.valueOf(trustServerCertificate));
        p.setProperty("app.db.h2Path", h2Path);
        return p;
    }

    private void read(Properties p) {
        String m = p.getProperty("app.db.mode", "SQL_SERVER").trim();
        try {
            mode = Mode.valueOf(m.toUpperCase());
        } catch (IllegalArgumentException e) {
            mode = Mode.SQL_SERVER;
        }
        host = p.getProperty("app.db.host", host).trim();
        try {
            port = Integer.parseInt(p.getProperty("app.db.port", String.valueOf(port)).trim());
        } catch (NumberFormatException ignored) {
            port = 1433;
        }
        databaseName = p.getProperty("app.db.name", databaseName).trim();
        username = p.getProperty("app.db.user", username);
        password = p.getProperty("app.db.password", password);
        String a = p.getProperty("app.db.auth", "SQL").trim();
        try {
            authMode = AuthMode.valueOf(a.toUpperCase());
        } catch (IllegalArgumentException e) {
            authMode = AuthMode.SQL;
        }
        encrypt = Boolean.parseBoolean(p.getProperty("app.db.encrypt", String.valueOf(encrypt)));
        trustServerCertificate = Boolean.parseBoolean(p.getProperty("app.db.trustServerCertificate", String.valueOf(trustServerCertificate)));
        h2Path = p.getProperty("app.db.h2Path", h2Path).trim();
    }

    /** Chuỗi kết nối JDBC tương ứng với chế độ đang chọn. */
    public String getJdbcUrl() {
        if (mode == Mode.H2_DEMO) {
            return "jdbc:h2:" + h2Path + ";MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE";
        }
        StringBuilder sb = new StringBuilder("jdbc:sqlserver://").append(host).append(':').append(port)
                .append(";databaseName=").append(databaseName)
                .append(";encrypt=").append(encrypt)
                .append(";trustServerCertificate=").append(trustServerCertificate)
                .append(";loginTimeout=8");
        if (authMode == AuthMode.WINDOWS) {
            sb.append(";integratedSecurity=true");
        }
        return sb.toString();
    }

    public String getJdbcUser() {
        if (mode == Mode.H2_DEMO) return "sa";
        return authMode == AuthMode.WINDOWS ? "" : username;
    }

    public String getJdbcPassword() {
        if (mode == Mode.H2_DEMO) return "";
        return authMode == AuthMode.WINDOWS ? "" : password;
    }

    public String getDisplayInfo() {
        if (mode == Mode.H2_DEMO) return "H2 Demo — " + h2Path;
        return "SQL Server — " + host + ":" + port + " / " + databaseName;
    }

    public DatabaseConfig copy() {
        DatabaseConfig c = new DatabaseConfig();
        c.mode = mode;
        c.host = host;
        c.port = port;
        c.databaseName = databaseName;
        c.username = username;
        c.password = password;
        c.authMode = authMode;
        c.encrypt = encrypt;
        c.trustServerCertificate = trustServerCertificate;
        c.h2Path = h2Path;
        return c;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public AuthMode getAuthMode() {
        return authMode;
    }

    public void setAuthMode(AuthMode authMode) {
        this.authMode = authMode;
    }

    public boolean isEncrypt() {
        return encrypt;
    }

    public void setEncrypt(boolean encrypt) {
        this.encrypt = encrypt;
    }

    public boolean isTrustServerCertificate() {
        return trustServerCertificate;
    }

    public void setTrustServerCertificate(boolean trustServerCertificate) {
        this.trustServerCertificate = trustServerCertificate;
    }

    public String getH2Path() {
        return h2Path;
    }

    public void setH2Path(String h2Path) {
        this.h2Path = h2Path;
    }
}
