package com.example.store.apis;

import com.example.store.model.Product;
import com.example.store.model.Result;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

import java.util.List;

/*
 كل الطلبات التي يرسلها التطبيق إلى السيرفر. كل دالة = ملف PHP.
 لاحظ أن التعديل والحذف لا يرسلان رقم المستخدم:
 السيرفر يعرفه من رمز الدخول، فلا يستطيع أحد تعديل حساب غيره.
*/
public interface APIServices {

    @GET("API.php")
    Call<List<Product>> getProducts();

    @FormUrlEncoded
    @POST("checkUser.php")
    Call<Result> signIn(
            @Field("email") String email,
            @Field("password") String password);

    @FormUrlEncoded
    @POST("InsertUser.php")
    Call<Result> signUp(
            @Field("name") String name,
            @Field("email") String email,
            @Field("phone") String phone,
            @Field("password") String password);

    @FormUrlEncoded
    @POST("updateUser.php")
    Call<Result> updateUser(
            @Field("name") String name,
            @Field("email") String email,
            @Field("phone") String phone,
            @Field("password") String password);

    // items نص JSON مثل: [{"id":1,"quantity":2}]
    @FormUrlEncoded
    @POST("createOrder.php")
    Call<Result> createOrder(@Field("items") String itemsJson);

    @POST("deleteUser.php")
    Call<Result> deleteUser();

    @POST("logout.php")
    Call<Result> signOut();
}
