package com.vppmart;

import com.vppmart.bus.AuthBus;
import com.vppmart.bus.HoaDonBus;
import com.vppmart.bus.KhachHangBus;
import com.vppmart.bus.LoaiSanPhamBus;
import com.vppmart.bus.NhaCungCapBus;
import com.vppmart.bus.NhanVienBus;
import com.vppmart.bus.PhieuNhapBus;
import com.vppmart.bus.SanPhamBus;
import com.vppmart.bus.ThongKeBus;
import com.vppmart.common.BusinessException;
import com.vppmart.dao.KhachHangDAO;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.HoaDon;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiKhachHang;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.NhanVien;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.PhuongThucThanhToan;
import com.vppmart.model.SanPham;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.VaiTro;
import com.vppmart.model.dto.DoanhThuTheoLoai;
import com.vppmart.model.dto.KhachHangThanhToan;
import com.vppmart.model.dto.SanPhamBanChay;
import com.vppmart.model.dto.ThongKeDoanhThu;
import com.vppmart.model.dto.TonKhoItem;
import com.vppmart.model.dto.TongQuan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm thử nghiệp vụ trên CSDL H2 in-memory (schema + seed thật). */
class NghiepVuTest {

    @BeforeEach
    void setUp() {
        TestDb.reset();
    }

    // ------------------------------------------------------------------ xác thực

    @Test
    void dangNhapVaDoiMatKhau() {
        AuthBus auth = new AuthBus();
        NhanVien admin = auth.dangNhap("admin", "123456");
        assertEquals(VaiTro.QUAN_LY, admin.getVaiTro());
        assertTrue(admin.isQuanLy());

        NhanVien nv = auth.dangNhap("nv01", "123456");
        assertEquals(VaiTro.NHAN_VIEN, nv.getVaiTro());
        assertFalse(nv.isQuanLy());

        BusinessException saiMatKhau = assertThrows(BusinessException.class, () -> auth.dangNhap("admin", "sai-mat-khau"));
        assertTrue(saiMatKhau.getMessage().contains("không đúng"));
        assertThrows(BusinessException.class, () -> auth.dangNhap("khong-ton-tai", "123456"));
        BusinessException biKhoa = assertThrows(BusinessException.class, () -> auth.dangNhap("nv05", "123456"));
        assertTrue(biKhoa.getMessage().contains("bị khóa"));

        // Đổi mật khẩu: sai mật khẩu cũ / xác nhận không khớp / trùng mật khẩu cũ đều bị chặn
        assertThrows(BusinessException.class, () -> auth.doiMatKhau(nv, "sai", "abc12345", "abc12345"));
        assertThrows(BusinessException.class, () -> auth.doiMatKhau(nv, "123456", "abc12345", "abc12346"));
        assertThrows(BusinessException.class, () -> auth.doiMatKhau(nv, "123456", "123456", "123456"));

        auth.doiMatKhau(nv, "123456", "abc12345", "abc12345");
        assertThrows(BusinessException.class, () -> auth.dangNhap("nv01", "123456"));
        NhanVien sauDoi = auth.dangNhap("nv01", "abc12345");
        assertEquals(nv.getMaNV(), sauDoi.getMaNV());

        NhanVien trongDb = new NhanVienBus().layTheoMa(nv.getMaNV());
        assertEquals(64, trongDb.getMatKhau().length());
        assertFalse(trongDb.getMatKhau().contains("abc12345"));
    }

    // ------------------------------------------------------------------ sản phẩm

