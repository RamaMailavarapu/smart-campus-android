package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SportAdapter extends RecyclerView.Adapter<SportAdapter.VH> {

    public interface OnSportMapClick {
        void onMapClick(SportItem item);
    }

    private final ArrayList<SportItem> list;
    private final OnSportMapClick listener;

    public SportAdapter(ArrayList<SportItem> list, OnSportMapClick listener) {
        this.list = list;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, location, status, slots, openTime;
        Button btnMap;

        VH(View v) {
            super(v);
            name = v.findViewById(R.id.txtSportName);
            location = v.findViewById(R.id.txtSportLocation);
            status = v.findViewById(R.id.txtSportStatus);
            slots = v.findViewById(R.id.txtSportSlots);
            openTime = v.findViewById(R.id.txtSportOpenTime);
            btnMap = v.findViewById(R.id.btnSportMap);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sport, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        SportItem item = list.get(position);

        h.name.setText(item.name != null ? item.name : "Unknown Facility");
        h.location.setText("Location: " + item.location);
        h.status.setText("Status: " + item.status);
        h.slots.setText("Available Slots: " + item.slots);
        h.openTime.setText("Open: " + item.openTime);

        h.btnMap.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMapClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}