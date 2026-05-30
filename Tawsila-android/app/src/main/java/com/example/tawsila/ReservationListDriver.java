package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.GsonBuilder;

import java.util.Collections;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ReservationListDriver extends AppCompatActivity implements ReservationDriverAdapter.OnItemClickListener {

    private ReservationDriverAdapter reservationDriverAdapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_reservations_driver);

        recyclerView = findViewById(R.id.recyclerViewClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long userId = getIntent().getLongExtra("USER_ID", -1);
        reservationDriverAdapter = new ReservationDriverAdapter(Collections.emptyList(), this, userId);
        reservationDriverAdapter.setOnItemClickListener(this);
        recyclerView.setAdapter(reservationDriverAdapter);

        Log.d("DriverReser", "onCreate called");

        setUpBottomNavigationView();
        fetchAndDisplayReservations();
    }

    @Override
    public void onItemClick(Reservation reservation) {
        // Handle item click
    }

    private void fetchAndDisplayReservations() {
        long covoiturageId = getIntent().getLongExtra("COVOITURAGE_ID", -1);
        Log.e("idCov", String.valueOf(covoiturageId));

        String baseUrl = MicroServiceApi.BASE_URLF + "/participationDriver/" + covoiturageId;
        Log.e("URL", "{" + baseUrl + "}");

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(MicroServiceApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
                .client(client)
                .build();

        MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);
        Call<List<Reservation>> call = microserviceApi.getFilteredReservations(baseUrl);

        call.enqueue(new Callback<List<Reservation>>() {
            @Override
            public void onResponse(Call<List<Reservation>> call, Response<List<Reservation>> response) {
                if (response.isSuccessful()) {
                    List<Reservation> reservationsList = response.body();
                    if (reservationsList != null) {
                        Log.d("Liste", "Received " + reservationsList.size() + " reservations");
                        reservationDriverAdapter.setFilteredData(reservationsList);
                        recyclerView.setVisibility(View.VISIBLE);
                    } else {
                        Log.e("Liste", "Response body is null");
                    }
                } else {
                    Log.e("Liste", "Failed to fetch filtered reservations: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Reservation>> call, Throwable t) {
                Log.e("Liste", "Error: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_trajet);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.bottom_home) {
                Intent intent = new Intent(this, Interface_driver.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_trajet) {
                Intent intent = new Intent(this, DriverCovoiturageActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_Add) {
                Intent intent = new Intent(this, driver_trajet.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_chat) {
                Intent intent = new Intent(this, ChatBotActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("role", "DRIVER");
                startActivity(intent);
                return true;
            } else if (id == R.id.bottom_profil) {
                Intent intent = new Intent(this, Profil_Driver.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
