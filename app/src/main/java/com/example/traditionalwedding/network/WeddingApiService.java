package com.example.traditionalwedding.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface WeddingApiService {

    @POST("couples/register-code")
    Call<ApiModels.CoupleCodeResponse> registerCoupleCode(@Body ApiModels.CoupleCodeRequest request);

    @POST("couples/link")
    Call<ApiModels.CoupleLinkResponse> linkCouple(@Body ApiModels.CoupleLinkRequest request);

    @POST("couples/disconnect")
    Call<ApiModels.SimpleResponse> disconnectCouple(@Body ApiModels.CoupleDisconnectRequest request);

    @POST("weddings/date")
    Call<ApiModels.SimpleResponse> syncWeddingDate(@Body ApiModels.WeddingDateSyncRequest request);

    @GET("weddings/{coupleCode}/date")
    Call<ApiModels.WeddingDateSyncResponse> fetchWeddingDate(@Path("coupleCode") String coupleCode);

    @POST("checklists/sync")
    Call<ApiModels.SimpleResponse> syncChecklist(@Body ApiModels.ChecklistSyncRequest request);

    @GET("checklists/{coupleCode}")
    Call<ApiModels.ChecklistSyncResponse> fetchChecklist(@Path("coupleCode") String coupleCode);

    @POST("guests/sync")
    Call<ApiModels.SimpleResponse> syncGuests(@Body ApiModels.GuestsSyncRequest request);

    @GET("guests/{coupleCode}")
    Call<ApiModels.GuestsSyncResponse> fetchGuests(@Path("coupleCode") String coupleCode);

    @POST("budgets/sync")
    Call<ApiModels.SimpleResponse> syncBudget(@Body ApiModels.BudgetSyncRequest request);

    @GET("budgets/{coupleCode}")
    Call<ApiModels.BudgetSyncResponse> fetchBudget(@Path("coupleCode") String coupleCode);
}
