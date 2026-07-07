package com.example.dailyroutelogger.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesUtil {
    private static final String PREF_NAME = "route_logger_prefs";
    public static final String KEY_INTERVAL = "recording_interval"; // seconds
    public static final String KEY_MAP_TYPE = "map_type"; // 1=normal, 2=satellite, 3=terrain
    public static final String KEY_DISTANCE_UNIT = "distance_unit"; // "km" or "mi"
    public static final String KEY_AUTO_SYNC = "auto_sync";

    public static int getInterval(Context context) {
        return getPrefs(context).getInt(KEY_INTERVAL, 5);
    }

    public static void setInterval(Context context, int seconds) {
        getPrefs(context).edit().putInt(KEY_INTERVAL, seconds).apply();
    }

    public static int getMapType(Context context) {
        return getPrefs(context).getInt(KEY_MAP_TYPE, 1);
    }

    public static void setMapType(Context context, int type) {
        getPrefs(context).edit().putInt(KEY_MAP_TYPE, type).apply();
    }

    public static String getDistanceUnit(Context context) {
        return getPrefs(context).getString(KEY_DISTANCE_UNIT, "km");
    }

    public static void setDistanceUnit(Context context, String unit) {
        getPrefs(context).edit().putString(KEY_DISTANCE_UNIT, unit).apply();
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}