package com.vppmart.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Nạp icon SVG (FlatLaf Extras) và ảnh sản phẩm PNG từ classpath hoặc thư mục dữ liệu. */
public final class Icons {

    private Icons() {
    }

    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

    /** Icon SVG theo tên (không gồm phần mở rộng), với màu mặc định. */
    public static FlatSVGIcon of(String name, int size) {
        return of(name, size, null);
    }

    /** Icon SVG theo tên, tô lại toàn bộ nét vẽ bằng màu chỉ định (null = giữ màu gốc). */
    public static FlatSVGIcon of(String name, int size, Color color) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", size, size);
        if (color != null) {
            icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color));
        }
        return icon;
    }

    /** Icon trắng (dùng cho nút có nền đậm / thanh bên tối). */
    public static FlatSVGIcon white(String name, int size) {
        return of(name, size, Color.WHITE);
    }

    /**
     * Ảnh sản phẩm (PNG) theo đường dẫn lưu trong CSDL.
     * Ưu tiên classpath (vd "images/products/sp01.png"), sau đó tới file trên đĩa (ảnh người dùng tự thêm).
     */
    public static ImageIcon productImage(String path, int width, int height) {
        if (path == null || path.isBlank()) return null;
        String key = path + "@" + width + "x" + height;
        ImageIcon cached = CACHE.get(key);
        if (cached != null) return cached;
        try {
            byte[] data = null;
            String resource = path.startsWith("/") ? path : "/" + path;
            try (InputStream in = Icons.class.getResourceAsStream(resource)) {
                if (in != null) data = in.readAllBytes();
            }
            if (data == null) {
                File f = new File(path);
                if (f.isFile()) data = java.nio.file.Files.readAllBytes(f.toPath());
            }
            if (data == null) return null;
            BufferedImage raw = ImageIO.read(new java.io.ByteArrayInputStream(data));
            if (raw == null) return null;
            Image scaled = raw.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(scaled, 0, 0, null);
            g2.dispose();
            ImageIcon icon = new ImageIcon(out);
            CACHE.put(key, icon);
            return icon;
        } catch (Exception e) {
            return null;
        }
    }

    /** Ảnh giữ chỗ khi sản phẩm chưa có ảnh: biểu tượng hộp trên nền nhạt. */
    public static ImageIcon placeholder(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UITheme.PRIMARY_LIGHT);
        g2.fillRoundRect(0, 0, width, height, 14, 14);
        int s = Math.min(width, height) / 2;
        g2.drawImage(of("image", s, UITheme.PRIMARY).getImage(), (width - s) / 2, (height - s) / 2, null);
        g2.dispose();
        return new ImageIcon(img);
    }

    /** Vẽ logo VPP Mart (hình vuông bo góc xanh lá + chữ V trắng) kích thước tuỳ ý. */
    public static ImageIcon logo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(UITheme.PRIMARY);
        g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.bold(size * 0.52f));
        String text = "V";
        java.awt.FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(text)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent() + Math.round(size * 0.02f);
        g2.drawString(text, x, y);
        g2.setColor(UITheme.ACCENT);
        int dot = Math.max(4, size / 6);
        g2.fillOval(size - dot - Math.max(3, size / 12), Math.max(3, size / 12), dot, dot);
        g2.dispose();
        return new ImageIcon(img);
    }
}
