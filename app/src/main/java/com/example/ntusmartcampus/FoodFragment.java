package com.example.ntusmartcampus;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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
import java.util.Locale;
import java.util.Map;

public class FoodFragment extends Fragment {

    private FirebaseFirestore db;
    private final ArrayList<FoodItem> menuList = new ArrayList<>();
    private FoodAdapter adapter;

    private TextView txtCartSummary;
    private Button btnCheckout;

    private ArrayList<Map<String, Object>> pendingItems = new ArrayList<>();
    private int pendingTotalItems = 0;
    private double pendingTotalPrice = 0.0;

    private ActivityResultLauncher<Intent> paymentLauncher;

    public FoodFragment() {
        super(R.layout.fragment_food);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        paymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();

                        String paymentId = data.getStringExtra("payment_id");
                        String paymentStatus = data.getStringExtra("payment_status");
                        String paymentMethod = data.getStringExtra("payment_method");
                        long paymentTime = data.getLongExtra("payment_time", 0L);
                        String paymentLast4 = data.getStringExtra("payment_last4");

                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                        if (user == null) {
                            Toast.makeText(getContext(),
                                    "You must be logged in",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        db.collection("users")
                                .document(user.getUid())
                                .get()
                                .addOnSuccessListener(userDoc ->
                                        saveOrder(
                                                user,
                                                userDoc,
                                                pendingItems,
                                                pendingTotalItems,
                                                pendingTotalPrice,
                                                paymentId,
                                                paymentStatus,
                                                paymentMethod,
                                                paymentTime,
                                                paymentLast4
                                        ))
                                .addOnFailureListener(e ->
                                        Toast.makeText(getContext(),
                                                "Failed to load user profile",
                                                Toast.LENGTH_SHORT).show());
                    }
                }
        );
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        txtCartSummary = view.findViewById(R.id.txtCartSummary);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        RecyclerView rv = view.findViewById(R.id.recyclerFood);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new FoodAdapter(
                menuList,
                item -> {
                    Toast.makeText(getContext(),
                            "Added to cart: " + item.name,
                            Toast.LENGTH_SHORT).show();
                    updateCartSummary();
                },
                this::updateCartSummary
        );

        rv.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> checkoutCart());

        loadFood();
        updateCartSummary();
    }

    private void loadFood() {
        db.collection("menu")
                .get()
                .addOnSuccessListener(snapshot -> {
                    menuList.clear();

                    Log.d("FOOD", "Docs: " + snapshot.size());

                    for (QueryDocumentSnapshot doc : snapshot) {
                        FoodItem item = doc.toObject(FoodItem.class);
                        item.id = doc.getId();
                        item.quantity = 0;
                        menuList.add(item);
                    }

                    adapter.notifyDataSetChanged();
                    updateCartSummary();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Food load failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void updateCartSummary() {
        int totalItems = 0;
        double totalPrice = 0.0;

        for (FoodItem item : menuList) {
            totalItems += item.quantity;
            totalPrice += item.price * item.quantity;
        }

        txtCartSummary.setText(
                "Cart: " + totalItems + " items | Total: £" +
                        String.format(Locale.getDefault(), "%.2f", totalPrice)
        );
    }

    private void checkoutCart() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(getContext(), "You must be logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<Map<String, Object>> items = new ArrayList<>();
        int tempTotalItems = 0;
        double tempTotalPrice = 0.0;

        for (FoodItem f : menuList) {
            if (f.quantity > 0) {
                Map<String, Object> oneItem = new HashMap<>();
                oneItem.put("foodName", f.name);
                oneItem.put("place", f.place);
                oneItem.put("price", f.price);
                oneItem.put("quantity", f.quantity);
                items.add(oneItem);

                tempTotalPrice += f.price * f.quantity;
                tempTotalItems += f.quantity;
            }
        }

        if (items.isEmpty()) {
            Toast.makeText(getContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        pendingItems = items;
        pendingTotalItems = tempTotalItems;
        pendingTotalPrice = tempTotalPrice;

        Intent intent = new Intent(requireContext(), PaymentActivity.class);
        intent.putExtra("total_items", pendingTotalItems);
        intent.putExtra("total_price", pendingTotalPrice);
        paymentLauncher.launch(intent);
    }

    private void saveOrder(FirebaseUser user,
                           DocumentSnapshot userDoc,
                           ArrayList<Map<String, Object>> items,
                           int totalItems,
                           double totalPrice,
                           String paymentId,
                           String paymentStatus,
                           String paymentMethod,
                           long paymentTime,
                           String paymentLast4) {

        String userEmail = user.getEmail() != null ? user.getEmail() : "";
        String userRole = "Student";

        if (userDoc.exists()) {
            String storedRole = userDoc.getString("role");
            if (storedRole != null && !storedRole.trim().isEmpty()) {
                userRole = storedRole;
            }
        }

        long orderTime = System.currentTimeMillis();
        String orderDate = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
                .format(new Date(orderTime));

        Map<String, Object> order = new HashMap<>();
        order.put("userId", user.getUid());
        order.put("userEmail", userEmail);
        order.put("userRole", userRole);

        order.put("items", items);
        order.put("totalItems", totalItems);
        order.put("totalPrice", totalPrice);

        order.put("status", "Ordered");
        order.put("orderTime", orderTime);
        order.put("orderDate", orderDate);

        order.put("paymentId", paymentId);
        order.put("paymentStatus", paymentStatus);
        order.put("paymentMethod", paymentMethod);
        order.put("paymentTime", paymentTime);
        order.put("paymentCardLast4", paymentLast4);

        db.collection("orders")
                .add(order)
                .addOnSuccessListener(d -> {
                    for (FoodItem item : menuList) {
                        item.quantity = 0;
                    }

                    adapter.notifyDataSetChanged();
                    updateCartSummary();

                    NotificationHelper.showNotification(
                            requireContext(),
                            (int) System.currentTimeMillis(),
                            "Food Order Confirmed",
                            "Your order has been placed successfully. Total: £" +
                                    String.format(Locale.getDefault(), "%.2f", totalPrice)
                    );

                    Intent successIntent = new Intent(requireContext(), PaymentSuccessActivity.class);
                    successIntent.putExtra("payment_id", paymentId);
                    successIntent.putExtra("payment_status", paymentStatus);
                    successIntent.putExtra("payment_method", paymentMethod);
                    successIntent.putExtra("payment_time", paymentTime);
                    successIntent.putExtra("payment_last4", paymentLast4);
                    startActivity(successIntent);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(),
                                "Checkout failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}