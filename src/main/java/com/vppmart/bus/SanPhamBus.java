package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.LoaiSanPhamDAO;
import com.vppmart.dao.NhaCungCapDAO;
import com.vppmart.dao.SanPhamDAO;
import com.vppmart.model.LoaiSanPham;
import com.vppmart.model.NhaCungCap;
import com.vppmart.model.SanPham;
import com.vppmart.model.dto.ImportResult;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.util.ExcelHelper;
import com.vppmart.util.MoneyUtil;
import com.vppmart.util.ValidateUtil;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Nghiệp vụ sản phẩm văn phòng phẩm: CRUD, tìm kiếm thường/nâng cao, nhập & xuất Excel. */
public class SanPhamBus {

    /** Tiêu đề các cột của file Excel nhập sản phẩm (dùng chung cho nhập và tạo file mẫu). */
    public static final String[] EXCEL_HEADERS = {
            "Tên sản phẩm*", "Loại sản phẩm*", "Nhà cung cấp", "Đơn vị tính*", "Giá nhập*", "Giá bán*",
            "Số lượng tồn", "Mức tối thiểu", "Vị trí kho", "Mô tả", "Trạng thái"
    };

    private static final int SO_LUONG_TOI_DA = 1_000_000;

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final LoaiSanPhamDAO loaiDAO = new LoaiSanPhamDAO();
    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();

    public List<SanPham> timKiem(String keyword, Integer maLoai, Boolean dangKinhDoanh, Boolean sapHet) {
        return sanPhamDAO.timKiem(keyword, maLoai, dangKinhDoanh, sapHet);
    }

    public List<SanPham> timKiem(String keyword) {
        return sanPhamDAO.timKiem(keyword, null, null, null);
    }

    public List<SanPham> layDangKinhDoanh() {
        return sanPhamDAO.findDangKinhDoanh();
    }

    public SanPham layTheoMa(int maSP) {
        return sanPhamDAO.findById(maSP);
    }

    public List<SanPham> timKiemNangCao(List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new BusinessException("Vui lòng thêm ít nhất một điều kiện tìm kiếm nâng cao.");
        }
        try {
            return sanPhamDAO.timKiemNangCao(conditions);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public int themSanPham(SanPham sp) {
        chuanHoaVaKiemTra(sp);
        if (sanPhamDAO.existsTen(sp.getTenSP(), null)) {
            throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" đã tồn tại. Vui lòng nhập tên khác.");
        }
        return sanPhamDAO.insert(sp);
    }

    public boolean capNhatSanPham(SanPham sp) {
        if (sp == null || sp.getMaSP() <= 0) throw new BusinessException("Chưa chọn sản phẩm cần cập nhật.");
        if (sanPhamDAO.findById(sp.getMaSP()) == null) {
            throw new BusinessException("Không tìm thấy sản phẩm cần cập nhật.");
        }
        chuanHoaVaKiemTra(sp);
        if (sanPhamDAO.existsTen(sp.getTenSP(), sp.getMaSP())) {
            throw new BusinessException("Tên sản phẩm \"" + sp.getTenSP() + "\" đã được sử dụng cho sản phẩm khác.");
        }
        return sanPhamDAO.update(sp);
    }

    public boolean xoaSanPham(int maSP) {
        SanPham sp = sanPhamDAO.findById(maSP);
        if (sp == null) throw new BusinessException("Không tìm thấy sản phẩm cần xóa.");
        int soHoaDon = sanPhamDAO.countChiTietHoaDon(maSP);
        int soPhieuNhap = sanPhamDAO.countChiTietPhieuNhap(maSP);
        if (soHoaDon > 0 || soPhieuNhap > 0) {
            throw new BusinessException("Không thể xóa sản phẩm \"" + sp.getTenSP() + "\" vì đã phát sinh " + soHoaDon
                    + " dòng hóa đơn và " + soPhieuNhap + " dòng phiếu nhập. Hãy chuyển sản phẩm sang trạng thái Ngừng kinh doanh.");
        }
        return sanPhamDAO.delete(maSP);
    }

