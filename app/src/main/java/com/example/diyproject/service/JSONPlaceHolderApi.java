package com.example.diyproject.service;

import com.example.diyproject.service.classes.*;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.Map;
public interface JSONPlaceHolderApi {

    //  МАТЕРИАЛЫ
    @GET("/api/materials")
    Call<List<Material>> getAllMaterials();

    @GET("/api/materials/{id}")
    Call<Material> getMaterialById(@Path("id") Long id);

    @PUT("/api/materials/{id}")
    Call<Material> updateMaterial(@Path("id") Long id, @Body Material material);

    @DELETE("/api/materials/{id}")
    Call<ResponseBody> deleteMaterial(@Path("id") Long id);

    @GET("/api/materials/search")
    Call<List<Material>> searchMaterials(@Query("query") String query);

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


    //КАТЕГОРИИ
    @GET("/api/categories")
    Call<List<Category>> getAllCategories();

    @POST("/api/categories")
    Call<Category> createCategory(@Body Category category);

    @DELETE("/api/categories/{id}")
    Call<ResponseBody> deleteCategory(@Path("id") Long id);

    @GET("/api/categories/with-materials")
    Call<List<Category>> getCategoriesWithMaterials();


    //ИНСТРУКЦИИ
    @GET("/api/instructions")
    Call<List<Instruction>> getAllInstructions();

    @GET("/api/instructions/{id}")
    Call<Instruction> getInstructionById(@Path("id") Long id);

    @POST("/api/instructions")
    Call<Instruction> createInstruction(@Body Instruction instruction);

    @PUT("/api/instructions/{id}")
    Call<Instruction> updateInstruction(@Path("id") Long id, @Body Instruction instruction);

    @DELETE("/api/instructions/{id}")
    Call<ResponseBody> deleteInstruction(@Path("id") Long id);



    //ШАГИ ИНСТРУКЦИИ
    @POST("/api/steps")
    Call<InstructionStep> createStep(@Query("instructionId") Long instructionId, @Body InstructionStep step);

    @GET("/api/steps")
    Call<List<InstructionStep>> getAllSteps();

    @PUT("/api/steps/{id}")
    Call<InstructionStep> updateStep(@Path("id") Long id, @Body InstructionStep step);

    @DELETE("/api/steps/{id}")
    Call<ResponseBody> deleteStep(@Path("id") Long id);


    //ПОЛЬЗОВАТЕЛЬ
    @GET("/api/users/{id}")
    Call<User> getUserById(@Path("id") Long id);

    @GET("/api/users/{id}")
    Call<User> getUserById(@Path("id") Long id, @Query("viewerId") Long viewerId);

    @PUT("/api/users/{id}")
    Call<User> updateUser(@Path("id") Long id, @Body User user);

    @GET("/api/users/by-username/{username}")
    Call<User> getUserByUsername(@Path("username") String username);

    //Материалы пользователя
    @GET("/api/users/{userId}/materials")
    Call<List<Material>> getUserMaterials(@Path("userId") Long userId);


    // Материалы пользователя по категории
    @GET("/api/users/{userId}/materials/by-category/{categoryId}")
    Call<List<Material>> getUserMaterialsByCategory(
            @Path("userId") Long userId,
            @Path("categoryId") Long categoryId);

    // Категории материалов конкретного пользователя
    @GET("/api/users/{userId}/categories/with-materials")
    Call<List<Category>> getUserCategoriesWithMaterials(@Path("userId") Long userId);

    @POST("/api/users/{userId}/materials")
    Call<Material> createMaterialForUser(@Path("userId") Long userId, @Body Material material);

    @POST("/api/users/{userId}/materials/{materialId}")
    Call<ResponseBody> addMaterialToUser(@Path("userId") Long userId, @Path("materialId") Long materialId);
    @DELETE("/api/users/{userId}/materials/{materialId}")
    Call<ResponseBody> removeMaterialFromUser(@Path("userId") Long userId, @Path("materialId") Long materialId);

    // Инструкции пользователя
    @GET("/api/users/{userId}/instructions")
    Call<List<Instruction>> getUserInstructions(@Path("userId") Long userId);

    @POST("/api/users/{userId}/instructions")
    Call<Instruction> createInstructionForUser(@Path("userId") Long userId, @Body Instruction instruction);
    @POST("/api/users/{userId}/instructions/{instructionId}")
    Call<ResponseBody> addInstructionToUser(@Path("userId") Long userId, @Path("instructionId") Long instructionId);
    @DELETE("/api/users/{userId}/instructions/{instructionId}")
    Call<ResponseBody> removeInstructionFromUser(@Path("userId") Long userId, @Path("instructionId") Long instructionId);

    // Авторизация
    @POST("/api/users/login")
    Call<User> login(@Body Map<String, String> body);

    // Поиск
    @GET("/api/instructions/search")
    Call<List<Instruction>> searchInstructions(@Query("query") String query);

    // АЛЬБОМЫ
    @GET("/api/albums/user/{userId}")
    Call<List<Album>> getUserAlbums(@Path("userId") Long userId);

    @POST("/api/albums/user/{userId}")
    Call<Album> createAlbum(@Path("userId") Long userId, @Body Album album);

    @POST("/api/albums/{albumId}/instructions/{instructionId}")
    Call<ResponseBody> addInstructionToAlbum(@Path("albumId") Long albumId, @Path("instructionId") Long instructionId);

    @DELETE("/api/albums/{albumId}/instructions/{instructionId}")
    Call<ResponseBody> removeInstructionFromAlbum(@Path("albumId") Long albumId, @Path("instructionId") Long instructionId);

    @GET("/api/albums/{albumId}/instructions")
    Call<List<Instruction>> getAlbumInstructions(@Path("albumId") Long albumId);

    @DELETE("/api/albums/{id}")
    Call<ResponseBody> deleteAlbum(@Path("id") Long id);

    // ПОДПИСКИ
    @POST("/api/subscriptions/{followerId}/follow/{followingId}")
    Call<ResponseBody> followUser(@Path("followerId") Long followerId, @Path("followingId") Long followingId);

    @DELETE("/api/subscriptions/{followerId}/follow/{followingId}")
    Call<ResponseBody> unfollowUser(@Path("followerId") Long followerId, @Path("followingId") Long followingId);

    @GET("/api/subscriptions/{followerId}/is-subscribed/{followingId}")
    Call<Boolean> isSubscribed(@Path("followerId") Long followerId, @Path("followingId") Long followingId);
}