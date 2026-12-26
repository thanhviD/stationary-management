package com.vppmart;

import com.vppmart.config.DatabaseBootstrap;
import com.vppmart.ui.common.ConnectionSettingsDialog;
import com.vppmart.ui.login.LoginFrame;
import com.vppmart.ui.theme.UITheme;

import javax.swing.SwingUtilities;

/**
 * Điểm khởi chạy ứng dụng "Quản lý bán văn phòng phẩm - VPP Mart".
 * 1) Thiết lập giao diện FlatLaf; 2) Kết nối CSDL (SQL Server hoặc H2 Demo), tự khởi tạo schema nếu trống;
 * 3) Mở màn hình đăng nhập.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("flatlaf.useWindowDecorations", "false");
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        UITheme.setup();

        boolean connected = false;
        while (!connected) {
            try {
                DatabaseBootstrap.ensureSchema();
                connected = true;
            } catch (Exception ex) {
                String error = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                String phuDe = "Không thể kết nối cơ sở dữ liệu theo cấu hình hiện tại ("
                        + DatabaseBootstrap.currentConfig().getDisplayInfo()
                        + "). Vui lòng kiểm tra dịch vụ SQL Server/chuỗi kết nối, hoặc dùng H2 Demo để chạy ngay mà không cần cài đặt.";
                connected = ConnectionSettingsDialog.showDialog(null, "Chưa kết nối được cơ sở dữ liệu", phuDe, error, false);
                if (!connected) {
                    System.exit(0);
                    return;
                }
            }
        }

        new LoginFrame().setVisible(true);
    }
}
