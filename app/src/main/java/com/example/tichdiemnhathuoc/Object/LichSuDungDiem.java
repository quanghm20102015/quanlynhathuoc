package com.example.tichdiemnhathuoc.Object;

import java.util.Date;

public class LichSuDungDiem {
    int id;
    int makhachhang;
    Date ngay;
    int DiemDung;

    public LichSuDungDiem(int id, int makhachhang, Date ngay, int diemDung) {
        this.id = id;
        this.makhachhang = makhachhang;
        this.ngay = ngay;
        DiemDung = diemDung;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMakhachhang() {
        return makhachhang;
    }

    public void setMakhachhang(int makhachhang) {
        this.makhachhang = makhachhang;
    }

    public Date getNgay() {
        return ngay;
    }

    public void setNgay(Date ngay) {
        this.ngay = ngay;
    }

    public int getDiemDung() {
        return DiemDung;
    }

    public void setDiemDung(int diemDung) {
        DiemDung = diemDung;
    }
}
