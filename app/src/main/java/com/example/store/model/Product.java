package com.example.store.model;

import com.google.gson.annotations.SerializedName;

/* منتج واحد من المتجر، بياناته تأتي من API.php. */
public class Product {

    // SerializedName يربط اسم الحقل في JSON مع المتغير
    @SerializedName("id")
    private final int id;

    @SerializedName("name")
    private final String name;

    @SerializedName("description")
    private final String description;

    @SerializedName("category")
    private final String category;

    @SerializedName("price")
    private final double price;

    @SerializedName("img")
    private final String img;

    public Product(int id, String name, String description, String category, double price, String img) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.img = img;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public String getCategory() { return category; }

    public double getPrice() { return price; }

    public String getImg() { return img; }
}