    @Test
    void sanPhamCrudVaRangBuoc() {
        SanPhamBus bus = new SanPhamBus();
        LoaiSanPham loai = new LoaiSanPhamBus().layTatCa().get(0);
        NhaCungCap ncc = new NhaCungCapBus().layTatCa().get(0);

        SanPham sp = new SanPham();
        sp.setTenSP("Bút thử nghiệm Test 01");
        sp.setMaLoai(loai.getMaLoai());
        sp.setMaNCC(ncc.getMaNCC());
        sp.setDonViTinh("Cây");
        sp.setGiaNhap(new BigDecimal("5000"));
        sp.setGiaBan(new BigDecimal("8000"));
        sp.setSoLuongTon(10);
        sp.setMucToiThieu(3);
        sp.setViTriKho("Kệ A1");
        sp.setMoTa("Sản phẩm dùng cho kiểm thử");
        int ma = bus.themSanPham(sp);
        assertTrue(ma > 0);

        SanPham daLuu = bus.layTheoMa(ma);
        assertNotNull(daLuu);
        assertEquals("Bút thử nghiệm Test 01", daLuu.getTenSP());
        assertEquals(0, new BigDecimal("8000").compareTo(daLuu.getGiaBan()));
        assertEquals(loai.getTenLoai(), daLuu.getTenLoai());
        assertEquals(ncc.getTenNCC(), daLuu.getTenNhaCungCap());

        // Trùng tên
        SanPham trungTen = saoChep(sp);
        trungTen.setTenSP("Bút thử nghiệm Test 01");
        BusinessException eTrung = assertThrows(BusinessException.class, () -> bus.themSanPham(trungTen));
        assertTrue(eTrung.getMessage().contains("đã tồn tại"));

        // Giá bán nhỏ hơn giá nhập
        SanPham loiGia = saoChep(sp);
        loiGia.setTenSP("Bút thử nghiệm Test 02");
        loiGia.setGiaNhap(new BigDecimal("10000"));
        loiGia.setGiaBan(new BigDecimal("9000"));
        BusinessException eGia = assertThrows(BusinessException.class, () -> bus.themSanPham(loiGia));
        assertTrue(eGia.getMessage().contains("Giá bán"));

        // Thiếu tên / đơn vị tính
        SanPham thieuTen = saoChep(sp);
        thieuTen.setTenSP("   ");
        assertThrows(BusinessException.class, () -> bus.themSanPham(thieuTen));
        SanPham thieuDvt = saoChep(sp);
        thieuDvt.setTenSP("Bút thử nghiệm Test 03");
        thieuDvt.setDonViTinh("");
        assertThrows(BusinessException.class, () -> bus.themSanPham(thieuDvt));

        // Cập nhật
        daLuu.setGiaBan(new BigDecimal("9500"));
        daLuu.setSoLuongTon(20);
        assertTrue(bus.capNhatSanPham(daLuu));
        SanPham sauCapNhat = bus.layTheoMa(ma);
        assertEquals(20, sauCapNhat.getSoLuongTon());
        assertEquals(0, new BigDecimal("9500").compareTo(sauCapNhat.getGiaBan()));

        // Cập nhật sang tên đã tồn tại của sản phẩm khác
        SanPham trungTenKhac = bus.layTheoMa(ma);
        trungTenKhac.setTenSP(bus.layTheoMa(1).getTenSP());
        assertThrows(BusinessException.class, () -> bus.capNhatSanPham(trungTenKhac));

        // Tìm kiếm thường
        List<SanPham> ketQua = bus.timKiem("bút", null, null, null);
        assertFalse(ketQua.isEmpty());
        assertTrue(ketQua.stream().anyMatch(s -> s.getMaSP() == ma));
        assertTrue(bus.timKiem("Test 01", null, null, null).stream().anyMatch(s -> s.getMaSP() == ma));

        // Xóa sản phẩm chưa phát sinh chứng từ: được phép
        assertTrue(bus.xoaSanPham(ma));
        assertNull(bus.layTheoMa(ma));

        // Xóa sản phẩm đã có hóa đơn / phiếu nhập: bị chặn
        BusinessException eXoa = assertThrows(BusinessException.class, () -> bus.xoaSanPham(1));
        assertTrue(eXoa.getMessage().contains("Không thể xóa"));
    }

    private static SanPham saoChep(SanPham goc) {
        SanPham sp = new SanPham();
        sp.setTenSP(goc.getTenSP());
        sp.setMaLoai(goc.getMaLoai());
        sp.setMaNCC(goc.getMaNCC());
        sp.setDonViTinh(goc.getDonViTinh());
        sp.setGiaNhap(goc.getGiaNhap());
        sp.setGiaBan(goc.getGiaBan());
        sp.setSoLuongTon(goc.getSoLuongTon());
        sp.setMucToiThieu(goc.getMucToiThieu());
        sp.setViTriKho(goc.getViTriKho());
        sp.setMoTa(goc.getMoTa());
        return sp;
    }

    // ------------------------------------------------------------------ loại SP, NCC, khách hàng

