package com.example.orak;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.orak.entities.Partner;

import java.util.ArrayList;
import java.util.List;

public class DB extends SQLiteOpenHelper {

    private static final String DBNAME = "partners.db";
    private static final int DBVERSION = 1;
    private static SQLiteDatabase db;
    public static String dbCreate = "CREATE TABLE PARTNERS(" +
            "ID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "ADDRESS TEXT," +
            "BULSTAT TEXT NOT NULL UNIQUE," +
            "EMAIL TEXT," +
            "NAME TEXT NOT NULL," +
            "PHONE TEXT);";

    public DB (@Nullable Context context){
        super(context, DBNAME, null, DBVERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(dbCreate);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE PARTNERS");
        db.execSQL(dbCreate);
    }

    public List<Partner> getAllPartners() {
        db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM PARTNERS", null);
        List<Partner> partnerList = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                partnerList.add(new Partner(
                        cursor.getString(cursor.getColumnIndexOrThrow("NAME")),
                        cursor.getString(cursor.getColumnIndexOrThrow("PHONE")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ADDRESS")),
                        cursor.getString(cursor.getColumnIndexOrThrow("BULSTAT")),
                        cursor.getString(cursor.getColumnIndexOrThrow("EMAIL")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("ID"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return partnerList;
    }

    public void updatePartner(Partner partner){
        db = this.getWritableDatabase();

        ContentValues val = new ContentValues();
        val.put("ADDRESS", partner.getAddress());
        val.put("BULSTAT", partner.getBulstat());
        val.put("EMAIL", partner.getEmail());
        val.put("NAME", partner.getName());
        val.put("PHONE",partner.getPhoneNumber());

        String[] whereArgs = {String.valueOf(partner.getId())};
        db.update("PARTNERS", val, "ID = ?", whereArgs);
        db.close();
    }

    public void deletePartner(int id){
        db = this.getWritableDatabase();
        String[] whereArgs = {String.valueOf(id)};

        db.delete("PARTNERS", "ID = ?", whereArgs);
        db.close();
    }

    public boolean createPartner(Partner partner){
        db = this.getWritableDatabase();

        ContentValues val = new ContentValues();
        val.put("ADDRESS", partner.getAddress());
        val.put("BULSTAT", partner.getBulstat());
        val.put("EMAIL", partner.getEmail());
        val.put("NAME", partner.getName());
        val.put("PHONE",partner.getPhoneNumber());

        long newRowId = db.insert("PARTNERS", null, val);
        db.close();
        return newRowId != -1;
    }

    public Partner findById(int id){
        db = this.getReadableDatabase();
        Partner partner = null;

        String[] columns = {"ID", "NAME", "PHONE", "ADDRESS", "BULSTAT", "EMAIL"};
        String[] whereArgs = {String.valueOf(id)};

        Cursor c = db.query("PARTNERS", columns, "ID = ?", whereArgs, null,null,null);
        if (c.moveToFirst()) {
            partner = new Partner(
                    c.getString(c.getColumnIndexOrThrow("NAME")),
                    c.getString(c.getColumnIndexOrThrow("PHONE")),
                    c.getString(c.getColumnIndexOrThrow("ADDRESS")),
                    c.getString(c.getColumnIndexOrThrow("BULSTAT")),
                    c.getString(c.getColumnIndexOrThrow("EMAIL")),
                    c.getInt(c.getColumnIndexOrThrow("ID"))
            );
        }
        c.close();
        db.close();
        return partner;
    }
}

