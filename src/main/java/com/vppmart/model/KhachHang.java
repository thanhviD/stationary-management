package com.vppmart.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** Khách hàng mua văn phòng phẩm (bán lẻ hoặc bán buôn). */
public class KhachHang {

    private int maKH;
    private String tenKH;
    private String dienThoai;
    private String email;
    private String diaChi;
    private LoaiKhachHang loaiKH = LoaiKhachHang.BAN_LE;
    private int diemTichLuy;
    private LocalDateTime ngayTao;
    private boolean trangThai = true;

    public KhachHang() {
    }

    public KhachHang(int maKH, String tenKH) {
        this.maKH = maKH;
        this.tenKH = tenKH;
    }

    public int getMaKH() {
        return maKH;
    }

    public void setMaKH(int maKH) {
        this.maKH = maKH;
    }

    public String getTenKH() {
        return tenKH;
    }

    public void setTenKH(String tenKH) {
        this.tenKH = tenKH;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public LoaiKhachHang getLoaiKH() {
        return loaiKH;
    }

    public void setLoaiKH(LoaiKhachHang loaiKH) {
        this.loaiKH = loaiKH;
    }

    public int getDiemTichLuy() {
        return diemTichLuy;
    }

    public void setDiemTichLuy(int diemTichLuy) {
        this.diemTichLuy = diemTichLuy;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isBanBuon() {
        return loaiKH == LoaiKhachHang.BAN_BUON;
    }

    public String getMaHienThi() {
        return String.format("KH%05d", maKH);
    }

    @Override
    public String toString() {
        return tenKH == null ? "" : tenKH;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KhachHang other)) return false;
        return maKH == other.maKH;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maKH);
    }
}
