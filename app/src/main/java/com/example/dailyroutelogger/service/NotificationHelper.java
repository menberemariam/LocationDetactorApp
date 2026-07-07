package com.example.dailyroutelogger.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import com.example.dailyroutelogger.R;
import com.example.dailyroutelogger.ui.MainActivity;

public class NotificationHelper {
    public static final String CHANNEL_RECORDING = "recording_channel";
    public static final String CHANNEL_ALERTS = "alerts_channel";
    private static final int FOREGROUND_ID = 101;
    private static final int ALERT_ID = 102;

    private Context context;
    private NotificationManager manager;

    public NotificationHelper(Context context) {
        this.context = context;
        manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createChannels();
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel recording = new NotificationChannel(
                    CHANNEL_RECORDING,
                    context.getString(R.string.channel_recording),
                    NotificationManager.IMPORTANCE_LOW
            );
            manager.createNotificationChannel(recording);

            NotificationChannel alerts = new NotificationChannel(
                    CHANNEL_ALERTS,
                    context.getString(R.string.channel_alerts),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(alerts);
        }
    }

    // Foreground notification for recording service
    public Notification buildForegroundNotification(String distance, String duration) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Stop action (will be handled in service)
        Intent stopIntent = new Intent(context, LocationService.class);
        stopIntent.setAction(LocationService.ACTION_STOP);
        PendingIntent stopPendingIntent = PendingIntent.getService(
                context, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(context, CHANNEL_RECORDING)
                .setContentTitle(context.getString(R.string.notification_recording_title))
                .setContentText(String.format("%s | %s", distance, duration))
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .addAction(android.R.drawable.ic_media_pause, "Stop", stopPendingIntent)
                .build();
    }

    // Update the ongoing notification
    public void updateForegroundNotification(String distance, String duration) {
        Notification notification = buildForegroundNotification(distance, duration);
        manager.notify(FOREGROUND_ID, notification);
    }

    // Show an alert (GPS lost, export completed, etc.)
    public void showAlert(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ALERTS)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setAutoCancel(true);
        manager.notify(ALERT_ID, builder.build());
    }

    // Simple recording started notification
    public void showRecordingStarted() {
        showAlert("Recording started", "Route recording is now active.");
    }

    // Recording stopped summary
    public void showRecordingStopped(String distance, String duration) {
        showAlert("Recording stopped", String.format("Distance: %s | Duration: %s", distance, duration));
    }

    public void showGpsLost() {
        showAlert("GPS Signal Lost", "Recording will resume when GPS returns.");
    }
}