package com.vppmart.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Doanh thu (các hóa đơn Hoàn thành) trong một ngày. */
public class DoanhThuNgay {

    private LocalDate ngay;
    private int soHoaDon;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal giamGia = BigDecimal.ZERO;
    private BigDecimal thanhTien = BigDecimal.ZERO;

    public LocalDate getNgay() {
        return ngay;
    }

    public void setNgay(LocalDate ngay) {
        this.ngay = ngay;
    }

    public int getSoHoaDon() {
        return soHoaDon;
    }

    public void setSoHoaDon(int soHoaDon) {
        this.soHoaDon = soHoaDon;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public BigDecimal getGiamGia() {
        return giamGia;
    }

    public void setGiamGia(BigDecimal giamGia) {
        this.giamGia = giamGia;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }
}
