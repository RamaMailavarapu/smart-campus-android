package com.example.ntusmartcampus;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class SpaceBookingFragment extends Fragment {

    private final ArrayList<SpaceItem> spaces = new ArrayList<>();
    private SpaceAdapter adapter;
    private FirebaseFirestore db;

    public SpaceBookingFragment() {
        super(R.layout.fragment_space_booking);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.recyclerSpaces);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new SpaceAdapter(spaces, this::showBookingDialog, this::showOnMap);
        recyclerView.setAdapter(adapter);

        loadSpaces();
    }

    private void loadSpaces() {
        db.collection("spaces")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    spaces.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        SpaceItem item = doc.toObject(SpaceItem.class);
                        item.id = doc.getId();
                        spaces.add(item);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load spaces: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showOnMap(SpaceItem item) {
        Bundle bundle = new Bundle();
        bundle.putDouble("lat", item.lat);
        bundle.putDouble("lon", item.lon);
        bundle.putString("facility_name", item.name);

        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.googleMapFragment, bundle);
    }

    private void showBookingDialog(SpaceItem item) {
        if (!item.available) {
            Toast.makeText(requireContext(), "This space is unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("bookings")
                .whereEqualTo("spaceId", item.id)
                .whereEqualTo("status", "Booked")
                .get()
                .addOnSuccessListener(snapshot -> {
                    ArrayList<String> next10Days = getNext10Days();
                    Set<String> bookedDates = new HashSet<>();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        String bookedDate = doc.getString("selectedDate");
                        if (bookedDate != null) {
                            bookedDates.add(bookedDate);
                        }
                    }

                    ArrayList<String> availableDates = new ArrayList<>();
                    for (String date : next10Days) {
                        if (!bookedDates.contains(date)) {
                            availableDates.add(date);
                        }
                    }

                    if (availableDates.isEmpty()) {
                        Toast.makeText(requireContext(),
                                "No available dates for the next 10 days",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    openBookingDialogWithDates(item, availableDates);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to check available dates",
                                Toast.LENGTH_SHORT).show());
    }

    private void openBookingDialogWithDates(SpaceItem item, ArrayList<String> availableDates) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_space_booking, null, false);

        TextView txtDialogSpaceName = dialogView.findViewById(R.id.txtDialogSpaceName);
        Spinner spinnerBookingDates = dialogView.findViewById(R.id.spinnerBookingDates);
        EditText etAttendeesCount = dialogView.findViewById(R.id.etAttendeesCount);
        EditText etBookingDescription = dialogView.findViewById(R.id.etBookingDescription);

        txtDialogSpaceName.setText("Book " + item.name);

        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                availableDates
        );
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBookingDates.setAdapter(dateAdapter);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Confirm Booking", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String selectedDate = spinnerBookingDates.getSelectedItem().toString();
            String attendeesText = etAttendeesCount.getText().toString().trim();
            String description = etBookingDescription.getText().toString().trim();

            if (attendeesText.isEmpty()) {
                etAttendeesCount.setError("Enter how many students will attend");
                etAttendeesCount.requestFocus();
                return;
            }

            int attendeesCount;
            try {
                attendeesCount = Integer.parseInt(attendeesText);
            } catch (Exception e) {
                etAttendeesCount.setError("Enter a valid number");
                etAttendeesCount.requestFocus();
                return;
            }

            if (attendeesCount <= 0) {
                etAttendeesCount.setError("Attendees must be at least 1");
                etAttendeesCount.requestFocus();
                return;
            }

            if (attendeesCount > item.capacity) {
                etAttendeesCount.setError("Cannot exceed room capacity (" + item.capacity + ")");
                etAttendeesCount.requestFocus();
                return;
            }

            if (description.isEmpty()) {
                etBookingDescription.setError("Enter booking description");
                etBookingDescription.requestFocus();
                return;
            }

            proceedWithBooking(item, selectedDate, attendeesCount, description);
            dialog.dismiss();
        }));

        dialog.show();
    }

    private ArrayList<String> getNext10Days() {
        ArrayList<String> dates = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        for (int i = 0; i < 10; i++) {
            dates.add(sdf.format(calendar.getTime()));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        return dates;
    }

    private void proceedWithBooking(SpaceItem item, String selectedDate, int attendeesCount, String description) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(requireContext(), "You must be logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(userDoc -> saveBooking(user, userDoc, item, selectedDate, attendeesCount, description))
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load user profile",
                                Toast.LENGTH_SHORT).show());
    }

    private void saveBooking(FirebaseUser user,
                             DocumentSnapshot userDoc,
                             SpaceItem item,
                             String selectedDate,
                             int attendeesCount,
                             String description) {

        String userEmail = user.getEmail() != null ? user.getEmail() : "";
        String userRole = "Student";

        if (userDoc.exists()) {
            String storedRole = userDoc.getString("role");
            if (storedRole != null && !storedRole.trim().isEmpty()) {
                userRole = storedRole;
            }
        }

        long bookingTime = System.currentTimeMillis();
        String bookingDate = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
                .format(new Date(bookingTime));

        Map<String, Object> booking = new HashMap<>();
        booking.put("userId", user.getUid());
        booking.put("userEmail", userEmail);
        booking.put("userRole", userRole);

        booking.put("spaceId", item.id);
        booking.put("spaceName", item.name);
        booking.put("location", item.location);
        booking.put("capacity", item.capacity);

        booking.put("selectedDate", selectedDate);
        booking.put("attendeesCount", attendeesCount);
        booking.put("description", description);

        booking.put("status", "Booked");
        booking.put("bookingTime", bookingTime);
        booking.put("bookingDate", bookingDate);

        db.collection("bookings")
                .add(booking)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(requireContext(),
                            "Booked " + item.name + " on " + selectedDate,
                            Toast.LENGTH_LONG).show();

                    NotificationHelper.showNotification(
                            requireContext(),
                            (int) System.currentTimeMillis(),
                            "Space Booking Confirmed",
                            item.name + " booked for " + selectedDate +
                                    ". Attendees: " + attendeesCount
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Booking failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}