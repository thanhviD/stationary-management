package com.vppmart.model.search;

import com.vppmart.dao.SearchQueryBuilder;

/**
 * Khai báo các cột tìm kiếm nâng cao cho từng màn hình (whitelist cột + biểu thức SQL).
 * Đặt tại tầng model để cả DAO (sinh SQL) và UI (hiển thị dialog tìm kiếm nâng cao) cùng sử dụng
 * mà UI không cần phụ thuộc trực tiếp vào tầng DAO.
 */
public final class SearchFields {

    private SearchFields() {
    }

    public static final SearchQueryBuilder.SearchColumns SAN_PHAM = SearchQueryBuilder.SearchColumns.create()
            .text("tenSP", "Tên sản phẩm", "sp.TenSP")
            .text("tenLoai", "Loại sản phẩm", "l.TenLoai")
            .text("tenNCC", "Nhà cung cấp", "n.TenNCC")
            .text("donViTinh", "Đơn vị tính", "sp.DonViTinh")
            .number("giaNhap", "Giá nhập", "sp.GiaNhap")
            .number("giaBan", "Giá bán", "sp.GiaBan")
            .number("soLuongTon", "Số lượng tồn", "sp.SoLuongTon")
            .number("mucToiThieu", "Mức tối thiểu", "sp.MucToiThieu")
            .text("viTriKho", "Vị trí kho", "sp.ViTriKho")
            .text("moTa", "Mô tả", "sp.MoTa")
            .choice("trangThai", "Trạng thái", "CASE WHEN sp.TrangThai = 1 THEN 'Đang kinh doanh' ELSE 'Ngừng kinh doanh' END",
                    "Đang kinh doanh", "Ngừng kinh doanh");

    public static final SearchQueryBuilder.SearchColumns HOA_DON = SearchQueryBuilder.SearchColumns.create()
            .number("maHD", "Mã hóa đơn (số)", "h.MaHD")
            .date("ngayLap", "Ngày lập", "h.NgayLap")
            .text("tenKhachHang", "Khách hàng", "k.TenKH")
            .text("tenNhanVien", "Nhân viên lập", "n.TenNV")
            .number("tongTien", "Tổng tiền hàng", "h.TongTien")
            .number("giamGia", "Giảm giá (%)", "h.GiamGia")
            .number("thanhTien", "Thành tiền", "h.ThanhTien")
            .choice("phuongThucTT", "Phương thức thanh toán", "h.PhuongThucTT", "Tiền mặt", "Chuyển khoản", "Thẻ")
            .choice("trangThai", "Trạng thái", "h.TrangThai", "Hoàn thành", "Đã hủy")
            .text("ghiChu", "Ghi chú", "h.GhiChu");

    public static final SearchQueryBuilder.SearchColumns PHIEU_NHAP = SearchQueryBuilder.SearchColumns.create()
            .number("maPN", "Mã phiếu nhập (số)", "p.MaPN")
            .date("ngayNhap", "Ngày nhập", "p.NgayNhap")
            .text("tenNhaCungCap", "Nhà cung cấp", "n.TenNCC")
            .text("tenNhanVien", "Nhân viên nhập", "v.TenNV")
            .number("tongTien", "Tổng tiền nhập", "p.TongTien")
            .choice("trangThai", "Trạng thái", "p.TrangThai", "Đã nhập", "Đã hủy")
            .text("ghiChu", "Ghi chú", "p.GhiChu");

    public static final SearchQueryBuilder.SearchColumns KHACH_HANG = SearchQueryBuilder.SearchColumns.create()
            .text("tenKH", "Tên khách hàng", "k.TenKH")
            .text("dienThoai", "Điện thoại", "k.DienThoai")
            .text("email", "Email", "k.Email")
            .text("diaChi", "Địa chỉ", "k.DiaChi")
            .choice("loaiKH", "Loại khách hàng", "k.LoaiKH", "Bán lẻ", "Bán buôn")
            .number("diemTichLuy", "Điểm tích lũy", "k.DiemTichLuy")
            .date("ngayTao", "Ngày tạo", "k.NgayTao")
            .choice("trangThai", "Trạng thái", "CASE WHEN k.TrangThai = 1 THEN 'Đang hoạt động' ELSE 'Ngừng hoạt động' END",
                    "Đang hoạt động", "Ngừng hoạt động");

    public static final SearchQueryBuilder.SearchColumns NHAN_VIEN = SearchQueryBuilder.SearchColumns.create()
            .text("tenNV", "Tên nhân viên", "n.TenNV")
            .choice("gioiTinh", "Giới tính", "n.GioiTinh", "Nam", "Nữ", "Khác")
            .date("ngaySinh", "Ngày sinh", "n.NgaySinh")
            .text("dienThoai", "Điện thoại", "n.DienThoai")
            .text("email", "Email", "n.Email")
            .text("diaChi", "Địa chỉ", "n.DiaChi")
            .text("chucVu", "Chức vụ", "n.ChucVu")
            .text("tenDangNhap", "Tên đăng nhập", "n.TenDangNhap")
            .choice("vaiTro", "Vai trò", "n.VaiTro", "Quản lý", "Nhân viên")
            .date("ngayVaoLam", "Ngày vào làm", "n.NgayVaoLam")
            .choice("trangThai", "Trạng thái", "CASE WHEN n.TrangThai = 1 THEN 'Đang làm việc' ELSE 'Đã khóa' END",
                    "Đang làm việc", "Đã khóa");

    public static final SearchQueryBuilder.SearchColumns NHA_CUNG_CAP = SearchQueryBuilder.SearchColumns.create()
            .text("tenNCC", "Tên nhà cung cấp", "n.TenNCC")
            .text("nguoiLienHe", "Người liên hệ", "n.NguoiLienHe")
            .text("dienThoai", "Điện thoại", "n.DienThoai")
            .text("email", "Email", "n.Email")
            .text("diaChi", "Địa chỉ", "n.DiaChi")
            .choice("trangThai", "Trạng thái", "CASE WHEN n.TrangThai = 1 THEN 'Đang hợp tác' ELSE 'Ngừng hợp tác' END",
                    "Đang hợp tác", "Ngừng hợp tác");
}
