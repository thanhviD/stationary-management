package com.vppmart.model.search;

/** Một điều kiện tìm kiếm nâng cao: (logic kết hợp với điều kiện trước) field operator value [value2]. */
public class SearchCondition {

    public enum Logic {
        AND("VÀ (AND)"),
        OR("HOẶC (OR)");

        private final String nhan;

        Logic(String nhan) {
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

    private Logic logic = Logic.AND;
    private String fieldKey;
    private SearchOperator operator = SearchOperator.CONTAINS;
    private String value;
    private String value2;

    public SearchCondition() {
    }

    public SearchCondition(Logic logic, String fieldKey, SearchOperator operator, String value, String value2) {
        this.logic = logic;
        this.fieldKey = fieldKey;
        this.operator = operator;
        this.value = value;
        this.value2 = value2;
    }

    public Logic getLogic() {
        return logic;
    }

    public void setLogic(Logic logic) {
        this.logic = logic;
    }

    public String getFieldKey() {
        return fieldKey;
    }

    public void setFieldKey(String fieldKey) {
        this.fieldKey = fieldKey;
    }

    public SearchOperator getOperator() {
        return operator;
    }

    public void setOperator(SearchOperator operator) {
        this.operator = operator;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getValue2() {
        return value2;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    public SearchCondition copy() {
        return new SearchCondition(logic, fieldKey, operator, value, value2);
    }

    /** Mô tả ngắn gọn điều kiện để hiển thị (vd: "Tên SP chứa 'bút'" ). */
    public String moTa(String fieldLabel) {
        String op = operator == null ? "" : operator.getNhan();
        String v = value == null ? "" : value;
        if (operator != null && operator.needsSecondValue()) {
            return fieldLabel + " " + op + " " + v + " .. " + (value2 == null ? "" : value2);
        }
        return fieldLabel + " " + op + " " + v;
    }
}
