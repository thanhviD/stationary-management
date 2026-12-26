package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.KhachHangDAO;
import com.vppmart.model.KhachHang;
import com.vppmart.model.LoaiKhachHang;
import com.vppmart.model.dto.ImportResult;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.DateUtil;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ khách hàng: CRUD, tìm kiếm thường/nâng cao, nhập & xuất Excel. */
public class KhachHangBus {

    /** Tiêu đề các cột của file Excel nhập khách hàng. */
    public static final String[] EXCEL_HEADERS = {
            "Tên khách hàng*", "Điện thoại", "Email", "Địa chỉ", "Loại khách hàng", "Trạng thái"
    };

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();

    public List<KhachHang> layTatCa() {
        return khachHangDAO.findAll();
    }

    public List<KhachHang> layHoatDong() {
        return khachHangDAO.findHoatDong();
    }

    public KhachHang layTheoMa(int maKH) {
        return khachHangDAO.findById(maKH);
    }

    public List<KhachHang> timKiem(String keyword) {
        return khachHangDAO.timKiem(keyword);
    }

    public List<KhachHang> timKiem(String keyword, LoaiKhachHang loaiKH) {
        return khachHangDAO.timKiem(keyword, loaiKH);
    }

    public List<KhachHang> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return khachHangDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public int them(KhachHang kh) {
        chuanHoaVaKiemTra(kh);
        if (khachHangDAO.existsTenAndPhone(kh.getTenKH(), kh.getDienThoai(), null)) {
            throw new BusinessException("Khách hàng \"" + kh.getTenKH() + "\" với số điện thoại này đã tồn tại.");
        }
        kh.setDiemTichLuy(0);
        kh.setNgayTao(null);
        return khachHangDAO.insert(kh);
    }

    public boolean capNhat(KhachHang kh) {
        if (kh == null || kh.getMaKH() <= 0) throw new BusinessException("Chưa chọn khách hàng cần cập nhật.");
        if (khachHangDAO.findById(kh.getMaKH()) == null) {
            throw new BusinessException("Không tìm thấy khách hàng cần cập nhật.");
        }
        chuanHoaVaKiemTra(kh);
        if (khachHangDAO.existsTenAndPhone(kh.getTenKH(), kh.getDienThoai(), kh.getMaKH())) {
            throw new BusinessException("Khách hàng \"" + kh.getTenKH() + "\" với số điện thoại này đã tồn tại.");
        }
        return khachHangDAO.update(kh);
    }

    public boolean xoa(int maKH) {
        KhachHang kh = khachHangDAO.findById(maKH);
        if (kh == null) throw new BusinessException("Không tìm thấy khách hàng cần xóa.");
        int soHoaDon = khachHangDAO.countHoaDon(maKH);
        if (soHoaDon > 0) {
            throw new BusinessException("Không thể xóa khách hàng \"" + kh.getTenKH() + "\" vì đã có " + soHoaDon
                    + " hóa đơn. Hãy chuyển khách hàng sang trạng thái Ngừng hoạt động.");
        }
        return khachHangDAO.delete(maKH);
    }

    private void chuanHoaVaKiemTra(KhachHang kh) {
        if (kh == null) throw new BusinessException("Dữ liệu khách hàng không hợp lệ.");
        kh.setTenKH(ValidateUtil.requireText(kh.getTenKH(), "tên khách hàng", 150));
        kh.setDienThoai(ValidateUtil.phone(kh.getDienThoai(), false, "điện thoại"));
        kh.setEmail(ValidateUtil.email(kh.getEmail()));
        kh.setDiaChi(ValidateUtil.optionalText(kh.getDiaChi(), "địa chỉ", 255));
        if (kh.getLoaiKH() == null) throw new BusinessException("Vui lòng chọn loại khách hàng (Bán lẻ / Bán buôn).");
        if (kh.getDiemTichLuy() < 0) throw new BusinessException("Điểm tích lũy không được âm.");
    }

    // ------------------------------------------------------------------ Excel

