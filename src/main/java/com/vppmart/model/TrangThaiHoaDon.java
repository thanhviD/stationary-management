package com.vppmart.model;

/** Trạng thái hóa đơn bán hàng. */
public enum TrangThaiHoaDon {
    HOAN_THANH("Hoàn thành"),
    DA_HUY("Đã hủy");

    private final String nhan;

    TrangThaiHoaDon(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static TrangThaiHoaDon fromNhan(String text) {
        if (text != null) {
            for (TrangThaiHoaDon v : values()) {
                if (v.nhan.equalsIgnoreCase(text.trim()) || v.name().equalsIgnoreCase(text.trim())) {
                    return v;
                }
            }
        }
        throw new IllegalArgumentException("Trạng thái hóa đơn không hợp lệ: " + text);
    }

    @Override
    public String toString() {
        return nhan;
    }
}
