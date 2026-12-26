package com.vppmart.report;

import java.util.ArrayList;
import java.util.List;

/**
 * Mô tả nội dung một báo cáo in ấn (hóa đơn, phiếu nhập, tồn kho, doanh thu)
 * độc lập với cách hiển thị: xem trước trên màn hình, in máy in hoặc xuất PDF.
 */
public final class ReportDocument {

    /** Một dòng thông tin dạng nhãn – giá trị ở phần đầu báo cáo. */
    public static final class ThongTin {
        private final String nhan;
        private final String giaTri;

        public ThongTin(String nhan, String giaTri) {
            this.nhan = nhan == null ? "" : nhan;
            this.giaTri = giaTri == null ? "" : giaTri;
        }

        public String getNhan() {
            return nhan;
        }

        public String getGiaTri() {
            return giaTri;
        }
    }

    private final String tieuDe;
    private String phuDe = "";
    private final List<ThongTin> thongTin = new ArrayList<>();
    private final List<ReportBlock> khoi = new ArrayList<>();
    private String chuKyTrai;
    private String chuKyPhai;

    public ReportDocument(String tieuDe) {
        this.tieuDe = tieuDe == null ? "BÁO CÁO" : tieuDe;
    }

    public ReportDocument phuDe(String phuDe) {
        this.phuDe = phuDe == null ? "" : phuDe;
        return this;
    }

    public ReportDocument themThongTin(String nhan, String giaTri) {
        thongTin.add(new ThongTin(nhan, giaTri));
        return this;
    }

    public ReportDocument themDoan(String noiDung) {
        khoi.add(new ReportParagraph(noiDung, ReportParagraph.Kieu.THUONG));
        return this;
    }

    public ReportDocument themDoanDam(String noiDung) {
        khoi.add(new ReportParagraph(noiDung, ReportParagraph.Kieu.DAM));
        return this;
    }

    public ReportDocument themTieuDeMuc(String noiDung) {
        khoi.add(new ReportParagraph(noiDung, ReportParagraph.Kieu.TIEU_DE_MUC));
        return this;
    }

    public ReportDocument themGhiChu(String noiDung) {
        khoi.add(new ReportParagraph(noiDung, ReportParagraph.Kieu.GHI_CHU));
        return this;
    }

    public ReportDocument themBang(ReportTable bang) {
        if (bang != null) khoi.add(bang);
        return this;
    }

    public ReportDocument datChuKy(String benTrai, String benPhai) {
        this.chuKyTrai = benTrai;
        this.chuKyPhai = benPhai;
        return this;
    }

    public ReportDocument datChuKyMotBen(String nhan) {
        return datChuKy(nhan, null);
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public String getPhuDe() {
        return phuDe;
    }

    public List<ThongTin> getThongTin() {
        return thongTin;
    }

    public List<ReportBlock> getKhoi() {
        return khoi;
    }

    public String getChuKyTrai() {
        return chuKyTrai;
    }

    public String getChuKyPhai() {
        return chuKyPhai;
    }
}