    @Test
    void loaiSanPhamCrud() {
        LoaiSanPhamBus bus = new LoaiSanPhamBus();
        int truoc = bus.layTatCa().size();

        LoaiSanPham loai = new LoaiSanPham();
        loai.setTenLoai("Loại kiểm thử ABC");
        loai.setMoTa("Mô tả kiểm thử");
        int ma = bus.them(loai);
        assertTrue(ma > 0);
        assertEquals(truoc + 1, bus.layTatCa().size());

        LoaiSanPham trung = new LoaiSanPham();
        trung.setTenLoai("Loại kiểm thử ABC");
        assertThrows(BusinessException.class, () -> bus.them(trung));

        LoaiSanPham daLuu = bus.layTheoMa(ma);
        daLuu.setTenLoai("Loại kiểm thử ABC (đổi tên)");
        assertTrue(bus.capNhat(daLuu));
        assertEquals("Loại kiểm thử ABC (đổi tên)", bus.layTheoMa(ma).getTenLoai());

        assertTrue(bus.xoa(ma));
        assertNull(bus.layTheoMa(ma));

        // Loại đang có sản phẩm không xóa được
        BusinessException e = assertThrows(BusinessException.class, () -> bus.xoa(1));
        assertTrue(e.getMessage().contains("Không thể xóa"));
    }

    @Test
    void nhaCungCapCrud() {
        NhaCungCapBus bus = new NhaCungCapBus();
        NhaCungCap ncc = new NhaCungCap();
        ncc.setTenNCC("NCC Kiểm Thử ABC");
        ncc.setNguoiLienHe("Nguyễn Văn Test");
        ncc.setDienThoai("0912345678");
        ncc.setEmail("ncc.test@vppmart.vn");
        ncc.setDiaChi("Hà Nội");
        int ma = bus.them(ncc);
        assertTrue(ma > 0);

        NhaCungCap trung = new NhaCungCap();
        trung.setTenNCC("NCC Kiểm Thử ABC");
        assertThrows(BusinessException.class, () -> bus.them(trung));

        NhaCungCap saiEmail = new NhaCungCap();
        saiEmail.setTenNCC("NCC Kiểm Thử XYZ");
        saiEmail.setEmail("email-khong-hop-le");
        assertThrows(BusinessException.class, () -> bus.them(saiEmail));

        NhaCungCap daLuu = bus.timTheoMa(ma);
        daLuu.setDienThoai("0987654321");
        assertTrue(bus.capNhat(daLuu));
        assertEquals("0987654321", bus.timTheoMa(ma).getDienThoai());

        assertTrue(bus.xoa(ma));
        assertNull(bus.timTheoMa(ma));

        // NCC đang cung cấp sản phẩm không xóa được
        BusinessException e = assertThrows(BusinessException.class, () -> bus.xoa(1));
        assertTrue(e.getMessage().contains("Không thể xóa"));
    }

    @Test
    void khachHangCrud() {
        KhachHangBus bus = new KhachHangBus();
        KhachHang kh = new KhachHang();
        kh.setTenKH("Khách Kiểm Thử ABC");
        kh.setDienThoai("0912345678");
        kh.setEmail("kh.test@vppmart.vn");
        kh.setDiaChi("Hà Nội");
        kh.setLoaiKH(LoaiKhachHang.BAN_BUON);
        int ma = bus.them(kh);
        assertTrue(ma > 0);

        KhachHang daLuu = bus.layTheoMa(ma);
        assertEquals(LoaiKhachHang.BAN_BUON, daLuu.getLoaiKH());
        assertEquals(0, daLuu.getDiemTichLuy());
        assertNotNull(daLuu.getNgayTao());

        // Trùng tên + điện thoại
        KhachHang trung = new KhachHang();
        trung.setTenKH("Khách Kiểm Thử ABC");
        trung.setDienThoai("0912345678");
        trung.setLoaiKH(LoaiKhachHang.BAN_LE);
        assertThrows(BusinessException.class, () -> bus.them(trung));

        // Thiếu loại khách hàng
        KhachHang thieuLoai = new KhachHang();
        thieuLoai.setTenKH("Khách Thiếu Loại");
        thieuLoai.setLoaiKH(null);
        assertThrows(BusinessException.class, () -> bus.them(thieuLoai));

        daLuu.setDiaChi("TP. Hồ Chí Minh");
        daLuu.setLoaiKH(LoaiKhachHang.BAN_LE);
        assertTrue(bus.capNhat(daLuu));
        KhachHang sau = bus.layTheoMa(ma);
        assertEquals("TP. Hồ Chí Minh", sau.getDiaChi());
        assertEquals(LoaiKhachHang.BAN_LE, sau.getLoaiKH());

        assertTrue(bus.xoa(ma));
        assertNull(bus.layTheoMa(ma));

        // Khách hàng đã có hóa đơn không xóa được
        KhachHangDAO dao = new KhachHangDAO();
        KhachHang coHoaDon = bus.layTatCa().stream().filter(k -> dao.countHoaDon(k.getMaKH()) > 0).findFirst().orElseThrow();
        BusinessException e = assertThrows(BusinessException.class, () -> bus.xoa(coHoaDon.getMaKH()));
        assertTrue(e.getMessage().contains("Không thể xóa"));
    }

