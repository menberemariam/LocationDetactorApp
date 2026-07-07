package com.example.dailyroutelogger.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.dailyroutelogger.R;
import com.example.dailyroutelogger.data.DatabaseHelper;
import com.example.dailyroutelogger.data.Session;
import com.example.dailyroutelogger.util.GPXExporter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryFragment extends Fragment {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<Session> sessions;
    private ArrayAdapter<Session> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        listView = view.findViewById(R.id.lv_sessions);
        dbHelper = new DatabaseHelper(getContext());

        sessions = dbHelper.getAllSessions();
        adapter = new ArrayAdapter<Session>(getContext(), R.layout.item_session, R.id.tv_session_date, sessions) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_session, parent, false);
                }
                Session session = getItem(position);
                TextView tvDate = convertView.findViewById(R.id.tv_session_date);
                TextView tvDist = convertView.findViewById(R.id.tv_session_distance);
                TextView tvDur = convertView.findViewById(R.id.tv_session_duration);

                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US);
                tvDate.setText(sdf.format(new Date(session.getStartTime())));

                String unit = com.example.dailyroutelogger.util.PreferencesUtil.getDistanceUnit(getContext());
                double dist = unit.equals("mi") ? session.getTotalDistance() / 1609.344 : session.getTotalDistance() / 1000.0;
                tvDist.setText(String.format(Locale.US, "Dist: %.1f %s", dist, unit));

                long durMs = session.getEndTime() - session.getStartTime();
                long sec = durMs / 1000;
                long min = sec / 60;
                sec = sec % 60;
                long hr = min / 60;
                min = min % 60;
                String durStr;
                if (hr > 0) durStr = String.format(Locale.US, "%dh %02dm", hr, min);
                else durStr = String.format(Locale.US, "%d:%02d", min, sec);
                tvDur.setText("Duration: " + durStr);

                return convertView;
            }
        };
        listView.setAdapter(adapter);
        registerForContextMenu(listView);
        return view;
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lv_sessions) {
            menu.setHeaderTitle("Session Options");
            menu.add(0, 1, 0, "Export GPX");
            menu.add(0, 2, 0, "Delete");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Session selected = sessions.get(info.position);
        long sessionId = selected.getId();

        if (item.getItemId() == 1) { // Export
            try {
                File file = GPXExporter.exportSession(getContext(), sessionId);
                shareFile(file);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            return true;
        } else if (item.getItemId() == 2) { // Delete
            new AlertDialog.Builder(getContext())
                    .setTitle("Delete Session")
                    .setMessage("Delete this session? This cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteSession(sessionId);
                        sessions = dbHelper.getAllSessions();
                        adapter.clear();
                        adapter.addAll(sessions);
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void shareFile(File file) {
        Uri uri = FileProvider.getUriForFile(getContext(),
                getContext().getPackageName() + ".fileprovider", file);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/gpx+xml");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "Share GPX file"));
    }
}