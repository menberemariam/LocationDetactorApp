package com.example.dailyroutelogger.service;

import android.app.Notification;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.dailyroutelogger.data.DatabaseHelper;
import com.example.dailyroutelogger.util.PreferencesUtil;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import java.util.Locale;

public class LocationService extends Service {
    public static final String ACTION_START = "start_recording";
    public static final String ACTION_STOP = "stop_recording";
    private static final String TAG = "LocationService";

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private DatabaseHelper dbHelper;
    private NotificationHelper notificationHelper;
    private long sessionId = -1;
    private double totalDistance = 0;
    private Location lastLocation = null;
    private long recordingStartTime;
    private int pointCount = 0;
    private boolean isRecording = false;
    private int intervalSec = 5;

    private LocationServiceBinder binder = new LocationServiceBinder();
    private OnLocationUpdateListener listener;

    public interface OnLocationUpdateListener {
        void onLocationUpdate(Location location, double distance, long durationMs);
    }

    public class LocationServiceBinder extends Binder {
        public LocationService getService() {
            return LocationService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        dbHelper = new DatabaseHelper(this);
        notificationHelper = new NotificationHelper(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopRecording();
            return START_NOT_STICKY;
        }

        if (intent != null && ACTION_START.equals(intent.getAction())) {
            intervalSec = PreferencesUtil.getInterval(this);
            startRecording();
        }
        return START_STICKY;
    }

    private void startRecording() {
        if (isRecording) return;

        recordingStartTime = System.currentTimeMillis();
        sessionId = dbHelper.insertSession(recordingStartTime, recordingStartTime, 0, 0);
        totalDistance = 0;
        lastLocation = null;
        pointCount = 0;
        isRecording = true;

        Notification notification = notificationHelper.buildForegroundNotification("0.0 km", "0:00");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(101, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        } else {
            startForeground(101, notification);
        }

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(intervalSec * 1000L);
        locationRequest.setFastestInterval(intervalSec * 500L);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    onNewLocation(location);
                }
            }
        };

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        } catch (SecurityException e) {
            Log.e(TAG, "Location permission missing", e);
            stopSelf();
        }

        notificationHelper.showRecordingStarted();
    }

    private void onNewLocation(Location location) {
        if (!isRecording) return;

        if (lastLocation != null) {
            float[] results = new float[1];
            Location.distanceBetween(
                    lastLocation.getLatitude(), lastLocation.getLongitude(),
                    location.getLatitude(), location.getLongitude(),
                    results);
            totalDistance += results[0];
        }
        lastLocation = location;
        pointCount++;

        dbHelper.insertPoint(sessionId, location.getLatitude(), location.getLongitude(),
                location.getTime(), location.getSpeed(), location.getAccuracy());

        updateSessionStats();

        long durationMs = System.currentTimeMillis() - recordingStartTime;
        String distStr = formatDistance(totalDistance);
        String durStr = formatDuration(durationMs);
        notificationHelper.updateForegroundNotification(distStr, durStr);

        if (listener != null) {
            listener.onLocationUpdate(location, totalDistance, durationMs);
        }
    }

    private void updateSessionStats() {
        android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("end_time", System.currentTimeMillis());
        values.put("total_distance", totalDistance);
        values.put("point_count", pointCount);
        db.update("sessions", values, "id = ?", new String[]{String.valueOf(sessionId)});
    }

    private void stopRecording() {
        if (!isRecording) return;
        isRecording = false;

        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        long durationMs = System.currentTimeMillis() - recordingStartTime;
        String distStr = formatDistance(totalDistance);
        String durStr = formatDuration(durationMs);
        notificationHelper.showRecordingStopped(distStr, durStr);

        stopForeground(true);
        stopSelf();
    }

    private String formatDistance(double meters) {
        String unit = PreferencesUtil.getDistanceUnit(this);
        if (unit.equals("mi")) {
            double miles = meters / 1609.344;
            return String.format(Locale.US, "%.2f mi", miles);
        } else {
            double km = meters / 1000.0;
            return String.format(Locale.US, "%.1f km", km);
        }
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        else return String.format(Locale.US, "%d:%02d", m, s);
    }

    public boolean isRecording() { return isRecording; }
    public long getSessionId() { return sessionId; }
    public double getTotalDistance() { return totalDistance; }
    public long getRecordingStartTime() { return recordingStartTime; }

    public void setOnLocationUpdateListener(OnLocationUpdateListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }
}