package com.example.store.model;

import com.google.gson.annotations.SerializedName;

/* المستخدم. كلمة السر غير موجودة هنا عمداً: التطبيق لا يحفظها أبداً. */
public class User {

    @SerializedName("id")
    private final int id;

    @SerializedName("name")
    private final String name;

    @SerializedName("email")
    private final String email;

    @SerializedName("phone")
    private final String phone;

    public User(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }
}
