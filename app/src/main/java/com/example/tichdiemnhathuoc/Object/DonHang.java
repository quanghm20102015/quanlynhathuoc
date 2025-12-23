package com.example.tichdiemnhathuoc.Object;

import java.util.Date;

public class DonHang {
    int id;
    int MaKhachHang;
    Date Ngay;
    int SoTien;
    int SoDiem;
    String LoaiThuoc;

    public DonHang(int id, int maKhachHang, Date ngay, int soTien, int soDiem, String loaiThuoc) {
        this.id = id;
        MaKhachHang = maKhachHang;
        Ngay = ngay;
        SoTien = soTien;
        SoDiem = soDiem;
        LoaiThuoc = loaiThuoc;
    }

    public int getId() {
        return id;
    }

    public int getMaKhachHang() {
        return MaKhachHang;
    }

    public Date getNgay() {
        return Ngay;
    }

    public int getSoTien() {
        return SoTien;
    }

    public int getSoDiem() {
        return SoDiem;
    }

    public String getLoaiThuoc() {
        return LoaiThuoc;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setMaKhachHang(int maKhachHang) {
        MaKhachHang = maKhachHang;
    }

    public void setNgay(Date ngay) {
        Ngay = ngay;
    }

    public void setSoTien(int soTien) {
        SoTien = soTien;
    }

    public void setSoDiem(int soDiem) {
        SoDiem = soDiem;
    }

    public void setLoaiThuoc(String loaiThuoc) {
        LoaiThuoc = loaiThuoc;
    }
}
