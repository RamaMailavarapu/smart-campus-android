package com.example.ntusmartcampus;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FacilitiesFragment extends Fragment {

    public FacilitiesFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_facilities, container, false);

        RecyclerView recycler = view.findViewById(R.id.recyclerFacilities);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        ArrayList<FacilityItem> list = new ArrayList<>();
        list.add(new FacilityItem("Available Spaces", "Find and book available campus spaces"));
        list.add(new FacilityItem("Closest Printers", "Find printers + colour/B&W costs"));
        list.add(new FacilityItem("Food Ordering", "Order from NTU food places"));
        list.add(new FacilityItem("Sports Facilities", "Check gym / courts availability"));
        list.add(new FacilityItem("Campus Activities", "See events happening today"));

        FacilityAdapter adapter = new FacilityAdapter(list, item -> {
            androidx.navigation.NavController navController =
                    androidx.navigation.fragment.NavHostFragment
                            .findNavController(FacilitiesFragment.this);

            if ("Available Spaces".equals(item.title)) {
                navController.navigate(R.id.spaceBookingFragment);

            } else if ("Food Ordering".equals(item.title)) {
                navController.navigate(R.id.foodFragment);

            } else if ("Campus Activities".equals(item.title)) {
                navController.navigate(R.id.campusActivitiesFragment);

            } else if ("Sports Facilities".equals(item.title)) {
                navController.navigate(R.id.sportsFragment);

            } else if ("Closest Printers".equals(item.title)) {
                navController.navigate(R.id.printersFragment);

            } else {
                Bundle bundle = new Bundle();
                bundle.putString("facility_name", item.title);
                navController.navigate(R.id.facilityDetailFragment, bundle);
            }
        });

        recycler.setAdapter(adapter);

        return view;
    }
}