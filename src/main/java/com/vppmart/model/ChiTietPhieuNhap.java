package com.vppmart.model;

import java.math.BigDecimal;

/** Một dòng hàng trong phiếu nhập hàng. */
public class ChiTietPhieuNhap {

    private int maPN;
    private int maSP;
    private int soLuong;
    private BigDecimal donGiaNhap = BigDecimal.ZERO;
    private BigDecimal thanhTien = BigDecimal.ZERO;

    // --- Thuộc tính dẫn xuất (JOIN) ---
    private String tenSanPham;
    private String donViTinh;

    public ChiTietPhieuNhap() {
    }

    public ChiTietPhieuNhap(int maSP, String tenSanPham, String donViTinh, int soLuong, BigDecimal donGiaNhap) {
        this.maSP = maSP;
        this.tenSanPham = tenSanPham;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = tinhThanhTien();
    }

    public int getMaPN() {
        return maPN;
    }

    public void setMaPN(int maPN) {
        this.maPN = maPN;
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

    public BigDecimal getDonGiaNhap() {
        return donGiaNhap;
    }

    public void setDonGiaNhap(BigDecimal donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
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
        if (donGiaNhap == null) return BigDecimal.ZERO;
        return donGiaNhap.multiply(BigDecimal.valueOf(soLuong));
    }
}
