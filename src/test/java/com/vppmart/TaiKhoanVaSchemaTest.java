package com.vppmart;

import com.vppmart.bus.AuthBus;
import com.vppmart.bus.SchemaInfoBus;
import com.vppmart.common.BusinessException;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.model.NhanVien;
import com.vppmart.model.VaiTro;
import com.vppmart.model.dto.TableSchemaInfo;
import com.vppmart.model.dto.TableSchemaInfo.ColumnSchemaInfo;
import com.vppmart.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử phần bổ sung theo phạm vi môn học:
 * đăng ký tài khoản qua thủ tục lưu trữ (CallableStatement) và đọc cấu trúc CSDL bằng ResultSetMetaData.
 */
class TaiKhoanVaSchemaTest {

    @BeforeEach
    void setUp() {
        TestDb.reset();
    }

    // ------------------------------------------------------------------ đăng ký tài khoản (stored procedure)

    @Test
    void dangKyTaiKhoanQuaThuTucLuuTru() {
        AuthBus auth = new AuthBus();
        NhanVienDAO dao = new NhanVienDAO();
        int truoc = dao.findAll().size();

        NhanVien nv = auth.dangKy("Nguyễn Văn Mới", "newuser01", "abc12345", "abc12345");

        assertNotNull(nv);
        assertTrue(nv.getMaNV() > 0);
        assertEquals("Nguyễn Văn Mới", nv.getTenNV());
        assertEquals("newuser01", nv.getTenDangNhap());
        assertEquals(VaiTro.NHAN_VIEN, nv.getVaiTro());
        assertTrue(nv.isHoatDong());
        assertEquals("Nhân viên", nv.getChucVu());
        assertEquals(LocalDate.now(), nv.getNgayVaoLam());

        // Mật khẩu được băm SHA-256 (64 ký tự hex), không lưu mật khẩu gốc
        assertEquals(64, nv.getMatKhau().length());
        assertEquals(PasswordUtil.hash("abc12345"), nv.getMatKhau());
        assertFalse(nv.getMatKhau().contains("abc12345"));

        assertEquals(truoc + 1, dao.findAll().size(), "Thủ tục phải thêm đúng 1 dòng nhân viên");

        // Tài khoản vừa tạo đăng nhập được ngay
        NhanVien dangNhap = auth.dangNhap("newuser01", "abc12345");
        assertEquals(nv.getMaNV(), dangNhap.getMaNV());
        assertThrows(BusinessException.class, () -> auth.dangNhap("newuser01", "sai-mat-khau"));
    }

    @Test
    void goiTrucTiepThuTucDangKyTraVeMaNhanVien() {
        NhanVienDAO dao = new NhanVienDAO();
        int maNV = dao.dangKyTaiKhoan("Trần Thị Thủ Tục", "proctest", PasswordUtil.hash("123456"), "Nhân viên");
        assertTrue(maNV > 0);
        NhanVien nv = dao.findById(maNV);
        assertNotNull(nv);
        assertEquals("Trần Thị Thủ Tục", nv.getTenNV());
        assertEquals("proctest", nv.getTenDangNhap());
        assertTrue(nv.isHoatDong());
    }

    @Test
    void dangKyTuChoiDuLieuKhongHopLe() {
        AuthBus auth = new AuthBus();
        NhanVienDAO dao = new NhanVienDAO();
        int truoc = dao.findAll().size();

        // Tên đăng nhập đã tồn tại
        BusinessException trung = assertThrows(BusinessException.class,
                () -> auth.dangKy("Người Trùng", "admin", "123456", "123456"));
        assertTrue(trung.getMessage().contains("đã được sử dụng"));

        // Không phân biệt hoa thường khi kiểm tra trùng
        auth.dangKy("Người Mới", "trung.ten", "123456", "123456");
        BusinessException trungCase = assertThrows(BusinessException.class,
                () -> auth.dangKy("Người Khác", "TRUNG.TEN", "123456", "123456"));
        assertTrue(trungCase.getMessage().contains("đã được sử dụng"));

        // Tên đăng nhập có khoảng trắng
        BusinessException khoangTrang = assertThrows(BusinessException.class,
                () -> auth.dangKy("Người Lỗi", "co khoang trang", "123456", "123456"));
        assertTrue(khoangTrang.getMessage().contains("khoảng trắng"));

        // Tên đăng nhập quá ngắn / ký tự không hợp lệ
        assertThrows(BusinessException.class, () -> auth.dangKy("Người Lỗi", "ab", "123456", "123456"));
        assertThrows(BusinessException.class, () -> auth.dangKy("Người Lỗi", "tên-có-dấu", "123456", "123456"));

        // Mật khẩu dưới 6 ký tự
        BusinessException ngan = assertThrows(BusinessException.class,
                () -> auth.dangKy("Người Lỗi", "hopLe01", "12345", "12345"));
        assertTrue(ngan.getMessage().contains("6 ký tự"));

        // Xác nhận mật khẩu không khớp
        BusinessException khongKhop = assertThrows(BusinessException.class,
                () -> auth.dangKy("Người Lỗi", "hopLe02", "123456", "1234567"));
        assertTrue(khongKhop.getMessage().contains("không khớp"));

        // Họ tên rỗng / quá ngắn
        assertThrows(BusinessException.class, () -> auth.dangKy("   ", "hopLe03", "123456", "123456"));
        assertThrows(BusinessException.class, () -> auth.dangKy("A", "hopLe04", "123456", "123456"));

        // Chỉ có duy nhất tài khoản "trung.ten" được thêm thành công
        assertEquals(truoc + 1, dao.findAll().size(), "Các lần đăng ký lỗi không được ghi thêm dòng nào");
    }

