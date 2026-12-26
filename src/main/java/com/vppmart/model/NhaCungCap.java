package com.vppmart.model;

import java.util.Objects;

/** Nhà cung cấp văn phòng phẩm. */
public class NhaCungCap {

    private int maNCC;
    private String tenNCC;
    private String nguoiLienHe;
    private String dienThoai;
    private String email;
    private String diaChi;
    private boolean trangThai = true;

    public NhaCungCap() {
    }

    public NhaCungCap(int maNCC, String tenNCC) {
        this.maNCC = maNCC;
        this.tenNCC = tenNCC;
    }

    public int getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(int maNCC) {
        this.maNCC = maNCC;
    }

    public String getTenNCC() {
        return tenNCC;
    }

    public void setTenNCC(String tenNCC) {
        this.tenNCC = tenNCC;
    }

    public String getNguoiLienHe() {
        return nguoiLienHe;
    }

    public void setNguoiLienHe(String nguoiLienHe) {
        this.nguoiLienHe = nguoiLienHe;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isHoatDong() {
        return trangThai;
    }

    @Override
    public String toString() {
        return tenNCC == null ? "" : tenNCC;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NhaCungCap other)) return false;
        return maNCC == other.maNCC;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maNCC);
    }
}
