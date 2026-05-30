package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.GsonBuilder;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ListeDriversActivity extends AppCompatActivity {

    private DriverAdapter driverAdapter;
    private RecyclerView recyclerView;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_drivers);
        setUpBottomNavigationView();

        recyclerView = findViewById(R.id.recyclerViewDrivers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        driverAdapter = new DriverAdapter(Collections.emptyList());
        recyclerView.setAdapter(driverAdapter);

        Button listeDriversButton = findViewById(R.id.listeDriversButton);
        listeDriversButton.setOnClickListener(v -> fetchAndDisplayDrivers());
    }

    private void fetchAndDisplayDrivers() {
        Call<List<ClientDTO>> call = microserviceApi.getDrivers();
        call.enqueue(new Callback<List<ClientDTO>>() {
            @Override
            public void onResponse(Call<List<ClientDTO>> call, Response<List<ClientDTO>> response) {
                if (response.isSuccessful()) {
                    List<ClientDTO> driversList = response.body();
                    if (driversList != null) {
                        driverAdapter = new DriverAdapter(driversList);
                        recyclerView.setAdapter(driverAdapter);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                } else {
                    Log.e("ListeDriversActivity", "Échec de la récupération des conducteurs: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<ClientDTO>> call, Throwable t) {
                Log.e("ListeDriversActivity", "Erreur: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.liste_driver);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.Acceuil) {
                Intent intent = new Intent(this, Interface_admin.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.liste_driver) {
                Intent intent = new Intent(this, ListeDriversActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.liste_client) {
                Intent intent = new Intent(this, ListeClientsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.carpooling) {
                Intent intent = new Intent(this, ListCovAdmin.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.profile_image) {
                Intent intent = new Intent(this, Profil_Admin.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
