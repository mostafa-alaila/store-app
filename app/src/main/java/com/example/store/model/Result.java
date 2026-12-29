package com.example.store.model;

import com.google.gson.annotations.SerializedName;

/*
 رد السيرفر على كل الطلبات ما عدا قائمة المنتجات.
 error   : هل حدث خطأ
 message : رسالة نعرضها للمستخدم
 user    : بيانات المستخدم (في الدخول والتعديل)
 token   : رمز الدخول (في الدخول فقط)
*/
public class Result {

    @SerializedName("error")
    private boolean error;

    @SerializedName("message")
    private String message;

    @SerializedName("user")
    private User user;

    @SerializedName("token")
    private String token;

    public boolean isError() { return error; }

    public String getMessage() { return message; }

    public User getUser() { return user; }

    public String getToken() { return token; }
}
