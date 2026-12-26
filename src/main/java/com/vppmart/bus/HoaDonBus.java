package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.HoaDonDAO;
import com.vppmart.dao.KhachHangDAO;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.dao.SanPhamDAO;
import com.vppmart.model.ChiTietHoaDon;
import com.vppmart.model.HoaDon;
import com.vppmart.model.KhachHang;
import com.vppmart.model.NhanVien;
import com.vppmart.model.PhuongThucThanhToan;
import com.vppmart.model.SanPham;
import com.vppmart.model.TrangThaiHoaDon;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.DateUtil;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Nghiệp vụ hóa đơn bán hàng: tìm kiếm, lập hóa đơn (kiểm tra tồn kho, tính tiền, cộng điểm), hủy hóa đơn, xuất Excel. */
public class HoaDonBus {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    public List<HoaDon> timKiem(LocalDate tuNgay, LocalDate denNgay, String keyword, TrangThaiHoaDon trangThai) {
        kiemTraKhoangNgay(tuNgay, denNgay);
        return hoaDonDAO.timKiem(tuNgay, denNgay, keyword, trangThai);
    }

    public List<HoaDon> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return hoaDonDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public HoaDon layTheoMa(int maHD) {
        return hoaDonDAO.findById(maHD);
    }

    public List<ChiTietHoaDon> layChiTiet(int maHD) {
        return hoaDonDAO.findChiTiet(maHD);
    }

    public List<HoaDon> layGanDay(int limit) {
        return hoaDonDAO.findGanDay(limit);
    }