    private void chuanHoaVaKiemTra(SanPham sp) {
        if (sp == null) throw new BusinessException("Dữ liệu sản phẩm không hợp lệ.");
        sp.setTenSP(ValidateUtil.requireText(sp.getTenSP(), "tên sản phẩm", 150));
        sp.setDonViTinh(ValidateUtil.requireText(sp.getDonViTinh(), "đơn vị tính", 30));
        if (loaiDAO.findById(sp.getMaLoai()) == null) {
            throw new BusinessException("Loại sản phẩm không tồn tại. Vui lòng chọn lại.");
        }
        if (sp.getMaNCC() != null && nccDAO.findById(sp.getMaNCC()) == null) {
            throw new BusinessException("Nhà cung cấp không tồn tại. Vui lòng chọn lại.");
        }
        if (sp.getGiaNhap() == null || sp.getGiaNhap().signum() < 0) {
            throw new BusinessException("Giá nhập phải là số không âm.");
        }
        if (sp.getGiaBan() == null || sp.getGiaBan().signum() < 0) {
            throw new BusinessException("Giá bán phải là số không âm.");
        }
        sp.setGiaNhap(sp.getGiaNhap().setScale(0, RoundingMode.HALF_UP));
        sp.setGiaBan(sp.getGiaBan().setScale(0, RoundingMode.HALF_UP));
        if (sp.getGiaBan().compareTo(sp.getGiaNhap()) < 0) {
            throw new BusinessException("Giá bán phải lớn hơn hoặc bằng giá nhập (" + MoneyUtil.formatVnd(sp.getGiaNhap()) + ").");
        }
        if (sp.getSoLuongTon() < 0) throw new BusinessException("Số lượng tồn không được âm.");
        if (sp.getSoLuongTon() > SO_LUONG_TOI_DA) throw new BusinessException("Số lượng tồn quá lớn (tối đa " + MoneyUtil.formatInteger(SO_LUONG_TOI_DA) + ").");
        if (sp.getMucToiThieu() < 0) throw new BusinessException("Mức tồn tối thiểu không được âm.");
        if (sp.getMucToiThieu() > SO_LUONG_TOI_DA) throw new BusinessException("Mức tồn tối thiểu quá lớn (tối đa " + MoneyUtil.formatInteger(SO_LUONG_TOI_DA) + ").");
        sp.setViTriKho(ValidateUtil.optionalText(sp.getViTriKho(), "vị trí kho", 50));
        sp.setHinhAnh(ValidateUtil.optionalText(sp.getHinhAnh(), "hình ảnh", 255));
        sp.setMoTa(ValidateUtil.optionalText(sp.getMoTa(), "mô tả", 500));
    }

    // ------------------------------------------------------------------ Excel

