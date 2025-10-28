package com.dadm.softwaredirectoryapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.dadm.softwaredirectoryapp.model.Company;

import java.util.ArrayList;
import java.util.List;

public class CompanyDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "companies.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_COMPANIES = "companies";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_URL = "url";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PRODUCTS = "products";
    public static final String COLUMN_CLASSIFICATION = "classification";

    public CompanyDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_COMPANIES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_URL + " TEXT, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_PRODUCTS + " TEXT, " +
                COLUMN_CLASSIFICATION + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPANIES);
        onCreate(db);
    }

    // Create
    public long addCompany(Company company) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, company.getName());
        values.put(COLUMN_URL, company.getUrl());
        values.put(COLUMN_PHONE, company.getPhone());
        values.put(COLUMN_EMAIL, company.getEmail());
        values.put(COLUMN_PRODUCTS, company.getProducts());
        values.put(COLUMN_CLASSIFICATION, company.getClassification());
        long id = db.insert(TABLE_COMPANIES, null, values);
        db.close();
        return id;
    }

    // Read (con filtros opcionales)
    public List<Company> getAllCompanies(String nameFilter, String classificationFilter) {
        List<Company> companies = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_COMPANIES + " WHERE 1=1");
        List<String> argsList = new ArrayList<>();

        if (nameFilter != null && !nameFilter.isEmpty()) {
            query.append(" AND " + COLUMN_NAME + " LIKE ?");
            argsList.add("%" + nameFilter + "%");
        }
        if (classificationFilter != null && !classificationFilter.isEmpty()) {
            query.append(" AND " + COLUMN_CLASSIFICATION + " = ?");
            argsList.add(classificationFilter);
        }
        query.append(" ORDER BY " + COLUMN_NAME + " COLLATE NOCASE ASC");

        String[] args = argsList.isEmpty() ? null : argsList.toArray(new String[0]);
        Cursor cursor = db.rawQuery(query.toString(), args);

        if (cursor.moveToFirst()) {
            do {
                Company c = new Company(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_URL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASSIFICATION))
                );
                companies.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return companies;
    }

    // Update
    public int updateCompany(Company company) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, company.getName());
        values.put(COLUMN_URL, company.getUrl());
        values.put(COLUMN_PHONE, company.getPhone());
        values.put(COLUMN_EMAIL, company.getEmail());
        values.put(COLUMN_PRODUCTS, company.getProducts());
        values.put(COLUMN_CLASSIFICATION, company.getClassification());
        int rows = db.update(TABLE_COMPANIES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(company.getId())});
        db.close();
        return rows;
    }

    // Delete
    public int deleteCompany(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_COMPANIES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // Helper simple: obtener por id
    public Company getCompanyById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_COMPANIES, null, COLUMN_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Company c = new Company(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_URL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCTS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASSIFICATION))
            );
            cursor.close();
            db.close();
            return c;
        }
        if (cursor != null) cursor.close();
        db.close();
        return null;
    }
}
