package com.example.tawsila;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Url;

public interface ApiParticipation {

    String BASE_URL = "http://192.168.56.1:8080";

    @POST
    Call<ResponseBody> postReservation(@Url String url);

    @GET
    Call<ResponseBody> getFilteredReservations(@Url String url);

    @GET("/p/participants/cov/{covoiturageId}")
    Call<List<ParticipationRequest>> getParticipantsForCovoiturage(@Path("covoiturageId") long covoiturageId);
}
