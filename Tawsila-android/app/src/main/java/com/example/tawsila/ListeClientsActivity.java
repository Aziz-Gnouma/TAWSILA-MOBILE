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

public class ListeClientsActivity extends AppCompatActivity {

    private ClientAdapter clientAdapter;
    private RecyclerView recyclerView;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_clients);
        setUpBottomNavigationView();

        recyclerView = findViewById(R.id.recyclerViewClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        clientAdapter = new ClientAdapter(Collections.emptyList());
        recyclerView.setAdapter(clientAdapter);

        Button listeClientsButton = findViewById(R.id.listeClientsButton);
        listeClientsButton.setOnClickListener(v -> fetchAndDisplayDrivers());
    }

    private void fetchAndDisplayDrivers() {
        Call<List<ClientDTO>> call = microserviceApi.getClients();
        call.enqueue(new Callback<List<ClientDTO>>() {
            @Override
            public void onResponse(Call<List<ClientDTO>> call, Response<List<ClientDTO>> response) {
                if (response.isSuccessful()) {
                    List<ClientDTO> clientList = response.body();
                    if (clientList != null) {
                        clientAdapter = new ClientAdapter(clientList);
                        recyclerView.setAdapter(clientAdapter);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                } else {
                    Log.e("ListeDriversActivity", "Échec de la récupération des clients: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<ClientDTO>> call, Throwable t) {
                Log.e("ListeClientsActivity", "Erreur: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.liste_client);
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
