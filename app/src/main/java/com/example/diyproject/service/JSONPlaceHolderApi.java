package com.example.diyproject.service;

import com.example.diyproject.service.classes.Category;
import com.example.diyproject.service.classes.Hashtag;
import com.example.diyproject.ui.storage.MaterialItem;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface JSONPlaceHolderApi {

    @GET("/api/materials")
    Call<List<MaterialItem>> getAllMaterials();

    @GET("/api/materials/{id}")
    Call<MaterialItem> getMaterialById(@Path("id") Long id);

    @POST("/api/materials")
    Call<MaterialItem> createMaterial(@Body MaterialItem material);

    @PUT("/api/materials/{id}")
    Call<MaterialItem> updateMaterial(@Path("id") Long id, @Body MaterialItem material);

    @DELETE("/api/materials/{id}")
    Call<ResponseBody> deleteMaterial(@Path("id") Long id);


    // Поиск (название, описание, хештег)
    @GET("/api/materials/search")
    Call<List<MaterialItem>> searchMaterials(@Query("query") String query);

    // Фильтр по категории
    @GET("/api/materials/by-category/{categoryId}")
    Call<List<MaterialItem>> getMaterialsByCategory(@Path("categoryId") Long categoryId);




    //ХЕШТЕГИ
    @GET("/api/hashtags")
    Call<List<Hashtag>> getAllHashtags();

    @GET("/api/hashtags/search")
    Call<List<Hashtag>> searchHashtags(@Query("query") String query);

    @POST("/api/hashtags")
    Call<Hashtag> createHashtag(@Body Hashtag hashtag);

    @DELETE("/api/hashtags/{id}")
    Call<ResponseBody> deleteHashtag(@Path("id") Long id);




    //Категории
    @GET("/api/categories")
    Call<List<Category>> getAllCategories();
}
