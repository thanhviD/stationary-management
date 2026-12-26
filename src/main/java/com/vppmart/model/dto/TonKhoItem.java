package com.vppmart.model.dto;

import java.math.BigDecimal;

/** Một dòng báo cáo tồn kho kèm đánh giá: sắp hết / hết hàng / chậm bán / ổn định. */
public class TonKhoItem {

    private int maSP;
    private String tenSP;
    private String tenLoai;
    private String donViTinh;
    private int soLuongTon;
    private int mucToiThieu;
    private BigDecimal giaNhap = BigDecimal.ZERO;
    private int soLuongBan30Ngay;
    private boolean sanPhamHoatDong = true;

    public int getMaSP() {
        return maSP;
    }

    public void setMaSP(int maSP) {
        this.maSP = maSP;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public int getMucToiThieu() {
        return mucToiThieu;
    }

    public void setMucToiThieu(int mucToiThieu) {
        this.mucToiThieu = mucToiThieu;
    }

    public BigDecimal getGiaNhap() {
        return giaNhap;
    }

    public void setGiaNhap(BigDecimal giaNhap) {
        this.giaNhap = giaNhap;
    }

    public int getSoLuongBan30Ngay() {
        return soLuongBan30Ngay;
    }

    public void setSoLuongBan30Ngay(int soLuongBan30Ngay) {
        this.soLuongBan30Ngay = soLuongBan30Ngay;
    }

    public boolean isSanPhamHoatDong() {
        return sanPhamHoatDong;
    }

    public void setSanPhamHoatDong(boolean sanPhamHoatDong) {
        this.sanPhamHoatDong = sanPhamHoatDong;
    }

    public BigDecimal getGiaTriTon() {
        return giaNhap.multiply(BigDecimal.valueOf(soLuongTon));
    }

    public boolean isHetHang() {
        return sanPhamHoatDong && soLuongTon <= 0;
    }

    public boolean isSapHet() {
        return sanPhamHoatDong && soLuongTon > 0 && soLuongTon <= mucToiThieu;
    }

    public boolean isChamBan() {
        return sanPhamHoatDong && soLuongTon > 0 && soLuongBan30Ngay == 0;
    }

    public String getNhanTrangThai() {
        if (!sanPhamHoatDong) return "Ngừng bán";
        if (isHetHang()) return "Hết hàng";
        if (isSapHet()) return "Sắp hết";
        if (isChamBan()) return "Chậm bán";
        return "Ổn định";
    }
}
