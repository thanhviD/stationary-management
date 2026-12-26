package com.vppmart.report;

/** Một khối nội dung trong báo cáo (đoạn văn hoặc bảng). */
public sealed interface ReportBlock permits ReportParagraph, ReportTable {
}
