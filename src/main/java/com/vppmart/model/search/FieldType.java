package com.vppmart.model.search;

/** Kiểu dữ liệu của một trường dùng trong tìm kiếm nâng cao. */
public enum FieldType {
    TEXT("Văn bản"),
    NUMBER("Số"),
    DATE("Ngày"),
    CHOICE("Lựa chọn");

    private final String nhan;

    FieldType(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
