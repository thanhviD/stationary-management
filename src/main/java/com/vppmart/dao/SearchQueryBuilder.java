package com.vppmart.dao;

import com.vppmart.model.search.FieldDef;
import com.vppmart.model.search.FieldType;
import com.vppmart.model.search.SearchCondition;
import com.vppmart.model.search.SearchOperator;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sinh mệnh đề WHERE tham số hóa (?) cho tìm kiếm nâng cao AND/OR.
 * Chỉ chấp nhận các cột đã khai báo trong whitelist (SearchColumns) nên an toàn với SQL Injection.
 * Các điều kiện được kết hợp tuần tự từ trên xuống: ((ĐK1 logic ĐK2) logic ĐK3) ...
 */
public final class SearchQueryBuilder {

    private static final DateTimeFormatter VN_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private SearchQueryBuilder() {
    }

    /** Một cột được phép tìm kiếm: nhãn hiển thị + biểu thức SQL + kiểu dữ liệu. */
    public static final class Column {
        private final String label;
        private final String expr;
        private final FieldType type;
        private final List<String> choices;

        private Column(String label, String expr, FieldType type, List<String> choices) {
            this.label = label;
            this.expr = expr;
            this.type = type;
            this.choices = choices;
        }

        public String getLabel() {
            return label;
        }

        public String getExpr() {
            return expr;
        }

        public FieldType getType() {
            return type;
        }

        public List<String> getChoices() {
            return choices;
        }

        public FieldDef toFieldDef(String key) {
            return switch (type) {
                case TEXT -> FieldDef.text(key, label);
                case NUMBER -> FieldDef.number(key, label);
                case DATE -> FieldDef.date(key, label);
                case CHOICE -> FieldDef.choice(key, label, choices.toArray(String[]::new));
            };
        }
    }

    /** Danh sách cột tìm kiếm của một màn hình (giữ thứ tự khai báo). */
    public static final class SearchColumns {
        private final LinkedHashMap<String, Column> columns = new LinkedHashMap<>();

        private SearchColumns() {
        }

        public static SearchColumns create() {
            return new SearchColumns();
        }

        public SearchColumns text(String key, String label, String expr) {
            columns.put(key, new Column(label, expr, FieldType.TEXT, List.of()));
            return this;
        }

        public SearchColumns number(String key, String label, String expr) {
            columns.put(key, new Column(label, expr, FieldType.NUMBER, List.of()));
            return this;
        }

        public SearchColumns date(String key, String label, String expr) {
            columns.put(key, new Column(label, expr, FieldType.DATE, List.of()));
            return this;
        }

        public SearchColumns choice(String key, String label, String expr, String... values) {
            columns.put(key, new Column(label, expr, FieldType.CHOICE, List.of(values)));
            return this;
        }

        public Column get(String key) {
            return columns.get(key);
        }

        public Map<String, Column> asMap() {
            return columns;
        }

        public List<FieldDef> fieldDefs() {
            List<FieldDef> defs = new ArrayList<>();
            columns.forEach((key, col) -> defs.add(col.toFieldDef(key)));
            return defs;
        }

        public String labelOf(String key) {
            Column c = columns.get(key);
            return c == null ? key : c.getLabel();
        }
    }

    /** Kết quả: mệnh đề WHERE (không gồm từ khóa WHERE) + danh sách tham số theo đúng thứ tự dấu ?. */
    public record SqlFragment(String sql, List<Object> params) {
    }

