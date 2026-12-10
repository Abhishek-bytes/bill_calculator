package com.example.bill_calculator_24bhi10006;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hospital_bills.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_BILL_HISTORY = "bill_history";
    private static final String COL_ID = "id";
    private static final String COL_BILL_NUMBER = "bill_number";
    private static final String COL_CREATED_AT = "created_at";
    private static final String COL_FORMATTED_DATE = "formatted_date";
    private static final String COL_PATIENT_NAME = "patient_name";
    private static final String COL_PATIENT_AGE = "patient_age";
    private static final String COL_PATIENT_PHONE = "patient_phone";
    private static final String COL_PATIENT_DEPARTMENT = "patient_department";
    private static final String COL_CONSULTATION_FEES = "consultation_fees";
    private static final String COL_MEDICINE_CHARGES = "medicine_charges";
    private static final String COL_LAB_CHARGES = "lab_charges";
    private static final String COL_TOTAL_BILL = "total_bill";

    public BillDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableSql = "CREATE TABLE " + TABLE_BILL_HISTORY + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_BILL_NUMBER + " TEXT UNIQUE NOT NULL, "
                + COL_CREATED_AT + " INTEGER NOT NULL, "
                + COL_FORMATTED_DATE + " TEXT NOT NULL, "
                + COL_PATIENT_NAME + " TEXT NOT NULL DEFAULT '', "
                + COL_PATIENT_AGE + " TEXT NOT NULL DEFAULT '', "
                + COL_PATIENT_PHONE + " TEXT NOT NULL DEFAULT '', "
                + COL_PATIENT_DEPARTMENT + " TEXT NOT NULL DEFAULT '', "
                + COL_CONSULTATION_FEES + " REAL NOT NULL, "
                + COL_MEDICINE_CHARGES + " REAL NOT NULL, "
                + COL_LAB_CHARGES + " REAL NOT NULL, "
                + COL_TOTAL_BILL + " REAL NOT NULL"
                + ")";
        db.execSQL(createTableSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_BILL_HISTORY + " ADD COLUMN " + COL_PATIENT_NAME + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_BILL_HISTORY + " ADD COLUMN " + COL_PATIENT_AGE + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_BILL_HISTORY + " ADD COLUMN " + COL_PATIENT_PHONE + " TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_BILL_HISTORY + " ADD COLUMN " + COL_PATIENT_DEPARTMENT + " TEXT NOT NULL DEFAULT ''");
        }
    }

    public long insertBill(BillRecord bill) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BILL_NUMBER, bill.getBillNumber());
        values.put(COL_CREATED_AT, bill.getCreatedAtMillis());
        values.put(COL_FORMATTED_DATE, bill.getFormattedDate());
        values.put(COL_PATIENT_NAME, bill.getPatientName());
        values.put(COL_PATIENT_AGE, bill.getPatientAge());
        values.put(COL_PATIENT_PHONE, bill.getPatientPhone());
        values.put(COL_PATIENT_DEPARTMENT, bill.getPatientDepartment());
        values.put(COL_CONSULTATION_FEES, bill.getConsultationFees());
        values.put(COL_MEDICINE_CHARGES, bill.getMedicineCharges());
        values.put(COL_LAB_CHARGES, bill.getLabCharges());
        values.put(COL_TOTAL_BILL, bill.getTotalBill());

        long rowId = db.insert(TABLE_BILL_HISTORY, null, values);
        if (rowId != -1) {
            bill.setId(rowId);
        }
        return rowId;
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> bills = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String[] columns = {
                COL_ID,
                COL_BILL_NUMBER,
                COL_CREATED_AT,
                COL_FORMATTED_DATE,
                COL_PATIENT_NAME,
                COL_PATIENT_AGE,
                COL_PATIENT_PHONE,
                COL_PATIENT_DEPARTMENT,
                COL_CONSULTATION_FEES,
                COL_MEDICINE_CHARGES,
                COL_LAB_CHARGES,
                COL_TOTAL_BILL
        };

        try (Cursor cursor = db.query(
                TABLE_BILL_HISTORY,
                columns,
                null,
                null,
                null,
                null,
                COL_CREATED_AT + " DESC, " + COL_ID + " DESC"
        )) {
            int idIndex = cursor.getColumnIndexOrThrow(COL_ID);
            int billNoIndex = cursor.getColumnIndexOrThrow(COL_BILL_NUMBER);
            int createdAtIndex = cursor.getColumnIndexOrThrow(COL_CREATED_AT);
            int dateIndex = cursor.getColumnIndexOrThrow(COL_FORMATTED_DATE);
            int nameIndex = cursor.getColumnIndexOrThrow(COL_PATIENT_NAME);
            int ageIndex = cursor.getColumnIndexOrThrow(COL_PATIENT_AGE);
            int phoneIndex = cursor.getColumnIndexOrThrow(COL_PATIENT_PHONE);
            int deptIndex = cursor.getColumnIndexOrThrow(COL_PATIENT_DEPARTMENT);
            int consultIndex = cursor.getColumnIndexOrThrow(COL_CONSULTATION_FEES);
            int medIndex = cursor.getColumnIndexOrThrow(COL_MEDICINE_CHARGES);
            int labIndex = cursor.getColumnIndexOrThrow(COL_LAB_CHARGES);
            int totalIndex = cursor.getColumnIndexOrThrow(COL_TOTAL_BILL);

            while (cursor.moveToNext()) {
                bills.add(new BillRecord(
                        cursor.getLong(idIndex),
                        cursor.getString(billNoIndex),
                        cursor.getLong(createdAtIndex),
                        cursor.getString(dateIndex),
                        cursor.getString(nameIndex),
                        cursor.getString(ageIndex),
                        cursor.getString(phoneIndex),
                        cursor.getString(deptIndex),
                        cursor.getDouble(consultIndex),
                        cursor.getDouble(medIndex),
                        cursor.getDouble(labIndex),
                        cursor.getDouble(totalIndex)
                ));
            }
        }
        return bills;
    }
}
