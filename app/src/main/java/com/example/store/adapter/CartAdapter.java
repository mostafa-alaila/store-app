package com.example.store.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.store.R;
import com.example.store.model.CartItem;
import com.example.store.util.Ui;

import java.util.ArrayList;
import java.util.List;

/* سطور السلة، مع زر زيادة وزر إنقاص. */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {

    public interface Listener {
        void onQuantityChange(int productId, int quantity);
    }

    private final Listener listener;
    private List<CartItem> items = new ArrayList<>();

    public CartAdapter(Listener listener) {
        this.listener = listener;
    }

    public void show(List<CartItem> items) {
        this.items = new ArrayList<>(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CartItem item = items.get(position);
        int id = item.getProduct().getId();

        holder.name.setText(item.getProduct().getName());
        holder.price.setText(Ui.price(item.getProduct().getPrice()));
        holder.quantity.setText(String.valueOf(item.getQuantity()));
        Ui.loadProductImage(holder.image, item.getProduct().getImg());

        holder.plus.setOnClickListener(v -> listener.onQuantityChange(id, item.getQuantity() + 1));
        holder.minus.setOnClickListener(v -> listener.onQuantityChange(id, item.getQuantity() - 1));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView price;
        final TextView quantity;
        final View plus;
        final View minus;

        Holder(@NonNull View view) {
            super(view);
            image = view.findViewById(R.id.cartImage);
            name = view.findViewById(R.id.cartName);
            price = view.findViewById(R.id.cartPrice);
            quantity = view.findViewById(R.id.cartQuantity);
            plus = view.findViewById(R.id.plusButton);
            minus = view.findViewById(R.id.minusButton);
        }
    }
}
