package com.vppmart.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Doanh thu tổng hợp theo một kỳ (1 ngày hoặc 1 tháng) dùng cho biểu đồ / báo cáo. */
public class DoanhThuKy {

    private String nhan;
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private int soHoaDon;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal giamGia = BigDecimal.ZERO;
    private BigDecimal thanhTien = BigDecimal.ZERO;

    public DoanhThuKy() {
    }

    public DoanhThuKy(String nhan, LocalDate tuNgay, LocalDate denNgay) {
        this.nhan = nhan;
        this.tuNgay = tuNgay;
        this.denNgay = denNgay;
    }

    public String getNhan() {
        return nhan;
    }

    public void setNhan(String nhan) {
        this.nhan = nhan;
    }

    public LocalDate getTuNgay() {
        return tuNgay;
    }

    public void setTuNgay(LocalDate tuNgay) {
        this.tuNgay = tuNgay;
    }

    public LocalDate getDenNgay() {
        return denNgay;
    }

    public void setDenNgay(LocalDate denNgay) {
        this.denNgay = denNgay;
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
