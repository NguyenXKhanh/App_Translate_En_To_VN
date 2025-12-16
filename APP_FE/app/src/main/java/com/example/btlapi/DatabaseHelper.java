package com.example.btlapi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "translation_history.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_HISTORY = "history";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_ORIGINAL_TEXT = "original_text";
    private static final String COLUMN_TRANSLATED_TEXT = "translated_text";
    private static final int MAX_HISTORY_RECORDS = 20; // Giới hạn tối đa 20 bản ghi

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_HISTORY_TABLE = "CREATE TABLE " + TABLE_HISTORY + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORIGINAL_TEXT + " TEXT, " +
                COLUMN_TRANSLATED_TEXT + " TEXT)";
        db.execSQL(CREATE_HISTORY_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    public void addHistory(String originalText, String translatedText) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Kiểm tra số lượng bản ghi hiện tại
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_HISTORY;
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        // Nếu số lượng bản ghi >= 20, xóa bản ghi cũ nhất
        if (count >= MAX_HISTORY_RECORDS) {
            String deleteQuery = "DELETE FROM " + TABLE_HISTORY +
                    " WHERE " + COLUMN_ID + " IN (" +
                    "SELECT " + COLUMN_ID + " FROM " + TABLE_HISTORY +
                    " ORDER BY " + COLUMN_ID + " ASC LIMIT " + (count - MAX_HISTORY_RECORDS + 1) + ")";
            db.execSQL(deleteQuery);
        }

        // Thêm bản ghi mới
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORIGINAL_TEXT, originalText);
        values.put(COLUMN_TRANSLATED_TEXT, translatedText);
        db.insert(TABLE_HISTORY, null, values);

        db.close();
    }

    public List<HistoryItem> getAllHistory() {
        List<HistoryItem> historyList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HISTORY + " ORDER BY " + COLUMN_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String originalText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORIGINAL_TEXT));
                String translatedText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATED_TEXT));
                historyList.add(new HistoryItem(originalText, translatedText));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return historyList;
    }
}