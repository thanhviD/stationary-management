package com.vppmart.model;

import java.math.BigDecimal;

/** Một dòng hàng trong hóa đơn bán hàng. */
public class ChiTietHoaDon {

    private int maHD;
    private int maSP;
    private int soLuong;
    private BigDecimal donGia = BigDecimal.ZERO;
    private BigDecimal thanhTien = BigDecimal.ZERO;

    // --- Thuộc tính dẫn xuất (JOIN) ---
    private String tenSanPham;
    private String donViTinh;

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(int maSP, String tenSanPham, String donViTinh, int soLuong, BigDecimal donGia) {
        this.maSP = maSP;
        this.tenSanPham = tenSanPham;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = tinhThanhTien();
    }

    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public int getMaSP() {
        return maSP;
    }

    public void setMaSP(int maSP) {
        this.maSP = maSP;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal tinhThanhTien() {
        if (donGia == null) return BigDecimal.ZERO;
        return donGia.multiply(BigDecimal.valueOf(soLuong));
    }
}
