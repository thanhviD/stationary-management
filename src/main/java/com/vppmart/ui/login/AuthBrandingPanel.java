package com.vppmart.ui.login;

import com.vppmart.ui.theme.Icons;
import com.vppmart.ui.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Panel thương hiệu bên trái dùng chung cho hai màn hình xác thực: Đăng nhập (LoginFrame) và Đăng ký (RegisterFrame).
 */
final class AuthBrandingPanel {

    private AuthBrandingPanel() {
    }

    static JPanel create() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x0A2418), getWidth(), getHeight(), new Color(0x1F5A3E)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(getWidth() - 180, -120, 380, 380);
                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillOval(-160, getHeight() - 240, 360, 360);
                g2.setColor(new Color(245, 158, 11, 26));
                g2.fillOval(getWidth() - 130, getHeight() - 150, 230, 230);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(470, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(44, 46, 34, 42));

        // Logo + tên ứng dụng
        JPanel brandRow = new JPanel(new BorderLayout(12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(400, 56));
        JLabel logo = new JLabel(Icons.logo(46));
        JPanel nameBox = new JPanel();
        nameBox.setOpaque(false);
        nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("VPP Mart");
        name.setFont(UITheme.bold(25));
        name.setForeground(Color.WHITE);
        JLabel tag = new JLabel("VĂN PHÒNG PHẨM");
        tag.setFont(UITheme.bold(10));
        tag.setForeground(new Color(0x9FC0AF));
        nameBox.add(name);
        nameBox.add(tag);
        brandRow.add(logo, BorderLayout.WEST);
        brandRow.add(nameBox, BorderLayout.CENTER);
        p.add(brandRow);

        p.add(Box.createVerticalStrut(74));

        JLabel eyebrow = new JLabel("PHẦN MỀM QUẢN LÝ BÁN HÀNG");
        eyebrow.setFont(UITheme.bold(11));
        eyebrow.setForeground(UITheme.ACCENT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(eyebrow);
        p.add(Box.createVerticalStrut(10));

        JLabel headline = new JLabel("<html><body style='width: 360px'>Quản lý bán<br>"
                + "<span style='color:#9FE3BE'>văn phòng phẩm</span></body></html>");
        headline.setFont(UITheme.bold(31));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(headline);
        p.add(Box.createVerticalStrut(14));

        JLabel desc = new JLabel("<html><body style='width: 350px; line-height: 1.45'>"
                + "Giải pháp toàn diện cho cửa hàng văn phòng phẩm: bán hàng nhanh, quản lý kho thông minh, "
                + "thống kê trực quan và báo cáo chuyên nghiệp.</body></html>");
        desc.setFont(UITheme.regular(13));
        desc.setForeground(new Color(0xBFD8CB));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(desc);

        p.add(Box.createVerticalStrut(30));

        String[] features = {
                "Bán hàng nhanh với giỏ hàng, giảm giá và in hóa đơn",
                "Quản lý nhập hàng, tồn kho và cảnh báo sắp hết",
                "Tìm kiếm nâng cao AND/OR trên mọi danh mục",
                "Thống kê doanh thu, lợi nhuận bằng biểu đồ trực quan",
                "Nhập / xuất Excel và báo cáo PDF chuyên nghiệp"
        };
        for (String f : features) {
            JPanel row = new JPanel();
            row.setOpaque(false);
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel check = new JLabel(Icons.of("check", 15, new Color(0x9FE3BE)));
            JLabel text = new JLabel(f);
            text.setFont(UITheme.regular(13));
            text.setForeground(new Color(0xE3F0E8));
            row.add(check);
            row.add(Box.createHorizontalStrut(10));
            row.add(text);
            row.add(Box.createHorizontalGlue());
            p.add(row);
            p.add(Box.createVerticalStrut(13));
        }

        p.add(Box.createVerticalGlue());
        JLabel version = new JLabel("Phiên bản 1.0  •  Java Swing  •  SQL Server / H2");
        version.setFont(UITheme.regular(11));
        version.setForeground(new Color(0x7E9C8B));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(version);
        return p;
    }
}
