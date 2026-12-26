package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.model.NhanVien;
import com.vppmart.model.VaiTro;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.DateUtil;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.PasswordUtil;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Nghiệp vụ nhân viên: CRUD tài khoản (chỉ Quản lý), đổi mật khẩu, tìm kiếm nâng cao, xuất Excel.
 * Có các ràng buộc an toàn: không tự hạ quyền / tự khóa / tự xóa mình; luôn còn ít nhất một quản lý đang hoạt động.
 */
public class NhanVienBus {

    private static final Set<String> GIOI_TINH = Set.of("Nam", "Nữ", "Khác");

    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    public List<NhanVien> layTatCa() {
        return nhanVienDAO.findAll();
    }

    public List<NhanVien> layHoatDong() {
        return nhanVienDAO.findHoatDong();
    }

    public NhanVien layTheoMa(int maNV) {
        return nhanVienDAO.findById(maNV);
    }

    public List<NhanVien> timKiem(String keyword) {
        return nhanVienDAO.timKiem(keyword);
    }

    public List<NhanVien> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return nhanVienDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    /**
     * Thêm nhân viên mới (chỉ Quản lý). Mật khẩu được băm SHA-256 trước khi lưu.
     */
    public int them(NhanVien nv, String matKhau, NhanVien nguoiThucHien) {
        yeuCauQuanLy(nguoiThucHien, "thêm nhân viên");
        chuanHoaVaKiemTra(nv);
        String pw = ValidateUtil.password(matKhau, true, "mật khẩu");
        if (nhanVienDAO.existsTenDangNhap(nv.getTenDangNhap(), null)) {
            throw new BusinessException("Tên đăng nhập \"" + nv.getTenDangNhap() + "\" đã được sử dụng.");
        }
        nv.setMatKhau(PasswordUtil.hash(pw));
        return nhanVienDAO.insert(nv);
    }

    /**
     * Cập nhật thông tin nhân viên (chỉ Quản lý). Nếu matKhauMoi rỗng thì giữ nguyên mật khẩu cũ.
     */
    public boolean capNhat(NhanVien nv, String matKhauMoi, NhanVien nguoiThucHien) {
        yeuCauQuanLy(nguoiThucHien, "cập nhật nhân viên");
        if (nv == null || nv.getMaNV() <= 0) throw new BusinessException("Chưa chọn nhân viên cần cập nhật.");
        NhanVien cu = nhanVienDAO.findById(nv.getMaNV());
        if (cu == null) throw new BusinessException("Không tìm thấy nhân viên cần cập nhật.");
        chuanHoaVaKiemTra(nv);
        if (nhanVienDAO.existsTenDangNhap(nv.getTenDangNhap(), nv.getMaNV())) {
            throw new BusinessException("Tên đăng nhập \"" + nv.getTenDangNhap() + "\" đã được người khác sử dụng.");
        }

        boolean laChinhMinh = cu.getMaNV() == nguoiThucHien.getMaNV();
        if (laChinhMinh) {
            if (cu.isQuanLy() && !nv.isQuanLy()) {
                throw new BusinessException("Bạn không thể tự hạ quyền của chính mình xuống Nhân viên.");
            }
            if (cu.isHoatDong() && !nv.isTrangThai()) {
                throw new BusinessException("Bạn không thể tự khóa tài khoản của chính mình.");
            }
        }
        boolean matQuyenQuanLy = cu.isQuanLy() && cu.isHoatDong() && (!nv.isQuanLy() || !nv.isTrangThai());
        if (matQuyenQuanLy && !conQuanLyKhac(cu.getMaNV())) {
            throw new BusinessException("Hệ thống phải còn ít nhất một quản lý đang hoạt động.");
        }

        boolean ok = nhanVienDAO.update(nv);
        if (matKhauMoi != null && !matKhauMoi.isEmpty()) {
            String pw = ValidateUtil.password(matKhauMoi, true, "mật khẩu mới");
            nhanVienDAO.updateMatKhau(nv.getMaNV(), PasswordUtil.hash(pw));
        }
        return ok;
    }

