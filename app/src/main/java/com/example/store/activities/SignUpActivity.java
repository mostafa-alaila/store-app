package com.example.store.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.store.R;
import com.example.store.apis.ResultCallback;
import com.example.store.apis.RetrofitClient;
import com.example.store.model.Result;
import com.example.store.util.Ui;
import com.example.store.util.UserForm;

import com.google.android.material.textfield.TextInputLayout;

/* إنشاء حساب جديد، ثم الرجوع إلى شاشة الدخول. */
public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout name;
    private TextInputLayout email;
    private TextInputLayout phone;
    private TextInputLayout password;
    private Button signUpButton;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        View root = findViewById(R.id.root);
        Ui.applyInsets(root, root, root);

        name = findViewById(R.id.nameLayout);
        email = findViewById(R.id.emailLayout);
        phone = findViewById(R.id.phoneLayout);
        password = findViewById(R.id.passwordLayout);
        signUpButton = findViewById(R.id.signUpButton);
        progress = findViewById(R.id.progress);

        signUpButton.setOnClickListener(v -> signUp());
        findViewById(R.id.haveAccount).setOnClickListener(v -> finish());
    }

    private void signUp() {
        if (!UserForm.check(name, email, phone, password, true)) return;

        setLoading(true);
        RetrofitClient.getApi(this)
                .signUp(Ui.text(name), Ui.text(email), Ui.text(phone), Ui.rawText(password))
                .enqueue(new ResultCallback(this) {
                    @Override
                    protected void onSuccess(@NonNull Result result) {
                        toast(result.getMessage());
                        finish(); // شاشة الدخول ما زالت مفتوحة خلف هذه الشاشة
                    }

                    @Override
                    protected void onError(@NonNull String message) {
                        setLoading(false);
                        toast(message);
                    }
                });
    }

    private void setLoading(boolean loading) {
        signUpButton.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
