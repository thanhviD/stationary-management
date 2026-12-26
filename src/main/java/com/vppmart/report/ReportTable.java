package com.vppmart.report;

import java.util.ArrayList;
import java.util.List;

/** Bảng dữ liệu trong báo cáo: tiêu đề cột, độ rộng tỷ lệ %, căn lề, các dòng và dòng tổng (nếu có). */
public final class ReportTable implements ReportBlock {

    public enum CanLe { TRAI, PHAI, GIUA }

    private final String tieuDe;
    private final String[] cot;
    private final int[] doRong;
    private final CanLe[] canLe;
    private final List<String[]> dong = new ArrayList<>();
    private String[] dongTong;

    public ReportTable(String tieuDe, String[] cot, int[] doRong, CanLe[] canLe) {
        this.tieuDe = tieuDe;
        this.cot = cot == null ? new String[0] : cot.clone();
        this.doRong = doRong == null ? null : doRong.clone();
        this.canLe = canLe == null ? null : canLe.clone();
    }

    public ReportTable themDong(String... giaTri) {
        dong.add(giaTri == null ? new String[0] : giaTri.clone());
        return this;
    }

    public ReportTable datDongTong(String... giaTri) {
        this.dongTong = giaTri == null ? null : giaTri.clone();
        return this;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public String[] getCot() {
        return cot;
    }

    public int[] getDoRong() {
        return doRong;
    }

    public CanLe[] getCanLe() {
        return canLe;
    }

    public List<String[]> getDong() {
        return dong;
    }

    public String[] getDongTong() {
        return dongTong;
    }
}
