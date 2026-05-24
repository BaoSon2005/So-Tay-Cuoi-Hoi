package com.example.traditionalwedding.network;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.example.traditionalwedding.models.BudgetItem;
import com.example.traditionalwedding.models.Guest;
import com.example.traditionalwedding.models.Task;
import com.example.traditionalwedding.utils.Constants;
import com.example.traditionalwedding.utils.CountdownHelper;
import com.example.traditionalwedding.utils.LocalDataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Response;

public final class WeddingRepository {

    public interface RepositoryCallback<T> {
        void onSuccess(T data);

        void onError(String message);
    }

    private static volatile WeddingRepository instance;

    private final WeddingApiService weddingApiService;
    private final OpenWeatherApiService openWeatherApiService;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private WeddingRepository() {
        weddingApiService = RetrofitClient.getWeddingApiService();
        openWeatherApiService = RetrofitClient.getOpenWeatherApiService();
    }

    public static WeddingRepository getInstance() {
        if (instance == null) {
            synchronized (WeddingRepository.class) {
                if (instance == null) {
                    instance = new WeddingRepository();
                }
            }
        }
        return instance;
    }

    public void registerCoupleCode(
            @NonNull Context context,
            @NonNull RepositoryCallback<ApiModels.CoupleCodeResponse> callback
    ) {
        String ownCode = LocalDataStore.getOwnCoupleCode(context);
        enqueue(
                weddingApiService.registerCoupleCode(new ApiModels.CoupleCodeRequest(ownCode, "Android")),
                callback
        );
    }

    public void linkCouple(
            @NonNull Context context,
            @NonNull String partnerCode,
            @NonNull RepositoryCallback<ApiModels.CoupleLinkResponse> callback
    ) {
        String ownCode = LocalDataStore.getOwnCoupleCode(context);
        enqueue(weddingApiService.linkCouple(new ApiModels.CoupleLinkRequest(ownCode, partnerCode)), callback);
    }

    public void disconnectCouple(
            @NonNull Context context,
            @NonNull RepositoryCallback<ApiModels.SimpleResponse> callback
    ) {
        enqueue(
                weddingApiService.disconnectCouple(new ApiModels.CoupleDisconnectRequest(
                        LocalDataStore.getOwnCoupleCode(context),
                        LocalDataStore.getPartnerCode(context),
                        LocalDataStore.getSharedWeddingId(context)
                )),
                callback
        );
    }

    public void syncWeddingDate(
            @NonNull Context context,
            @NonNull String weddingDateIso,
            @NonNull RepositoryCallback<ApiModels.SimpleResponse> callback
    ) {
        enqueue(
                weddingApiService.syncWeddingDate(new ApiModels.WeddingDateSyncRequest(
                        LocalDataStore.getOwnCoupleCode(context),
                        LocalDataStore.getSharedWeddingId(context),
                        weddingDateIso
                )),
                callback
        );
    }

    public void fetchWeddingDate(
            @NonNull Context context,
            @NonNull RepositoryCallback<ApiModels.WeddingDateSyncResponse> callback
    ) {
        enqueue(weddingApiService.fetchWeddingDate(LocalDataStore.getOwnCoupleCode(context)), callback);
    }

    public void syncChecklist(
            @NonNull Context context,
            @NonNull List<Task> tasks,
            @NonNull RepositoryCallback<ApiModels.SimpleResponse> callback
    ) {
        List<ApiModels.TaskPayload> payloads = new ArrayList<>();
        for (Task task : tasks) {
            payloads.add(new ApiModels.TaskPayload(task));
        }
        enqueue(
                weddingApiService.syncChecklist(new ApiModels.ChecklistSyncRequest(
                        LocalDataStore.getOwnCoupleCode(context),
                        LocalDataStore.getSharedWeddingId(context),
                        payloads
                )),
                callback
        );
    }