    /**
     * Xóa nhân viên (chỉ Quản lý, không tự xóa mình, bị chặn nếu đã có hóa đơn / phiếu nhập).
     */
    public boolean xoa(int maNV, NhanVien nguoiThucHien) {
        yeuCauQuanLy(nguoiThucHien, "xóa nhân viên");
        if (nguoiThucHien.getMaNV() == maNV) {
            throw new BusinessException("Bạn không thể xóa tài khoản của chính mình.");
        }
        NhanVien nv = nhanVienDAO.findById(maNV);
        if (nv == null) throw new BusinessException("Không tìm thấy nhân viên cần xóa.");
        if (nv.isQuanLy() && nv.isHoatDong() && !conQuanLyKhac(maNV)) {
            throw new BusinessException("Không thể xóa quản lý cuối cùng của hệ thống.");
        }
        int soHoaDon = nhanVienDAO.countHoaDon(maNV);
        int soPhieuNhap = nhanVienDAO.countPhieuNhap(maNV);
        if (soHoaDon > 0 || soPhieuNhap > 0) {
            throw new BusinessException("Không thể xóa nhân viên \"" + nv.getTenNV() + "\" vì đã lập " + soHoaDon
                    + " hóa đơn và " + soPhieuNhap + " phiếu nhập. Hãy chuyển sang trạng thái Đã khóa.");
        }
        return nhanVienDAO.delete(maNV);
    }

    private void yeuCauQuanLy(NhanVien nguoiThucHien, String hanhDong) {
        if (nguoiThucHien == null || !nguoiThucHien.isQuanLy()) {
            throw new BusinessException("Chỉ quản lý mới có quyền " + hanhDong + ".");
        }
    }

    private boolean conQuanLyKhac(int maNVBiLoai) {
        return nhanVienDAO.findAll().stream()
                .anyMatch(n -> n.getMaNV() != maNVBiLoai && n.isQuanLy() && n.isHoatDong());
    }

    private void chuanHoaVaKiemTra(NhanVien nv) {
        if (nv == null) throw new BusinessException("Dữ liệu nhân viên không hợp lệ.");
        nv.setTenNV(ValidateUtil.requireText(nv.getTenNV(), "tên nhân viên", 100));
        String gt = ValidateUtil.optionalText(nv.getGioiTinh(), "giới tính", 10);
        if (gt != null && !GIOI_TINH.contains(gt)) {
            throw new BusinessException("Giới tính không hợp lệ (chỉ nhận: Nam, Nữ, Khác).");
        }
        nv.setGioiTinh(gt);
        if (nv.getNgaySinh() != null) {
            if (nv.getNgaySinh().isAfter(LocalDate.now())) {
                throw new BusinessException("Ngày sinh không được sau ngày hôm nay.");
            }
            if (nv.getNgaySinh().isBefore(LocalDate.of(1900, 1, 1))) {
                throw new BusinessException("Ngày sinh không hợp lệ (phải sau năm 1900).");
            }
        }
        nv.setDienThoai(ValidateUtil.phone(nv.getDienThoai(), false, "điện thoại"));
        nv.setEmail(ValidateUtil.email(nv.getEmail()));
        nv.setDiaChi(ValidateUtil.optionalText(nv.getDiaChi(), "địa chỉ", 255));
        nv.setChucVu(ValidateUtil.optionalText(nv.getChucVu(), "chức vụ", 50));
        nv.setTenDangNhap(ValidateUtil.username(nv.getTenDangNhap()));
        if (nv.getVaiTro() == null) throw new BusinessException("Vui lòng chọn vai trò (Quản lý / Nhân viên).");
        if (nv.getNgayVaoLam() != null && nv.getNgayVaoLam().isBefore(LocalDate.of(1900, 1, 1))) {
            throw new BusinessException("Ngày vào làm không hợp lệ.");
        }
    }

    /** Xuất danh sách nhân viên ra Excel (không xuất mật khẩu). */
    public void xuatExcel(List<NhanVien> ds, File file) {
        String[] headers = {"Mã NV", "Họ tên", "Giới tính", "Ngày sinh", "Điện thoại", "Email", "Địa chỉ", "Chức vụ",
                "Tên đăng nhập", "Vai trò", "Ngày vào làm", "Trạng thái"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (NhanVien n : ds) {
                rows.add(new Object[]{n.getMaNV(), n.getTenNV(), n.getGioiTinh(), DateUtil.formatDate(n.getNgaySinh()),
                        n.getDienThoai(), n.getEmail(), n.getDiaChi(), n.getChucVu(), n.getTenDangNhap(),
                        n.getVaiTro().getNhan(), DateUtil.formatDate(n.getNgayVaoLam()),
                        n.isHoatDong() ? "Đang làm việc" : "Đã khóa"});
            }
        }
        ExcelHelper.export(file, "NhanVien", "DANH SÁCH NHÂN VIÊN", headers, rows);
    }
}