    /**
     * Nhập sản phẩm từ file Excel. Mỗi dòng hợp lệ được thêm mới ngay; dòng lỗi được ghi lại để báo cáo,
     * các dòng còn lại vẫn tiếp tục nhập.
     */
    public ImportResult nhapExcel(File file) {
        List<ExcelHelper.SheetRow> rows = ExcelHelper.readRows(file, EXCEL_HEADERS);
        if (rows.isEmpty()) {
            throw new BusinessException("File Excel không có dòng dữ liệu nào để nhập.");
        }
        Map<String, LoaiSanPham> loaiMap = new HashMap<>();
        for (LoaiSanPham l : loaiDAO.findAll()) loaiMap.put(norm(l.getTenLoai()), l);
        Map<String, NhaCungCap> nccMap = new HashMap<>();
        for (NhaCungCap n : nccDAO.findAll()) nccMap.put(norm(n.getTenNCC()), n);

        ImportResult result = new ImportResult();
        result.setTongSo(rows.size());
        for (ExcelHelper.SheetRow row : rows) {
            String[] v = row.getValues();
            try {
                SanPham sp = new SanPham();
                sp.setTenSP(cell(v, 0));
                String tenLoai = cell(v, 1);
                if (tenLoai.isEmpty()) throw new BusinessException("Thiếu thông tin Loại sản phẩm.");
                LoaiSanPham loai = loaiMap.get(norm(tenLoai));
                if (loai == null) {
                    throw new BusinessException("Loại sản phẩm \"" + tenLoai + "\" không tồn tại trong hệ thống (xem menu Loại sản phẩm).");
                }
                sp.setMaLoai(loai.getMaLoai());
                String tenNCC = cell(v, 2);
                if (!tenNCC.isEmpty()) {
                    NhaCungCap ncc = nccMap.get(norm(tenNCC));
                    if (ncc == null) {
                        throw new BusinessException("Nhà cung cấp \"" + tenNCC + "\" không tồn tại trong hệ thống (xem menu Nhà cung cấp).");
                    }
                    sp.setMaNCC(ncc.getMaNCC());
                }
                sp.setDonViTinh(cell(v, 3));
                sp.setGiaNhap(MoneyUtil.parseVnd(cell(v, 4), "giá nhập"));
                sp.setGiaBan(MoneyUtil.parseVnd(cell(v, 5), "giá bán"));
                sp.setSoLuongTon(parseInt(cell(v, 6), 0, "Số lượng tồn"));
                sp.setMucToiThieu(parseInt(cell(v, 7), 5, "Mức tối thiểu"));
                sp.setViTriKho(emptyToNull(cell(v, 8)));
                sp.setMoTa(emptyToNull(cell(v, 9)));
                sp.setTrangThai(parseTrangThai(cell(v, 10)));
                chuanHoaVaKiemTra(sp);
                if (sanPhamDAO.existsTen(sp.getTenSP(), null)) {
                    throw new BusinessException("Sản phẩm \"" + sp.getTenSP() + "\" đã tồn tại trong hệ thống.");
                }
                sanPhamDAO.insert(sp);
                result.setThanhCong(result.getThanhCong() + 1);
            } catch (BusinessException e) {
                result.addLoi("Dòng " + row.getRowNumber() + ": " + e.getMessage());
            }
        }
        return result;
    }

