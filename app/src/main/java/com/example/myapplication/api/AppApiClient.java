package com.example.myapplication.api;

import java.util.concurrent.TimeUnit;

import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AppApiClient {

    private static AppApiService apiService;

    public static synchronized AppApiService getApiService() {
        if (apiService == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder httpClientBuilder = new OkHttpClient.Builder()
                    .connectTimeout(2, TimeUnit.SECONDS)
                    .readTimeout(3, TimeUnit.SECONDS)
                    .writeTimeout(3, TimeUnit.SECONDS)
                    .addInterceptor(loggingInterceptor);

            // Add Basic Authentication header if DB_USERNAME and DB_PASSWORD are set in DatabaseConfig
            if (!"your_username_here".equalsIgnoreCase(DatabaseConfig.DB_USERNAME)) {
                httpClientBuilder.addInterceptor(chain -> {
                    Request original = chain.request();
                    String credential = Credentials.basic(DatabaseConfig.DB_USERNAME, DatabaseConfig.DB_PASSWORD);
                    Request request = original.newBuilder()
                            .header("Authorization", credential)
                            .build();
                    return chain.proceed(request);
                });
            }

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(DatabaseConfig.getBaseUrl())
                    .client(httpClientBuilder.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(AppApiService.class);
        }
        return apiService;
    }
}
