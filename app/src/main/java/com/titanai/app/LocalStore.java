package com.titanai.app;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

final class LocalStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "titan_local.db";

    LocalStore(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE forecasts (id INTEGER PRIMARY KEY AUTOINCREMENT, created_at INTEGER NOT NULL, revenue REAL NOT NULL, costs REAL NOT NULL, growth REAL NOT NULL, projected REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No schema upgrades are needed for the initial release.
    }

    void saveForecast(double revenue, double costs, double growth, double projected) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("created_at", System.currentTimeMillis());
        values.put("revenue", revenue);
        values.put("costs", costs);
        values.put("growth", growth);
        values.put("projected", projected);
        getWritableDatabase().insertOrThrow("forecasts", null, values);
    }

    List<String> recentForecasts() {
        List<String> rows = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT created_at, revenue, projected FROM forecasts ORDER BY id DESC LIMIT 5", null)) {
            while (cursor.moveToNext()) {
                rows.add(cursor.getLong(0) + "|" + cursor.getDouble(1) + "|" + cursor.getDouble(2));
            }
        }
        return rows;
    }

    int forecastCount() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM forecasts", null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    void clearForecasts() {
        getWritableDatabase().delete("forecasts", null, null);
    }
}