    /**
     * Lập hóa đơn bán hàng:
     * - Kiểm tra nhân viên hoạt động, khách hàng (nếu có) đang hoạt động, sản phẩm đang kinh doanh và đủ tồn kho.
     * - Luôn dùng giá bán hiện tại trong CSDL; tổng tiền = Σ(số lượng × giá bán).
     * - Thành tiền = Tổng tiền × (100 - giảm giá%) / 100 (làm tròn về đồng).
     * - Điểm tích lũy cộng cho khách = floor(Thành tiền / 10.000); trừ kho + ghi hóa đơn trong 1 transaction.
     * @return mã hóa đơn vừa lập
     */
    public int lapHoaDon(NhanVien nv, KhachHang kh, List<ChiTietHoaDon> gioHang, BigDecimal giamGiaPercent,
                         PhuongThucThanhToan pttt, String ghiChu) {
        if (nv == null) throw new BusinessException("Chưa có nhân viên lập hóa đơn.");
        NhanVien nvDb = nhanVienDAO.findById(nv.getMaNV());
        if (nvDb == null || !nvDb.isHoatDong()) {
            throw new BusinessException("Tài khoản nhân viên không tồn tại hoặc đã bị khóa.");
        }
        if (gioHang == null || gioHang.isEmpty()) {
            throw new BusinessException("Giỏ hàng đang trống. Vui lòng chọn ít nhất một sản phẩm.");
        }
        if (pttt == null) throw new BusinessException("Vui lòng chọn phương thức thanh toán.");

        BigDecimal giamGia = giamGiaPercent == null ? BigDecimal.ZERO : giamGiaPercent;
        if (giamGia.signum() < 0 || giamGia.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Giảm giá phải nằm trong khoảng từ 0% đến 100%.");
        }
        giamGia = giamGia.setScale(2, RoundingMode.HALF_UP);
        String note = ValidateUtil.optionalText(ghiChu, "ghi chú", 255);

        Integer maKH = null;
        if (kh != null) {
            KhachHang khDb = khachHangDAO.findById(kh.getMaKH());
            if (khDb == null) throw new BusinessException("Khách hàng không tồn tại trong hệ thống.");
            if (!khDb.isTrangThai()) {
                throw new BusinessException("Khách hàng \"" + khDb.getTenKH() + "\" đã ngừng hoạt động, không thể lập hóa đơn.");
            }
            maKH = khDb.getMaKH();
        }

        List<ChiTietHoaDon> dsChiTiet = new ArrayList<>();
        Set<Integer> daCo = new HashSet<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : gioHang) {
            if (ct == null) throw new BusinessException("Dữ liệu giỏ hàng không hợp lệ.");
            SanPham sp = sanPhamDAO.findById(ct.getMaSP());
            if (sp == null) throw new BusinessException("Không tìm thấy sản phẩm mã " + ct.getMaSP() + " trong hệ thống.");
            if (!sp.isTrangThai()) {
                throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" đã ngừng kinh doanh, không thể bán.");
            }
            if (ct.getSoLuong() <= 0) {
                throw new BusinessException("Số lượng sản phẩm \"" + sp.getTenSP() + "\" phải lớn hơn 0.");
            }
            if (!daCo.add(sp.getMaSP())) {
                throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" bị trùng trong giỏ hàng. Hãy gộp số lượng.");
            }
            if (sp.getSoLuongTon() < ct.getSoLuong()) {
                throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" chỉ còn " + sp.getSoLuongTon() + " " + sp.getDonViTinh()
                        + " trong kho, không đủ " + ct.getSoLuong() + " để bán.");
            }
            ChiTietHoaDon moi = new ChiTietHoaDon(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), ct.getSoLuong(), sp.getGiaBan());
            dsChiTiet.add(moi);
            tongTien = tongTien.add(moi.getThanhTien());
        }
        if (tongTien.signum() <= 0) throw new BusinessException("Tổng tiền hóa đơn phải lớn hơn 0.");

        BigDecimal thanhTien = tongTien.multiply(BigDecimal.valueOf(100).subtract(giamGia))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        HoaDon hd = new HoaDon();
        hd.setMaNV(nvDb.getMaNV());
        hd.setMaKH(maKH);
        hd.setNgayLap(LocalDateTime.now());
        hd.setTongTien(tongTien.setScale(0, RoundingMode.HALF_UP));
        hd.setGiamGia(giamGia);
        hd.setThanhTien(thanhTien);
        hd.setPhuongThucTT(pttt);
        hd.setTrangThai(TrangThaiHoaDon.HOAN_THANH);
        hd.setGhiChu(note);
        return hoaDonDAO.insert(hd, dsChiTiet);
    }

    /**
     * Hủy hóa đơn (chỉ Quản lý đang hoạt động): hoàn kho, trừ điểm tích lũy đã cộng.
     */
    public void huyHoaDon(int maHD, NhanVien nguoiHuy) {
        NhanVien quanLy = kiemTraQuanLyHoatDong(nguoiHuy, "hủy hóa đơn");
        HoaDon hd = hoaDonDAO.findById(maHD);
        if (hd == null) throw new BusinessException("Không tìm thấy hóa đơn cần hủy.");
        if (hd.isDaHuy()) throw new BusinessException("Hóa đơn " + hd.getMaHienThi() + " đã được hủy trước đó.");
        if (!hoaDonDAO.huyHoaDon(maHD, quanLy.getMaNV())) {
            throw new BusinessException("Không thể hủy hóa đơn " + hd.getMaHienThi() + " (trạng thái đã thay đổi). Vui lòng tải lại danh sách.");
        }
    }

    private NhanVien kiemTraQuanLyHoatDong(NhanVien nguoiDung, String hanhDong) {
        if (nguoiDung == null) throw new BusinessException("Bạn chưa đăng nhập.");
        NhanVien db = nhanVienDAO.findById(nguoiDung.getMaNV());
        if (db == null || !db.isHoatDong()) throw new BusinessException("Tài khoản của bạn không tồn tại hoặc đã bị khóa.");
        if (!db.isQuanLy()) throw new BusinessException("Chỉ quản lý mới có quyền " + hanhDong + ".");
        return db;
    }

    private static void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Từ ngày không được sau Đến ngày.");
        }
    }

    /** Xuất danh sách hóa đơn ra Excel. */
    public void xuatExcel(List<HoaDon> ds, File file) {
        String[] headers = {"Mã hóa đơn", "Ngày lập", "Khách hàng", "Nhân viên lập", "Tổng tiền hàng", "Giảm giá (%)",
                "Số tiền giảm", "Thành tiền", "Phương thức thanh toán", "Trạng thái", "Ghi chú"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (HoaDon h : ds) {
                rows.add(new Object[]{h.getMaHienThi(), DateUtil.formatDateTime(h.getNgayLap()), h.getTenKhachHangHienThi(),
                        h.getTenNhanVien(), h.getTongTien(), h.getGiamGia(), h.getSoTienGiam(), h.getThanhTien(),
                        h.getPhuongThucTT().getNhan(), h.getTrangThai().getNhan(), h.getGhiChu()});
            }
        }
        ExcelHelper.export(file, "HoaDon", "DANH SÁCH HÓA ĐƠN BÁN HÀNG", headers, rows);
    }
}
