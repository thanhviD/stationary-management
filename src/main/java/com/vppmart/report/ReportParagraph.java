package com.vppmart.report;

/** Đoạn văn trong báo cáo. */
public final class ReportParagraph implements ReportBlock {

    public enum Kieu { THUONG, DAM, TIEU_DE_MUC, GHI_CHU }

    private final String noiDung;
    private final Kieu kieu;

    public ReportParagraph(String noiDung, Kieu kieu) {
        this.noiDung = noiDung == null ? "" : noiDung;
        this.kieu = kieu == null ? Kieu.THUONG : kieu;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public Kieu getKieu() {
        return kieu;
    }
}
