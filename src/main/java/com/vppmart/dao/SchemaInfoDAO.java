package com.vppmart.dao;

import com.vppmart.common.DataAccessException;
import com.vppmart.model.dto.TableSchemaInfo;
import com.vppmart.model.dto.TableSchemaInfo.ColumnSchemaInfo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Đọc cấu trúc 9 bảng của CSDL bằng ResultSetMetaData (JDBC):
 * số cột, tên cột, kiểu dữ liệu, kích thước, cho phép NULL (kèm số dòng hiện có của mỗi bảng).
 */
public class SchemaInfoDAO {

    /**
     * Tên cột viết đúng chuẩn thiết kế (PascalCase). H2 lưu định danh không trích dẫn ở dạng chữ thường
     * (DATABASE_TO_LOWER) nên metadata trả về "mahd", "masp"...; bảng tra này giúp hộp thoại hiển thị
     * thống nhất với SQL Server (MaHD, MaSP...).
     */
    private static final Map<String, String> TEN_COT_CHUAN = new LinkedHashMap<>();

    /** Danh sách bảng theo thứ tự thiết kế: tên bảng vật lý → mô tả tiếng Việt. */
    private static final Map<String, String> BANG = new LinkedHashMap<>();

    static {
        String[] tenCot = {
                // LoaiSanPham
                "MaLoai", "TenLoai", "MoTa", "TrangThai",
                // NhaCungCap - KhachHang - NhanVien
                "MaNCC", "TenNCC", "NguoiLienHe", "DienThoai", "Email", "DiaChi",
                "MaKH", "TenKH", "LoaiKH", "DiemTichLuy", "NgayTao",
                "MaNV", "TenNV", "GioiTinh", "NgaySinh", "ChucVu", "TenDangNhap", "MatKhau", "VaiTro", "NgayVaoLam",
                // SanPham
                "MaSP", "TenSP", "DonViTinh", "GiaNhap", "GiaBan", "SoLuongTon", "MucToiThieu", "ViTriKho", "HinhAnh",
                // HoaDon - ChiTietHoaDon
                "MaHD", "NgayLap", "TongTien", "GiamGia", "ThanhTien", "PhuongThucTT", "GhiChu",
                "SoLuong", "DonGia",
                // PhieuNhap - ChiTietPhieuNhap
                "MaPN", "NgayNhap", "DonGiaNhap"
        };
        for (String cot : tenCot) {
            TEN_COT_CHUAN.put(cot.toUpperCase(Locale.ROOT), cot);
        }
    }

    static {
        BANG.put("LoaiSanPham", "Loại sản phẩm");
        BANG.put("NhaCungCap", "Nhà cung cấp");
        BANG.put("KhachHang", "Khách hàng");
        BANG.put("NhanVien", "Nhân viên");
        BANG.put("SanPham", "Sản phẩm");
        BANG.put("HoaDon", "Hóa đơn bán hàng");
        BANG.put("ChiTietHoaDon", "Chi tiết hóa đơn");
        BANG.put("PhieuNhap", "Phiếu nhập hàng");
        BANG.put("ChiTietPhieuNhap", "Chi tiết phiếu nhập");
    }

    /** Đọc cấu trúc của tất cả các bảng trong CSDL hiện hành. */
    public List<TableSchemaInfo> docCauTruc() {
        List<TableSchemaInfo> ketQua = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            for (Map.Entry<String, String> e : BANG.entrySet()) {
                ketQua.add(docBang(conn, e.getKey(), e.getValue()));
            }
            return ketQua;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi đọc cấu trúc cơ sở dữ liệu: " + e.getMessage(), e);
        }
    }

    private TableSchemaInfo docBang(Connection conn, String tenBang, String moTa) throws SQLException {
        List<ColumnSchemaInfo> cot = new ArrayList<>();
        int soCot;
        // Truy vấn không trả dòng nào nhưng vẫn có đầy đủ metadata mô tả các cột của bảng
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + tenBang + " WHERE 1 = 0")) {
            ResultSetMetaData md = rs.getMetaData();
            soCot = md.getColumnCount();
            for (int i = 1; i <= soCot; i++) {
                String kieu = md.getColumnTypeName(i);
                boolean choPhepNull = md.isNullable(i) != ResultSetMetaData.columnNoNulls;
                String tenCot = TEN_COT_CHUAN.getOrDefault(md.getColumnName(i).toUpperCase(Locale.ROOT), md.getColumnName(i));
                cot.add(new ColumnSchemaInfo(i, tenCot, kieu, kichThuoc(md, i, kieu), choPhepNull));
            }
        }
        int soDong;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tenBang)) {
            rs.next();
            soDong = rs.getInt(1);
        }
        return new TableSchemaInfo(tenBang, moTa, soDong, soCot, List.copyOf(cot));
    }

    /** Diễn giải kích thước cột từ metadata: chuỗi → độ dài ký tự, số thập phân → precision,scale, còn lại → precision. */
    private static String kichThuoc(ResultSetMetaData md, int i, String kieu) throws SQLException {
        String k = kieu == null ? "" : kieu.toUpperCase(Locale.ROOT);
        if (k.contains("CHAR") || k.contains("BINARY") || k.contains("TEXT") || k.contains("CLOB") || k.contains("BLOB")) {
            int size = md.getColumnDisplaySize(i);
            return (size < 0 || size >= 1_000_000_000) ? "MAX" : String.valueOf(size);
        }
        if (k.contains("DECIMAL") || k.contains("NUMERIC") || k.contains("MONEY")) {
            return md.getPrecision(i) + "," + md.getScale(i);
        }
        int precision = md.getPrecision(i);
        return precision > 0 ? String.valueOf(precision) : "-";
    }
}
