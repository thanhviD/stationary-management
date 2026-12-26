package com.vppmart.model;

/** Vai trò của nhân viên trong hệ thống. */
public enum VaiTro {
    QUAN_LY("Quản lý"),
    NHAN_VIEN("Nhân viên");

    private final String nhan;

    VaiTro(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static VaiTro fromNhan(String text) {
        if (text != null) {
            for (VaiTro v : values()) {
                if (v.nhan.equalsIgnoreCase(text.trim()) || v.name().equalsIgnoreCase(text.trim())) {
                    return v;
                }
            }
        }
        throw new IllegalArgumentException("Vai trò không hợp lệ: " + text);
    }

    @Override
    public String toString() {
        return nhan;
    }
}
