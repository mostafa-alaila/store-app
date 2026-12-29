package com.example.store.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.store.R;
import com.example.store.adapter.CartAdapter;
import com.example.store.apis.ResultCallback;
import com.example.store.apis.RetrofitClient;
import com.example.store.cart.Cart;
import com.example.store.data.ShoppingStorage;
import com.example.store.model.CartItem;
import com.example.store.model.Result;
import com.example.store.util.Ui;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/* السلة: تعديل الكميات، والمجموع، وإرسال الطلب. */
public class CartFragment extends Fragment {

    private ShoppingStorage storage;
    private Cart cart;
    private CartAdapter adapter;
    private TextView total;
    private View emptyMessage;
    private View checkoutBar;
    private Button orderButton;

    public CartFragment() {
        super(R.layout.fragment_cart);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        storage = new ShoppingStorage(requireContext());
        cart = storage.loadCart();

        total = view.findViewById(R.id.cartTotal);
        emptyMessage = view.findViewById(R.id.emptyMessage);
        checkoutBar = view.findViewById(R.id.checkoutBar);
        orderButton = view.findViewById(R.id.orderButton);

        RecyclerView list = view.findViewById(R.id.cartList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter((productId, quantity) -> {
            if (!orderButton.isEnabled()) return; // الطلب قيد الإرسال
            cart.setQuantity(productId, quantity);
            storage.saveCart(cart);
            showCart();
        });
        list.setAdapter(adapter);

        orderButton.setOnClickListener(v -> confirmOrder());
        showCart();
    }

    private void showCart() {
        adapter.show(cart.getItems());
        total.setText(Ui.price(cart.totalCents()));
        emptyMessage.setVisibility(cart.isEmpty() ? View.VISIBLE : View.GONE);
        checkoutBar.setVisibility(cart.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void confirmOrder() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_order)
                .setMessage(getString(R.string.confirm_order_text, Ui.price(cart.totalCents())))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.place_order, (dialog, which) -> placeOrder())
                .show();
    }

    private void placeOrder() {
        // نرسل الرقم والكمية فقط. السيرفر هو الذي يحسب السعر
        JsonArray items = new JsonArray();
        for (CartItem item : cart.getItems()) {
            JsonObject line = new JsonObject();
            line.addProperty("id", item.getProduct().getId());
            line.addProperty("quantity", item.getQuantity());
            items.add(line);
        }

        orderButton.setEnabled(false);
        RetrofitClient.getApi(requireContext()).createOrder(items.toString())
                .enqueue(new ResultCallback(requireActivity()) {
                    @Override
                    protected void onSuccess(@NonNull Result result) {
                        // نفرغ السلة المحفوظة حتى لو خرج المستخدم من هذه الشاشة
                        cart.clear();
                        storage.saveCart(cart);
                        if (getView() == null) return;
                        orderButton.setEnabled(true);
                        showCart();
                        showMessage(result.getMessage());
                    }

                    @Override
                    protected void onError(@NonNull String message) {
                        if (getView() == null) return;
                        orderButton.setEnabled(true);
                        showMessage(message);
                    }
                });
    }

    private void showMessage(String text) {
        Snackbar.make(requireView(), text, Snackbar.LENGTH_LONG).show();
    }
}
