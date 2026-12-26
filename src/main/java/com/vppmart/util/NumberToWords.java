package com.vppmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Đọc số tiền VND thành chữ tiếng Việt (dùng cho hóa đơn, phiếu nhập, báo cáo). */
public final class NumberToWords {

    private static final String[] DON_VI = {"", "nghìn", "triệu", "tỷ", "nghìn tỷ", "triệu tỷ"};
    private static final String[] SO = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};

    private NumberToWords() {
    }

    /** Ví dụ 16241550 -> "Mười sáu triệu hai trăm bốn mươi mốt nghìn năm trăm năm mươi đồng". */
    public static String docTien(BigDecimal amount) {
        if (amount == null) return "Không đồng";
        BigDecimal rounded = amount.setScale(0, RoundingMode.HALF_UP);
        boolean am = rounded.signum() < 0;
        BigDecimal abs = rounded.abs();
        if (abs.compareTo(new BigDecimal("1000000000000000000")) >= 0) {
            return "Số tiền quá lớn để đọc";
        }
        long value = abs.longValue();
        if (value == 0) return "Không đồng";

        List<Integer> nhom = new ArrayList<>();
        while (value > 0) {
            nhom.add((int) (value % 1000));
            value /= 1000;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = nhom.size() - 1; i >= 0; i--) {
            int g = nhom.get(i);
            if (g == 0) continue;
            boolean coNhomCaoHon = sb.length() > 0;
            if (coNhomCaoHon) sb.append(' ');
            sb.append(docBaChuSo(g, coNhomCaoHon));
            String dv = i < DON_VI.length ? DON_VI[i] : "";
            if (!dv.isEmpty()) sb.append(' ').append(dv);
        }
        String result = sb.toString().replaceAll("\\s+", " ").trim();
        result = Character.toUpperCase(result.charAt(0)) + result.substring(1) + " đồng";
        return am ? "Âm " + Character.toLowerCase(result.charAt(0)) + result.substring(1) : result;
    }

    private static String docBaChuSo(int n, boolean dayDu) {
        int tram = n / 100;
        int chuc = (n % 100) / 10;
        int dv = n % 10;
        StringBuilder sb = new StringBuilder();
        if (tram > 0 || dayDu) {
            sb.append(SO[tram]).append(" trăm");
        }
        if (chuc > 1) {
            sb.append(' ').append(SO[chuc]).append(" mươi");
            if (dv == 1) sb.append(" mốt");
            else if (dv == 5) sb.append(" lăm");
            else if (dv > 0) sb.append(' ').append(SO[dv]);
        } else if (chuc == 1) {
            sb.append(" mười");
            if (dv == 5) sb.append(" lăm");
            else if (dv > 0) sb.append(' ').append(SO[dv]);
        } else if (dv > 0) {
            if (tram > 0 || dayDu) sb.append(" lẻ");
            sb.append(' ').append(SO[dv]);
        }
        return sb.toString().trim();
    }
}