    public void fetchChecklist(
            @NonNull Context context,
            @NonNull RepositoryCallback<List<ApiModels.TaskPayload>> callback
    ) {
        weddingApiService.fetchChecklist(LocalDataStore.getOwnCoupleCode(context))
                .enqueue(new retrofit2.Callback<ApiModels.ChecklistSyncResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiModels.ChecklistSyncResponse> call,
                            @NonNull Response<ApiModels.ChecklistSyncResponse> response
                    ) {
                        ApiModels.ChecklistSyncResponse body = response.body();
                        if (response.isSuccessful() && body != null) {
                            callback.onSuccess(body.tasks == null ? new ArrayList<>() : body.tasks);
                        } else {
                            callback.onError(buildHttpError(response));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.ChecklistSyncResponse> call, @NonNull Throwable throwable) {
                        callback.onError(buildNetworkError(throwable));
                    }
                });
    }

    public void syncGuests(
            @NonNull Context context,
            @NonNull List<Guest> guests,
            @NonNull RepositoryCallback<ApiModels.SimpleResponse> callback
    ) {
        List<ApiModels.GuestPayload> payloads = new ArrayList<>();
        for (Guest guest : guests) {
            payloads.add(new ApiModels.GuestPayload(guest));
        }
        enqueue(
                weddingApiService.syncGuests(new ApiModels.GuestsSyncRequest(
                        LocalDataStore.getOwnCoupleCode(context),
                        LocalDataStore.getSharedWeddingId(context),
                        payloads
                )),
                callback
        );
    }

    public void fetchGuests(
            @NonNull Context context,
            @NonNull RepositoryCallback<List<Guest>> callback
    ) {
        weddingApiService.fetchGuests(LocalDataStore.getOwnCoupleCode(context))
                .enqueue(new retrofit2.Callback<ApiModels.GuestsSyncResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiModels.GuestsSyncResponse> call,
                            @NonNull Response<ApiModels.GuestsSyncResponse> response
                    ) {
                        ApiModels.GuestsSyncResponse body = response.body();
                        if (!response.isSuccessful() || body == null) {
                            callback.onError(buildHttpError(response));
                            return;
                        }
                        List<Guest> guests = new ArrayList<>();
                        if (body.guests != null) {
                            for (ApiModels.GuestPayload payload : body.guests) {
                                guests.add(payload.toGuest());
                            }
                        }
                        callback.onSuccess(guests);
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.GuestsSyncResponse> call, @NonNull Throwable throwable) {
                        callback.onError(buildNetworkError(throwable));
                    }
                });
    }

    public void syncBudget(
            @NonNull Context context,
            @NonNull List<BudgetItem> items,
            @NonNull RepositoryCallback<ApiModels.SimpleResponse> callback
    ) {
        List<ApiModels.BudgetPayload> payloads = new ArrayList<>();
        for (BudgetItem item : items) {
            payloads.add(new ApiModels.BudgetPayload(item));
        }
        enqueue(
                weddingApiService.syncBudget(new ApiModels.BudgetSyncRequest(
                        LocalDataStore.getOwnCoupleCode(context),
                        LocalDataStore.getSharedWeddingId(context),
                        payloads
                )),
                callback
        );
    }

    public void fetchBudget(
            @NonNull Context context,
            @NonNull RepositoryCallback<List<BudgetItem>> callback
    ) {
        weddingApiService.fetchBudget(LocalDataStore.getOwnCoupleCode(context))
                .enqueue(new retrofit2.Callback<ApiModels.BudgetSyncResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiModels.BudgetSyncResponse> call,
                            @NonNull Response<ApiModels.BudgetSyncResponse> response
                    ) {
                        ApiModels.BudgetSyncResponse body = response.body();
                        if (!response.isSuccessful() || body == null) {
                            callback.onError(buildHttpError(response));
                            return;
                        }
                        List<BudgetItem> budgetItems = new ArrayList<>();
                        if (body.items != null) {
                            for (ApiModels.BudgetPayload payload : body.items) {
                                budgetItems.add(payload.toBudgetItem());
                            }
                        }
                        callback.onSuccess(budgetItems);
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.BudgetSyncResponse> call, @NonNull Throwable throwable) {
                        callback.onError(buildNetworkError(throwable));
                    }
                });
    }

    public void fetchWeddingWeather(
            @NonNull String weddingDateIso,
            @NonNull RepositoryCallback<ApiModels.WeatherInfo> callback
    ) {
        if (Constants.OPEN_WEATHER_API_KEY.trim().isEmpty()) {
            mainHandler.postDelayed(() -> callback.onSuccess(createMockWeather(weddingDateIso)), 200);
            return;
        }

        openWeatherApiService.getForecast(
                Constants.DEFAULT_WEATHER_LATITUDE,
                Constants.DEFAULT_WEATHER_LONGITUDE,
                Constants.OPEN_WEATHER_API_KEY,
                "metric",
                "vi"
        ).enqueue(new retrofit2.Callback<ApiModels.OpenWeatherForecastResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiModels.OpenWeatherForecastResponse> call,
                    @NonNull Response<ApiModels.OpenWeatherForecastResponse> response
            ) {
                ApiModels.OpenWeatherForecastResponse body = response.body();
                if (!response.isSuccessful() || body == null || body.list == null || body.list.isEmpty()) {
                    callback.onError(buildHttpError(response));
                    return;
                }
                callback.onSuccess(findClosestForecast(weddingDateIso, body.list));
            }

            @Override
            public void onFailure(@NonNull Call<ApiModels.OpenWeatherForecastResponse> call, @NonNull Throwable throwable) {
                callback.onError(buildNetworkError(throwable));
            }
        });
    }

    private <T> void enqueue(@NonNull Call<T> call, @NonNull RepositoryCallback<T> callback) {
        call.enqueue(new retrofit2.Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                T body = response.body();
                if (response.isSuccessful() && body != null) {
                    callback.onSuccess(body);
                } else {
                    callback.onError(buildHttpError(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable throwable) {
                callback.onError(buildNetworkError(throwable));
            }
        });
    }

    private ApiModels.WeatherInfo findClosestForecast(String weddingDateIso, List<ApiModels.ForecastItem> items) {
        long targetMillis = CountdownHelper.getWeddingTimeMillis(weddingDateIso);
        ApiModels.ForecastItem closest = items.get(0);
        long bestDistance = Math.abs((closest.dt * 1000L) - targetMillis);
        for (ApiModels.ForecastItem item : items) {
            long distance = Math.abs((item.dt * 1000L) - targetMillis);
            if (distance < bestDistance) {
                bestDistance = distance;
                closest = item;
            }
        }

        double temperature = closest.main == null ? 0 : closest.main.temp;
        String description = "Dự báo thời tiết";
        if (closest.weather != null && !closest.weather.isEmpty()) {
            String fromApi = closest.weather.get(0).description;
            if (fromApi != null && !fromApi.trim().isEmpty()) {
                description = capitalize(fromApi.trim());
            }
        }
        return new ApiModels.WeatherInfo(
                temperature,
                description,
                "OpenWeatherMap - " + Constants.DEFAULT_WEATHER_CITY,
                false
        );
    }

    private ApiModels.WeatherInfo createMockWeather(String weddingDateIso) {
        int seed = Math.abs(weddingDateIso.hashCode());
        double temperature = 24 + (seed % 8);
        String[] states = new String[]{
                "Nắng nhẹ, thuận lợi cho lễ cưới",
                "Có mây, thời tiết dễ chịu",
                "Mưa nhỏ rải rác, nên chuẩn bị ô",
                "Trời quang, phù hợp đón khách"
        };
        return new ApiModels.WeatherInfo(
                temperature,
                states[seed % states.length],
                "Dữ liệu mô phỏng - " + Constants.DEFAULT_WEATHER_CITY,
                true
        );
    }

    private String buildHttpError(Response<?> response) {
        return "Máy chủ trả về mã " + response.code() + ".";
    }

    private String buildNetworkError(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return "Không kết nối được máy chủ.";
        }
        return "Không kết nối được máy chủ: " + message;
    }

    private String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }
}
