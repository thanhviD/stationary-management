package com.vppmart.model.dto;

import java.math.BigDecimal;

/** Doanh thu theo loại sản phẩm (ngành hàng). */
public class DoanhThuTheoLoai {

    private int maLoai;
    private String tenLoai;
    private int soLuongBan;
    private BigDecimal doanhThu = BigDecimal.ZERO;
    /** Tỷ trọng doanh thu (%) - do tầng BUS tính sau khi có tổng doanh thu. */
    private double tyTrong;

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

    public int getSoLuongBan() {
        return soLuongBan;
    }

    public void setSoLuongBan(int soLuongBan) {
        this.soLuongBan = soLuongBan;
    }

    public BigDecimal getDoanhThu() {
        return doanhThu;
    }

    public void setDoanhThu(BigDecimal doanhThu) {
        this.doanhThu = doanhThu;
    }

    public double getTyTrong() {
        return tyTrong;
    }

    public void setTyTrong(double tyTrong) {
        this.tyTrong = tyTrong;
    }
}
