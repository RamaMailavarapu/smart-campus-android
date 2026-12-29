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

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.VH> {

    public interface OnAddToCartClick {
        void onAddToCart(FoodItem item);
    }

    public interface OnQuantityChanged {
        void onQuantityChanged();
    }

    private final ArrayList<FoodItem> list;
    private final OnAddToCartClick addListener;
    private final OnQuantityChanged quantityChangedListener;

    public FoodAdapter(ArrayList<FoodItem> list,
                       OnAddToCartClick addListener,
                       OnQuantityChanged quantityChangedListener) {
        this.list = list;
        this.addListener = addListener;
        this.quantityChangedListener = quantityChangedListener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, place, price, quantity, btnPlus, btnMinus;
        Button btnAddToCart;

        VH(View v) {
            super(v);
            name = v.findViewById(R.id.txtFoodName);
            place = v.findViewById(R.id.txtFoodPlace);
            price = v.findViewById(R.id.txtFoodPrice);
            quantity = v.findViewById(R.id.txtQuantity);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnAddToCart = v.findViewById(R.id.btnOrderFood);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FoodItem f = list.get(pos);

        h.name.setText(f.name != null ? f.name : "Unknown Item");
        h.place.setText("Place: " + (f.place != null ? f.place : "Unknown"));
        h.price.setText("£" + String.format(Locale.getDefault(), "%.2f", f.price));
        h.quantity.setText(String.valueOf(f.quantity));

        if (!f.available) {
            h.btnPlus.setEnabled(false);
            h.btnMinus.setEnabled(false);
            h.btnAddToCart.setEnabled(false);
            h.btnAddToCart.setText("Unavailable");
            h.btnPlus.setAlpha(0.5f);
            h.btnMinus.setAlpha(0.5f);
        } else {
            h.btnPlus.setEnabled(true);
            h.btnMinus.setEnabled(true);
            h.btnAddToCart.setEnabled(true);
            h.btnAddToCart.setText("Add to Cart");
            h.btnPlus.setAlpha(1f);
            h.btnMinus.setAlpha(1f);
        }

        h.btnPlus.setOnClickListener(v -> {
            int currentPos = h.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            FoodItem item = list.get(currentPos);
            item.quantity++;
            h.quantity.setText(String.valueOf(item.quantity));

            if (quantityChangedListener != null) {
                quantityChangedListener.onQuantityChanged();
            }
        });

        h.btnMinus.setOnClickListener(v -> {
            int currentPos = h.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            FoodItem item = list.get(currentPos);
            if (item.quantity > 0) {
                item.quantity--;
                h.quantity.setText(String.valueOf(item.quantity));

                if (quantityChangedListener != null) {
                    quantityChangedListener.onQuantityChanged();
                }
            }
        });

        h.btnAddToCart.setOnClickListener(v -> {
            int currentPos = h.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            FoodItem item = list.get(currentPos);

            if (item.quantity <= 0) {
                return;
            }

            if (addListener != null) {
                addListener.onAddToCart(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}