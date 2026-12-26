package com.vppmart.model;

import java.time.LocalDate;
import java.util.Objects;

/** Nhân viên (tài khoản đăng nhập + thông tin cá nhân). */
public class NhanVien {

    private int maNV;
    private String tenNV;
    private String gioiTinh;
    private LocalDate ngaySinh;
    private String dienThoai;
    private String email;
    private String diaChi;
    private String chucVu;
    private String tenDangNhap;
    private String matKhau; // SHA-256 hex
    private VaiTro vaiTro = VaiTro.NHAN_VIEN;
    private LocalDate ngayVaoLam;
    private boolean trangThai = true;

    public NhanVien() {
    }

    public int getMaNV() {
        return maNV;
    }

    public void setMaNV(int maNV) {
        this.maNV = maNV;
    }

    public String getTenNV() {
        return tenNV;
    }

    public void setTenNV(String tenNV) {
        this.tenNV = tenNV;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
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

    public String getChucVu() {
        return chucVu;
    }

    public void setChucVu(String chucVu) {
        this.chucVu = chucVu;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public VaiTro getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(VaiTro vaiTro) {
        this.vaiTro = vaiTro;
    }

    public LocalDate getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(LocalDate ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isQuanLy() {
        return vaiTro == VaiTro.QUAN_LY;
    }

    public boolean isHoatDong() {
        return trangThai;
    }

    public String getHoTen() {
        return tenNV;
    }

    /** Chữ cái đầu của tên để hiển thị avatar (vd: "Nguyễn Văn An" -> "A"). */
    public String getChuDauTen() {
        if (tenNV == null || tenNV.isBlank()) return "?";
        String[] parts = tenNV.trim().split("\\s+");
        return parts[parts.length - 1].substring(0, 1).toUpperCase();
    }

    @Override
    public String toString() {
        return tenNV == null ? "" : tenNV;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NhanVien other)) return false;
        return maNV == other.maNV;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maNV);
    }
}
