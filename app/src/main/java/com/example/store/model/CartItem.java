package com.example.store.model;

import com.google.gson.annotations.SerializedName;

/* سطر واحد في السلة: منتج وكميته. */
public class CartItem {

    @SerializedName("product")
    private final Product product;

    @SerializedName("quantity")
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
}