    /** Xuất danh sách sản phẩm ra file Excel. */
    public void xuatExcel(List<SanPham> ds, File file) {
        String[] headers = {"Mã SP", "Tên sản phẩm", "Loại sản phẩm", "Nhà cung cấp", "Đơn vị tính", "Giá nhập", "Giá bán",
                "Số lượng tồn", "Mức tối thiểu", "Trạng thái tồn kho", "Vị trí kho", "Mô tả", "Trạng thái kinh doanh"};
        List<Object[]> rows = new ArrayList<>();
        if (ds != null) {
            for (SanPham sp : ds) {
                rows.add(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getTenLoai(), sp.getTenNhaCungCap(), sp.getDonViTinh(),
                        sp.getGiaNhap(), sp.getGiaBan(), sp.getSoLuongTon(), sp.getMucToiThieu(), nhanTonKho(sp),
                        sp.getViTriKho(), sp.getMoTa(), sp.isTrangThai() ? "Đang kinh doanh" : "Ngừng kinh doanh"});
            }
        }
        ExcelHelper.export(file, "SanPham", "DANH SÁCH SẢN PHẨM VĂN PHÒNG PHẨM", headers, rows);
    }

    /** Xuất file Excel mẫu (đúng cột để nhập) kèm sheet hướng dẫn. */
    public void xuatFileMau(File file) {
        List<String> guide = List.of(
                "HƯỚNG DẪN NHẬP SẢN PHẨM TỪ EXCEL",
                "1. Nhập dữ liệu bắt đầu từ dòng ngay dưới dòng tiêu đề (có thể xóa dòng tiêu đề mẫu và dùng file của bạn nếu đúng tên cột).",
                "2. Các cột bắt buộc (có dấu *): Tên sản phẩm, Loại sản phẩm, Đơn vị tính, Giá nhập, Giá bán.",
                "3. Loại sản phẩm: phải trùng tên với loại đã có trong hệ thống (xem menu Danh mục → Loại sản phẩm).",
                "4. Nhà cung cấp: để trống nếu chưa xác định; nếu nhập phải trùng tên nhà cung cấp đã có trong hệ thống.",
                "5. Giá nhập, Giá bán: số nguyên VND, không nhập chữ (ví dụ: 3500 hoặc 3.500). Giá bán phải lớn hơn hoặc bằng giá nhập.",
                "6. Số lượng tồn: mặc định 0. Mức tối thiểu: mặc định 5. Vị trí kho và Mô tả: có thể để trống.",
                "7. Trạng thái: Đang kinh doanh (mặc định) hoặc Ngừng kinh doanh.",
                "8. Sản phẩm trùng tên đã có sẽ được bỏ qua và ghi rõ lỗi ở cửa sổ kết quả; các dòng hợp lệ khác vẫn được nhập.",
                "MẸO: Vào menu Sản phẩm → Xuất Excel để lấy danh sách hiện tại làm mẫu, sau đó sửa nội dung và dùng Nhập Excel.",
                "",
                "Ví dụ một dòng dữ liệu:",
                "Bút bi Xanh 0.5mm | Bút viết | Công ty CP Tập đoàn Thiên Long | Cây | 3500 | 5000 | 100 | 20 | Kệ A1 | Bút bi mực xanh | Đang kinh doanh"
        );
        ExcelHelper.exportTemplate(file, "SanPham", "MẪU NHẬP SẢN PHẨM VĂN PHÒNG PHẨM", EXCEL_HEADERS, guide);
    }

    // ------------------------------------------------------------------ helpers

    private static String cell(String[] values, int index) {
        if (values == null || index < 0 || index >= values.length || values[index] == null) return "";
        return values[index].trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private static int parseInt(String text, int defaultValue, String fieldName) {
        if (text == null || text.trim().isEmpty()) return defaultValue;
        String cleaned = text.trim().replaceAll("[\\s.,]", "");
        if (!cleaned.matches("\\d+")) {
            throw new BusinessException(fieldName + " phải là số nguyên không âm (giá trị hiện tại: \"" + text.trim() + "\").");
        }
        try {
            long value = Long.parseLong(cleaned);
            if (value > SO_LUONG_TOI_DA) throw new BusinessException(fieldName + " quá lớn (tối đa " + MoneyUtil.formatInteger(SO_LUONG_TOI_DA) + ").");
            return (int) value;
        } catch (NumberFormatException e) {
            throw new BusinessException(fieldName + " quá lớn (tối đa " + MoneyUtil.formatInteger(SO_LUONG_TOI_DA) + ").");
        }
    }

    private static boolean parseTrangThai(String text) {
        String n = norm(text);
        if (n.isEmpty() || n.equals("dang kinh doanh") || n.equals("dang ban") || n.equals("co") || n.equals("1") || n.equals("true")) return true;
        if (n.equals("ngung kinh doanh") || n.equals("ngung ban") || n.equals("khong") || n.equals("0") || n.equals("false")) return false;
        throw new BusinessException("Trạng thái \"" + text + "\" không hợp lệ (chỉ nhận: Đang kinh doanh / Ngừng kinh doanh).");
    }

    /** Chuẩn hóa chuỗi để so khớp tên: chữ thường, bỏ dấu tiếng Việt, gộp khoảng trắng. */
    static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        n = n.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
        return n.replaceAll("\\s+", " ").trim();
    }

    private static String nhanTonKho(SanPham sp) {
        if (!sp.isTrangThai()) return "Ngừng kinh doanh";
        if (sp.isHetHang()) return "Hết hàng";
        if (sp.isSapHet()) return "Sắp hết";
        return "Còn hàng";
    }

    /** Tiện ích cho UI: chuyển BigDecimal tiền từ chuỗi người dùng nhập (có kiểm tra). */
    public static BigDecimal parseTien(String text, String fieldName) {
        return MoneyUtil.parseVnd(text, fieldName);
    }
}
