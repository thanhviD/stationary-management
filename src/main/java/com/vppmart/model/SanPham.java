package com.vppmart.model;

import java.math.BigDecimal;

/** Sản phẩm văn phòng phẩm (bút, vở, giấy in, dụng cụ,...). */
public class SanPham {

    private int maSP;
    private String tenSP;
    private int maLoai;
    private Integer maNCC;
    private String donViTinh;
    private BigDecimal giaNhap = BigDecimal.ZERO;
    private BigDecimal giaBan = BigDecimal.ZERO;
    private int soLuongTon;
    private int mucToiThieu = 5;
    private String viTriKho;
    private String hinhAnh;
    private String moTa;
    private boolean trangThai = true;

    // --- Thuộc tính dẫn xuất (JOIN khi đọc, không lưu trong bảng SanPham) ---
    private String tenLoai;
    private String tenNhaCungCap;

    public SanPham() {
    }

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

    public int getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(int maLoai) {
        this.maLoai = maLoai;
    }

    public Integer getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(Integer maNCC) {
        this.maNCC = maNCC;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal getGiaNhap() {
        return giaNhap;
    }

    public void setGiaNhap(BigDecimal giaNhap) {
        this.giaNhap = giaNhap;
    }

    public BigDecimal getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(BigDecimal giaBan) {
        this.giaBan = giaBan;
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

    public String getViTriKho() {
        return viTriKho;
    }

    public void setViTriKho(String viTriKho) {
        this.viTriKho = viTriKho;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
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

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }

    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    // --- Phương thức nghiệp vụ ---

    /** Sắp hết hàng: còn hàng nhưng tồn kho <= mức tối thiểu. */
    public boolean isSapHet() {
        return soLuongTon > 0 && soLuongTon <= mucToiThieu;
    }

    public boolean isHetHang() {
        return soLuongTon <= 0;
    }

    public boolean isNgungKinhDoanh() {
        return !trangThai;
    }

    /** Giá trị tồn kho hiện tại = số lượng tồn x giá nhập. */
    public BigDecimal getGiaTriTon() {
        return giaNhap.multiply(BigDecimal.valueOf(soLuongTon));
    }

    public String getMaHienThi() {
        return String.format("SP%05d", maSP);
    }

    @Override
    public String toString() {
        return tenSP == null ? "" : tenSP;
    }
}
