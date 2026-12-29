package com.example.ntusmartcampus;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class SportsFragment extends Fragment {

    private FirebaseFirestore db;
    private final ArrayList<SportItem> sportList = new ArrayList<>();
    private SportAdapter adapter;

    public SportsFragment() {
        super(R.layout.fragment_sports);
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.recyclerSports);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new SportAdapter(sportList, this::showOnMap);
        recyclerView.setAdapter(adapter);

        loadSports();
    }

    private void loadSports() {
        db.collection("sports")
                .get()
                .addOnSuccessListener(snapshot -> {
                    sportList.clear();

                    Log.d("SPORTS", "Docs: " + snapshot.size());

                    for (QueryDocumentSnapshot doc : snapshot) {
                        SportItem item = doc.toObject(SportItem.class);
                        item.id = doc.getId();
                        sportList.add(item);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Failed to load sports: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showOnMap(SportItem item) {
        Bundle bundle = new Bundle();
        bundle.putDouble("lat", item.lat);
        bundle.putDouble("lon", item.lon);
        bundle.putString("facility_name", item.name);

        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.googleMapFragment, bundle);
    }
}