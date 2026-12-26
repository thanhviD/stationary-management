package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.NhaCungCapDAO;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.dao.PhieuNhapDAO;
import com.vppmart.dao.SanPhamDAO;
import com.vppmart.model.ChiTietPhieuNhap;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.NhanVien;
import com.vppmart.model.PhieuNhap;
import com.vppmart.model.SanPham;
import com.vppmart.model.TrangThaiPhieuNhap;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.DateUtil;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.MoneyUtil;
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

/** Nghiệp vụ phiếu nhập hàng: tìm kiếm, lập phiếu nhập (cộng kho, cập nhật giá nhập), hủy phiếu nhập, xuất Excel. */
public class PhieuNhapBus {

    private final PhieuNhapDAO phieuNhapDAO = new PhieuNhapDAO();
    private final NhaCungCapDAO nhaCungCapDAO = new NhaCungCapDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();

    public List<PhieuNhap> timKiem(LocalDate tuNgay, LocalDate denNgay, String keyword, TrangThaiPhieuNhap trangThai) {
        kiemTraKhoangNgay(tuNgay, denNgay);
        return phieuNhapDAO.timKiem(tuNgay, denNgay, keyword, trangThai);
    }

    public List<PhieuNhap> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return phieuNhapDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public PhieuNhap layTheoMa(int maPN) {
        return phieuNhapDAO.findById(maPN);
    }

    public List<ChiTietPhieuNhap> layChiTiet(int maPN) {
        return phieuNhapDAO.findChiTiet(maPN);
    }

    /**
     * Lập phiếu nhập hàng:
     * - Nhân viên đang hoạt động, nhà cung cấp đang hợp tác, sản phẩm đang kinh doanh.
     * - Giá nhập mới không được lớn hơn giá bán hiện tại của sản phẩm.
     * - Ghi phiếu nhập + chi tiết, cộng tồn kho và cập nhật GiáNhập = Đơn giá nhập mới (trong 1 transaction).
     * @return mã phiếu nhập vừa lập
     */
    public int lapPhieuNhap(NhanVien nv, NhaCungCap ncc, List<ChiTietPhieuNhap> dsChiTiet, String ghiChu) {
        if (nv == null) throw new BusinessException("Chưa có nhân viên lập phiếu nhập.");
        NhanVien nvDb = nhanVienDAO.findById(nv.getMaNV());
        if (nvDb == null || !nvDb.isHoatDong()) {
            throw new BusinessException("Tài khoản nhân viên không tồn tại hoặc đã bị khóa.");
        }
        if (ncc == null) throw new BusinessException("Vui lòng chọn nhà cung cấp.");
        NhaCungCap nccDb = nhaCungCapDAO.findById(ncc.getMaNCC());
        if (nccDb == null) throw new BusinessException("Nhà cung cấp không tồn tại trong hệ thống.");
        if (!nccDb.isHoatDong()) {
            throw new BusinessException("Nhà cung cấp \"" + nccDb.getTenNCC() + "\" đã ngừng hợp tác, không thể nhập hàng.");
        }
        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            throw new BusinessException("Phiếu nhập phải có ít nhất một sản phẩm.");
        }
        String note = ValidateUtil.optionalText(ghiChu, "ghi chú", 255);

