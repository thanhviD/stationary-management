package com.vppmart.dao;

import java.util.ArrayList;
import java.util.List;

/** Bộ tách câu lệnh SQL đơn giản: bỏ comment dòng, bỏ dòng GO, tách theo dấu ; ngoài chuỗi. */
public final class SqlScriptRunner {

    private SqlScriptRunner() {
    }

    public static List<String> splitStatements(String script) {
        if (script == null) return List.of();
        // Bỏ BOM + các dòng GO (SQL Server batch separator)
        String cleaned = script.replace("\uFEFF", "").replaceAll("(?im)^\\s*GO\\s*\\r?$", "");

        List<String> result = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        boolean inLineComment = false;

        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    cur.append('\n');
                }
                continue;
            }
            if (!inQuote && c == '-' && i + 1 < cleaned.length() && cleaned.charAt(i + 1) == '-') {
                inLineComment = true;
                i++;
                continue;
            }
            if (c == '\'') {
                cur.append(c);
                if (inQuote && i + 1 < cleaned.length() && cleaned.charAt(i + 1) == '\'') {
                    cur.append('\'');
                    i++;
                } else {
                    inQuote = !inQuote;
                }
                continue;
            }
            if (!inQuote && c == ';') {
                addIfNotBlank(result, cur);
                cur.setLength(0);
                continue;
            }
            cur.append(c);
        }
        addIfNotBlank(result, cur);
        return result;
    }

    private static void addIfNotBlank(List<String> result, StringBuilder sb) {
        String stmt = sb.toString().trim();
        if (!stmt.isEmpty()) result.add(stmt);
    }
}
