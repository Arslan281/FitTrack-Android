package com.example.myapplication;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @GET("posts")
    Call<List<ApiPost>> getPosts(@Query("_limit") int limit);

    @POST("posts")
    Call<ApiPost> createPost(@Body ApiPost post);
}
