package com.vppmart.model;

/** Loại khách hàng: mua lẻ hay mua buôn (hưởng chiết khấu). */
public enum LoaiKhachHang {
    BAN_LE("Bán lẻ"),
    BAN_BUON("Bán buôn");

    private final String nhan;

    LoaiKhachHang(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static LoaiKhachHang fromNhan(String text) {
        if (text != null) {
            for (LoaiKhachHang v : values()) {
                if (v.nhan.equalsIgnoreCase(text.trim()) || v.name().equalsIgnoreCase(text.trim())) {
                    return v;
                }
            }
        }
        throw new IllegalArgumentException("Loại khách hàng không hợp lệ: " + text);
    }

    @Override
    public String toString() {
        return nhan;
    }
}
