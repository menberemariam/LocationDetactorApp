package com.example.dailyroutelogger.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "route_logger.db";
    private static final int DATABASE_VERSION = 1;

    // Sessions table
    private static final String TABLE_SESSIONS = "sessions";
    private static final String COL_SESSION_ID = "id";
    private static final String COL_START_TIME = "start_time";
    private static final String COL_END_TIME = "end_time";
    private static final String COL_TOTAL_DISTANCE = "total_distance";
    private static final String COL_POINT_COUNT = "point_count";

    // Points table
    private static final String TABLE_POINTS = "points";
    private static final String COL_POINT_ID = "id";
    private static final String COL_SESSION_FK = "session_id";
    private static final String COL_LATITUDE = "latitude";
    private static final String COL_LONGITUDE = "longitude";
    private static final String COL_TIMESTAMP = "timestamp";
    private static final String COL_SPEED = "speed";
    private static final String COL_ACCURACY = "accuracy";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_START_TIME + " INTEGER, " +
                COL_END_TIME + " INTEGER, " +
                COL_TOTAL_DISTANCE + " REAL, " +
                COL_POINT_COUNT + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_POINTS + " (" +
                COL_POINT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SESSION_FK + " INTEGER, " +
                COL_LATITUDE + " REAL, " +
                COL_LONGITUDE + " REAL, " +
                COL_TIMESTAMP + " INTEGER, " +
                COL_SPEED + " REAL, " +
                COL_ACCURACY + " REAL, " +
                "FOREIGN KEY (" + COL_SESSION_FK + ") REFERENCES " + TABLE_SESSIONS + "(" + COL_SESSION_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POINTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        onCreate(db);
    }

    // Insert a new session and return its ID
    public long insertSession(long startTime, long endTime, double totalDistance, int pointCount) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_START_TIME, startTime);
        values.put(COL_END_TIME, endTime);
        values.put(COL_TOTAL_DISTANCE, totalDistance);
        values.put(COL_POINT_COUNT, pointCount);
        return db.insert(TABLE_SESSIONS, null, values);
    }

    // Insert a GPS point for a session
    public long insertPoint(long sessionId, double lat, double lng, long timestamp, float speed, float accuracy) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SESSION_FK, sessionId);
        values.put(COL_LATITUDE, lat);
        values.put(COL_LONGITUDE, lng);
        values.put(COL_TIMESTAMP, timestamp);
        values.put(COL_SPEED, speed);
        values.put(COL_ACCURACY, accuracy);
        return db.insert(TABLE_POINTS, null, values);
    }

    // Get all sessions ordered by start time descending
    public List<Session> getAllSessions() {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_SESSIONS, null, null, null, null, null, COL_START_TIME + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Session s = new Session();
                s.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_ID)));
                s.setStartTime(cursor.getLong(cursor.getColumnIndexOrThrow(COL_START_TIME)));
                s.setEndTime(cursor.getLong(cursor.getColumnIndexOrThrow(COL_END_TIME)));
                s.setTotalDistance(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_DISTANCE)));
                s.setPointCount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POINT_COUNT)));
                sessions.add(s);
            }
            cursor.close();
        }
        return sessions;
    }

    // Get all points for a session, ordered by timestamp
    public List<GpsPoint> getPointsForSession(long sessionId) {
        List<GpsPoint> points = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_POINTS, null, COL_SESSION_FK + " = ?",
                new String[]{String.valueOf(sessionId)}, null, null, COL_TIMESTAMP + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                GpsPoint p = new GpsPoint();
                p.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_POINT_ID)));
                p.setSessionId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_FK)));
                p.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)));
                p.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)));
                p.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP)));
                p.setSpeed(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_SPEED)));
                p.setAccuracy(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_ACCURACY)));
                points.add(p);
            }
            cursor.close();
        }
        return points;
    }

    // Delete a session and its points
    public void deleteSession(long sessionId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_POINTS, COL_SESSION_FK + " = ?", new String[]{String.valueOf(sessionId)});
        db.delete(TABLE_SESSIONS, COL_SESSION_ID + " = ?", new String[]{String.valueOf(sessionId)});
    }

    // Delete all sessions
    public void deleteAllSessions() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_POINTS, null, null);
        db.delete(TABLE_SESSIONS, null, null);
    }
}