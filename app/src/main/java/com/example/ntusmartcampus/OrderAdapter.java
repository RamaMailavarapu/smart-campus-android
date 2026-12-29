package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    public interface OnCancelOrderClick {
        void onCancelOrder(OrderItem item);
    }

    private final ArrayList<OrderItem> list;
    private final OnCancelOrderClick listener;

    public OrderAdapter(ArrayList<OrderItem> list, OnCancelOrderClick listener) {
        this.list = list;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtDate, txtStatus, txtItems, txtTotal;
        Button btnCancel;

        VH(View v) {
            super(v);
            txtDate = v.findViewById(R.id.txtOrderDate);
            txtStatus = v.findViewById(R.id.txtOrderStatus);
            txtItems = v.findViewById(R.id.txtOrderItems);
            txtTotal = v.findViewById(R.id.txtOrderTotal);
            btnCancel = v.findViewById(R.id.btnCancelOrder);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        OrderItem item = list.get(position);

        h.txtDate.setText("Date: " + (item.orderDate != null ? item.orderDate : "Unknown"));
        h.txtStatus.setText("Status: " + (item.status != null ? item.status : "Unknown"));
        h.txtItems.setText("Items: " + buildItemsText(item.items));
        h.txtTotal.setText("Total: £" +
                String.format(Locale.getDefault(), "%.2f", item.totalPrice));

        h.btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelOrder(item);
            }
        });
    }

    private String buildItemsText(ArrayList<HashMap<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            return "No items";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < items.size(); i++) {
            HashMap<String, Object> map = items.get(i);

            String foodName = map.get("foodName") != null ? map.get("foodName").toString() : "Item";
            String quantity = map.get("quantity") != null ? map.get("quantity").toString() : "0";
            String price = map.get("price") != null ? map.get("price").toString() : "0";

            sb.append(foodName)
                    .append(" x")
                    .append(quantity)
                    .append(" (£")
                    .append(price)
                    .append(")");

            if (i < items.size() - 1) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}