package com.vppmart.util;

import com.vppmart.common.BusinessException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Xuất / đọc file Excel (.xlsx) bằng Apache POI: bảng dữ liệu có tiêu đề, định dạng, bộ lọc, file mẫu nhập. */
public final class ExcelHelper {

    private static final DateTimeFormatter XUAT_LUC = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ExcelHelper() {
    }

    /**
     * Xuất bảng dữ liệu ra file Excel.
     * Các ô kiểu BigDecimal/Integer/Long được ghi dạng số (định dạng #,##0), còn lại ghi dạng chuỗi.
     */
    public static void export(File file, String sheetName, String title, String[] headers, List<Object[]> rows) {
        if (file == null) throw new BusinessException("Chưa chọn file để xuất.");
        if (headers == null || headers.length == 0) throw new BusinessException("Không có cột dữ liệu để xuất Excel.");
        try (Workbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet(safeSheetName(sheetName));
            writeTitle(sheet, st, title, headers.length, "Xuất lúc " + LocalDateTime.now().format(XUAT_LUC) + "  •  VPP Mart");
            int headerRow = writeHeader(sheet, st, headers);
            int rowIdx = headerRow + 1;
            int[] widths = new int[headers.length];
            for (int i = 0; i < headers.length; i++) widths[i] = displayLength(headers[i]);
            if (rows != null) {
                for (Object[] data : rows) {
                    Row row = sheet.createRow(rowIdx++);
                    row.setHeightInPoints(19);
                    for (int c = 0; c < headers.length; c++) {
                        Object value = (data != null && c < data.length) ? data[c] : null;
                        writeCell(row, c, value, st);
                        widths[c] = Math.max(widths[c], displayLength(value == null ? "" : String.valueOf(value)));
                    }
                }
            }
            applyWidths(sheet, widths);
            finishSheet(sheet, headerRow, Math.max(headerRow, rowIdx - 1), headers.length);
            writeToFile(wb, file);
        } catch (IOException e) {
            throw new BusinessException("Không ghi được file Excel (file có thể đang mở hoặc không có quyền ghi): " + e.getMessage());
        }
    }

    /** Xuất file Excel mẫu (chỉ tiêu đề cột + sheet "Hướng dẫn" đi kèm). */
    public static void exportTemplate(File file, String sheetName, String title, String[] headers, List<String> huongDan) {
        if (file == null) throw new BusinessException("Chưa chọn file để lưu mẫu.");
        try (Workbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet(safeSheetName(sheetName));
            writeTitle(sheet, st, title, headers.length, "File mẫu nhập dữ liệu  •  Xem sheet \"Hướng dẫn\" trước khi nhập  •  VPP Mart");
            int headerRow = writeHeader(sheet, st, headers);
            int[] widths = new int[headers.length];
            for (int i = 0; i < headers.length; i++) widths[i] = Math.max(displayLength(headers[i]) + 4, 14);
            applyWidths(sheet, widths);
            finishSheet(sheet, headerRow, headerRow, headers.length);

            if (huongDan != null && !huongDan.isEmpty()) {
                Sheet guide = wb.createSheet("Hướng dẫn");
                guide.setColumnWidth(0, 110 * 256);
                int r = 0;
                for (String line : huongDan) {
                    Row row = guide.createRow(r++);
                    Cell cell = row.createCell(0);
                    boolean tieuDe = r == 1;
                    cell.setCellValue(line == null ? "" : line);
                    cell.setCellStyle(tieuDe ? st.title : st.wrap);
                    row.setHeightInPoints(tieuDe ? 26 : (line != null && line.length() > 100 ? 30 : 18));
                }
            }
            writeToFile(wb, file);
        } catch (IOException e) {
            throw new BusinessException("Không ghi được file Excel mẫu (file có thể đang mở hoặc không có quyền ghi): " + e.getMessage());
        }
    }

    /** Một dòng dữ liệu đã đọc từ Excel kèm số dòng thực tế (1-based) để báo lỗi chính xác. */
    public static final class SheetRow {
        private final int rowNumber;
        private final String[] values;

        SheetRow(int rowNumber, String[] values) {
            this.rowNumber = rowNumber;
            this.values = values;
        }

        public int getRowNumber() {
            return rowNumber;
        }

        public String[] getValues() {
            return values;
        }
    }