    /**
     * Nhập khách hàng từ Excel. Dòng hợp lệ được thêm mới với 0 điểm; dòng lỗi được ghi lại và bỏ qua.
     */
    public ImportResult nhapExcel(File file) {
        List<ExcelHelper.SheetRow> rows = ExcelHelper.readRows(file, EXCEL_HEADERS);
        if (rows.isEmpty()) {
            throw new BusinessException("File Excel không có dòng dữ liệu nào để nhập.");
        }
        ImportResult result = new ImportResult();
        result.setTongSo(rows.size());
        for (ExcelHelper.SheetRow row : rows) {
            String[] v = row.getValues();
            try {
                KhachHang kh = new KhachHang();
                kh.setTenKH(cell(v, 0));
                kh.setDienThoai(emptyToNull(cell(v, 1)));
                kh.setEmail(emptyToNull(cell(v, 2)));
                kh.setDiaChi(emptyToNull(cell(v, 3)));
                kh.setLoaiKH(parseLoai(cell(v, 4)));
                kh.setTrangThai(parseTrangThai(cell(v, 5)));
                chuanHoaVaKiemTra(kh);
                if (khachHangDAO.existsTenAndPhone(kh.getTenKH(), kh.getDienThoai(), null)) {
                    throw new BusinessException("Khách hàng \"" + kh.getTenKH() + "\" với số điện thoại này đã tồn tại.");
                }
                kh.setDiemTichLuy(0);
                kh.setNgayTao(null);
                khachHangDAO.insert(kh);
                result.setThanhCong(result.getThanhCong() + 1);
            } catch (BusinessException e) {
                result.addLoi("Dòng " + row.getRowNumber() + ": " + e.getMessage());
            }
        }
        return result;
    }

    /** Xuất danh sách khách hàng ra Excel. */
    public void xuatExcel(List<KhachHang> ds, File file) {
        String[] headers = {"Mã KH", "Tên khách hàng", "Điện thoại", "Email", "Địa chỉ", "Loại khách hàng", "Điểm tích lũy", "Ngày tạo", "Trạng thái"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (KhachHang k : ds) {
                rows.add(new Object[]{k.getMaKH(), k.getTenKH(), k.getDienThoai(), k.getEmail(), k.getDiaChi(),
                        k.getLoaiKH().getNhan(), k.getDiemTichLuy(), DateUtil.formatDate(k.getNgayTao()),
                        k.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động"});
            }
        }
        ExcelHelper.export(file, "KhachHang", "DANH SÁCH KHÁCH HÀNG", headers, rows);
    }

    /** Xuất file Excel mẫu nhập khách hàng kèm sheet hướng dẫn. */
    public void xuatFileMau(File file) {
        List<String> guide = List.of(
                "HƯỚNG DẪN NHẬP KHÁCH HÀNG TỪ EXCEL",
                "1. Nhập dữ liệu bắt đầu từ dòng ngay dưới dòng tiêu đề (có thể dùng file của bạn nếu đúng tên cột).",
                "2. Cột bắt buộc: Tên khách hàng. Các cột còn lại có thể để trống.",
                "3. Điện thoại: 9-12 chữ số, có thể có dấu chấm/khoảng trắng (ví dụ 0912.345.678).",
                "4. Email: đúng định dạng (ví dụ ten@domain.com) nếu có nhập.",
                "5. Loại khách hàng: Bán lẻ (mặc định) hoặc Bán buôn.",
                "6. Trạng thái: Đang hoạt động (mặc định) hoặc Ngừng hoạt động.",
                "7. Khách hàng trùng cả tên và số điện thoại sẽ bị bỏ qua và ghi rõ lỗi; các dòng hợp lệ khác vẫn được nhập.",
                "8. Khách hàng mới được nhập sẽ có Điểm tích lũy = 0.",
                "",
                "Ví dụ một dòng dữ liệu:",
                "Công ty TNHH Văn phòng phẩm Minh Anh | 0912.345.678 | lienhe@minhanh.vn | 12 Nguyễn Trãi, Hà Nội | Bán buôn | Đang hoạt động"
        );
        ExcelHelper.exportTemplate(file, "KhachHang", "MẪU NHẬP KHÁCH HÀNG", EXCEL_HEADERS, guide);
    }

    private static String cell(String[] values, int index) {
        if (values == null || index < 0 || index >= values.length || values[index] == null) return "";
        return values[index].trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private static LoaiKhachHang parseLoai(String text) {
        String n = SanPhamBus.norm(text);
        if (n.isEmpty() || n.equals("ban le") || n.equals("le")) return LoaiKhachHang.BAN_LE;
        if (n.equals("ban buon") || n.equals("buon") || n.equals("si")) return LoaiKhachHang.BAN_BUON;
        throw new BusinessException("Loại khách hàng \"" + text + "\" không hợp lệ (chỉ nhận: Bán lẻ / Bán buôn).");
    }

    private static boolean parseTrangThai(String text) {
        String n = SanPhamBus.norm(text);
        if (n.isEmpty() || n.equals("dang hoat dong") || n.equals("hoat dong") || n.equals("co") || n.equals("1") || n.equals("true")) return true;
        if (n.equals("ngung hoat dong") || n.equals("khong hoat dong") || n.equals("khong") || n.equals("0") || n.equals("false")) return false;
        throw new BusinessException("Trạng thái \"" + text + "\" không hợp lệ (chỉ nhận: Đang hoạt động / Ngừng hoạt động).");
    }
}
