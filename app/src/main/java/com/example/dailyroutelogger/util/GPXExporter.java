package com.example.dailyroutelogger.util;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import com.example.dailyroutelogger.R;
import com.example.dailyroutelogger.data.DatabaseHelper;
import com.example.dailyroutelogger.data.GpsPoint;
import com.example.dailyroutelogger.data.Session;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class GPXExporter {

    public static File exportSession(Context context, long sessionId) throws IOException {
        DatabaseHelper db = new DatabaseHelper(context);
        Session session = getSessionById(db, sessionId);
        List<GpsPoint> points = db.getPointsForSession(sessionId);

        if (session == null || points.isEmpty()) {
            throw new IOException("No data for session " + sessionId);
        }

        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "RouteLogger");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "route_" + sessionId + "_" + formatDate(session.getStartTime()) + ".gpx";
        File file = new File(dir, fileName);

        FileWriter writer = new FileWriter(file);
        writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        writer.write("<gpx version=\"1.1\" creator=\"DailyRouteLogger\">\n");
        writer.write("  <trk>\n    <trkseg>\n");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        for (GpsPoint p : points) {
            writer.write(String.format(Locale.US,
                    "      <trkpt lat=\"%.7f\" lon=\"%.7f\"><time>%s</time></trkpt>\n",
                    p.getLatitude(), p.getLongitude(),
                    sdf.format(new Date(p.getTimestamp()))));
        }

        writer.write("    </trkseg>\n  </trk>\n</gpx>");
        writer.close();

        // Show a notification that export is done
        new com.example.dailyroutelogger.service.NotificationHelper(context)
                .showAlert("Export Completed", "GPX file saved: " + fileName);

        return file;
    }

    private static Session getSessionById(DatabaseHelper db, long id) {
        List<Session> sessions = db.getAllSessions();
        for (Session s : sessions) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    private static String formatDate(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        return sdf.format(new Date(millis));
    }
}