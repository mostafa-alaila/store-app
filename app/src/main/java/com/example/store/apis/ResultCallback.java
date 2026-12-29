package com.example.store.apis;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.store.R;
import com.example.store.model.Result;
import com.example.store.util.Navigation;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/*
 يستقبل رد السيرفر ويعالج الأخطاء المشتركة في مكان واحد،
 حتى لا نكرر نفس الكود في كل شاشة.
*/
public abstract class ResultCallback implements Callback<Result> {

    private final Activity activity;

    protected ResultCallback(Activity activity) {
        this.activity = activity;
    }

    protected abstract void onSuccess(@NonNull Result result);

    protected abstract void onError(@NonNull String message);

    @Override
    public final void onResponse(@NonNull Call<Result> call, @NonNull Response<Result> response) {
        // المستخدم أغلق الشاشة أثناء الانتظار
        if (activity.isFinishing() || activity.isDestroyed()) return;

        // 401 يعني أن رمز الدخول انتهى
        if (response.code() == 401) {
            Navigation.signOutLocally(activity);
            return;
        }

        Result result = response.body();
        if (result == null) {
            onError(activity.getString(R.string.error_server));
        } else if (result.isError()) {
            onError(result.getMessage());
        } else {
            onSuccess(result);
        }
    }

    @Override
    public final void onFailure(@NonNull Call<Result> call, @NonNull Throwable t) {
        Log.e("StoreApi", "Request failed", t);
        if (activity.isFinishing() || activity.isDestroyed()) return;
        onError(activity.getString(R.string.error_connection));
    }
}
