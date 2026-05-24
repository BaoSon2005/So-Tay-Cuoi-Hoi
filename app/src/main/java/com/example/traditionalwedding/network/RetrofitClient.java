package com.example.traditionalwedding.network;

import com.example.traditionalwedding.utils.Constants;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static volatile WeddingApiService weddingApiService;
    private static volatile OpenWeatherApiService openWeatherApiService;

    private RetrofitClient() {
    }

    public static WeddingApiService getWeddingApiService() {
        if (weddingApiService == null) {
            synchronized (RetrofitClient.class) {
                if (weddingApiService == null) {
                    weddingApiService = createRetrofit(Constants.API_BASE_URL)
                            .create(WeddingApiService.class);
                }
            }
        }
        return weddingApiService;
    }

    public static OpenWeatherApiService getOpenWeatherApiService() {
        if (openWeatherApiService == null) {
            synchronized (RetrofitClient.class) {
                if (openWeatherApiService == null) {
                    openWeatherApiService = createRetrofit(Constants.OPEN_WEATHER_BASE_URL)
                            .create(OpenWeatherApiService.class);
                }
            }
        }
        return openWeatherApiService;
    }

    private static Retrofit createRetrofit(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}
