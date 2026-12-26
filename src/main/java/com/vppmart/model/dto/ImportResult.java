package com.vppmart.model.dto;

import java.util.ArrayList;
import java.util.List;

/** Kết quả nhập dữ liệu từ file Excel. */
public class ImportResult {

    private int tongSo;
    private int thanhCong;
    private final List<String> loi = new ArrayList<>();

    public int getTongSo() {
        return tongSo;
    }

    public void setTongSo(int tongSo) {
        this.tongSo = tongSo;
    }

    public int getThanhCong() {
        return thanhCong;
    }

    public void setThanhCong(int thanhCong) {
        this.thanhCong = thanhCong;
    }

    public List<String> getLoi() {
        return loi;
    }

    public void addLoi(String thongBao) {
        loi.add(thongBao);
    }

    public boolean isThanhCongHoanToan() {
        return loi.isEmpty() && thanhCong == tongSo;
    }
}