    // ------------------------------------------------------------------ cấu trúc CSDL (ResultSetMetaData)

    @Test
    void docCauTrucBangResultSetMetaData() {
        List<TableSchemaInfo> ds = new SchemaInfoBus().docCauTruc();

        assertEquals(9, ds.size(), "CSDL có đúng 9 bảng");
        assertEquals(List.of("LoaiSanPham", "NhaCungCap", "KhachHang", "NhanVien", "SanPham",
                        "HoaDon", "ChiTietHoaDon", "PhieuNhap", "ChiTietPhieuNhap"),
                ds.stream().map(TableSchemaInfo::tenBang).toList());

        for (TableSchemaInfo t : ds) {
            assertEquals(t.soCot(), t.cot().size(), "Số cột metadata phải khớp danh sách cột: " + t.tenBang());
            assertEquals(t.soCot(), t.cot().get(t.soCot() - 1).thuTu());
            for (ColumnSchemaInfo c : t.cot()) {
                assertNotNull(c.tenCot());
                assertFalse(c.tenCot().isBlank());
                assertNotNull(c.kieuDuLieu(), "Kiểu dữ liệu cột " + c.tenCot());
                assertFalse(c.kieuDuLieu().isBlank());
                assertNotNull(c.kichThuoc(), "Kích thước cột " + c.tenCot());
                assertFalse(c.kichThuoc().isBlank());
            }
        }

        TableSchemaInfo sanPham = timBang(ds, "SanPham");
        assertEquals("Sản phẩm", sanPham.moTa());
        assertEquals(13, sanPham.soCot());
        assertEquals(40, sanPham.soDong(), "Bảng SanPham có 40 dòng dữ liệu mẫu");
        ColumnSchemaInfo maSP = timCot(sanPham, "MaSP");
        assertFalse(maSP.choPhepNull(), "Khóa chính MaSP không được NULL");
        ColumnSchemaInfo tenSP = timCot(sanPham, "TenSP");
        assertFalse(tenSP.choPhepNull());
        ColumnSchemaInfo moTa = timCot(sanPham, "MoTa");
        assertTrue(moTa.choPhepNull());
        ColumnSchemaInfo giaBan = timCot(sanPham, "GiaBan");
        assertTrue(giaBan.kieuDuLieu().toUpperCase().contains("DECIMAL"), "GiaBan kiểu DECIMAL: " + giaBan.kieuDuLieu());
        assertEquals("18,2", giaBan.kichThuoc(), "DECIMAL(18,2) → precision,scale");

        TableSchemaInfo hoaDon = timBang(ds, "HoaDon");
        assertEquals(10, hoaDon.soCot());
        assertFalse(timCot(hoaDon, "MaHD").choPhepNull());
        assertTrue(timCot(hoaDon, "GhiChu").choPhepNull());

        TableSchemaInfo chiTietHoaDon = timBang(ds, "ChiTietHoaDon");
        assertEquals(5, chiTietHoaDon.soCot());
        assertEquals(List.of("MaHD", "MaSP", "SoLuong", "DonGia", "ThanhTien"),
                chiTietHoaDon.cot().stream().map(ColumnSchemaInfo::tenCot).toList());
    }

    private static TableSchemaInfo timBang(List<TableSchemaInfo> ds, String tenBang) {
        return ds.stream().filter(t -> t.tenBang().equals(tenBang)).findFirst().orElseThrow();
    }

    private static ColumnSchemaInfo timCot(TableSchemaInfo t, String tenCot) {
        return t.cot().stream().filter(c -> c.tenCot().equalsIgnoreCase(tenCot)).findFirst().orElseThrow();
    }
}
