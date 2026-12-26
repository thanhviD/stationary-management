package com.vppmart.common;

/** Lỗi truy cập cơ sở dữ liệu (kết nối, SQL, transaction...). */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
