package com.example.store.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.store.R;
import com.example.store.model.Product;
import com.example.store.util.Ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 الوسيط بين قائمة المنتجات وشكل كل بطاقة على الشاشة.
 RecyclerView يعيد استعمال البطاقات، فتبقى القائمة سريعة مهما كبرت.
*/
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.Holder> {

    // الشاشة تقرر ماذا يحدث عند الضغط، والـ Adapter يخبرها فقط
    public interface Listener {
        void onOpen(Product product);

        void onToggleFavorite(Product product);

        void onAddToCart(Product product);
    }

    private final Listener listener;
    private List<Product> products = new ArrayList<>();
    private Set<String> favorites = new HashSet<>();

    public ProductAdapter(Listener listener) {
        this.listener = listener;
    }

    public void show(List<Product> products, Set<String> favorites) {
        this.products = products;
        this.favorites = favorites;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Product product = products.get(position);
        boolean favorite = favorites.contains(String.valueOf(product.getId()));

        holder.name.setText(product.getName());
        holder.price.setText(Ui.price(product.getPrice()));
        Ui.loadProductImage(holder.image, product.getImg());
        holder.favorite.setImageResource(favorite
                ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
        holder.favorite.setContentDescription(holder.itemView.getContext().getString(
                favorite ? R.string.remove_favorite : R.string.add_favorite));

        holder.itemView.setOnClickListener(v -> listener.onOpen(product));
        holder.favorite.setOnClickListener(v -> listener.onToggleFavorite(product));
        holder.add.setOnClickListener(v -> listener.onAddToCart(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView price;
        final ImageButton favorite;
        final View add;

        Holder(@NonNull View view) {
            super(view);
            image = view.findViewById(R.id.productImage);
            name = view.findViewById(R.id.productName);
            price = view.findViewById(R.id.productPrice);
            favorite = view.findViewById(R.id.favoriteButton);
            add = view.findViewById(R.id.addButton);
        }
    }
}