    // ------------------------------------------------------------------ nhân viên & phân quyền

    @Test
    void nhanVienVaPhanQuyenQuanLy() {
        AuthBus auth = new AuthBus();
        NhanVien admin = auth.dangNhap("admin", "123456");
        NhanVien nv = auth.dangNhap("nv01", "123456");
        NhanVienBus bus = new NhanVienBus();

        NhanVien moi = new NhanVien();
        moi.setTenNV("Nhân Viên Kiểm Thử");
        moi.setGioiTinh("Nam");
        moi.setDienThoai("0901234567");
        moi.setEmail("nv.test@vppmart.vn");
        moi.setChucVu("Nhân viên bán hàng");
        moi.setTenDangNhap("nvtest");
        moi.setVaiTro(VaiTro.NHAN_VIEN);
        moi.setNgayVaoLam(LocalDate.now());
        moi.setTrangThai(true);

        // Nhân viên không được thêm nhân viên
        BusinessException eQuyen = assertThrows(BusinessException.class, () -> bus.them(moi, "123456", nv));
        assertTrue(eQuyen.getMessage().contains("Chỉ quản lý"));

        int maNV = bus.them(moi, "123456", admin);
        assertTrue(maNV > 0);
        NhanVien moiDb = bus.layTheoMa(maNV);
        assertEquals(64, moiDb.getMatKhau().length());
        assertFalse(moiDb.getMatKhau().contains("123456"));
        assertEquals(maNV, auth.dangNhap("nvtest", "123456").getMaNV());

        // Trùng tên đăng nhập
        NhanVien trung = new NhanVien();
        trung.setTenNV("Người Trùng");
        trung.setTenDangNhap("nvtest");
        trung.setVaiTro(VaiTro.NHAN_VIEN);
        assertThrows(BusinessException.class, () -> bus.them(trung, "123456", admin));

        // Quản lý không được tự hạ quyền / tự khóa / tự xóa chính mình
        NhanVien adminDb = bus.layTheoMa(admin.getMaNV());
        NhanVien tuHaQuyen = bus.layTheoMa(admin.getMaNV());
        tuHaQuyen.setVaiTro(VaiTro.NHAN_VIEN);
        BusinessException eHaQuyen = assertThrows(BusinessException.class, () -> bus.capNhat(tuHaQuyen, null, adminDb));
        assertTrue(eHaQuyen.getMessage().contains("hạ quyền"));

        NhanVien tuKhoa = bus.layTheoMa(admin.getMaNV());
        tuKhoa.setTrangThai(false);
        BusinessException eTuKhoa = assertThrows(BusinessException.class, () -> bus.capNhat(tuKhoa, null, adminDb));
        assertTrue(eTuKhoa.getMessage().contains("tự khóa"));

        BusinessException eTuXoa = assertThrows(BusinessException.class, () -> bus.xoa(admin.getMaNV(), adminDb));
        assertTrue(eTuXoa.getMessage().contains("chính mình"));

        // Cập nhật nhân viên + đổi mật khẩu
        NhanVien capNhat = bus.layTheoMa(maNV);
        capNhat.setChucVu("Thu ngân");
        assertTrue(bus.capNhat(capNhat, "654321", adminDb));
        assertEquals("Thu ngân", bus.layTheoMa(maNV).getChucVu());
        assertThrows(BusinessException.class, () -> auth.dangNhap("nvtest", "123456"));
        assertEquals(maNV, auth.dangNhap("nvtest", "654321").getMaNV());

        // Khóa tài khoản mới tạo → không đăng nhập được
        NhanVien khoa = bus.layTheoMa(maNV);
        khoa.setTrangThai(false);
        assertTrue(bus.capNhat(khoa, null, adminDb));
        assertThrows(BusinessException.class, () -> auth.dangNhap("nvtest", "654321"));

        // Xóa nhân viên chưa có chứng từ: được phép
        assertTrue(bus.xoa(maNV, adminDb));
        assertNull(bus.layTheoMa(maNV));

        // Xóa nhân viên đã lập hóa đơn: bị chặn
        BusinessException eXoa = assertThrows(BusinessException.class, () -> bus.xoa(nv.getMaNV(), adminDb));
        assertTrue(eXoa.getMessage().contains("Không thể xóa"));
    }

