package com.vppmart.model.search;

import java.util.Arrays;
import java.util.List;

/** Toán tử so sánh trong tìm kiếm nâng cao. */
public enum SearchOperator {
    CONTAINS("Chứa", FieldType.TEXT),
    NOT_CONTAINS("Không chứa", FieldType.TEXT),
    STARTS_WITH("Bắt đầu bằng", FieldType.TEXT),
    EQUALS("Bằng", FieldType.TEXT, FieldType.NUMBER, FieldType.DATE, FieldType.CHOICE),
    NOT_EQUALS("Khác", FieldType.TEXT, FieldType.NUMBER, FieldType.CHOICE),
    GT("Lớn hơn (>)", FieldType.NUMBER, FieldType.DATE),
    GTE("Lớn hơn hoặc bằng (>=)", FieldType.NUMBER, FieldType.DATE),
    LT("Nhỏ hơn (<)", FieldType.NUMBER, FieldType.DATE),
    LTE("Nhỏ hơn hoặc bằng (<=)", FieldType.NUMBER, FieldType.DATE),
    BETWEEN("Trong khoảng (a..b)", FieldType.NUMBER, FieldType.DATE);

    private final String nhan;
    private final List<FieldType> supportedTypes;

    SearchOperator(String nhan, FieldType... types) {
        this.nhan = nhan;
        this.supportedTypes = Arrays.asList(types);
    }

    public String getNhan() {
        return nhan;
    }

    public boolean supports(FieldType type) {
        return supportedTypes.contains(type);
    }

    public boolean needsSecondValue() {
        return this == BETWEEN;
    }

    public static List<SearchOperator> forType(FieldType type) {
        return Arrays.stream(values()).filter(op -> op.supports(type)).toList();
    }

    @Override
    public String toString() {
        return nhan;
    }
}
