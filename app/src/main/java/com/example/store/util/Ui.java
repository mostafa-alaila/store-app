package com.example.store.util;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import com.example.store.R;
import com.example.store.apis.RetrofitClient;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/* دوال صغيرة تستعملها أكثر من شاشة. */
public final class Ui {

    private Ui() { }

    public static String price(long cents) {
        return String.format(Locale.US, "$%.2f", cents / 100.0);
    }

    public static String price(double amount) {
        return price(Math.round(amount * 100));
    }

    public static void loadProductImage(ImageView view, String fileName) {
        Glide.with(view)
                .load(RetrofitClient.imageUrl(fileName))
                .placeholder(R.drawable.ic_placeholder_product)
                .error(R.drawable.ic_placeholder_product)
                .into(view);
    }

    // النص كما كتبه المستخدم بالضبط (لكلمة السر)
    public static String rawText(TextInputLayout layout) {
        EditText editText = layout.getEditText();
        return editText == null ? "" : editText.getText().toString();
    }

    public static String text(TextInputLayout layout) {
        return rawText(layout).trim();
    }

    public static void setText(TextInputLayout layout, String text) {
        EditText editText = layout.getEditText();
        if (editText != null) editText.setText(text);
    }

    /*
     من أندرويد 15 يرسم التطبيق خلف شريط الساعة وأزرار التنقل.
     هنا نضيف مسافة حتى لا يختفي المحتوى تحتها أو تحت لوحة المفاتيح.
    */
    public static void applyInsets(View root, View top, View bottom) {
        int topPadding = top.getPaddingTop();
        int bottomPadding = bottom.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            top.setPadding(top.getPaddingLeft(), topPadding + bars.top,
                    top.getPaddingRight(), top.getPaddingBottom());
            bottom.setPadding(bottom.getPaddingLeft(), bottom.getPaddingTop(),
                    bottom.getPaddingRight(), bottomPadding + bars.bottom);
            return insets;
        });
    }
}
