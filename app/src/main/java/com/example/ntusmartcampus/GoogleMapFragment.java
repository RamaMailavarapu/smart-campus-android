package com.example.ntusmartcampus;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class GoogleMapFragment extends Fragment implements OnMapReadyCallback {

    private static final String TAG = "GoogleMapFragment";
    private static final int DEFAULT_ZOOM = 17;

    private GoogleMap mMap;
    private FusedLocationProviderClient client;

    private Marker userMarker;
    private Marker facilityMarker;

    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    private double currentDestLat = 52.9548;
    private double currentDestLon = -1.1581;
    private String currentDestName = "NTU Clifton";
    private String currentDestQuery = "Nottingham Trent University Clifton Campus";

    private boolean openedFromFacility = false;

    public GoogleMapFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        locationPermissionLauncher =
                registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                    boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                            || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                    if (granted) {
                        getUserLocationFresh(false);
                    } else {
                        Toast.makeText(requireContext(),
                                "Please allow location permission to use My Location.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_google_map, container, false);

        client = LocationServices.getFusedLocationProviderClient(requireActivity());

        readDestinationFromArgs();

        Button btnDirections = view.findViewById(R.id.btnDirections);
        btnDirections.setOnClickListener(v -> openDirectionsToQuery(currentDestQuery));

        ImageButton btnMyLocation = view.findViewById(R.id.btnMyLocation);
        btnMyLocation.setOnClickListener(v -> forceRecenterToUser());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    private void readDestinationFromArgs() {
        Bundle args = getArguments();
        if (args == null) return;

        if (args.containsKey("lat") && args.containsKey("lon")) {
            currentDestLat = args.getDouble("lat", currentDestLat);
            currentDestLon = args.getDouble("lon", currentDestLon);
            openedFromFacility = true;
        }

        if (args.containsKey("facility_name")) {
            currentDestName = args.getString("facility_name", currentDestName);
        }

        if (args.containsKey("facility_query")) {
            currentDestQuery = args.getString("facility_query", currentDestQuery);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        if (openedFromFacility) {
            showFacilityDestinationOnMap();
            getUserLocationFresh(false); // blue dot only, no camera jump
        } else {
            getUserLocationFresh(true);  // normal map open = go to user
        }
    }

    private void showFacilityDestinationOnMap() {
        if (mMap == null) return;

        LatLng dest = new LatLng(currentDestLat, currentDestLon);

        if (facilityMarker != null) facilityMarker.remove();
        facilityMarker = mMap.addMarker(new MarkerOptions()
                .position(dest)
                .title(currentDestName));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(dest, 16f));

        Toast.makeText(requireContext(), "Showing: " + currentDestName, Toast.LENGTH_SHORT).show();
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocationLayer() {
        mMap.setMyLocationEnabled(true);
    }

    private void getUserLocationFresh(boolean moveCameraToUser) {
        if (mMap == null) return;

        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }

        try {
            enableMyLocationLayer();
        } catch (SecurityException e) {
            Log.e(TAG, "SecurityException enabling MyLocation layer", e);
            return;
        }

        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (!isAdded() || mMap == null) return;

                    if (location != null) {
                        showUserOnMap(location.getLatitude(), location.getLongitude(), moveCameraToUser);
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "getCurrentLocation failed", e));
    }

    private void forceRecenterToUser() {
        getUserLocationFresh(true);
    }

    private void showUserOnMap(double lat, double lon, boolean moveCamera) {
        if (mMap == null) return;

        LatLng userLocation = new LatLng(lat, lon);

        if (userMarker != null) userMarker.remove();
        userMarker = mMap.addMarker(new MarkerOptions()
                .position(userLocation)
                .title("You are here"));

        if (moveCamera) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, DEFAULT_ZOOM));
        }
    }

    private void openDirectionsToQuery(String query) {
        Uri uri = Uri.parse("google.navigation:q=" + Uri.encode(query));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Uri webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(query));
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mMap != null && hasLocationPermission()) {
            getUserLocationFresh(false);
        }
    }
}