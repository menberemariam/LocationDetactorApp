package com.example.dailyroutelogger.worker;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.File;

public class SyncWorker extends Worker {
    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // 1. Sync unsynced sessions to remote server (if implemented)
        // 2. Clean old GPX files older than 30 days
        cleanOldGpxFiles();
        return Result.success();
    }

    private void cleanOldGpxFiles() {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "RouteLogger");
        if (!dir.exists()) return;
        long thirtyDaysMs = 30L * 24 * 60 * 60 * 1000;
        long now = System.currentTimeMillis();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".gpx") && (now - file.lastModified() > thirtyDaysMs)) {
                    file.delete();
                }
            }
        }
        Log.d("SyncWorker", "GPX cleanup done");
    }
}