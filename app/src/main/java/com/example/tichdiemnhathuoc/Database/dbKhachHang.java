package com.example.tichdiemnhathuoc.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tichdiemnhathuoc.Common.clsCommon;
import com.example.tichdiemnhathuoc.Object.KhachHang;
import com.example.tichdiemnhathuoc.Object.Student;

import java.util.ArrayList;
import java.util.List;

public class dbKhachHang extends SQLiteOpenHelper {

    private static final String KEY_ID = "id";
    private static final String KEY_TEN = "ten";
    private static final String KEY_SDT = "sodienthoai";

    public dbKhachHang(Context context) {
        super(context, clsCommon.DATABASE_NAME, null, clsCommon.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        String create_students_table = String.format("CREATE TABLE %s(%s INTEGER PRIMARY KEY, %s TEXT, %s TEXT)", clsCommon.TABLE_DON_HANG, KEY_ID, KEY_TEN, KEY_SDT);
        sqLiteDatabase.execSQL(create_students_table);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

        String drop_students_table = String.format("DROP TABLE IF EXISTS %s", clsCommon.TABLE_DON_HANG);
        sqLiteDatabase.execSQL(drop_students_table);

        onCreate(sqLiteDatabase);
    }
    public void addKhachHang(KhachHang khachHang) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_TEN, khachHang.getTen());
        values.put(KEY_SDT, khachHang.getSodienthoai());

        db.insert(clsCommon.TABLE_DON_HANG, null, values);
        db.close();
    }
    public KhachHang getKhachHang(int khachHangId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(clsCommon.TABLE_DON_HANG, null, KEY_ID + " = ?", new String[] { String.valueOf(khachHangId) },null, null, null);
        if(cursor != null)
            cursor.moveToFirst();
        KhachHang khachHang = new KhachHang(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
        return khachHang;
    }

    public List<KhachHang> getAllKhachHangs() {
        List<KhachHang>  khachHangList = new ArrayList<>();
        String query = "SELECT * from " + clsCommon.TABLE_DON_HANG;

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

    public void updateKhachHang(KhachHang khachHang) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TEN, khachHang.getTen());
        values.put(KEY_SDT, khachHang.getSodienthoai());

        db.update(clsCommon.TABLE_DON_HANG, values, KEY_ID + " = ?", new String[] { String.valueOf(khachHang.getId()) });
        db.close();
    }

    public void deleteKhachHang(int khachHangId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(clsCommon.TABLE_DON_HANG, KEY_ID + " = ?", new String[] { String.valueOf(khachHangId) });
        db.close();
    }
}
