package com.example.store.apis;

import android.content.Context;

import com.example.store.BuildConfig;
import com.example.store.data.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/*
 يبني Retrofit مرة واحدة لكل التطبيق.
 الاستعمال: RetrofitClient.getApi(context).getProducts()
*/
public final class RetrofitClient {

    private static APIServices api;

    private RetrofitClient() { }

    public static synchronized APIServices getApi(Context context) {
        if (api == null) {
            SessionManager session = new SessionManager(context);

            // Interceptor يضيف رمز الدخول إلى كل طلب تلقائياً
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request request = chain.request().newBuilder()
                                .header("X-Auth-Token", session.getToken())
                                .build();
                        return chain.proceed(request);
                    })
                    .build();

            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(APIServices.class);
        }
        return api;
    }

    public static String imageUrl(String fileName) {
        return BuildConfig.BASE_URL + "uploads/" + fileName;
    }
}
