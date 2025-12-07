package com.moneytracker.dlopez;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "transactions_db";
    private static final int DATABASE_VERSION = 6;

    private static final String TABLE_NAME = "transactions";

    private static final String COL_ID = "id";
    private static final String COL_TYPE = "type";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_CATEGORY = "category";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_DATE = "date";
    private static final String COL_PAYMENT = "payment_method";

    private static final String TABLE_CATEGORIES = "categories";

    private static final String C_ID = "id";
    private static final String C_NAME = "name";
    private static final String C_TYPE = "type";
    private static final String C_ICON = "icon";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_TYPE + " TEXT, " +
                        COL_AMOUNT + " REAL, " +
                        COL_CATEGORY + " TEXT, " +
                        COL_DESCRIPTION + " TEXT, " +
                        COL_DATE + " TEXT, " +
                        COL_PAYMENT + " TEXT)";
        db.execSQL(createTable);

        String createCategories =
                "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                        C_ID + " INTEGER PRIMARY KEY, " +
                        C_NAME + " TEXT, " +
                        C_TYPE + " TEXT, " +
                        C_ICON + " TEXT)";
        db.execSQL(createCategories);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        onCreate(db);
    }

    public long insertTransactionWithId(Integer optionalId, String type, double amount,
                                        String category, String desc, String date, String payment) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TYPE, type);
        values.put(COL_AMOUNT, amount);
        values.put(COL_CATEGORY, category);
        values.put(COL_DESCRIPTION, desc);
        values.put(COL_DATE, date);
        values.put(COL_PAYMENT, payment);

        if (optionalId != null) {
            if (getTransactionById(optionalId) != null) return -2;
            values.put(COL_ID, optionalId);
            long res = db.insert(TABLE_NAME, null, values);
            return (res == -1) ? -1 : optionalId;
        } else {
            long res = db.insert(TABLE_NAME, null, values);
            return res;
        }
    }

    public Transaction getTransactionById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{COL_ID, COL_TYPE, COL_AMOUNT, COL_CATEGORY, COL_DESCRIPTION, COL_DATE, COL_PAYMENT},
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            Transaction t = new Transaction();
            t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            t.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)));
            t.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AMOUNT)));
            t.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
            t.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
            t.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
            t.setPaymentMethod(cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT)));
            cursor.close();
            return t;
        }
        return null;
    }

    public boolean updateTransaction(int id, String type, double amount,
                                     String category, String desc, String date, String payment) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_AMOUNT, amount);
        values.put(COL_CATEGORY, category);
        values.put(COL_DESCRIPTION, desc);
        values.put(COL_DATE, date);
        values.put(COL_PAYMENT, payment);

        int rows = db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean updateTransactionWithNewId(int oldId, int newId, String type, double amount,
                                              String category, String desc, String date, String payment) {

        SQLiteDatabase db = getWritableDatabase();

        if (oldId == newId)
            return updateTransaction(oldId, type, amount, category, desc, date, payment);

        if (getTransactionById(newId) != null)
            return false;

        ContentValues values = new ContentValues();
        values.put(COL_ID, newId);
        values.put(COL_TYPE, type);
        values.put(COL_AMOUNT, amount);
        values.put(COL_CATEGORY, category);
        values.put(COL_DESCRIPTION, desc);
        values.put(COL_DATE, date);
        values.put(COL_PAYMENT, payment);

        int rows = db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(oldId)});
        return rows > 0;
    }

    public boolean deleteTransaction(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }


}
