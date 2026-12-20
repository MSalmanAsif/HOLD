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
    private static final int DB_VERSION = 2;
    private static final String TABLE = "held_items";

    public CapsuleDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "package_name TEXT, "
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

    public void insertItem(String packageName, String appName, String title, String body, long timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("package_name", packageName);
        cv.put("app_name", appName);
        cv.put("title", title);
        cv.put("body", body);
        cv.put("timestamp", timestamp);
        db.insert(TABLE, null, cv);
    }

    public List<CapsuleItem> getAllItems() {
        return queryItems(null, null);
    }

    public List<CapsuleItem> searchItems(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllItems();
        }
        String like = "%" + query.trim() + "%";
        return queryItems("app_name LIKE ? OR title LIKE ? OR body LIKE ?",
                new String[]{like, like, like});
    }

    private List<CapsuleItem> queryItems(String selection, String[] args) {
        List<CapsuleItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE,
                new String[]{"id", "package_name", "app_name", "title", "body", "timestamp"},
                selection, args, null, null, "timestamp DESC");
        if (c.moveToFirst()) {
            do {
                list.add(new CapsuleItem(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getLong(5)
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public int getCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public void clearAll() {
        getWritableDatabase().delete(TABLE, null, null);
    }
}