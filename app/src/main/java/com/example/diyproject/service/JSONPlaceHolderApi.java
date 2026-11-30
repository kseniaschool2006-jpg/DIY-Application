package com.example.diyproject.service;

import com.example.diyproject.service.classes.Category;
import com.example.diyproject.service.classes.Hashtag;
import com.example.diyproject.service.classes.Material;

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
    Call<List<Material>> getAllMaterials();

    @GET("/api/materials/{id}")
    Call<Material> getMaterialById(@Path("id") Long id);

    @POST("/api/materials")
    Call<Material> createMaterial(@Body Material material);

    @PUT("/api/materials/{id}")
    Call<Material> updateMaterial(@Path("id") Long id, @Body Material material);

    @DELETE("/api/materials/{id}")
    Call<ResponseBody> deleteMaterial(@Path("id") Long id);


    // Поиск (название, описание, хештег)
    @GET("/api/materials/search")
    Call<List<Material>> searchMaterials(@Query("query") String query);

    // Фильтр по категории
    @GET("/api/materials/by-category/{categoryId}")
    Call<List<Material>> getMaterialsByCategory(@Path("categoryId") Long categoryId);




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
