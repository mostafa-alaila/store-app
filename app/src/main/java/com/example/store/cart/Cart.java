package com.example.store.cart;

import com.example.store.model.CartItem;
import com.example.store.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 منطق السلة فقط، بدون أي كود أندرويد.
 لهذا نستطيع اختباره بسرعة في CartTest بدون محاكي.
*/
public class Cart {

    public static final int MAX_QUANTITY = 99;

    private final List<CartItem> items = new ArrayList<>();

    public Cart(List<CartItem> saved) {
        if (saved != null) items.addAll(saved);
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // إضافة قطعة. إذا كان المنتج موجوداً نزيد الكمية بدل تكرار السطر
    public void add(Product product) {
        CartItem item = find(product.getId());
        if (item == null) {
            items.add(new CartItem(product, 1));
        } else {
            setQuantity(product.getId(), item.getQuantity() + 1);
        }
    }

    // الكمية صفر تعني حذف المنتج من السلة
    public void setQuantity(int productId, int quantity) {
        CartItem item = find(productId);
        if (item == null) return;
        if (quantity <= 0) {
            items.remove(item);
        } else {
            item.setQuantity(Math.min(quantity, MAX_QUANTITY));
        }
    }

    public void clear() {
        items.clear();
    }

    // نحسب بالسنتات (أعداد صحيحة) لأن double يعطي نتائج مثل 0.30000000000000004
    public long totalCents() {
        long total = 0;
        for (CartItem item : items) {
            total += Math.round(item.getProduct().getPrice() * 100) * item.getQuantity();
        }
        return total;
    }

    private CartItem find(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) return item;
        }
        return null;
    }
}
