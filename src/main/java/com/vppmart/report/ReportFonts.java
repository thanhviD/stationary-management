package com.vppmart.report;

import java.awt.Font;
import java.io.InputStream;

/** Nạp font Noto Sans (hỗ trợ đầy đủ tiếng Việt) từ resources cho báo cáo xem trước/in/PDF. */
final class ReportFonts {

    static final Font REGULAR;
    static final Font BOLD;

    static {
        Font regular = null;
        Font bold = null;
        try {
            regular = load("/fonts/NotoSans-Regular.ttf");
            bold = load("/fonts/NotoSans-Bold.ttf");
        } catch (Exception e) {
            // fallback font hệ thống nếu thiếu resource
        }
        if (regular == null) regular = new Font("Segoe UI", Font.PLAIN, 12);
        if (bold == null) bold = new Font("Segoe UI", Font.BOLD, 12);
        REGULAR = regular;
        BOLD = bold;
    }

    private ReportFonts() {
    }

    private static Font load(String resource) throws Exception {
        try (InputStream in = ReportFonts.class.getResourceAsStream(resource)) {
            if (in == null) return null;
            return Font.createFont(Font.TRUETYPE_FONT, in);
        }
    }

    static Font thuong(float size) {
        return REGULAR.deriveFont(Font.PLAIN, size);
    }

    static Font dam(float size) {
        // deriveFont(BOLD) vừa đánh dấu style BOLD (PDF dùng để chọn font đậm) vừa giữ nét đậm của file font
        return BOLD.deriveFont(Font.BOLD, size);
    }
}
