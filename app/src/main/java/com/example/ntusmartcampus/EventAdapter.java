package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.VH> {

    public interface OnEventMapClick {
        void onMapClick(EventItem item);
    }

    private final ArrayList<EventItem> list;
    private final OnEventMapClick listener;

    public EventAdapter(ArrayList<EventItem> list, OnEventMapClick listener) {
        this.list = list;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, dateTime, location, category, description;
        Button btnMap;

        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtEventTitle);
            dateTime = v.findViewById(R.id.txtEventDateTime);
            location = v.findViewById(R.id.txtEventLocation);
            category = v.findViewById(R.id.txtEventCategory);
            description = v.findViewById(R.id.txtEventDescription);
            btnMap = v.findViewById(R.id.btnEventMap);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        EventItem item = list.get(position);

        h.title.setText(item.title != null ? item.title : "Untitled Event");
        h.dateTime.setText("Date: " + item.date + " | Time: " + item.time);
        h.location.setText("Location: " + item.location);
        h.category.setText("Category: " + item.category);
        h.description.setText(item.description != null ? item.description : "");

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