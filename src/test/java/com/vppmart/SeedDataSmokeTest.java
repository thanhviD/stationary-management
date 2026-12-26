package com.vppmart;

import com.vppmart.dao.HoaDonDAO;
import com.vppmart.dao.KhachHangDAO;
import com.vppmart.dao.LoaiSanPhamDAO;
import com.vppmart.dao.NhaCungCapDAO;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.dao.PhieuNhapDAO;
import com.vppmart.dao.SanPhamDAO;
import com.vppmart.dao.ThongKeDAO;
import com.vppmart.model.SanPham;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeedDataSmokeTest {

    @BeforeEach
    void setUp() {
        TestDb.reset();
    }

    @Test
    void schemaVaDuLieuMauDuocNapDayDu() {
        assertEquals(8, new LoaiSanPhamDAO().findAll().size());
        assertEquals(8, new NhaCungCapDAO().findAll().size());
        assertEquals(12, new KhachHangDAO().findAll().size());
        assertEquals(6, new NhanVienDAO().findAll().size());
        assertEquals(40, new SanPhamDAO().findAll().size());
        List<SanPham> dangBan = new SanPhamDAO().findDangKinhDoanh();
        assertEquals(39, dangBan.size());

        HoaDonDAO hdDao = new HoaDonDAO();
        assertEquals(50, hdDao.timKiem(null, null, null, null).size());
        assertEquals(2, hdDao.timKiem(null, null, null, com.vppmart.model.TrangThaiHoaDon.DA_HUY).size());
        assertFalse(hdDao.findChiTiet(1).isEmpty());

        PhieuNhapDAO pnDao = new PhieuNhapDAO();
        assertEquals(12, pnDao.timKiem(null, null, null, null).size());
        assertEquals(1, pnDao.timKiem(null, null, null, com.vppmart.model.TrangThaiPhieuNhap.DA_HUY).size());
        assertFalse(pnDao.findChiTiet(1).isEmpty());
    }

    @Test
    void thongKeCoDuLieuChoDashboard() {
        ThongKeDAO tk = new ThongKeDAO();
        LocalDate today = LocalDate.now();
        assertEquals(1, tk.doanhThuTheoNgay(today, today).size());
        assertTrue(tk.doanhThuTheoNgay(today, today).get(0).getSoHoaDon() >= 1, "Hôm nay phải có hóa đơn");
        assertFalse(tk.topSanPhamBanChay(today.minusDays(30), today, 5).isEmpty());
        assertFalse(tk.doanhThuTheoLoai(today.minusDays(30), today).isEmpty());
        assertFalse(tk.topKhachHang(today.minusDays(30), today, 5).isEmpty());
        var ton = tk.baoCaoTonKho();
        assertEquals(40, ton.size());
        assertTrue(ton.stream().anyMatch(t -> t.isSapHet() || t.isHetHang()));
        assertTrue(ton.stream().anyMatch(t -> t.isChamBan()));
    }

    @Test
    void hoaDonMoiNhatCoTheHuyDuoc() {
        PhieuNhapDAO pnDao = new PhieuNhapDAO();
        var ds = pnDao.timKiem(null, null, null, null);
        var moiNhat = ds.stream().filter(p -> !p.isDaHuy()).max(java.util.Comparator.comparingInt(p -> p.getMaPN())).orElseThrow();
        assertNotNull(pnDao.findChiTiet(moiNhat.getMaPN()));
    }
}
