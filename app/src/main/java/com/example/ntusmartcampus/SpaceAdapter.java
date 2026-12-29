package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SpaceAdapter extends RecyclerView.Adapter<SpaceAdapter.VH> {

    public interface OnBookClick {
        void onBook(SpaceItem item);
    }

    public interface OnMapClick {
        void onMap(SpaceItem item);
    }

    private final ArrayList<SpaceItem> list;
    private final OnBookClick bookListener;
    private final OnMapClick mapListener;

    public SpaceAdapter(ArrayList<SpaceItem> list, OnBookClick bookListener, OnMapClick mapListener) {
        this.list = list;
        this.bookListener = bookListener;
        this.mapListener = mapListener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, details;
        Button btnBook, btnMap;

        VH(View v) {
            super(v);
            name = v.findViewById(R.id.txtSpaceName);
            details = v.findViewById(R.id.txtSpaceDetails);
            btnBook = v.findViewById(R.id.btnBookSpace);
            btnMap = v.findViewById(R.id.btnSpaceMap);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_space, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        SpaceItem item = list.get(position);

        h.name.setText(item.name);
        h.details.setText(
                "Type: " + item.type + "\n" +
                        "Location: " + item.location + "\n" +
                        "Capacity: " + item.capacity + "\n" +
                        "Status: " + (item.available ? "Available" : "Booked")
        );

        if (item.available) {
            h.btnBook.setEnabled(true);
            h.btnBook.setText("Book");
        } else {
            h.btnBook.setEnabled(false);
            h.btnBook.setText("Unavailable");
        }

        h.btnBook.setOnClickListener(v -> {
            if (bookListener != null) {
                bookListener.onBook(item);
            }
        });

        h.btnMap.setOnClickListener(v -> {
            if (mapListener != null) {
                mapListener.onMap(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}