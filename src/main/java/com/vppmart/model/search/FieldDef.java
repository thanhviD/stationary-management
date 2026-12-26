package com.vppmart.model.search;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Mô tả một trường có thể tìm kiếm nâng cao (dùng chung cho UI và DAO). */
public class FieldDef {

    private final String key;
    private final String label;
    private final FieldType type;
    private final List<String> choices;

    private FieldDef(String key, String label, FieldType type, List<String> choices) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.choices = choices;
    }

    public static FieldDef text(String key, String label) {
        return new FieldDef(key, label, FieldType.TEXT, Collections.emptyList());
    }

    public static FieldDef number(String key, String label) {
        return new FieldDef(key, label, FieldType.NUMBER, Collections.emptyList());
    }

    public static FieldDef date(String key, String label) {
        return new FieldDef(key, label, FieldType.DATE, Collections.emptyList());
    }

    public static FieldDef choice(String key, String label, String... values) {
        return new FieldDef(key, label, FieldType.CHOICE, Arrays.asList(values));
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public FieldType getType() {
        return type;
    }

    public List<String> getChoices() {
        return choices;
    }

    @Override
    public String toString() {
        return label;
    }
}
