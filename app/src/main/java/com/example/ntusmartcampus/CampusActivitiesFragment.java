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

public class CampusActivitiesFragment extends Fragment {

    private FirebaseFirestore db;
    private final ArrayList<EventItem> eventList = new ArrayList<>();
    private EventAdapter adapter;

    public CampusActivitiesFragment() {
        super(R.layout.fragment_campus_activities);
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.recyclerEvents);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new EventAdapter(eventList, this::showOnMap);
        recyclerView.setAdapter(adapter);

        loadEvents();
    }

    private void loadEvents() {
        db.collection("events")
                .get()
                .addOnSuccessListener(snapshot -> {
                    eventList.clear();

                    Log.d("EVENTS", "Docs: " + snapshot.size());

                    for (QueryDocumentSnapshot doc : snapshot) {
                        EventItem item = doc.toObject(EventItem.class);
                        item.id = doc.getId();
                        eventList.add(item);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Failed to load events: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showOnMap(EventItem item) {
        Bundle bundle = new Bundle();
        bundle.putDouble("lat", item.lat);
        bundle.putDouble("lon", item.lon);
        bundle.putString("facility_name", item.title);

        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.googleMapFragment, bundle);
    }
}