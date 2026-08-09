package com.example.cs360_projecttwo_davidsmith_inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database schema constants
    public static final String DATABASE_NAME = "inventory.db";
    public static final String TABLE_NAME = "inventory_table";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "ITEM_NAME";
    public static final String COL_3 = "QUANTITY";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create table query
        db.execSQL("create table " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, ITEM_NAME TEXT, QUANTITY INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ==========================================
    // ENHANCED CRUD OPERATIONS
    // ==========================================

    // CREATE: Insert new item with validation and error handling
    public boolean insertItem(String name, int qty) {
        // Defensive Validation: Prevent empty names or negative quantities
        if (name == null || name.trim().isEmpty() || qty < 0) {
            Log.e("DB_ERROR", "Validation failed: Invalid name or negative quantity.");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, name.trim());
        contentValues.put(COL_3, qty);

        try {
            long result = db.insert(TABLE_NAME, null, contentValues);
            return result != -1;
        } catch (SQLException e) {
            Log.e("DB_ERROR", "Error inserting item: " + e.getMessage());
            return false;
        }
    }

    // READ: Fetch all items safely
    public Cursor getAllItems() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    // UPDATE: Update quantity using parameterized queries and validation
    public boolean updateItemQuantity(int id, int qty) {
        // Defensive Validation: Prevent negative inventory quantities
        if (qty < 0 || id <= 0) {
            Log.e("DB_ERROR", "Validation failed: Invalid ID or negative quantity.");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_3, qty);

        try {
            int rowsAffected = db.update(TABLE_NAME, contentValues, "ID = ?", new String[]{String.valueOf(id)});
            return rowsAffected > 0;
        } catch (SQLException e) {
            Log.e("DB_ERROR", "Error updating item: " + e.getMessage());
            return false;
        }
    }

    // DELETE: Delete item using parameterized queries
    public boolean deleteItem(int id) {
        if (id <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int rowsDeleted = db.delete(TABLE_NAME, "ID = ?", new String[]{String.valueOf(id)});
            return rowsDeleted > 0;
        } catch (SQLException e) {
            Log.e("DB_ERROR", "Error deleting item: " + e.getMessage());
            return false;
        }
    }
    // ==========================================
    // USER AUTHENTICATION
    // ==========================================

    public boolean checkUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }


        if (username.equals("admin")) {

            return password.equals("admin");
        }

        return false;
    }
}