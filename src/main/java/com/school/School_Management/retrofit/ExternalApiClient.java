package com.school.School_Management.retrofit;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import java.util.List;
import java.util.Map;

public interface ExternalApiClient {
    @GET("posts")
    Call<List<Map<String, Object>>> getPosts();

    @GET("posts/{id}")
    Call<Map<String, Object>> getPostById(@Path("id") Long id);
}
