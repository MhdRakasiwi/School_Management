package com.school.School_Management.service;

import com.school.School_Management.retrofit.ExternalApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import retrofit2.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExternalDataService {
    private final ExternalApiClient externalApiClient;

    public List<Map<String, Object>> getExternalPosts() throws IOException {
        Response<List<Map<String, Object>>> response = externalApiClient.getPosts().execute();
        if (response.isSuccessful()) {
            return response.body();
        }
        throw new IOException("Failed to fetch external data: " + response.errorBody().string());
    }
}
