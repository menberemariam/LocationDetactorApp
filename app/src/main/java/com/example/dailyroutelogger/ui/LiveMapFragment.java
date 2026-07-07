package com.example.dailyroutelogger.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.example.dailyroutelogger.R;
import com.example.dailyroutelogger.service.LocationService;
import com.example.dailyroutelogger.util.PreferencesUtil;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LiveMapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private LocationService locationService;
    private Button btnStartStop;
    private TextView tvDistance, tvDuration;
    private PolylineOptions polylineOptions;
    private List<LatLng> pathPoints = new ArrayList<>();
    private boolean isRecording = false;
    private long elapsedRealtimeBase = 0;
    private boolean boundToService = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_live_map, container, false);

        btnStartStop = view.findViewById(R.id.btn_start_stop);
        tvDistance = view.findViewById(R.id.tv_distance);
        tvDuration = view.findViewById(R.id.tv_duration);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnStartStop.setOnClickListener(v -> {
            if (!isRecording) {
                startRecording();
            } else {
                stopRecording();
            }
        });

        return view;
    }

    public void setLocationService(LocationService service) {
        this.locationService = service;
        boundToService = true;
        if (locationService != null && locationService.isRecording()) {
            // Service already recording, sync UI
            isRecording = true;
            btnStartStop.setText(R.string.stop_recording);
            updateUIfromService();
            locationService.setOnLocationUpdateListener((location, distance, durationMs) -> {
                updateUI(distance, durationMs);
                addPolylinePoint(location);
            });
        }
    }

    private void startRecording() {
        if (!boundToService || locationService == null) {
            Toast.makeText(getContext(), "Service not available", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(getContext(), "Location permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }
        pathPoints.clear();
        polylineOptions = new PolylineOptions().width(10).color(Color.BLUE);

        // Start service
        Intent intent = new Intent(getActivity(), LocationService.class);
        intent.setAction(LocationService.ACTION_START);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            requireActivity().startForegroundService(intent);
        } else {
            requireActivity().startService(intent);
        }

        isRecording = true;
        btnStartStop.setText(R.string.stop_recording);
        locationService.setOnLocationUpdateListener((location, distance, durationMs) -> {
            updateUI(distance, durationMs);
            addPolylinePoint(location);
        });
    }

    private void stopRecording() {
        Intent intent = new Intent(getActivity(), LocationService.class);
        intent.setAction(LocationService.ACTION_STOP);
        requireActivity().startService(intent);
        isRecording = false;
        btnStartStop.setText(R.string.start_recording);
    }

    private void updateUI(double distance, long durationMs) {
        String unit = PreferencesUtil.getDistanceUnit(requireContext());
        double displayDist = unit.equals("mi") ? distance / 1609.344 : distance / 1000.0;
        String unitStr = unit.equals("mi") ? "mi" : "km";
        tvDistance.setText(String.format(Locale.US, "Distance: %.1f %s", displayDist, unitStr));
        tvDuration.setText(String.format(Locale.US, "Duration: %s", formatDuration(durationMs)));
    }

    private void addPolylinePoint(Location location) {
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        pathPoints.add(latLng);
        if (googleMap != null && polylineOptions != null) {
            polylineOptions.add(latLng);
            googleMap.clear(); // To redraw polyline, clear and re-add
            googleMap.addPolyline(polylineOptions);
        }
    }

    private void updateUIfromService() {
        if (locationService != null && isRecording) {
            long durationMs = System.currentTimeMillis() - locationService.getRecordingStartTime();
            updateUI(locationService.getTotalDistance(), durationMs);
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

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
        }
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        // Set map type from preferences
        int mapType = PreferencesUtil.getMapType(requireContext());
        switch (mapType) {
            case 2: googleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE); break;
            case 3: googleMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN); break;
            default: googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        }

        // If already recording and there are points, draw them
        if (locationService != null && locationService.isRecording()) {
            // Points already stored, but we can load from DB if needed.
        }
    }
}