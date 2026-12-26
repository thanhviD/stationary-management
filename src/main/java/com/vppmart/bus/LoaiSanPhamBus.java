package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.LoaiSanPhamDAO;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ loại sản phẩm (ngành hàng). */
public class LoaiSanPhamBus {

    private final LoaiSanPhamDAO loaiDAO = new LoaiSanPhamDAO();

    public List<LoaiSanPham> layTatCa() {
        return loaiDAO.findAll();
    }

    public List<LoaiSanPham> layDangSuDung() {
        return loaiDAO.findDangSuDung();
    }

    public List<LoaiSanPham> timKiem(String keyword) {
        return loaiDAO.timKiem(keyword);
    }

    public LoaiSanPham layTheoMa(int maLoai) {
        return loaiDAO.findById(maLoai);
    }

    public int them(LoaiSanPham loai) {
        chuanHoaVaKiemTra(loai);
        if (loaiDAO.existsTen(loai.getTenLoai(), null)) {
            throw new BusinessException("Tên loại sản phẩm \"" + loai.getTenLoai() + "\" đã tồn tại.");
        }
        return loaiDAO.insert(loai);
    }

    public boolean capNhat(LoaiSanPham loai) {
        if (loai == null || loai.getMaLoai() <= 0) throw new BusinessException("Chưa chọn loại sản phẩm cần cập nhật.");
        chuanHoaVaKiemTra(loai);
        if (loaiDAO.findById(loai.getMaLoai()) == null) {
            throw new BusinessException("Không tìm thấy loại sản phẩm cần cập nhật.");
        }
        if (loaiDAO.existsTen(loai.getTenLoai(), loai.getMaLoai())) {
            throw new BusinessException("Tên loại sản phẩm \"" + loai.getTenLoai() + "\" đã tồn tại.");
        }
        return loaiDAO.update(loai);
    }

    public boolean xoa(int maLoai) {
        LoaiSanPham loai = loaiDAO.findById(maLoai);
        if (loai == null) throw new BusinessException("Không tìm thấy loại sản phẩm cần xóa.");
        int soSanPham = loaiDAO.countSanPham(maLoai);
        if (soSanPham > 0) {
            throw new BusinessException("Không thể xóa loại sản phẩm \"" + loai.getTenLoai() + "\" vì đang có " + soSanPham
                    + " sản phẩm sử dụng. Hãy chuyển loại này sang trạng thái Ngừng sử dụng.");
        }
        return loaiDAO.delete(maLoai);
    }

    private void chuanHoaVaKiemTra(LoaiSanPham loai) {
        if (loai == null) throw new BusinessException("Dữ liệu loại sản phẩm không hợp lệ.");
        loai.setTenLoai(ValidateUtil.requireText(loai.getTenLoai(), "tên loại sản phẩm", 100));
        loai.setMoTa(ValidateUtil.optionalText(loai.getMoTa(), "mô tả", 255));
    }

    /** Xuất danh sách loại sản phẩm ra Excel. */
    public void xuatExcel(List<LoaiSanPham> ds, File file) {
        String[] headers = {"Mã loại", "Tên loại sản phẩm", "Mô tả", "Số sản phẩm", "Trạng thái"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (LoaiSanPham l : ds) {
                rows.add(new Object[]{l.getMaLoai(), l.getTenLoai(), l.getMoTa(), l.getSoLuongSanPham(),
                        l.isDangSuDung() ? "Đang sử dụng" : "Ngừng sử dụng"});
            }
        }
        ExcelHelper.export(file, "LoaiSanPham", "DANH SÁCH LOẠI SẢN PHẨM", headers, rows);
    }
}