    // ------------------------------------------------------------------ hóa đơn

    @Test
    void lapVaHuyHoaDon() {
        AuthBus auth = new AuthBus();
        NhanVien admin = auth.dangNhap("admin", "123456");
        NhanVien nv = auth.dangNhap("nv01", "123456");
        SanPhamBus spBus = new SanPhamBus();
        KhachHangBus khBus = new KhachHangBus();
        HoaDonBus hdBus = new HoaDonBus();

        List<SanPham> dangKinhDoanh = spBus.layDangKinhDoanh();
        SanPham sp1 = dangKinhDoanh.stream().filter(s -> s.getSoLuongTon() >= 10).findFirst().orElseThrow();
        SanPham sp2 = dangKinhDoanh.stream().filter(s -> s.getSoLuongTon() >= 5 && s.getMaSP() != sp1.getMaSP()).findFirst().orElseThrow();
        KhachHang kh = khBus.layHoatDong().stream().filter(k -> k.getDiemTichLuy() < 1_000_000).findFirst().orElseThrow();

        int diemCu = kh.getDiemTichLuy();
        int ton1 = sp1.getSoLuongTon();
        int ton2 = sp2.getSoLuongTon();

        List<ChiTietHoaDon> gio = List.of(
                new ChiTietHoaDon(sp1.getMaSP(), sp1.getTenSP(), sp1.getDonViTinh(), 3, sp1.getGiaBan()),
                new ChiTietHoaDon(sp2.getMaSP(), sp2.getTenSP(), sp2.getDonViTinh(), 2, sp2.getGiaBan()));
        BigDecimal tong = sp1.getGiaBan().multiply(BigDecimal.valueOf(3)).add(sp2.getGiaBan().multiply(BigDecimal.valueOf(2)));
        BigDecimal giamGia = BigDecimal.valueOf(10);
        BigDecimal thanhTien = tong.multiply(BigDecimal.valueOf(90)).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

        int maHD = hdBus.lapHoaDon(nv, kh, gio, giamGia, PhuongThucThanhToan.TIEN_MAT, "Khách kiểm thử");
        HoaDon hd = hdBus.layTheoMa(maHD);
        assertNotNull(hd);
        assertEquals(0, tong.compareTo(hd.getTongTien()));
        assertEquals(0, thanhTien.compareTo(hd.getThanhTien()));
        assertEquals(0, giamGia.compareTo(hd.getGiamGia()));
        assertEquals(TrangThaiHoaDon.HOAN_THANH, hd.getTrangThai());
        assertEquals(PhuongThucThanhToan.TIEN_MAT, hd.getPhuongThucTT());
        assertEquals(kh.getMaKH(), hd.getMaKH());
        assertEquals(nv.getMaNV(), hd.getMaNV());
        assertEquals(2, hdBus.layChiTiet(maHD).size());

        // Trừ kho
        assertEquals(ton1 - 3, spBus.layTheoMa(sp1.getMaSP()).getSoLuongTon());
        assertEquals(ton2 - 2, spBus.layTheoMa(sp2.getMaSP()).getSoLuongTon());

        // Cộng điểm = floor(thành tiền / 10.000)
        int diemCong = thanhTien.divide(BigDecimal.valueOf(10_000), 0, RoundingMode.FLOOR).intValue();
        assertEquals(diemCu + diemCong, khBus.layTheoMa(kh.getMaKH()).getDiemTichLuy());

        // Nhân viên không được hủy hóa đơn
        BusinessException eQuyen = assertThrows(BusinessException.class, () -> hdBus.huyHoaDon(maHD, nv));
        assertTrue(eQuyen.getMessage().contains("Chỉ quản lý"));

        // Quản lý hủy: hoàn kho, trừ điểm, đổi trạng thái
        hdBus.huyHoaDon(maHD, admin);
        assertTrue(hdBus.layTheoMa(maHD).isDaHuy());
        assertEquals(ton1, spBus.layTheoMa(sp1.getMaSP()).getSoLuongTon());
        assertEquals(ton2, spBus.layTheoMa(sp2.getMaSP()).getSoLuongTon());
        assertEquals(diemCu, khBus.layTheoMa(kh.getMaKH()).getDiemTichLuy());

        // Hủy lần hai bị chặn
        assertThrows(BusinessException.class, () -> hdBus.huyHoaDon(maHD, admin));

        // Không đủ tồn kho: bị chặn, kho và số hóa đơn giữ nguyên
        SanPham sp = spBus.layTheoMa(sp1.getMaSP());
        int tonTruoc = sp.getSoLuongTon();
        int soHDTruoc = hdBus.timKiem(null, null, null, null).size();
        BusinessException eTon = assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null,
                List.of(new ChiTietHoaDon(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), tonTruoc + 1, sp.getGiaBan())),
                BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null));
        assertTrue(eTon.getMessage().contains("không đủ"));
        assertEquals(tonTruoc, spBus.layTheoMa(sp.getMaSP()).getSoLuongTon());
        assertEquals(soHDTruoc, hdBus.timKiem(null, null, null, null).size());

        // Sản phẩm ngừng kinh doanh không bán được
        SanPham ngung = spBus.layTheoMa(40);
        assertNotNull(ngung);
        assertFalse(ngung.isTrangThai());
        BusinessException eNgung = assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null,
                List.of(new ChiTietHoaDon(ngung.getMaSP(), ngung.getTenSP(), ngung.getDonViTinh(), 1, ngung.getGiaBan())),
                BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null));
        assertTrue(eNgung.getMessage().contains("ngừng kinh doanh"));

        // Giảm giá ngoài [0, 100] bị chặn
        assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null, gio, BigDecimal.valueOf(101), PhuongThucThanhToan.TIEN_MAT, null));
        assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null, gio, BigDecimal.valueOf(-1), PhuongThucThanhToan.TIEN_MAT, null));

        // Giỏ hàng rỗng / trùng sản phẩm
        assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null, List.of(), BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null));
        assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, null, List.of(
                new ChiTietHoaDon(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 1, sp.getGiaBan()),
                new ChiTietHoaDon(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 1, sp.getGiaBan())),
                BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null));

        // Khách hàng ngừng hoạt động không được lập hóa đơn
        KhachHang khNghi = khBus.layTatCa().stream().filter(k -> !k.isTrangThai()).findFirst().orElse(null);
        if (khNghi != null) {
            assertThrows(BusinessException.class, () -> hdBus.lapHoaDon(nv, khNghi, gio, BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null));
        }
    }

    // ------------------------------------------------------------------ phiếu nhập

    @Test
    void lapVaHuyPhieuNhap() {
        AuthBus auth = new AuthBus();
        NhanVien admin = auth.dangNhap("admin", "123456");
        NhanVien nv = auth.dangNhap("nv01", "123456");
        SanPhamBus spBus = new SanPhamBus();
        PhieuNhapBus pnBus = new PhieuNhapBus();
        HoaDonBus hdBus = new HoaDonBus();
        NhaCungCap ncc = new NhaCungCapBus().layHoatDong().get(0);

        SanPham sp = spBus.layDangKinhDoanh().stream()
                .filter(s -> s.getGiaBan().compareTo(new BigDecimal("2000")) >= 0)
                .findFirst().orElseThrow();
        BigDecimal giaMoi = sp.getGiaBan().subtract(new BigDecimal("500"));
        int tonCu = sp.getSoLuongTon();

        ChiTietPhieuNhap ct = new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 10, giaMoi);
        int maPN = pnBus.lapPhieuNhap(nv, ncc, List.of(ct), "Nhập kiểm thử");
        PhieuNhap pn = pnBus.layTheoMa(maPN);
        assertNotNull(pn);
        assertEquals(0, giaMoi.multiply(BigDecimal.valueOf(10)).compareTo(pn.getTongTien()));
        assertEquals(1, pnBus.layChiTiet(maPN).size());

        // Cộng kho + cập nhật giá nhập
        SanPham sauNhap = spBus.layTheoMa(sp.getMaSP());
        assertEquals(tonCu + 10, sauNhap.getSoLuongTon());
        assertEquals(0, giaMoi.compareTo(sauNhap.getGiaNhap()));

        // Giá nhập lớn hơn giá bán: bị chặn
        BusinessException eGia = assertThrows(BusinessException.class, () -> pnBus.lapPhieuNhap(nv, ncc,
                List.of(new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 1, sp.getGiaBan().add(BigDecimal.ONE))), null));
        assertTrue(eGia.getMessage().contains("không được lớn hơn giá bán"));

        // Nhân viên không được hủy phiếu nhập
        BusinessException eQuyen = assertThrows(BusinessException.class, () -> pnBus.huyPhieuNhap(maPN, nv));
        assertTrue(eQuyen.getMessage().contains("Chỉ quản lý"));

        // Quản lý hủy: trừ lại kho
        pnBus.huyPhieuNhap(maPN, admin);
        assertTrue(pnBus.layTheoMa(maPN).isDaHuy());
        assertEquals(tonCu, spBus.layTheoMa(sp.getMaSP()).getSoLuongTon());
        assertThrows(BusinessException.class, () -> pnBus.huyPhieuNhap(maPN, admin));

        // Phiếu nhập mới: bán hàng làm tồn không đủ để thu hồi → chặn hủy
        int maPN2 = pnBus.lapPhieuNhap(nv, ncc,
                List.of(new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 5, giaMoi)), null);
        int tonSauNhap2 = spBus.layTheoMa(sp.getMaSP()).getSoLuongTon();
        int canBan = tonSauNhap2 - 4; // để lại 4 < 5
        assertTrue(canBan > 0);
        hdBus.lapHoaDon(nv, null,
                List.of(new ChiTietHoaDon(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), canBan, sp.getGiaBan())),
                BigDecimal.ZERO, PhuongThucThanhToan.TIEN_MAT, null);
        assertEquals(4, spBus.layTheoMa(sp.getMaSP()).getSoLuongTon());

        BusinessException eThieuTon = assertThrows(BusinessException.class, () -> pnBus.huyPhieuNhap(maPN2, admin));
        assertTrue(eThieuTon.getMessage().contains("Không thể hủy phiếu nhập"));
        assertFalse(pnBus.layTheoMa(maPN2).isDaHuy());
        assertEquals(4, spBus.layTheoMa(sp.getMaSP()).getSoLuongTon());

        // Phiếu nhập rỗng / trùng sản phẩm / NCC ngừng hợp tác
        assertThrows(BusinessException.class, () -> pnBus.lapPhieuNhap(nv, ncc, List.of(), null));
        assertThrows(BusinessException.class, () -> pnBus.lapPhieuNhap(nv, ncc, List.of(
                new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 1, giaMoi),
                new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 2, giaMoi)), null));
        NhaCungCap nccNghi = new NhaCungCapBus().layTatCa().stream().filter(n -> !n.isHoatDong()).findFirst().orElse(null);
        if (nccNghi != null) {
            assertThrows(BusinessException.class, () -> pnBus.lapPhieuNhap(nv, nccNghi,
                    List.of(new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), 1, giaMoi)), null));
        }
    }

    // ------------------------------------------------------------------ thống kê & dashboard

    @Test
    void thongKeVaTongQuan() {
        ThongKeBus tk = new ThongKeBus();
        LocalDate homNay = LocalDate.now();

        // 7 ngày: bù đủ 7 dòng, tổng khớp
        ThongKeDoanhThu t = tk.thongKeDoanhThu(homNay.minusDays(6), homNay);
        assertEquals(7, t.getDsTheoKy().size());
        assertEquals(homNay.minusDays(6), t.getDsTheoKy().get(0).getTuNgay());
        assertEquals(homNay, t.getDsTheoKy().get(6).getTuNgay());
        assertTrue(t.getTongHoaDon() >= 18, "7 ngày seed phải có ít nhất 18 hóa đơn hoàn thành");
        assertTrue(t.getTongThanhTien().signum() > 0);
        assertEquals(0, t.getTrungBinhHoaDon().compareTo(
                t.getTongThanhTien().divide(BigDecimal.valueOf(t.getTongHoaDon()), 0, RoundingMode.HALF_UP)));
        int tongHDTheoKy = t.getDsTheoKy().stream().mapToInt(k -> k.getSoHoaDon()).sum();
        assertEquals(t.getTongHoaDon(), tongHDTheoKy);
        BigDecimal tongThanhTheoKy = t.getDsTheoKy().stream().map(k -> k.getThanhTien()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, t.getTongThanhTien().compareTo(tongThanhTheoKy));

        // Khoảng dài > 62 ngày: gom theo tháng
        ThongKeDoanhThu dai = tk.thongKeDoanhThu(homNay.minusDays(100), homNay);
        assertTrue(dai.getDsTheoKy().size() >= 4 && dai.getDsTheoKy().size() <= 5);
        assertTrue(dai.getDsTheoKy().get(0).getNhan().startsWith("Tháng "));
        BigDecimal tongDaiTheoKy = dai.getDsTheoKy().stream().map(k -> k.getThanhTien()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, dai.getTongThanhTien().compareTo(tongDaiTheoKy));
        BigDecimal tongRawDai = new com.vppmart.dao.ThongKeDAO().doanhThuTheoNgay(homNay.minusDays(100), homNay)
                .stream().map(d -> d.getThanhTien()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, dai.getTongThanhTien().compareTo(tongRawDai));
        assertTrue(dai.getTongThanhTien().compareTo(t.getTongThanhTien()) >= 0);

        // Khoảng không hợp lệ
        assertThrows(BusinessException.class, () -> tk.thongKeDoanhThu(homNay, homNay.minusDays(1)));
        assertThrows(BusinessException.class, () -> tk.thongKeDoanhThu(null, homNay));
        assertThrows(BusinessException.class, () -> tk.thongKeDoanhThu(homNay, null));

        // Top sản phẩm bán chạy
        List<SanPhamBanChay> top = tk.topSanPhamBanChay(homNay.minusDays(30), homNay, 5);
        assertFalse(top.isEmpty());
        assertTrue(top.size() <= 5);
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).getSoLuongBan() >= top.get(i).getSoLuongBan());
        }
        assertTrue(top.get(0).getDoanhThu().signum() > 0);

        // Doanh thu theo loại: tỷ trọng cộng lại ≈ 100%
        List<DoanhThuTheoLoai> theoLoai = tk.doanhThuTheoLoai(homNay.minusDays(30), homNay);
        assertFalse(theoLoai.isEmpty());
        double tongTyTrong = theoLoai.stream().mapToDouble(DoanhThuTheoLoai::getTyTrong).sum();
        assertEquals(100.0, tongTyTrong, 0.5);

        // Top khách hàng
        List<KhachHangThanhToan> topKH = tk.topKhachHang(homNay.minusDays(30), homNay, 5);
        assertFalse(topKH.isEmpty());
        assertTrue(topKH.size() <= 5);

        // Tồn kho
        List<TonKhoItem> ton = tk.baoCaoTonKho();
        assertEquals(40, ton.size());
        assertTrue(ton.stream().anyMatch(TonKhoItem::isHetHang));
        assertTrue(ton.stream().anyMatch(TonKhoItem::isSapHet));
        assertTrue(ton.stream().anyMatch(TonKhoItem::isChamBan));

        // Dashboard
        TongQuan tq = tk.layTongQuan();
        assertEquals(7, tq.getDsDoanhThu7Ngay().size());
        assertEquals(homNay, tq.getDsDoanhThu7Ngay().get(6).getTuNgay());
        assertTrue(tq.getDoanhThuHomNay().signum() > 0);
        assertTrue(tq.getSoHoaDonHomNay() >= 6);
        assertTrue(tq.getTongSanPhamKinhDoanh() >= 39);
        assertTrue(tq.getSanPhamHetHang() >= 2);
        assertTrue(tq.getSanPhamSapHet() >= 4);
        assertTrue(tq.getSanPhamChamBan() >= 4);
        assertTrue(tq.getTongGiaTriTon().signum() > 0);
        assertFalse(tq.getDsSapHet().isEmpty());
        assertFalse(tq.getDsChamBan().isEmpty());
        assertFalse(tq.getHoaDonGanDay().isEmpty());
        assertTrue(tq.getDsSapHet().stream().allMatch(x -> x.isHetHang() || x.isSapHet()));
        assertTrue(tq.getDsChamBan().stream().allMatch(TonKhoItem::isChamBan));
    }
}
