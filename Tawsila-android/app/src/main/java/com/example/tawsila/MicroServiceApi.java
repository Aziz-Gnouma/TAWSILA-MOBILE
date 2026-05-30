package com.example.tawsila;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface MicroServiceApi {

    String BASE_URL = "http://192.168.56.1:8080";
    String BASE_URLF = "http://192.168.56.1:8080";

    @POST("/auth/register")
    Call<ResponseBody> registerUser(@Body UserDTO userDTO);

    @POST("/auth/token")
    Call<Map<String, Object>> getToken(@Body AuthRequest authRequest);

    @GET("/auth/validate")
    Call<ResponseBody> validateToken(@Query("token") String token);

    @GET("/auth/admin")
    Call<ResponseBody> getAdminEndpoint();

    @POST("/auth/upload_image/{id}")
    @Multipart
    Call<ResponseBody> setImageById(@Path("id") long id, @Part MultipartBody.Part file);

    @GET("/auth/{id}")
    Call<UserDTO> getUserInfo(@Path("id") long userId);

    @PUT("/auth/{id}")
    Call<ResponseBody> updateUser(@Path("id") long userId, @Body UserDTO updatedUser);

    @GET("/auth/drivers")
    Call<List<ClientDTO>> getDrivers();

    @DELETE("/auth/{id}")
    Call<ResponseBody> deleteUserById(@Path("id") long userId);

    @PUT("/auth/{id}/toggle-active")
    Call<Map<String, Object>> toggleUserActive(@Path("id") long userId);

    @GET("/auth/clients")
    Call<List<ClientDTO>> getClients();

    @GET("/driver/covoiturages")
    Call<List<Covoiturage>> getCovs();

    @GET
    Call<List<Covoiturage>> getFilteredCovoiturages(@Url String url);

    @GET
    Call<List<Reservation>> getFilteredReservations(@Url String url);

    @GET
    Call<Covoiturage> getCovoiturageDetails(@Url String url);

    @DELETE
    Call<ResponseBody> deleteCovoiturage(@Url String url);

    @GET
    Call<UserDTO> getParticipantInfo(@Url String url);

    @PUT
    Call<Reservation> UpdateReservations(@Url String url);

    @POST
    Call<Reservation> sendEmail(@Url String url);

    @DELETE
    Call<Reservation> DeleteReservations(@Url String url);
}
