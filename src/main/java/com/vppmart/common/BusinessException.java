package com.vppmart.common;

/** Lỗi nghiệp vụ (dữ liệu không hợp lệ, vi phạm quy tắc kinh doanh, không có quyền...). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