        List<ChiTietPhieuNhap> chiTietMoi = new ArrayList<>();
        Set<Integer> daCo = new HashSet<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietPhieuNhap ct : dsChiTiet) {
            if (ct == null) throw new BusinessException("Dữ liệu chi tiết phiếu nhập không hợp lệ.");
            SanPham sp = sanPhamDAO.findById(ct.getMaSP());
            if (sp == null) throw new BusinessException("Không tìm thấy sản phẩm mã " + ct.getMaSP() + " trong hệ thống.");
            if (!sp.isTrangThai()) {
                throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" đã ngừng kinh doanh, không nhập thêm.");
            }
            if (ct.getSoLuong() <= 0) {
                throw new BusinessException("Số lượng nhập của \"" + sp.getTenSP() + "\" phải lớn hơn 0.");
            }
            if (!daCo.add(sp.getMaSP())) {
                throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" bị trùng trong phiếu nhập. Hãy gộp số lượng.");
            }
            if (ct.getDonGiaNhap() == null || ct.getDonGiaNhap().signum() < 0) {
                throw new BusinessException("Đơn giá nhập của \"" + sp.getTenSP() + "\" phải là số không âm.");
            }
            BigDecimal donGia = ct.getDonGiaNhap().setScale(0, RoundingMode.HALF_UP);
            if (donGia.compareTo(sp.getGiaBan()) > 0) {
                throw new BusinessException("Giá nhập mới của \"" + sp.getTenSP() + "\" (" + MoneyUtil.formatVnd(donGia)
                        + ") không được lớn hơn giá bán hiện tại (" + MoneyUtil.formatVnd(sp.getGiaBan()) + ").");
            }
            ChiTietPhieuNhap moi = new ChiTietPhieuNhap(sp.getMaSP(), sp.getTenSP(), sp.getDonViTinh(), ct.getSoLuong(), donGia);
            chiTietMoi.add(moi);
            tongTien = tongTien.add(moi.getThanhTien());
        }
        if (tongTien.signum() <= 0) throw new BusinessException("Tổng tiền nhập phải lớn hơn 0.");

        PhieuNhap pn = new PhieuNhap();
        pn.setMaNCC(nccDb.getMaNCC());
        pn.setMaNV(nvDb.getMaNV());
        pn.setNgayNhap(LocalDateTime.now());
        pn.setTongTien(tongTien.setScale(0, RoundingMode.HALF_UP));
        pn.setTrangThai(TrangThaiPhieuNhap.DA_NHAP);
        pn.setGhiChu(note);
        return phieuNhapDAO.insert(pn, chiTietMoi);
    }

    /**
     * Hủy phiếu nhập (chỉ Quản lý đang hoạt động): đổi trạng thái Đã hủy và trừ lại tồn kho.
     * Nếu có sản phẩm không đủ tồn kho để thu hồi, nghiệp vụ bị chặn và phiếu giữ nguyên trạng thái Đã nhập.
     */
    public void huyPhieuNhap(int maPN, NhanVien nguoiHuy) {
        NhanVien quanLy = kiemTraQuanLyHoatDong(nguoiHuy);
        PhieuNhap pn = phieuNhapDAO.findById(maPN);
        if (pn == null) throw new BusinessException("Không tìm thấy phiếu nhập cần hủy.");
        if (pn.isDaHuy()) throw new BusinessException("Phiếu nhập " + pn.getMaHienThi() + " đã được hủy trước đó.");
        if (!phieuNhapDAO.huyPhieuNhap(maPN, quanLy.getMaNV())) {
            throw new BusinessException("Không thể hủy phiếu nhập " + pn.getMaHienThi() + " (trạng thái đã thay đổi). Vui lòng tải lại danh sách.");
        }
    }

    private NhanVien kiemTraQuanLyHoatDong(NhanVien nguoiDung) {
        if (nguoiDung == null) throw new BusinessException("Bạn chưa đăng nhập.");
        NhanVien db = nhanVienDAO.findById(nguoiDung.getMaNV());
        if (db == null || !db.isHoatDong()) throw new BusinessException("Tài khoản của bạn không tồn tại hoặc đã bị khóa.");
        if (!db.isQuanLy()) throw new BusinessException("Chỉ quản lý mới có quyền hủy phiếu nhập.");
        return db;
    }

    private static void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Từ ngày không được sau Đến ngày.");
        }
    }

    /** Xuất danh sách phiếu nhập ra Excel. */
    public void xuatExcel(List<PhieuNhap> ds, File file) {
        String[] headers = {"Mã phiếu nhập", "Ngày nhập", "Nhà cung cấp", "Nhân viên nhập", "Tổng tiền nhập", "Trạng thái", "Ghi chú"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (PhieuNhap p : ds) {
                rows.add(new Object[]{p.getMaHienThi(), DateUtil.formatDateTime(p.getNgayNhap()), p.getTenNhaCungCap(),
                        p.getTenNhanVien(), p.getTongTien(), p.getTrangThai().getNhan(), p.getGhiChu()});
            }
        }
        ExcelHelper.export(file, "PhieuNhap", "DANH SÁCH PHIẾU NHẬP HÀNG", headers, rows);
    }
}