    /**
     * Đọc dữ liệu từ sheet đầu tiên của file Excel.
     * Tự dò dòng tiêu đề trong 25 dòng đầu (khớp tên cột với expectedHeaders, không phân biệt hoa thường/dấu);
     * nếu không khớp cột nào thì coi dòng 1 là tiêu đề. Bỏ các dòng trống.
     */
    public static List<SheetRow> readRows(File file, String[] expectedHeaders) {
        if (file == null || !file.isFile()) throw new BusinessException("Không tìm thấy file Excel cần nhập.");
        String[] expected = expectedHeaders == null ? new String[0] : expectedHeaders;
        try (InputStream in = new FileInputStream(file); Workbook wb = WorkbookFactory.create(in)) {
            if (wb.getNumberOfSheets() == 0) throw new BusinessException("File Excel không có sheet dữ liệu.");
            Sheet sheet = wb.getSheetAt(0);
            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            DataFormatter formatter = new DataFormatter();

            int bestRow = -1;
            int bestScore = 0;
            int bestCols = 0;
            int maxScan = Math.min(sheet.getLastRowNum(), 25);
            for (int r = 0; r <= maxScan; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                int score = 0;
                for (int c = 0; c < expected.length; c++) {
                    String text = cellText(row.getCell(c), formatter, evaluator);
                    if (!text.isEmpty() && normalizeHeader(text).equals(normalizeHeader(expected[c]))) score++;
                }
                if (score > bestScore) {
                    bestScore = score;
                    bestRow = r;
                    bestCols = row.getLastCellNum();
                }
            }
            int minScore = Math.min(2, expected.length);
            if (bestRow < 0 || bestScore < minScore) {
                Row first = sheet.getRow(0);
                if (first == null || first.getLastCellNum() <= 0) {
                    throw new BusinessException("File Excel không có dòng tiêu đề cột.");
                }
                bestRow = 0;
                bestCols = first.getLastCellNum();
            }
            Row header = sheet.getRow(bestRow);
            int colCount = header == null ? 0 : header.getLastCellNum();
            if (colCount <= 0) throw new BusinessException("File Excel không có dòng tiêu đề cột.");
            colCount = Math.min(colCount, 60);

            List<SheetRow> rows = new ArrayList<>();
            for (int r = bestRow + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String[] values = new String[colCount];
                boolean coDuLieu = false;
                for (int c = 0; c < colCount; c++) {
                    String text = cellText(row.getCell(c), formatter, evaluator);
                    values[c] = text;
                    if (!text.isEmpty()) coDuLieu = true;
                }
                if (coDuLieu) rows.add(new SheetRow(r + 1, values));
            }
            return rows;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("File Excel không hợp lệ hoặc không đọc được (" + e.getMessage() + ").");
        }
    }

