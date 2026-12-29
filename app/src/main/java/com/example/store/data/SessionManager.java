package com.example.store.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.store.model.User;

/*
 يحفظ المستخدم الحالي ورمز الدخول داخل الهاتف،
 حتى يتذكره التطبيق بعد إغلاقه. كلمة السر لا تُحفظ أبداً.
*/
public class SessionManager {

    private static final String KEY_ID = "user_id";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PHONE = "user_phone";
    private static final String KEY_TOKEN = "token";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences("store_session", Context.MODE_PRIVATE);
    }

    public void signIn(User user, String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
        saveUser(user);
    }

    public void saveUser(User user) {
        prefs.edit()
                .putInt(KEY_ID, user.getId())
                .putString(KEY_NAME, user.getName())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_PHONE, user.getPhone())
                .apply();
    }

    public User getUser() {
        return new User(
                prefs.getInt(KEY_ID, 0),
                prefs.getString(KEY_NAME, ""),
                prefs.getString(KEY_EMAIL, ""),
                prefs.getString(KEY_PHONE, ""));
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    public boolean isSignedIn() {
        return !getToken().isEmpty();
    }

    public void signOut() {
        prefs.edit().clear().apply();
    }
}
