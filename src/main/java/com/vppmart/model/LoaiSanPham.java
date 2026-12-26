package com.vppmart.model;

import java.util.Objects;

/** Loại sản phẩm (ngành hàng văn phòng phẩm). */
public class LoaiSanPham {

    private int maLoai;
    private String tenLoai;
    private String moTa;
    private boolean trangThai = true;

    /** Số sản phẩm thuộc loại này (do DAO nạp khi thống kê / hiển thị). */
    private int soLuongSanPham;

    public LoaiSanPham() {
    }

    public LoaiSanPham(int maLoai, String tenLoai) {
        this.maLoai = maLoai;
        this.tenLoai = tenLoai;
    }

    public int getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(int maLoai) {
        this.maLoai = maLoai;
    }

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isDangSuDung() {
        return trangThai;
    }

    public int getSoLuongSanPham() {
        return soLuongSanPham;
    }

    public void setSoLuongSanPham(int soLuongSanPham) {
        this.soLuongSanPham = soLuongSanPham;
    }

    @Override
    public String toString() {
        return tenLoai == null ? "" : tenLoai;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LoaiSanPham other)) return false;
        return maLoai == other.maLoai;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maLoai);
    }
}
