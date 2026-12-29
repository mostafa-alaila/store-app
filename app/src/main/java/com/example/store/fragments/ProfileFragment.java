package com.example.store.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.store.R;
import com.example.store.activities.MainActivity;
import com.example.store.apis.ResultCallback;
import com.example.store.apis.RetrofitClient;
import com.example.store.data.SessionManager;
import com.example.store.model.Result;
import com.example.store.model.User;
import com.example.store.util.Ui;
import com.example.store.util.UserForm;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

/* تعديل الاسم والبريد والهاتف. كلمة السر اختيارية: إذا بقيت فارغة لا تتغير. */
public class ProfileFragment extends Fragment {

    private TextInputLayout name;
    private TextInputLayout email;
    private TextInputLayout phone;
    private TextInputLayout password;
    private Button updateButton;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        name = view.findViewById(R.id.nameLayout);
        email = view.findViewById(R.id.emailLayout);
        phone = view.findViewById(R.id.phoneLayout);
        password = view.findViewById(R.id.passwordLayout);
        updateButton = view.findViewById(R.id.updateButton);

        User user = new SessionManager(requireContext()).getUser();
        Ui.setText(name, user.getName());
        Ui.setText(email, user.getEmail());
        Ui.setText(phone, user.getPhone());

        updateButton.setOnClickListener(v -> update());
    }

    private void update() {
        if (!UserForm.check(name, email, phone, password, false)) return;

        updateButton.setEnabled(false);
        MainActivity activity = (MainActivity) requireActivity();
        RetrofitClient.getApi(activity)
                .updateUser(Ui.text(name), Ui.text(email), Ui.text(phone), Ui.rawText(password))
                .enqueue(new ResultCallback(activity) {
                    @Override
                    protected void onSuccess(@NonNull Result result) {
                        new SessionManager(activity).saveUser(result.getUser());
                        activity.showUser();
                        if (getView() == null) return;
                        Ui.setText(password, "");
                        showMessage(result.getMessage());
                    }

                    @Override
                    protected void onError(@NonNull String message) {
                        if (getView() != null) showMessage(message);
                    }
                });
    }

    private void showMessage(String message) {
        updateButton.setEnabled(true);
        Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG).show();
    }
}
