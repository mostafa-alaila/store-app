package com.example.store.activities;

import android.content.Intent;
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
import com.example.store.data.SessionManager;
import com.example.store.model.Result;
import com.example.store.util.Ui;
import com.example.store.util.UserForm;

import com.google.android.material.textfield.TextInputLayout;

/* أول شاشة. إذا كان المستخدم مسجلاً من قبل ننتقل مباشرة إلى المتجر. */
public class SignInActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private Button signInButton;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (new SessionManager(this).isSignedIn()) {
            openStore();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        View root = findViewById(R.id.root);
        Ui.applyInsets(root, root, root);

        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        signInButton = findViewById(R.id.signInButton);
        progress = findViewById(R.id.progress);

        signInButton.setOnClickListener(v -> signIn());
        findViewById(R.id.createAccount).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void signIn() {
        String password = Ui.rawText(passwordLayout);
        boolean valid = UserForm.checkEmail(emailLayout);
        valid &= UserForm.require(passwordLayout, !password.isEmpty(), R.string.error_password_empty);
        if (!valid) return;

        setLoading(true);
        // enqueue يرسل الطلب في الخلفية فلا تتجمد الشاشة
        RetrofitClient.getApi(this)
                .signIn(Ui.text(emailLayout), password)
                .enqueue(new ResultCallback(this) {
                    @Override
                    protected void onSuccess(@NonNull Result result) {
                        new SessionManager(SignInActivity.this)
                                .signIn(result.getUser(), result.getToken());
                        openStore();
                    }

                    @Override
                    protected void onError(@NonNull String message) {
                        setLoading(false);
                        Toast.makeText(SignInActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        signInButton.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void openStore() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
