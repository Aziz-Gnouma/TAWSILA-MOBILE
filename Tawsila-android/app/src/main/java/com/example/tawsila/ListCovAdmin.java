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

public class ListCovAdmin extends AppCompatActivity {

    private CovAdapter covAdapter;
    private RecyclerView recyclerView;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_cov);

        recyclerView = findViewById(R.id.recyclerViewCov);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        covAdapter = new CovAdapter(Collections.emptyList());
        recyclerView.setAdapter(covAdapter);

        Button listeCovoituragesButton = findViewById(R.id.listeCovoituragesButton);
        listeCovoituragesButton.setOnClickListener(v -> fetchAndDisplayCovoiturages());

        setUpBottomNavigationView();
    }

    private void fetchAndDisplayCovoiturages() {
        Call<List<Covoiturage>> call = microserviceApi.getCovs();
        call.enqueue(new Callback<List<Covoiturage>>() {
            @Override
            public void onResponse(Call<List<Covoiturage>> call, Response<List<Covoiturage>> response) {
                if (response.isSuccessful()) {
                    List<Covoiturage> covoituragesList = response.body();
                    if (covoituragesList != null) {
                        covAdapter = new CovAdapter(covoituragesList);
                        recyclerView.setAdapter(covAdapter);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                } else {
                    Log.e("ListeCovoiturage", "Échec de la récupération des covoiturages: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Covoiturage>> call, Throwable t) {
                Log.e("ListeCovoiturage", "Erreur: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.carpooling);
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
