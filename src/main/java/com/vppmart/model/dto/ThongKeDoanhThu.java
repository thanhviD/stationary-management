package com.vppmart.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Kết quả thống kê doanh thu trong khoảng [tuNgay, denNgay]. */
public class ThongKeDoanhThu {

    private LocalDate tuNgay;
    private LocalDate denNgay;
    private List<DoanhThuKy> dsTheoKy = new ArrayList<>();
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal tongGiamGia = BigDecimal.ZERO;
    private BigDecimal tongThanhTien = BigDecimal.ZERO;
    private int tongHoaDon;
    private BigDecimal trungBinhHoaDon = BigDecimal.ZERO;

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

    public List<DoanhThuKy> getDsTheoKy() {
        return dsTheoKy;
    }

    public void setDsTheoKy(List<DoanhThuKy> dsTheoKy) {
        this.dsTheoKy = dsTheoKy;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public BigDecimal getTongGiamGia() {
        return tongGiamGia;
    }

    public void setTongGiamGia(BigDecimal tongGiamGia) {
        this.tongGiamGia = tongGiamGia;
    }

    public BigDecimal getTongThanhTien() {
        return tongThanhTien;
    }

    public void setTongThanhTien(BigDecimal tongThanhTien) {
        this.tongThanhTien = tongThanhTien;
    }

    public int getTongHoaDon() {
        return tongHoaDon;
    }

    public void setTongHoaDon(int tongHoaDon) {
        this.tongHoaDon = tongHoaDon;
    }

    public BigDecimal getTrungBinhHoaDon() {
        return trungBinhHoaDon;
    }

    public void setTrungBinhHoaDon(BigDecimal trungBinhHoaDon) {
        this.trungBinhHoaDon = trungBinhHoaDon;
    }
}