    public static SqlFragment build(SearchColumns columns, List<SearchCondition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            throw new IllegalArgumentException("Chưa có điều kiện tìm kiếm nâng cao nào.");
        }
        List<Object> params = new ArrayList<>();
        String sql = null;
        for (int i = 0; i < conditions.size(); i++) {
            SearchCondition c = conditions.get(i);
            String expr = buildCondition(columns, c, i + 1, params);
            if (sql == null) {
                sql = "(" + expr + ")";
            } else {
                SearchCondition.Logic logic = c.getLogic() == null ? SearchCondition.Logic.AND : c.getLogic();
                sql = "(" + sql + " " + logic.name() + " " + expr + ")";
            }
        }
        return new SqlFragment(sql, params);
    }

    private static String buildCondition(SearchColumns columns, SearchCondition c, int index, List<Object> params) {
        if (c == null) throw new IllegalArgumentException("Điều kiện thứ " + index + " không hợp lệ.");
        Column col = columns.get(c.getFieldKey());
        if (col == null) {
            throw new IllegalArgumentException("Trường tìm kiếm của điều kiện thứ " + index + " không hợp lệ: " + c.getFieldKey());
        }
        SearchOperator op = c.getOperator();
        if (op == null) {
            throw new IllegalArgumentException("Điều kiện thứ " + index + " chưa chọn toán tử.");
        }
        if (!op.supports(col.getType())) {
            throw new IllegalArgumentException("Toán tử \"" + op.getNhan() + "\" không áp dụng cho trường \"" + col.getLabel() + "\".");
        }
        String raw = c.getValue() == null ? "" : c.getValue().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Điều kiện thứ " + index + " chưa nhập giá trị cho \"" + col.getLabel() + "\".");
        }
        return switch (col.getType()) {
            case TEXT -> buildText(col, op, raw, index, params);
            case NUMBER -> buildNumber(col, c, op, raw, index, params);
            case DATE -> buildDate(col, c, op, raw, index, params);
            case CHOICE -> buildChoice(col, op, raw, params);
        };
    }

    private static String buildText(Column col, SearchOperator op, String raw, int index, List<Object> params) {
        if (raw.length() > 200) {
            throw new IllegalArgumentException("Giá trị điều kiện thứ " + index + " quá dài (tối đa 200 ký tự).");
        }
        String upperExpr = "UPPER(COALESCE(" + col.getExpr() + ", ''))";
        String value = escapeLike(raw.toUpperCase(Locale.ROOT));
        return switch (op) {
            case CONTAINS -> {
                params.add("%" + value + "%");
                yield upperExpr + " LIKE ? ESCAPE '\\'";
            }
            case NOT_CONTAINS -> {
                params.add("%" + value + "%");
                yield upperExpr + " NOT LIKE ? ESCAPE '\\'";
            }
            case STARTS_WITH -> {
                params.add(value + "%");
                yield upperExpr + " LIKE ? ESCAPE '\\'";
            }
            case EQUALS -> {
                params.add(raw.toUpperCase(Locale.ROOT));
                yield upperExpr + " = ?";
            }
            case NOT_EQUALS -> {
                params.add(raw.toUpperCase(Locale.ROOT));
                yield "(" + col.getExpr() + " IS NULL OR " + upperExpr + " <> ?)";
            }
            default -> throw new IllegalArgumentException("Toán tử không hỗ trợ cho văn bản.");
        };
    }

    private static String buildNumber(Column col, SearchCondition c, SearchOperator op, String raw, int index, List<Object> params) {
        BigDecimal v1 = parseNumber(raw, col, index);
        if (op == SearchOperator.BETWEEN) {
            String raw2 = c.getValue2() == null ? "" : c.getValue2().trim();
            if (raw2.isEmpty()) {
                throw new IllegalArgumentException("Điều kiện thứ " + index + " (khoảng) chưa nhập giá trị thứ hai cho \"" + col.getLabel() + "\".");
            }
            BigDecimal v2 = parseNumber(raw2, col, index);
            if (v1.compareTo(v2) > 0) {
                throw new IllegalArgumentException("Khoảng giá trị của \"" + col.getLabel() + "\" không hợp lệ: giá trị đầu phải nhỏ hơn hoặc bằng giá trị cuối.");
            }
            params.add(v1);
            params.add(v2);
            return "(" + col.getExpr() + " >= ? AND " + col.getExpr() + " <= ?)";
        }
        params.add(v1);
        return col.getExpr() + " " + sqlOperator(op) + " ?";
    }

    private static String buildDate(Column col, SearchCondition c, SearchOperator op, String raw, int index, List<Object> params) {
        LocalDate d1 = parseDate(raw, col, index);
        String expr = "CAST(" + col.getExpr() + " AS DATE)";
        if (op == SearchOperator.BETWEEN) {
            String raw2 = c.getValue2() == null ? "" : c.getValue2().trim();
            if (raw2.isEmpty()) {
                throw new IllegalArgumentException("Điều kiện thứ " + index + " (khoảng) chưa nhập ngày thứ hai cho \"" + col.getLabel() + "\".");
            }
            LocalDate d2 = parseDate(raw2, col, index);
            if (d1.isAfter(d2)) {
                throw new IllegalArgumentException("Khoảng ngày của \"" + col.getLabel() + "\" không hợp lệ: ngày đầu phải trước hoặc bằng ngày cuối.");
            }
            params.add(Date.valueOf(d1));
            params.add(Date.valueOf(d2));
            return "(" + expr + " >= ? AND " + expr + " <= ?)";
        }
        params.add(Date.valueOf(d1));
        return expr + " " + sqlOperator(op) + " ?";
    }

    private static String buildChoice(Column col, SearchOperator op, String raw, List<Object> params) {
        String value = col.getChoices().stream().filter(ch -> ch.equalsIgnoreCase(raw)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Giá trị \"" + raw + "\" không hợp lệ cho trường \"" + col.getLabel() + "\" (chỉ chấp nhận: " + String.join(", ", col.getChoices()) + ")."));
        params.add(value);
        return col.getExpr() + (op == SearchOperator.NOT_EQUALS ? " <> ?" : " = ?");
    }

    private static BigDecimal parseNumber(String raw, Column col, int index) {
        try {
            String cleaned = raw.replace(" ", "").replace(",", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá trị \"" + raw + "\" của điều kiện thứ " + index + " không phải là số hợp lệ cho \"" + col.getLabel() + "\".");
        }
    }

    private static LocalDate parseDate(String raw, Column col, int index) {
        try {
            if (raw.matches("\\d{4}-\\d{2}-\\d{2}")) return LocalDate.parse(raw);
            return LocalDate.parse(raw, VN_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Giá trị \"" + raw + "\" của điều kiện thứ " + index + " không phải là ngày hợp lệ cho \"" + col.getLabel() + "\" (định dạng dd/MM/yyyy).");
        }
    }

    private static String sqlOperator(SearchOperator op) {
        return switch (op) {
            case EQUALS -> "=";
            case NOT_EQUALS -> "<>";
            case GT -> ">";
            case GTE -> ">=";
            case LT -> "<";
            case LTE -> "<=";
            default -> throw new IllegalArgumentException("Toán tử không hợp lệ: " + op);
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
    }
}
