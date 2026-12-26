package com.vppmart.model.dto;

import com.vppmart.model.HoaDon;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Dữ liệu tổng hợp cho màn hình Tổng quan (Dashboard). */
public class TongQuan {

    private BigDecimal doanhThuHomNay = BigDecimal.ZERO;
    private int soHoaDonHomNay;
    private BigDecimal trungBinhHomNay = BigDecimal.ZERO;

    private int sanPhamSapHet;
    private int sanPhamHetHang;
    private int sanPhamChamBan;
    private BigDecimal tongGiaTriTon = BigDecimal.ZERO;
    private int tongSanPhamKinhDoanh;

    private List<TonKhoItem> dsSapHet = new ArrayList<>();
    private List<TonKhoItem> dsChamBan = new ArrayList<>();
    private List<HoaDon> hoaDonGanDay = new ArrayList<>();
    private List<DoanhThuKy> dsDoanhThu7Ngay = new ArrayList<>();

    public BigDecimal getDoanhThuHomNay() {
        return doanhThuHomNay;
    }

    public void setDoanhThuHomNay(BigDecimal doanhThuHomNay) {
        this.doanhThuHomNay = doanhThuHomNay;
    }

    public int getSoHoaDonHomNay() {
        return soHoaDonHomNay;
    }

    public void setSoHoaDonHomNay(int soHoaDonHomNay) {
        this.soHoaDonHomNay = soHoaDonHomNay;
    }

    public BigDecimal getTrungBinhHomNay() {
        return trungBinhHomNay;
    }

    public void setTrungBinhHomNay(BigDecimal trungBinhHomNay) {
        this.trungBinhHomNay = trungBinhHomNay;
    }

    public int getSanPhamSapHet() {
        return sanPhamSapHet;
    }

    public void setSanPhamSapHet(int sanPhamSapHet) {
        this.sanPhamSapHet = sanPhamSapHet;
    }

    public int getSanPhamHetHang() {
        return sanPhamHetHang;
    }

    public void setSanPhamHetHang(int sanPhamHetHang) {
        this.sanPhamHetHang = sanPhamHetHang;
    }

    public int getSanPhamChamBan() {
        return sanPhamChamBan;
    }

    public void setSanPhamChamBan(int sanPhamChamBan) {
        this.sanPhamChamBan = sanPhamChamBan;
    }

    public BigDecimal getTongGiaTriTon() {
        return tongGiaTriTon;
    }

    public void setTongGiaTriTon(BigDecimal tongGiaTriTon) {
        this.tongGiaTriTon = tongGiaTriTon;
    }

    public int getTongSanPhamKinhDoanh() {
        return tongSanPhamKinhDoanh;
    }

    public void setTongSanPhamKinhDoanh(int tongSanPhamKinhDoanh) {
        this.tongSanPhamKinhDoanh = tongSanPhamKinhDoanh;
    }

    public List<TonKhoItem> getDsSapHet() {
        return dsSapHet;
    }

    public void setDsSapHet(List<TonKhoItem> dsSapHet) {
        this.dsSapHet = dsSapHet;
    }

    public List<TonKhoItem> getDsChamBan() {
        return dsChamBan;
    }

    public void setDsChamBan(List<TonKhoItem> dsChamBan) {
        this.dsChamBan = dsChamBan;
    }

    public List<HoaDon> getHoaDonGanDay() {
        return hoaDonGanDay;
    }

    public void setHoaDonGanDay(List<HoaDon> hoaDonGanDay) {
        this.hoaDonGanDay = hoaDonGanDay;
    }

    public List<DoanhThuKy> getDsDoanhThu7Ngay() {
        return dsDoanhThu7Ngay;
    }

    public void setDsDoanhThu7Ngay(List<DoanhThuKy> dsDoanhThu7Ngay) {
        this.dsDoanhThu7Ngay = dsDoanhThu7Ngay;
    }
}
