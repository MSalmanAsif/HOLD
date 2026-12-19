package com.example.hold;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class CapsuleDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "hold_capsule.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "held_items";

    public CapsuleDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "app_name TEXT, "
                + "title TEXT, "
                + "body TEXT, "
                + "timestamp INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void insertItem(String appName, String title, String body, long timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("app_name", appName);
        cv.put("title", title);
        cv.put("body", body);
        cv.put("timestamp", timestamp);
        db.insert(TABLE, null, cv);
    }

    public List<CapsuleItem> getAllItems() {
        List<CapsuleItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, app_name, title, body, timestamp FROM "
                + TABLE + " ORDER BY timestamp DESC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new CapsuleItem(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getLong(4)
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void clearAll() {
        getWritableDatabase().delete(TABLE, null, null);
    }
}