package com.example.store.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.store.R;
import com.example.store.activities.MainActivity;
import com.example.store.adapter.ProductAdapter;
import com.example.store.apis.RetrofitClient;
import com.example.store.cart.Cart;
import com.example.store.data.ShoppingStorage;
import com.example.store.model.Product;

import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/* قائمة المنتجات مع البحث. نفس الشاشة تعرض المفضلة إذا كان ARG_FAVORITES = true. */
public class ProductsFragment extends Fragment implements ProductAdapter.Listener {

    private static final String ARG_FAVORITES = "favorites";

    private final List<Product> allProducts = new ArrayList<>();
    private ShoppingStorage storage;
    private ProductAdapter adapter;
    private SwipeRefreshLayout refresh;
    private TextView message;
    private Button retry;
    private String search = "";
    private Call<List<Product>> request;

    public ProductsFragment() {
        super(R.layout.fragment_products);
    }

    public static ProductsFragment newInstance(boolean favoritesOnly) {
        Bundle args = new Bundle();
        args.putBoolean(ARG_FAVORITES, favoritesOnly);
        ProductsFragment fragment = new ProductsFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        storage = new ShoppingStorage(requireContext());
        refresh = view.findViewById(R.id.refresh);
        message = view.findViewById(R.id.message);
        retry = view.findViewById(R.id.retryButton);

        // عدد الأعمدة يتغير حسب عرض الشاشة (مجلد values ومجلد values-w600dp)
        RecyclerView list = view.findViewById(R.id.productList);
        list.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.product_columns)));
        adapter = new ProductAdapter(this);
        list.setAdapter(adapter);

        refresh.setOnRefreshListener(this::loadProducts);
        retry.setOnClickListener(v -> loadProducts());

        SearchView searchView = view.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus(); // إخفاء لوحة المفاتيح
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                search = text.trim().toLowerCase(Locale.ROOT);
                if (!allProducts.isEmpty()) showProducts();
                return true;
            }
        });

        loadProducts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (request != null) request.cancel(); // الشاشة أُغلقت، فلا حاجة للرد
    }

    private void loadProducts() {
        refresh.setRefreshing(true);
        message.setVisibility(View.GONE);
        retry.setVisibility(View.GONE);

        request = RetrofitClient.getApi(requireContext()).getProducts();
        request.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call,
                                   @NonNull Response<List<Product>> response) {
                if (call.isCanceled() || getView() == null) return;
                refresh.setRefreshing(false);

                List<Product> products = response.body();
                if (products == null) {
                    showError(R.string.error_server);
                    return;
                }
                allProducts.clear();
                allProducts.addAll(products);
                showProducts();
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                if (call.isCanceled() || getView() == null) return;
                Log.e("Products", "Request failed", t);
                refresh.setRefreshing(false);
                showError(R.string.error_connection);
            }
        });
    }

    // يطبق البحث والمفضلة ثم يعرض النتيجة
    private void showProducts() {
        boolean favoritesOnly = requireArguments().getBoolean(ARG_FAVORITES);
        Set<String> favorites = storage.loadFavorites();
        List<Product> visible = new ArrayList<>();
        for (Product product : allProducts) {
            boolean matches = (product.getName() + " " + product.getCategory())
                    .toLowerCase(Locale.ROOT).contains(search);
            boolean allowed = !favoritesOnly || favorites.contains(String.valueOf(product.getId()));
            if (matches && allowed) visible.add(product);
        }
        adapter.show(visible, favorites);

        message.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        message.setText(favoritesOnly && search.isEmpty()
                ? R.string.empty_favorites : R.string.empty_products);
    }

    private void showError(int text) {
        // إذا كانت المنتجات ظاهرة نتركها، ونعرض رسالة صغيرة فقط
        if (!allProducts.isEmpty()) {
            Snackbar.make(requireView(), text, Snackbar.LENGTH_LONG).show();
            return;
        }
        message.setText(text);
        message.setVisibility(View.VISIBLE);
        retry.setVisibility(View.VISIBLE);
    }

    @Override
    public void onOpen(Product product) {
        ProductDetailSheet.newInstance(product).show(getChildFragmentManager(), "detail");
    }

    @Override
    public void onToggleFavorite(Product product) {
        storage.toggleFavorite(product.getId());
        showProducts();
    }

    // تستدعيها أيضاً نافذة تفاصيل المنتج
    @Override
    public void onAddToCart(Product product) {
        Cart cart = storage.loadCart();
        cart.add(product);
        storage.saveCart(cart);
        Snackbar.make(requireView(), R.string.added_to_cart, Snackbar.LENGTH_SHORT)
                .setAction(R.string.view_cart, v ->
                        ((MainActivity) requireActivity()).openPage(R.id.nav_cart))
                .show();
    }
}
