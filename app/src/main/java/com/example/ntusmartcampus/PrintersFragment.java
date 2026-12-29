package com.example.ntusmartcampus;

import android.Manifest;
import android.location.Location;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;

public class PrintersFragment extends Fragment {

    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    private final ArrayList<PrinterItem> printerList = new ArrayList<>();
    private PrinterAdapter adapter;

    public PrintersFragment() {
        super(R.layout.fragment_printers);
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        RecyclerView recyclerView = view.findViewById(R.id.recyclerPrinters);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new PrinterAdapter(printerList, this::showOnMap);
        recyclerView.setAdapter(adapter);

        loadPrinters();
    }

    private void loadPrinters() {
        db.collection("printers")
                .get()
                .addOnSuccessListener(snapshot -> {
                    printerList.clear();

                    Log.d("PRINTERS", "Docs: " + snapshot.size());

                    for (QueryDocumentSnapshot doc : snapshot) {
                        PrinterItem item = doc.toObject(PrinterItem.class);
                        item.id = doc.getId();
                        printerList.add(item);

                        Log.d("PRINTERS", doc.getId() + " => " + doc.getData());
                    }

                    sortPrintersByDistance();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Failed to load printers: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void sortPrintersByDistance() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            adapter.notifyDataSetChanged();
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double userLat = location.getLatitude();
                        double userLon = location.getLongitude();

                        for (PrinterItem printer : printerList) {
                            if (printer.lat != 0 && printer.lon != 0) {
                                printer.distance = distanceInMeters(
                                        userLat, userLon,
                                        printer.lat, printer.lon
                                );
                            }
                        }

                        Collections.sort(printerList,
                                (a, b) -> Double.compare(a.distance, b.distance));
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("PRINTERS", "Failed to get location", e);
                    adapter.notifyDataSetChanged();
                });
    }

    private double distanceInMeters(double lat1, double lon1, double lat2, double lon2) {
        float[] result = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, result);
        return result[0];
    }

    private void showOnMap(PrinterItem item) {
        Bundle bundle = new Bundle();
        bundle.putDouble("lat", item.lat);
        bundle.putDouble("lon", item.lon);
        bundle.putString("facility_name", item.name);

        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.googleMapFragment, bundle);
    }
}