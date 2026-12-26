package com.vppmart.model.dto;

import java.util.List;

/** Thông tin cấu trúc một bảng trong CSDL, đọc trực tiếp từ ResultSetMetaData của JDBC. */
public record TableSchemaInfo(String tenBang, String moTa, int soDong, int soCot, List<ColumnSchemaInfo> cot) {

    /** Thông tin một cột: thứ tự, tên, kiểu dữ liệu, kích thước và có cho phép NULL hay không. */
    public record ColumnSchemaInfo(int thuTu, String tenCot, String kieuDuLieu, String kichThuoc, boolean choPhepNull) {
    }
}
