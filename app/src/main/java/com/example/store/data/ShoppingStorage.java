package com.example.store.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.store.cart.Cart;
import com.example.store.model.CartItem;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* يحفظ السلة والمفضلة على الهاتف، ولكل مستخدم ملف خاص به. */
public class ShoppingStorage {

    private static final String KEY_CART = "cart";
    private static final String KEY_FAVORITES = "favorites";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public ShoppingStorage(Context context) {
        int userId = new SessionManager(context).getUser().getId();
        prefs = context.getApplicationContext()
                .getSharedPreferences("store_shopping_" + userId, Context.MODE_PRIVATE);
    }

    public Cart loadCart() {
        List<CartItem> items = gson.fromJson(
                prefs.getString(KEY_CART, "[]"),
                new TypeToken<List<CartItem>>() { }.getType());
        return new Cart(items);
    }

    public void saveCart(Cart cart) {
        prefs.edit().putString(KEY_CART, gson.toJson(cart.getItems())).apply();
    }

    // أرقام المنتجات المفضلة. ننسخ المجموعة لأن أندرويد يمنع تعديل الأصلية
    public Set<String> loadFavorites() {
        return new HashSet<>(prefs.getStringSet(KEY_FAVORITES, new HashSet<>()));
    }

    public void toggleFavorite(int productId) {
        Set<String> favorites = loadFavorites();
        String id = String.valueOf(productId);
        if (!favorites.remove(id)) {
            favorites.add(id);
        }
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
