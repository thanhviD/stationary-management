package com.vppmart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Phiếu nhập hàng từ nhà cung cấp. */
public class PhieuNhap {

    private int maPN;
    private int maNCC;
    private int maNV;
    private LocalDateTime ngayNhap;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private TrangThaiPhieuNhap trangThai = TrangThaiPhieuNhap.DA_NHAP;
    private String ghiChu;

    // --- Thuộc tính dẫn xuất (JOIN) ---
    private String tenNhaCungCap;
    private String tenNhanVien;

    public PhieuNhap() {
    }

    public int getMaPN() {
        return maPN;
    }

    public void setMaPN(int maPN) {
        this.maPN = maPN;
    }

    public int getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(int maNCC) {
        this.maNCC = maNCC;
    }

    public int getMaNV() {
        return maNV;
    }

    public void setMaNV(int maNV) {
        this.maNV = maNV;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public TrangThaiPhieuNhap getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiPhieuNhap trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    public String getTenNhanVien() {
        return tenNhanVien;
    }

    public void setTenNhanVien(String tenNhanVien) {
        this.tenNhanVien = tenNhanVien;
    }

    public boolean isDaHuy() {
        return trangThai == TrangThaiPhieuNhap.DA_HUY;
    }

    /** Mã phiếu nhập hiển thị: PN000008. */
    public String getMaHienThi() {
        return String.format("PN%06d", maPN);
    }
}
