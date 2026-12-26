package com.vppmart.model;

/** Phương thức thanh toán của hóa đơn. */
public enum PhuongThucThanhToan {
    TIEN_MAT("Tiền mặt"),
    CHUYEN_KHOAN("Chuyển khoản"),
    THE("Thẻ");

    private final String nhan;

    PhuongThucThanhToan(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static PhuongThucThanhToan fromNhan(String text) {
        if (text != null) {
            for (PhuongThucThanhToan v : values()) {
                if (v.nhan.equalsIgnoreCase(text.trim()) || v.name().equalsIgnoreCase(text.trim())) {
                    return v;
                }
            }
        }
        throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ: " + text);
    }

    @Override
    public String toString() {
        return nhan;
    }
}
