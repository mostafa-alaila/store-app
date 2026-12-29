package com.example.store.fragments;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.store.R;
import com.example.store.apis.ResultCallback;
import com.example.store.apis.RetrofitClient;
import com.example.store.data.ShoppingStorage;
import com.example.store.model.Result;
import com.example.store.util.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/* حذف الحساب، مع سؤال تأكيد لأن الحذف نهائي. */
public class SettingsFragment extends Fragment {

    private Button deleteButton;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        deleteButton = view.findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.delete_account)
                        .setMessage(R.string.delete_account_text)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.delete, (dialog, which) -> deleteAccount())
                        .show());
    }

    private void deleteAccount() {
        deleteButton.setEnabled(false);
        Activity activity = requireActivity();
        RetrofitClient.getApi(activity).deleteUser().enqueue(new ResultCallback(activity) {
            @Override
            protected void onSuccess(@NonNull Result result) {
                new ShoppingStorage(activity).clear();
                Navigation.signOutLocally(activity);
            }

            @Override
            protected void onError(@NonNull String message) {
                if (getView() == null) return;
                deleteButton.setEnabled(true);
                Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG).show();
            }
        });
    }
}
