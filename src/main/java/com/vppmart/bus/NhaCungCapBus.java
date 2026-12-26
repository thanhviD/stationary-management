package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.NhaCungCapDAO;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ nhà cung cấp. */
public class NhaCungCapBus {

    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();

    public List<NhaCungCap> layTatCa() {
        return nccDAO.findAll();
    }

    public List<NhaCungCap> layHoatDong() {
        return nccDAO.findHoatDong();
    }

    public List<NhaCungCap> timKiem(String keyword) {
        return nccDAO.timKiem(keyword);
    }

    /** Tìm theo mã (trả về null nếu không có). */
    public NhaCungCap timTheoMa(int maNCC) {
        return nccDAO.findById(maNCC);
    }

    public List<NhaCungCap> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return nccDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public int them(NhaCungCap ncc) {
        chuanHoaVaKiemTra(ncc);
        if (nccDAO.existsTen(ncc.getTenNCC(), null)) {
            throw new BusinessException("Nhà cung cấp \"" + ncc.getTenNCC() + "\" đã tồn tại.");
        }
        return nccDAO.insert(ncc);
    }

    public boolean capNhat(NhaCungCap ncc) {
        if (ncc == null || ncc.getMaNCC() <= 0) throw new BusinessException("Chưa chọn nhà cung cấp cần cập nhật.");
        chuanHoaVaKiemTra(ncc);
        if (nccDAO.findById(ncc.getMaNCC()) == null) {
            throw new BusinessException("Không tìm thấy nhà cung cấp cần cập nhật.");
        }
        if (nccDAO.existsTen(ncc.getTenNCC(), ncc.getMaNCC())) {
            throw new BusinessException("Tên nhà cung cấp \"" + ncc.getTenNCC() + "\" đã tồn tại.");
        }
        return nccDAO.update(ncc);
    }

    public boolean xoa(int maNCC) {
        NhaCungCap ncc = nccDAO.findById(maNCC);
        if (ncc == null) throw new BusinessException("Không tìm thấy nhà cung cấp cần xóa.");
        int soSanPham = nccDAO.countSanPham(maNCC);
        if (soSanPham > 0) {
            throw new BusinessException("Không thể xóa nhà cung cấp \"" + ncc.getTenNCC() + "\" vì đang cung cấp " + soSanPham
                    + " sản phẩm. Hãy chuyển sang trạng thái Ngừng hợp tác.");
        }
        int soPhieuNhap = nccDAO.countPhieuNhap(maNCC);
        if (soPhieuNhap > 0) {
            throw new BusinessException("Không thể xóa nhà cung cấp \"" + ncc.getTenNCC() + "\" vì đã có " + soPhieuNhap
                    + " phiếu nhập hàng. Hãy chuyển sang trạng thái Ngừng hợp tác.");
        }
        return nccDAO.delete(maNCC);
    }

    private void chuanHoaVaKiemTra(NhaCungCap ncc) {
        if (ncc == null) throw new BusinessException("Dữ liệu nhà cung cấp không hợp lệ.");
        ncc.setTenNCC(ValidateUtil.requireText(ncc.getTenNCC(), "tên nhà cung cấp", 150));
        ncc.setNguoiLienHe(ValidateUtil.optionalText(ncc.getNguoiLienHe(), "người liên hệ", 100));
        ncc.setDienThoai(ValidateUtil.phone(ncc.getDienThoai(), false, "điện thoại"));
        ncc.setEmail(ValidateUtil.email(ncc.getEmail()));
        ncc.setDiaChi(ValidateUtil.optionalText(ncc.getDiaChi(), "địa chỉ", 255));
    }

    public void xuatExcel(List<NhaCungCap> ds, File file) {
        String[] headers = {"Mã NCC", "Tên nhà cung cấp", "Người liên hệ", "Điện thoại", "Email", "Địa chỉ", "Trạng thái"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (NhaCungCap n : ds) {
                rows.add(new Object[]{n.getMaNCC(), n.getTenNCC(), n.getNguoiLienHe(), n.getDienThoai(), n.getEmail(),
                        n.getDiaChi(), n.isHoatDong() ? "Đang hợp tác" : "Ngừng hợp tác"});
            }
        }
        ExcelHelper.export(file, "NhaCungCap", "DANH SÁCH NHÀ CUNG CẤP", headers, rows);
    }
}
