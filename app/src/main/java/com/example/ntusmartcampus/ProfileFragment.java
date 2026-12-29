package com.example.ntusmartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;

public class ProfileFragment extends Fragment {

    private FirebaseFirestore db;
    private FirebaseUser user;

    private final ArrayList<BookingItem> bookingList = new ArrayList<>();
    private final ArrayList<OrderItem> orderList = new ArrayList<>();

    private BookingAdapter bookingAdapter;
    private OrderAdapter orderAdapter;

    private String currentUserRole = "Student";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView txtUserEmail = view.findViewById(R.id.txtUserEmail);
        TextView txtUserRole = view.findViewById(R.id.txtUserRole);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        TextView txtBookingsHeader = view.findViewById(R.id.txtBookingsHeader);
        TextView txtOrdersHeader = view.findViewById(R.id.txtOrdersHeader);

        LinearLayout layoutBookingsSection = view.findViewById(R.id.layoutBookingsSection);
        LinearLayout layoutOrdersSection = view.findViewById(R.id.layoutOrdersSection);

        TextView txtNoBookings = view.findViewById(R.id.txtNoBookings);
        TextView txtNoOrders = view.findViewById(R.id.txtNoOrders);

        RecyclerView recyclerBookings = view.findViewById(R.id.recyclerBookings);
        RecyclerView recyclerOrders = view.findViewById(R.id.recyclerOrders);

        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        if (user == null) {
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }

        txtUserEmail.setText("Email: " + (user.getEmail() != null ? user.getEmail() : "No email"));
        txtUserRole.setText("Role: Loading...");

        recyclerBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerOrders.setLayoutManager(new LinearLayoutManager(requireContext()));

        bookingAdapter = new BookingAdapter(bookingList, this::cancelBooking);
        orderAdapter = new OrderAdapter(orderList, this::cancelOrder);

        recyclerBookings.setAdapter(bookingAdapter);
        recyclerOrders.setAdapter(orderAdapter);

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    String role = "Student";
                    if (doc.exists()) {
                        String storedRole = doc.getString("role");
                        if (storedRole != null && !storedRole.trim().isEmpty()) {
                            role = storedRole;
                        }
                    }

                    currentUserRole = role;
                    txtUserRole.setText("Role: " + role);

                    if ("Staff".equalsIgnoreCase(role)) {
                        txtBookingsHeader.setText("All Bookings ▼");
                        txtOrdersHeader.setText("My Orders ▼");
                        txtOrdersHeader.setVisibility(View.VISIBLE);
                    } else {
                        txtBookingsHeader.setText("My Bookings ▼");
                        txtOrdersHeader.setText("My Orders ▼");
                        txtOrdersHeader.setVisibility(View.VISIBLE);
                    }

                    loadBookings(txtNoBookings);
                    loadOrders(txtNoOrders);
                })
                .addOnFailureListener(e -> {
                    txtUserRole.setText("Role: (failed to load)");
                    loadBookings(txtNoBookings);
                    loadOrders(txtNoOrders);
                });

        txtBookingsHeader.setOnClickListener(v -> {
            if (layoutBookingsSection.getVisibility() == View.GONE) {
                layoutBookingsSection.setVisibility(View.VISIBLE);
                txtBookingsHeader.setText(
                        "Staff".equalsIgnoreCase(currentUserRole) ? "All Bookings ▲" : "My Bookings ▲"
                );
            } else {
                layoutBookingsSection.setVisibility(View.GONE);
                txtBookingsHeader.setText(
                        "Staff".equalsIgnoreCase(currentUserRole) ? "All Bookings ▼" : "My Bookings ▼"
                );
            }
        });

        txtOrdersHeader.setOnClickListener(v -> {
            if (layoutOrdersSection.getVisibility() == View.GONE) {
                layoutOrdersSection.setVisibility(View.VISIBLE);
                txtOrdersHeader.setText("My Orders ▲");
            } else {
                layoutOrdersSection.setVisibility(View.GONE);
                txtOrdersHeader.setText("My Orders ▼");
            }
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadBookings(TextView txtNoBookings) {
        if ("Staff".equalsIgnoreCase(currentUserRole)) {
            db.collection("bookings")
                    .get()
                    .addOnSuccessListener(q -> {
                        bookingList.clear();

                        for (QueryDocumentSnapshot doc : q) {
                            BookingItem b = doc.toObject(BookingItem.class);
                            b.id = doc.getId();
                            bookingList.add(b);
                        }

                        Collections.sort(bookingList, (a, b) -> Long.compare(b.bookingTime, a.bookingTime));

                        bookingAdapter.notifyDataSetChanged();
                        txtNoBookings.setVisibility(bookingList.isEmpty() ? View.VISIBLE : View.GONE);
                    });
        } else {
            db.collection("bookings")
                    .whereEqualTo("userId", user.getUid())
                    .get()
                    .addOnSuccessListener(q -> {
                        bookingList.clear();

                        for (QueryDocumentSnapshot doc : q) {
                            BookingItem b = doc.toObject(BookingItem.class);
                            b.id = doc.getId();
                            bookingList.add(b);
                        }

                        Collections.sort(bookingList, (a, b) -> Long.compare(b.bookingTime, a.bookingTime));

                        bookingAdapter.notifyDataSetChanged();
                        txtNoBookings.setVisibility(bookingList.isEmpty() ? View.VISIBLE : View.GONE);
                    });
        }
    }

    private void loadOrders(TextView txtNoOrders) {
        db.collection("orders")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(q -> {
                    orderList.clear();

                    for (QueryDocumentSnapshot doc : q) {
                        OrderItem order = doc.toObject(OrderItem.class);
                        order.id = doc.getId();
                        orderList.add(order);
                    }

                    Collections.sort(orderList, (a, b) -> Long.compare(b.orderTime, a.orderTime));

                    orderAdapter.notifyDataSetChanged();
                    txtNoOrders.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load orders",
                                Toast.LENGTH_SHORT).show());
    }

    private void cancelBooking(BookingItem item) {
        if (item.id == null) return;

        if (!"Staff".equalsIgnoreCase(currentUserRole)
                && item.userId != null
                && !item.userId.equals(user.getUid())) {
            Toast.makeText(requireContext(), "You cannot cancel this booking", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("bookings")
                .document(item.id)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(),
                            "Booking cancelled",
                            Toast.LENGTH_SHORT).show();

                    TextView txtNoBookings = requireView().findViewById(R.id.txtNoBookings);
                    loadBookings(txtNoBookings);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to cancel booking",
                                Toast.LENGTH_SHORT).show());
    }

    private void cancelOrder(OrderItem item) {
        if (item.id == null) return;

        if (item.userId != null && !item.userId.equals(user.getUid())) {
            Toast.makeText(requireContext(), "You cannot cancel this order", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("orders")
                .document(item.id)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(),
                            "Order cancelled",
                            Toast.LENGTH_SHORT).show();

                    TextView txtNoOrders = requireView().findViewById(R.id.txtNoOrders);
                    loadOrders(txtNoOrders);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to cancel order",
                                Toast.LENGTH_SHORT).show());
    }
}