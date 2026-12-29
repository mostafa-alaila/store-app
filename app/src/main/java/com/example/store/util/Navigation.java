package com.example.store.util;

import android.app.Activity;
import android.content.Intent;

import com.example.store.activities.SignInActivity;
import com.example.store.data.SessionManager;

/* الخروج من الحساب والرجوع إلى شاشة الدخول. */
public final class Navigation {

    private Navigation() { }

    // يمسح الجلسة ويفتح شاشة الدخول، ويغلق كل الشاشات السابقة
    public static void signOutLocally(Activity activity) {
        new SessionManager(activity).signOut();
        Intent intent = new Intent(activity, SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
