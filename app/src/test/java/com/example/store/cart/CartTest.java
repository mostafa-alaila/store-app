package com.example.store.cart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CartTest {

    private final com.example.store.model.Product mug =
            new com.example.store.model.Product(1, "Mug", "", "Home", 0.10, "mug.png");
    private final com.example.store.model.Product lamp =
            new com.example.store.model.Product(2, "Lamp", "", "Home", 24.75, "lamp.png");

    @Test
    public void addingSameProductIncreasesQuantity() {
        Cart cart = new Cart(null);
        cart.add(mug);
        cart.add(mug);
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void totalHasNoRoundingError() {
        Cart cart = new Cart(null);
        cart.add(mug);
        cart.setQuantity(1, 3);
        cart.add(lamp);
        assertEquals(30 + 2475, cart.totalCents());
    }

    @Test
    public void zeroQuantityRemovesProduct() {
        Cart cart = new Cart(null);
        cart.add(mug);
        cart.setQuantity(1, 0);
        assertTrue(cart.isEmpty());
    }

    @Test
    public void quantityStopsAtLimit() {
        Cart cart = new Cart(null);
        cart.add(mug);
        cart.setQuantity(1, 500);
        assertEquals(Cart.MAX_QUANTITY, cart.getItems().get(0).getQuantity());
    }
}
