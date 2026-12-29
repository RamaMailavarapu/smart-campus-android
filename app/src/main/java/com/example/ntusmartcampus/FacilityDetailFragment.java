package com.example.ntusmartcampus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

public class FacilityDetailFragment extends Fragment {

    public FacilityDetailFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_facility_detail, container, false);

        TextView tvTitle = view.findViewById(R.id.tvFacilityTitle);
        TextView tvContent = view.findViewById(R.id.tvFacilityContent);
        Button btnShowOnMap = view.findViewById(R.id.btnShowOnMap);

        String nameTemp = "Facility";
        if (getArguments() != null) {
            nameTemp = getArguments().getString("facility_name", "Facility");
        }
        final String facilityName = nameTemp;

        tvTitle.setText(facilityName);

        // Default coords + query
        double lat = 52.9550;
        double lon = -1.1506;
        String query = "Nottingham Trent University Clifton Campus";

        switch (facilityName) {

            case "Closest Printers":
                lat = 52.9555;
                lon = -1.1510;
                query = "Nottingham Trent University Clifton Library";
                tvContent.setText(
                        "Closest Printers\n\n" +
                                "• Library Printer\n" +
                                "  - B&W: 5p per page\n" +
                                "  - Colour: 20p per page\n\n" +
                                "• Pavilion Printer\n" +
                                "  - B&W: 5p per page\n" +
                                "  - Colour: 20p per page\n\n" +
                                "• Student Hub Printer\n" +
                                "  - B&W: 5p per page\n" +
                                "  - Colour: 20p per page\n\n" +
                                "Tip: Use B&W to save money."
                );
                break;

            case "Food Ordering":
                lat = 52.9542;
                lon = -1.1535;
                query = "NTU Clifton Shop SPAR";
                tvContent.setText(
                        "Food Ordering (Demo)\n\n" +
                                "Places available:\n" +
                                "• NTU Café – Sandwiches, Coffee\n" +
                                "• Food Court – Pizza, Wraps\n" +
                                "• SPAR – Snacks & Drinks\n\n" +
                                "Future upgrade:\n" +
                                "• Menu screen\n" +
                                "• Add to cart\n" +
                                "• Checkout"
                );
                break;

            case "Sports Facilities":
                lat = 52.9561;
                lon = -1.1498;
                query = "Nottingham Trent University Clifton Sports Centre";
                tvContent.setText(
                        "Sports Facilities Availability (Demo)\n\n" +
                                "• Gym: AVAILABLE\n" +
                                "• Sports Hall: BUSY\n" +
                                "• Courts: Limited slots today\n\n" +
                                "Future upgrade:\n" +
                                "• Booking timetable\n" +
                                "• Live occupancy"
                );
                break;

            case "Campus Activities":
                lat = 52.9558;
                lon = -1.1522;
                query = "Nottingham Trent University Clifton Campus";
                tvContent.setText(
                        "Campus Activities (Today)\n\n" +
                                "• 10:00 – Study Skills Workshop\n" +
                                "• 13:00 – Society Fair\n" +
                                "• 16:00 – Sports Tryouts\n\n" +
                                "Future upgrade:\n" +
                                "• Full events calendar\n" +
                                "• Event reminders"
                );
                break;

            default:
                tvContent.setText("No details available.");
                break;
        }

        double finalLat = lat;
        double finalLon = lon;
        final String finalQuery = query;

        btnShowOnMap.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putDouble("lat", finalLat);
            b.putDouble("lon", finalLon);
            b.putString("facility_name", facilityName);
            b.putString("facility_query", finalQuery);

            NavOptions navOptions = new NavOptions.Builder()
                    .setPopUpTo(R.id.facilityDetailFragment, true)
                    .build();

            NavController navController = NavHostFragment.findNavController(FacilityDetailFragment.this);
            navController.navigate(R.id.googleMapFragment, b, navOptions);
        });

        return view;
    }
}