package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FacilityAdapter extends RecyclerView.Adapter<FacilityAdapter.VH> {

    public interface OnFacilityClickListener {
        void onFacilityClick(FacilityItem item);
    }

    private final List<FacilityItem> items;
    private final OnFacilityClickListener listener;

    public FacilityAdapter(List<FacilityItem> items, OnFacilityClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_facility, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        FacilityItem item = items.get(position);
        holder.txtTitle.setText(item.title);
        holder.txtSubtitle.setText(item.subtitle);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFacilityClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtTitle, txtSubtitle;

        VH(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtSubtitle = itemView.findViewById(R.id.txtSubtitle);
        }
    }
}