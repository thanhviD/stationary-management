package com.vppmart.model;

/** Trạng thái phiếu nhập hàng. */
public enum TrangThaiPhieuNhap {
    DA_NHAP("Đã nhập"),
    DA_HUY("Đã hủy");

    private final String nhan;

    TrangThaiPhieuNhap(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static TrangThaiPhieuNhap fromNhan(String text) {
        if (text != null) {
            for (TrangThaiPhieuNhap v : values()) {
                if (v.nhan.equalsIgnoreCase(text.trim()) || v.name().equalsIgnoreCase(text.trim())) {
                    return v;
                }
            }
        }
        throw new IllegalArgumentException("Trạng thái phiếu nhập không hợp lệ: " + text);
    }

    @Override
    public String toString() {
        return nhan;
    }
}
