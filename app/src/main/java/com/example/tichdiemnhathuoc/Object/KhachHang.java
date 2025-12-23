package com.example.tichdiemnhathuoc.Object;

public class KhachHang {
    int id;
    String ten;
    String sodienthoai;

    public KhachHang(int id, String ten, String sodienthoai) {
        this.id = id;
        this.ten = ten;
        this.sodienthoai = sodienthoai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getSodienthoai() {
        return sodienthoai;
    }

    public void setSodienthoai(String sodienthoai) {
        this.sodienthoai = sodienthoai;
    }
}
