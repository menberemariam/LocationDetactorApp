package com.example.dailyroutelogger.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.dailyroutelogger.R;
import com.example.dailyroutelogger.util.PreferencesUtil;
import com.google.android.gms.maps.GoogleMap;

public class SettingsFragment extends Fragment {

    private TextView tvInterval;
    private RadioGroup rgMapType, rgUnit;
    private Button btnSyncNow;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvInterval = view.findViewById(R.id.tv_interval);
        Button btnChangeInterval = view.findViewById(R.id.btn_change_interval);
        rgMapType = view.findViewById(R.id.rg_map_type);
        rgUnit = view.findViewById(R.id.rg_unit);
        btnSyncNow = view.findViewById(R.id.btn_sync_now);

        // Load current preferences
        int interval = PreferencesUtil.getInterval(requireContext());
        tvInterval.setText(interval + " seconds");
        int mapType = PreferencesUtil.getMapType(requireContext());
        ((RadioButton) view.findViewById(mapType == 2 ? R.id.rb_satellite : mapType == 3 ? R.id.rb_terrain : R.id.rb_normal)).setChecked(true);
        String unit = PreferencesUtil.getDistanceUnit(requireContext());
        ((RadioButton) view.findViewById(unit.equals("mi") ? R.id.rb_miles : R.id.rb_km)).setChecked(true);

        btnChangeInterval.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Recording interval (seconds)");
            final EditText input = new EditText(getContext());
            input.setText(String.valueOf(interval));
            builder.setView(input);
            builder.setPositiveButton("OK", (dialog, which) -> {
                try {
                    int newInterval = Integer.parseInt(input.getText().toString());
                    if (newInterval < 1 || newInterval > 300) {
                        Toast.makeText(getContext(), "Interval must be 1-300 seconds", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PreferencesUtil.setInterval(requireContext(), newInterval);
                    tvInterval.setText(newInterval + " seconds");
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Invalid number", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        });

        rgMapType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_normal) PreferencesUtil.setMapType(requireContext(), 1);
            else if (checkedId == R.id.rb_satellite) PreferencesUtil.setMapType(requireContext(), 2);
            else if (checkedId == R.id.rb_terrain) PreferencesUtil.setMapType(requireContext(), 3);
        });

        rgUnit.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_km) PreferencesUtil.setDistanceUnit(requireContext(), "km");
            else PreferencesUtil.setDistanceUnit(requireContext(), "mi");
        });

        btnSyncNow.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Sync feature not implemented (design only)", Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}