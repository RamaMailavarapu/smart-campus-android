package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class PrinterAdapter extends RecyclerView.Adapter<PrinterAdapter.VH> {

    public interface OnPrinterMapClick {
        void onMapClick(PrinterItem item);
    }

    private final ArrayList<PrinterItem> list;
    private final OnPrinterMapClick listener;

    public PrinterAdapter(ArrayList<PrinterItem> list, OnPrinterMapClick listener) {
        this.list = list;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, location, status, bwCost, colourCost, distance;
        Button btnMap;

        VH(View v) {
            super(v);
            name = v.findViewById(R.id.txtPrinterName);
            location = v.findViewById(R.id.txtPrinterLocation);
            status = v.findViewById(R.id.txtPrinterStatus);
            bwCost = v.findViewById(R.id.txtPrinterBwCost);
            colourCost = v.findViewById(R.id.txtPrinterColourCost);
            distance = v.findViewById(R.id.txtPrinterDistance);
            btnMap = v.findViewById(R.id.btnPrinterMap);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_printer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PrinterItem item = list.get(position);

        h.name.setText(item.name != null ? item.name : "Unknown Printer");
        h.location.setText("Location: " + (item.location != null ? item.location : "Unknown"));
        h.status.setText("Status: " + (item.status != null ? item.status : "Unknown"));
        h.bwCost.setText("B&W Cost: £" + String.format(Locale.getDefault(), "%.2f", item.bwCost));
        h.colourCost.setText("Colour Cost: £" + String.format(Locale.getDefault(), "%.2f", item.colourCost));

        if (item.distance > 0) {
            h.distance.setText("Distance: " + String.format(Locale.getDefault(), "%.0f m", item.distance));
        } else {
            h.distance.setText("Distance: Not available");
        }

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