package com.vppmart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Hóa đơn bán hàng. */
public class HoaDon {

    private int maHD;
    private int maNV;
    private Integer maKH;
    private LocalDateTime ngayLap;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal giamGia = BigDecimal.ZERO;
    private BigDecimal thanhTien = BigDecimal.ZERO;
    private PhuongThucThanhToan phuongThucTT = PhuongThucThanhToan.TIEN_MAT;
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.HOAN_THANH;
    private String ghiChu;

    // --- Thuộc tính dẫn xuất (JOIN) ---
    private String tenKhachHang;
    private String tenNhanVien;

    public HoaDon() {
    }

    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public int getMaNV() {
        return maNV;
    }

    public void setMaNV(int maNV) {
        this.maNV = maNV;
    }

    public Integer getMaKH() {
        return maKH;
    }

    public void setMaKH(Integer maKH) {
        this.maKH = maKH;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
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

    public PhuongThucThanhToan getPhuongThucTT() {
        return phuongThucTT;
    }

    public void setPhuongThucTT(PhuongThucThanhToan phuongThucTT) {
        this.phuongThucTT = phuongThucTT;
    }

    public TrangThaiHoaDon getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiHoaDon trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getTenNhanVien() {
        return tenNhanVien;
    }

    public void setTenNhanVien(String tenNhanVien) {
        this.tenNhanVien = tenNhanVien;
    }

    public String getTenKhachHangHienThi() {
        return (tenKhachHang == null || tenKhachHang.isBlank()) ? "Khách lẻ" : tenKhachHang;
    }

    public boolean isDaHuy() {
        return trangThai == TrangThaiHoaDon.DA_HUY;
    }

    /** Mã hóa đơn hiển thị: HD000012. */
    public String getMaHienThi() {
        return String.format("HD%06d", maHD);
    }

    /** Số tiền được giảm (VND) = Tổng tiền - Thanh tiền. */
    public BigDecimal getSoTienGiam() {
        BigDecimal tong = tongTien == null ? BigDecimal.ZERO : tongTien;
        BigDecimal thanh = thanhTien == null ? BigDecimal.ZERO : thanhTien;
        return tong.subtract(thanh).max(BigDecimal.ZERO);
    }
}