    private static String cellText(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null) return "";
        String text = formatter.formatCellValue(cell, evaluator);
        return text == null ? "" : text.trim();
    }

    private static String normalizeHeader(String s) {
        if (s == null) return "";
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        n = n.replace('đ', 'd').replace('Đ', 'D').toLowerCase(java.util.Locale.ROOT);
        return n.replace("*", " ").replaceAll("\\s+", " ").trim();
    }

    // ------------------------------------------------------------------ chi tiết định dạng

    private static void writeTitle(Sheet sheet, Styles st, String title, int colCount, String subtitle) {
        Row r0 = sheet.createRow(0);
        r0.setHeightInPoints(28);
        Cell c0 = r0.createCell(0);
        c0.setCellValue(title == null ? "" : title);
        c0.setCellStyle(st.title);
        merge(sheet, 0, colCount);

        Row r1 = sheet.createRow(1);
        r1.setHeightInPoints(18);
        Cell c1 = r1.createCell(0);
        c1.setCellValue(subtitle);
        c1.setCellStyle(st.subtitle);
        merge(sheet, 1, colCount);
        sheet.createRow(2);
    }

    private static void merge(Sheet sheet, int row, int colCount) {
        if (colCount > 1) sheet.addMergedRegion(new CellRangeAddress(row, row, 0, colCount - 1));
    }

    private static int writeHeader(Sheet sheet, Styles st, String[] headers) {
        int headerRow = 3;
        Row row = sheet.createRow(headerRow);
        row.setHeightInPoints(24);
        for (int c = 0; c < headers.length; c++) {
            Cell cell = row.createCell(c);
            cell.setCellValue(headers[c] == null ? "" : headers[c]);
            cell.setCellStyle(st.header);
        }
        return headerRow;
    }

    private static void writeCell(Row row, int col, Object value, Styles st) {
        Cell cell = row.createCell(col);
        if (value == null) {
            cell.setBlank();
            cell.setCellStyle(st.text);
        } else if (value instanceof BigDecimal bd) {
            cell.setCellValue(bd.doubleValue());
            cell.setCellStyle(st.money);
        } else if (value instanceof Integer || value instanceof Long) {
            cell.setCellValue(((Number) value).doubleValue());
            cell.setCellStyle(st.integer);
        } else if (value instanceof Number n) {
            cell.setCellValue(n.doubleValue());
            cell.setCellStyle(st.number);
        } else {
            cell.setCellValue(String.valueOf(value));
            cell.setCellStyle(st.text);
        }
    }

    private static void applyWidths(Sheet sheet, int[] widths) {
        for (int c = 0; c < widths.length; c++) {
            int chars = Math.min(58, Math.max(11, widths[c] + 3));
            sheet.setColumnWidth(c, chars * 256);
        }
    }

    private static void finishSheet(Sheet sheet, int headerRow, int lastRow, int colCount) {
        sheet.createFreezePane(0, headerRow + 1);
        if (lastRow > headerRow && colCount > 0) {
            sheet.setAutoFilter(new CellRangeAddress(headerRow, lastRow, 0, colCount - 1));
        }
        sheet.setFitToPage(true);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.getPrintSetup().setFitHeight((short) 0);
        sheet.getPrintSetup().setLandscape(true);
        sheet.setMargin(Sheet.LeftMargin, 0.4);
        sheet.setMargin(Sheet.RightMargin, 0.4);
        sheet.setMargin(Sheet.TopMargin, 0.5);
        sheet.setMargin(Sheet.BottomMargin, 0.5);
    }

    private static int displayLength(Object value) {
        if (value == null) return 0;
        if (value instanceof BigDecimal bd) return MoneyUtil.formatNumber(bd).length();
        return String.valueOf(value).length();
    }

    private static String safeSheetName(String name) {
        String s = (name == null || name.isBlank()) ? "DuLieu" : name.trim();
        s = s.replaceAll("[\\\\/?*\\[\\]:]", " ");
        return s.length() > 31 ? s.substring(0, 31) : s;
    }

    private static void writeToFile(Workbook wb, File file) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục " + parent.getAbsolutePath());
        }
        try (OutputStream out = new FileOutputStream(file)) {
            wb.write(out);
        }
    }

    /** Bộ style dùng chung trong một workbook. */
    private static final class Styles {
        final CellStyle title;
        final CellStyle subtitle;
        final CellStyle header;
        final CellStyle text;
        final CellStyle money;
        final CellStyle integer;
        final CellStyle number;
        final CellStyle wrap;

        Styles(Workbook wb) {
            short borderColor = IndexedColors.GREY_25_PERCENT.getIndex();

            title = wb.createCellStyle();
            var fTitle = wb.createFont();
            fTitle.setBold(true);
            fTitle.setFontHeightInPoints((short) 14);
            fTitle.setColor(IndexedColors.DARK_GREEN.getIndex());
            title.setFont(fTitle);
            title.setVerticalAlignment(VerticalAlignment.CENTER);

            subtitle = wb.createCellStyle();
            var fSub = wb.createFont();
            fSub.setItalic(true);
            fSub.setFontHeightInPoints((short) 9);
            fSub.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            subtitle.setFont(fSub);
            subtitle.setVerticalAlignment(VerticalAlignment.CENTER);

            header = wb.createCellStyle();
            var fHeader = wb.createFont();
            fHeader.setBold(true);
            fHeader.setColor(IndexedColors.WHITE.getIndex());
            header.setFont(fHeader);
            header.setFillForegroundColor(IndexedColors.SEA_GREEN.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setAlignment(HorizontalAlignment.CENTER);
            header.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(header, borderColor);

            text = wb.createCellStyle();
            text.cloneStyleFrom(header);
            var fText = wb.createFont();
            fText.setColor(IndexedColors.BLACK.getIndex());
            text.setFont(fText);
            text.setAlignment(HorizontalAlignment.LEFT);
            text.setWrapText(true);

            money = wb.createCellStyle();
            money.cloneStyleFrom(text);
            money.setAlignment(HorizontalAlignment.RIGHT);
            money.setDataFormat(wb.createDataFormat().getFormat("#,##0"));

            integer = wb.createCellStyle();
            integer.cloneStyleFrom(text);
            integer.setAlignment(HorizontalAlignment.CENTER);
            integer.setDataFormat(wb.createDataFormat().getFormat("#,##0"));

            number = wb.createCellStyle();
            number.cloneStyleFrom(text);
            number.setAlignment(HorizontalAlignment.RIGHT);
            number.setDataFormat(wb.createDataFormat().getFormat("0.0"));

            wrap = wb.createCellStyle();
            wrap.cloneStyleFrom(text);
            wrap.setWrapText(true);
            wrap.setVerticalAlignment(VerticalAlignment.TOP);
        }

        private static void setBorder(CellStyle style, short color) {
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            style.setTopBorderColor(color);
            style.setBottomBorderColor(color);
            style.setLeftBorderColor(color);
            style.setRightBorderColor(color);
        }
    }
}
