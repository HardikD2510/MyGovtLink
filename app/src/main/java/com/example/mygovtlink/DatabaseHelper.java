package com.example.mygovtlink;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ComplaintsDB";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_COMPLAINTS = "complaints";
    public static final String COLUMN_ID = "complaintId";
    public static final String COLUMN_USER_NAME = "userName";
    public static final String COLUMN_DEPARTMENT = "department";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_IMAGE_URL = "imageUrl";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_TIMESTAMP = "timestamp";
    public static final String COLUMN_ESCALATION_LEVEL = "escalation_level";
    public static final String COLUMN_LAST_UPDATED = "last_updated";

    public static final String TABLE_ALERTS = "alerts";
    public static final String COLUMN_ALERT_ID = "alertId";
    public static final String COLUMN_ALERT_TITLE = "title";
    public static final String COLUMN_ALERT_MESSAGE = "message";
    public static final String COLUMN_ALERT_TYPE = "type";
    public static final String COLUMN_ALERT_TIME = "time";

    private static final String TABLE_COMPLAINTS_CREATE =
            "CREATE TABLE " + TABLE_COMPLAINTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USER_NAME + " TEXT, " +
                    COLUMN_DEPARTMENT + " TEXT, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_LOCATION + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_IMAGE_URL + " TEXT, " +
                    COLUMN_PRIORITY + " TEXT, " +
                    COLUMN_TIMESTAMP + " INTEGER, " +
                    COLUMN_ESCALATION_LEVEL + " INTEGER DEFAULT 0, " +
                    COLUMN_LAST_UPDATED + " INTEGER" +
                    ");";

    private static final String TABLE_ALERTS_CREATE =
            "CREATE TABLE " + TABLE_ALERTS + " (" +
                    COLUMN_ALERT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ALERT_TITLE + " TEXT, " +
                    COLUMN_ALERT_MESSAGE + " TEXT, " +
                    COLUMN_ALERT_TYPE + " TEXT, " +
                    COLUMN_ALERT_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_COMPLAINTS_CREATE);
        db.execSQL(TABLE_ALERTS_CREATE);
        insertSampleAlerts(db);
        insertSampleComplaintsForPublicProblem(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_COMPLAINTS + " ADD COLUMN " + COLUMN_PRIORITY + " TEXT DEFAULT 'NORMAL'");
        }
        if (oldVersion < 3) {
            db.execSQL(TABLE_ALERTS_CREATE);
            insertSampleAlerts(db);
        }
        if (oldVersion < 4) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
            db.execSQL(TABLE_COMPLAINTS_CREATE);
        }
    }

    private void insertSampleAlerts(SQLiteDatabase db) {
        insertAlert(db, "Water Leakage", "Water leakage detected near your area. Maintenance in progress.", "Warning");
        insertAlert(db, "Power Cut", "Scheduled power cut tomorrow from 10 AM to 2 PM for maintenance.", "Maintenance");
        insertAlert(db, "Road Construction", "Road construction nearby. Expect delays in commute.", "Notice");
    }

    private void insertSampleComplaintsForPublicProblem(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < 6; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_NAME, "User_" + i);
            values.put(COLUMN_DEPARTMENT, "Electricity");
            values.put(COLUMN_DESCRIPTION, "Complete power outage in the sector");
            values.put(COLUMN_LOCATION, "Sector 12");
            values.put(COLUMN_STATUS, "Submitted");
            values.put(COLUMN_PRIORITY, "NORMAL");
            values.put(COLUMN_TIMESTAMP, now);
            values.put(COLUMN_ESCALATION_LEVEL, 0);
            values.put(COLUMN_LAST_UPDATED, now);
            db.insert(TABLE_COMPLAINTS, null, values);
        }
    }

    private void insertAlert(SQLiteDatabase db, String title, String message, String type) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ALERT_TITLE, title);
        values.put(COLUMN_ALERT_MESSAGE, message);
        values.put(COLUMN_ALERT_TYPE, type);
        db.insert(TABLE_ALERTS, null, values);
    }

    public long insertComplaint(String userName, String department, String description, String location, String status, String imageUrl, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        long now = System.currentTimeMillis();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, userName);
        values.put(COLUMN_DEPARTMENT, department);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_IMAGE_URL, imageUrl);
        values.put(COLUMN_PRIORITY, priority);
        values.put(COLUMN_TIMESTAMP, now);
        values.put(COLUMN_ESCALATION_LEVEL, 0);
        values.put(COLUMN_LAST_UPDATED, now);

        long id = db.insert(TABLE_COMPLAINTS, null, values);
        db.close();
        return id;
    }

    public void updateComplaintEscalation(int id, String status, int level, long lastUpdated) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_ESCALATION_LEVEL, level);
        values.put(COLUMN_LAST_UPDATED, lastUpdated);
        db.update(TABLE_COMPLAINTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateEscalation(int id, int level, String status, long updatedTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ESCALATION_LEVEL, level);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_LAST_UPDATED, updatedTime);
        db.update(TABLE_COMPLAINTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void markResolved(int complaintId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, "Resolved");
        values.put(COLUMN_LAST_UPDATED, System.currentTimeMillis());
        db.update(TABLE_COMPLAINTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(complaintId)});
        db.close();
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_COMPLAINTS + " ORDER BY " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Complaint complaint = new Complaint();
                complaint.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))));
                complaint.setUserName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)));
                complaint.setDepartment(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT)));
                complaint.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                complaint.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
                complaint.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                complaint.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL)));
                complaint.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
                complaint.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
                complaint.setEscalationLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ESCALATION_LEVEL)));
                complaint.setLastUpdated(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_LAST_UPDATED)));
                complaints.add(complaint);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return complaints;
    }

    public List<Complaint> getAllPendingComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_COMPLAINTS + " WHERE " + COLUMN_STATUS + " != 'Resolved'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Complaint complaint = new Complaint();
                complaint.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))));
                complaint.setUserName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)));
                complaint.setDepartment(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT)));
                complaint.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                complaint.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
                complaint.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                complaint.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL)));
                complaint.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
                complaint.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
                complaint.setEscalationLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ESCALATION_LEVEL)));
                complaint.setLastUpdated(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_LAST_UPDATED)));
                complaints.add(complaint);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return complaints;
    }

    public List<Alert> getAllAlerts() {
        List<Alert> alerts = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ALERTS + " ORDER BY " + COLUMN_ALERT_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Alert alert = new Alert();
                alert.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ALERT_ID)));
                alert.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALERT_TITLE)));
                alert.setMessage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALERT_MESSAGE)));
                alert.setType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALERT_TYPE)));
                alert.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALERT_TIME)));
                alerts.add(alert);
            } while (cursor.moveToNext());
        }
        cursor.close();

        String publicQuery = "SELECT " + COLUMN_DEPARTMENT + ", " + COLUMN_LOCATION + ", " + COLUMN_DESCRIPTION + ", COUNT(*) as reportCount " +
                "FROM " + TABLE_COMPLAINTS + " " +
                "GROUP BY " + COLUMN_DEPARTMENT + ", " + COLUMN_LOCATION + " " +
                "HAVING reportCount >= 5";
        
        Cursor publicCursor = db.rawQuery(publicQuery, null);
        if (publicCursor.moveToFirst()) {
            do {
                String dept = publicCursor.getString(0);
                String loc = publicCursor.getString(1);
                String desc = publicCursor.getString(2);
                int count = publicCursor.getInt(3);

                Alert publicAlert = new Alert();
                publicAlert.setTitle("🚨 Public Problem: " + dept);
                publicAlert.setMessage("Area: " + loc + "\nProblem: " + desc + "\nReported by: " + count + " citizens");
                publicAlert.setType("Public");
                publicAlert.setTime("Critical Priority");
                alerts.add(0, publicAlert);
            } while (publicCursor.moveToNext());
        }
        publicCursor.close();

        db.close();
        return alerts;
    }
}
