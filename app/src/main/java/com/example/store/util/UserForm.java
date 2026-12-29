package com.example.store.util;

import android.util.Patterns;

import com.example.store.R;

import com.google.android.material.textfield.TextInputLayout;

/* فحص حقول المستخدم. تستعمله شاشة التسجيل وشاشة Profile. */
public final class UserForm {

    private static final int MIN_PASSWORD = 8;

    private UserForm() { }

    public static boolean check(TextInputLayout name, TextInputLayout email, TextInputLayout phone,
                                TextInputLayout password, boolean passwordRequired) {
        boolean valid = require(name, !Ui.text(name).isEmpty(), R.string.error_name);
        valid &= checkEmail(email);
        valid &= require(phone, Ui.text(phone).matches("\\+?[0-9]{7,15}"), R.string.error_phone);

        String pass = Ui.rawText(password);
        boolean passwordOk = pass.length() >= MIN_PASSWORD || (!passwordRequired && pass.isEmpty());
        valid &= require(password, passwordOk, R.string.error_password_short);
        return valid;
    }

    public static boolean checkEmail(TextInputLayout email) {
        return require(email, Patterns.EMAIL_ADDRESS.matcher(Ui.text(email)).matches(), R.string.error_email);
    }

    // يعرض الخطأ تحت الحقل، أو يمسحه إذا كان الحقل صحيحاً
    public static boolean require(TextInputLayout layout, boolean ok, int errorText) {
        layout.setError(ok ? null : layout.getContext().getString(errorText));
        return ok;
    }
}
