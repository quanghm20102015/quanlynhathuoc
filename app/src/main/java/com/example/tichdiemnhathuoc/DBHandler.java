package com.example.tichdiemnhathuoc;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import com.example.tichdiemnhathuoc.Common.clsCommon;
import com.example.tichdiemnhathuoc.Object.DanhSachDonHang;
import com.example.tichdiemnhathuoc.Object.DonHang;
import com.example.tichdiemnhathuoc.Object.KhachHang;
import com.example.tichdiemnhathuoc.Object.LichSuDungDiem;
import com.example.tichdiemnhathuoc.Object.Student;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHandler extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "schoolManager";
    private static final int DATABASE_VERSION = 1;
    public DBHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CreateKhachHang = String.format("Create table KhachHang(ID integer primary key , Ten Text, SoDienThoai Text)");
        String CreateDonHang = String.format("Create table DonHang(ID integer primary key , MaKhachHang Integer, Ngay Date, SoTien Integer, SoDiem Integer, LoaiThuoc Text)");
        String CreateLichSuDungDiem = String.format("Create table LichSuDungDiem(ID integer primary key , MaKhachHang Integer, Ngay Date, DiemDung integer)");
        String CreateQuyDoiDiem = String.format("Create table QuyDoiDiem(ID integer primary key,  SoTien integer)");

        db.execSQL(CreateKhachHang);
        db.execSQL(CreateDonHang);
        db.execSQL(CreateLichSuDungDiem);
        db.execSQL(CreateQuyDoiDiem);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        String dropKhachHang = String.format("DROP TABLE IF EXISTS KhachHang");
        String dropDonHang = String.format("DROP TABLE IF EXISTS DonHang");
        String dropLichSuDungDiem = String.format("DROP TABLE IF EXISTS LichSuDungDiem");
        String dropQuyDoiDiem = String.format("DROP TABLE IF EXISTS QuyDoiDiem");
        db.execSQL(dropKhachHang);
        db.execSQL(dropDonHang);
        db.execSQL(dropLichSuDungDiem);
        db.execSQL(dropQuyDoiDiem);
        onCreate(db);
    }

    public long addKhachHang(KhachHang khachHang) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("Ten", khachHang.getTen());
        values.put("SoDienThoai", khachHang.getSodienthoai());

        long id = db.insert("KhachHang", null, values);
        db.close();
        return id;
    }

    public void addDonHang(DonHang donHang, long idKhacHang) {
//        SimpleDateFormat timeStampFormat = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy");
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("MaKhachHang", idKhacHang);
        values.put("Ngay", donHang.getNgay().toString());
        values.put("SoTien", donHang.getSoTien());
        values.put("SoDiem", donHang.getSoDiem());
        values.put("LoaiThuoc", donHang.getLoaiThuoc());

        long id = db.insert("DonHang", null, values);
        db.close();
    }



    public List<KhachHang> getAllKhachHangs() {
        List<KhachHang>  khachHangList = new ArrayList<>();
        String query = "SELECT * from KhachHang";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();

        while(cursor.isAfterLast() == false) {
            KhachHang khachHang = new KhachHang(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
            khachHangList.add(khachHang);
            cursor.moveToNext();
        }
        return khachHangList;
    }
    public List<KhachHang> getKhachHangSDT(String SDT) {
        List<KhachHang>  khachHangList = new ArrayList<>();
        String query = "SELECT * FROM KhachHang WHERE SoDienThoai = \"" + SDT + "\"";
//        String query = "SELECT * from KhachHang";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();

        while(cursor.isAfterLast() == false) {
            KhachHang khachHang = new KhachHang(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
            khachHangList.add(khachHang);
            cursor.moveToNext();
        }
        return khachHangList;
    }

    public long tinhDiemKhachHang(long idKhachHang){
        String queryDiemKH = "SELECT sum(SoDiem) SoDiem FROM DonHang WHERE MaKhachHang = " + idKhachHang;
        String queryDiemDung = "SELECT sum(DiemDung) SoDiem FROM LichSuDungDiem WHERE MaKhachHang = " + idKhachHang;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursorDiemKH = db.rawQuery(queryDiemKH, null);
        cursorDiemKH.moveToFirst();

        int diemKH = cursorDiemKH.getInt(0);

        Cursor cursorDiemDung = db.rawQuery(queryDiemDung, null);
        cursorDiemDung.moveToFirst();
        int diemDung = cursorDiemDung.getInt(0);

        return diemKH - diemDung;
    }



    public long tinhSoDonHang(long idKhachHang){
        String querySoDonHang = "SELECT count(*) SoDonHang FROM DonHang WHERE MaKhachHang = " + idKhachHang;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursorSoDonHang = db.rawQuery(querySoDonHang, null);
        cursorSoDonHang.moveToFirst();

        int soDonHang = cursorSoDonHang.getInt(0);

        return soDonHang;
    }


    public void addLichSuDungDiem(LichSuDungDiem lichSuDungDiem, long idKhacHang) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("MaKhachHang", idKhacHang);
        values.put("Ngay", lichSuDungDiem.getNgay().toString());
        values.put("DiemDung", lichSuDungDiem.getDiemDung());

        long id = db.insert("LichSuDungDiem", null, values);
        db.close();
    }


    public List<DanhSachDonHang> getDonHang() {
        List<DanhSachDonHang>  donHangList = new ArrayList<>();
        String query = "select DonHang.Ngay, \n" +
                "KhachHang.Ten, \n" +
                "KhachHang.SoDienThoai, \n" +
                "DonHang.SoTien * 1000 as SoTien\n" +
                "from DonHang\n" +
                "inner join KhachHang on DonHang.MaKhachHang = KhachHang.ID\n" +
                "order by DonHang.Ngay DESC\n";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();


        while(cursor.isAfterLast() == false) {
            String strDate = cursor.getString(0);
            String strTen = cursor.getString(1);
            String strSoDienThoai = cursor.getString(2);
            int soTien = cursor.getInt(3);

            String giaTri1 = strSoDienThoai + " - " + strTen;
            String giaTri2 = String.valueOf(soTien);;

            DanhSachDonHang donHang = new DanhSachDonHang(giaTri1, giaTri2);
            donHangList.add(donHang);
            cursor.moveToNext();
        }
        return donHangList;
    }

    public List<DanhSachDonHang> getDonHangSDT(String SDT) throws ParseException {
        List<DanhSachDonHang>  donHangList = new ArrayList<>();
//        String query = "select DonHang.Ngay, \n" +
//                "KhachHang.Ten, \n" +
//                "KhachHang.SoDienThoai, \n" +
//                "DonHang.SoTien * 1000 as SoTien\n" +
//                " from DonHang\n" +
//                " inner join KhachHang on DonHang.MaKhachHang = KhachHang.ID\n" +
//                " left join LichSuDungDiem on DonHang.MaKhachHang = KhachHang.ID\n" +
//                " WHERE KhachHang.SoDienThoai = \"" + SDT + "\"" + "\n" +
//                " order by DonHang.Ngay DESC\n";

        String query = "select a.Ngay , KhachHang.Ten, KhachHang.SoDienThoai, a.SoDiem from \n" +
                "(select substr(a.Ngay,31,4) || '-' ||\n" +
                " CASE substr(a.Ngay,5,3) \n" +
                "    WHEN 'Jan' THEN '01'\n" +
                "    WHEN 'Feb' THEN '02'\n" +
                "    WHEN 'Mar' THEN '03'\n" +
                "    WHEN 'Apr' THEN '04'\n" +
                "    WHEN 'May' THEN '05'\n" +
                "    WHEN 'Jun' THEN '06'\n" +
                "    WHEN 'Jul' THEN '07'\n" +
                "    WHEN 'Aug' THEN '08'\n" +
                "    WHEN 'Sep' THEN '09'\n" +
                "    WHEN 'Oct' THEN '10'\n" +
                "    WHEN 'Nov' THEN '11'\n" +
                "    WHEN 'Dec' THEN '12'\n" +
                "  END || '-' ||\n" +
                "  substr(a.Ngay,9,2) || ' ' ||\n" +
                "  substr(a.Ngay,12,8) Ngay,\n" +
                "  a.MaKhachHang, a.SoDiem\n" +
                " from\n" +
                "  (select Ngay, MaKhachHang, SoDiem from DonHang UNION select Ngay, MaKhachHang, DiemDung * (-1) as SoDiem from LichSuDungDiem) a) a \n" +
                "inner join KhachHang on a.MaKhachHang = KhachHang.ID \n" +
                " WHERE KhachHang.SoDienThoai = \"" + SDT + "\"" + "\n" +
                "order by a.Ngay DESC  limit 100";

//        String query ="select a.Ngay, KhachHang.Ten, KhachHang.SoDienThoai, a.SoDiem from (select Ngay, MaKhachHang, SoDiem from DonHang UNION select Ngay, MaKhachHang, DiemDung * (-1) as SoDiem from LichSuDungDiem) a inner join KhachHang on a.MaKhachHang = KhachHang.ID WHERE KhachHang.SoDienThoai = \"" + SDT + "\"" + " order by a.Ngay DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();


        while(cursor.isAfterLast() == false) {
            try{
//                String strDate = cursor.getString(0);
                String dateOut = "";
                try{
                    String strDate = cursor.getString(0);
//                    @SuppressLint("SimpleDateFormat") SimpleDateFormat formatter = new SimpleDateFormat("EEE MMM dd HH:mm:ss zz yyyy", Locale.US);
                    @SuppressLint("SimpleDateFormat") SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

                    Date dateIn = formatter.parse(strDate);

                    Date date = new Date();
                    @SuppressLint("SimpleDateFormat") SimpleDateFormat formatterOut = new SimpleDateFormat("HH:mm dd/MM/yyyy");
                    dateOut = formatterOut.format(dateIn);
                }
                catch (Exception ex){
                    System.out.println(ex);
                }

                String strTen = cursor.getString(1);
                String strSoDienThoai = cursor.getString(2);
                int soDiem = cursor.getInt(3);

                String giaTri1 = "Ngày: " + dateOut;// + " - " +  strSoDienThoai + " - " + strTen;
                String giaTri2 = "Số điểm: " + String.valueOf(soDiem);

                DanhSachDonHang donHang = new DanhSachDonHang(giaTri1, giaTri2);
                donHangList.add(donHang);
                cursor.moveToNext();
            }
            catch (Exception ex){
                System.out.println(ex);
            }

        }
        return donHangList;
    }


    public List<DanhSachDonHang> getAllKhachHang() throws ParseException {
        List<DanhSachDonHang>  khachHangList = new ArrayList<>();
        String query ="select DISTINCT(KhachHang.SoDienThoai) SoDienThoai, KhachHang.Ten from DonHang left join KhachHang on DonHang.MaKhachHang = KhachHang.ID order by DonHang.ID desc limit 100";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();

        while(cursor.isAfterLast() == false) {
            String strSoDienThoai = cursor.getString(0);
            String strTenKH = cursor.getString(1);
            String giaTri1 = "Tên KH: " + strTenKH;
            String giaTri2 = "Số điện thoại: " + strSoDienThoai;

            DanhSachDonHang donHang = new DanhSachDonHang(giaTri1, giaTri2);
            khachHangList.add(donHang);
            cursor.moveToNext();
        }
        return khachHangList;
    }
}