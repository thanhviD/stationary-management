package com.vppmart.bus;

import com.vppmart.common.BusinessException;
import com.vppmart.dao.NhanVienDAO;
import com.vppmart.model.NhanVien;
import com.vppmart.model.VaiTro;
import com.vppmart.util.PasswordUtil;
import com.vppmart.util.ValidateUtil;

/** Nghiệp vụ xác thực: đăng nhập, đăng ký tài khoản, đổi mật khẩu (mật khẩu lưu dạng băm SHA-256). */
public class AuthBus {

    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();

    /**
     * Kiểm tra tên đăng nhập + mật khẩu. Tài khoản bị khóa không được đăng nhập.
     * @return nhân viên đăng nhập thành công
     */
    public NhanVien dangNhap(String tenDangNhap, String matKhau) {
        String tdn = ValidateUtil.requireText(tenDangNhap, "tên đăng nhập", 50);
        if (matKhau == null || matKhau.isEmpty()) {
            throw new BusinessException("Vui lòng nhập mật khẩu.");
        }
        NhanVien nv = nhanVienDAO.findByTenDangNhap(tdn);
        if (nv == null || !PasswordUtil.verify(matKhau, nv.getMatKhau())) {
            throw new BusinessException("Tên đăng nhập hoặc mật khẩu không đúng.");
        }
        if (!nv.isHoatDong()) {
            throw new BusinessException("Tài khoản đã bị khóa. Vui lòng liên hệ quản lý để mở lại.");
        }
        return nv;
    }

    /**
     * Đăng ký tài khoản nhân viên mới (tự đăng ký từ màn hình đăng nhập, vai trò mặc định "Nhân viên").
     * Ràng buộc: họ tên bắt buộc; tên đăng nhập 3-30 ký tự chữ không dấu/số/._ , không khoảng trắng, không trùng;
     * mật khẩu tối thiểu 6 ký tự và phải khớp xác nhận. Việc ghi CSDL thực hiện qua thủ tục lưu trữ sp_DangKyTaiKhoan.
     *
     * @return nhân viên vừa được tạo (đã đọc lại từ CSDL, không chứa mật khẩu gốc)
     */
    public NhanVien dangKy(String hoTen, String tenDangNhap, String matKhau, String xacNhanMatKhau) {
        String ten = ValidateUtil.requireText(hoTen, "họ tên", 100);
        if (ten.length() < 2) {
            throw new BusinessException("Họ tên phải có ít nhất 2 ký tự.");
        }
        if (tenDangNhap != null && tenDangNhap.chars().anyMatch(Character::isWhitespace)) {
            throw new BusinessException("Tên đăng nhập không được chứa khoảng trắng.");
        }
        String tdn = ValidateUtil.username(tenDangNhap);
        if (nhanVienDAO.existsTenDangNhap(tdn, null)) {
            throw new BusinessException("Tên đăng nhập \"" + tdn + "\" đã được sử dụng. Vui lòng chọn tên khác.");
        }
        String pw = ValidateUtil.password(matKhau, true, "mật khẩu");
        if (!pw.equals(xacNhanMatKhau)) {
            throw new BusinessException("Mật khẩu xác nhận không khớp.");
        }
        int maNV = nhanVienDAO.dangKyTaiKhoan(ten, tdn, PasswordUtil.hash(pw), VaiTro.NHAN_VIEN.getNhan());
        NhanVien nv = nhanVienDAO.findById(maNV);
        if (nv == null) {
            throw new BusinessException("Đăng ký thành công nhưng không đọc lại được tài khoản vừa tạo.");
        }
        return nv;
    }

    /** Đổi mật khẩu của chính người dùng đang đăng nhập. */
    public void doiMatKhau(NhanVien nguoiDung, String matKhauCu, String matKhauMoi, String xacNhanMatKhau) {
        if (nguoiDung == null) throw new BusinessException("Bạn chưa đăng nhập.");
        String cu = ValidateUtil.password(matKhauCu, true, "mật khẩu hiện tại");
        String moi = ValidateUtil.password(matKhauMoi, true, "mật khẩu mới");
        if (!moi.equals(xacNhanMatKhau)) {
            throw new BusinessException("Mật khẩu xác nhận không khớp với mật khẩu mới.");
        }
        if (moi.equals(cu)) {
            throw new BusinessException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        NhanVien trongDb = nhanVienDAO.findById(nguoiDung.getMaNV());
        if (trongDb == null) throw new BusinessException("Không tìm thấy tài khoản trong hệ thống.");
        if (!PasswordUtil.verify(cu, trongDb.getMatKhau())) {
            throw new BusinessException("Mật khẩu hiện tại không đúng.");
        }
        if (!nhanVienDAO.updateMatKhau(nguoiDung.getMaNV(), PasswordUtil.hash(moi))) {
            throw new BusinessException("Không cập nhật được mật khẩu.");
        }
        nguoiDung.setMatKhau(trongDb.getMatKhau());
    }
}
