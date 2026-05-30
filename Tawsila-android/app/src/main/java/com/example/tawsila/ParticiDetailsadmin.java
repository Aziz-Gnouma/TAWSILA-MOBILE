package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ParticiDetailsadmin extends AppCompatActivity {

    private final MicroServiceApi microServiceApi = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MicroServiceApi.class);

    private ParticipantAdapter participantAdapter;
    private RecyclerView participantRecyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_cov);

        long covoiturageId = getIntent().getLongExtra("COVOITURAGE_ID", -1);

        participantRecyclerView = findViewById(R.id.participantsRecyclerView);
        participantRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        participantAdapter = new ParticipantAdapter(Collections.emptyList());
        participantRecyclerView.setAdapter(participantAdapter);

        if (covoiturageId != -1L) {
            fetchParticipantsForCovoiturage(covoiturageId);
        }
        setUpBottomNavigationView();
    }

    private void fetchParticipantsForCovoiturage(long covoiturageId) {
        ApiParticipation participationApi = new Retrofit.Builder()
                .baseUrl(ApiParticipation.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiParticipation.class);

        Call<List<ParticipationRequest>> call = participationApi.getParticipantsForCovoiturage(covoiturageId);
        call.enqueue(new Callback<List<ParticipationRequest>>() {
            @Override
            public void onResponse(Call<List<ParticipationRequest>> call, Response<List<ParticipationRequest>> response) {
                if (response.isSuccessful()) {
                    List<ParticipationRequest> participantsList = response.body();
                    if (participantsList != null) {
                        fetchParticipantsDetails(participantsList);
                    }
                } else {
                    Log.e("DetailsActivity", "Échec de récupération des participants: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<ParticipationRequest>> call, Throwable t) {
                Log.e("DetailsActivity", "Erreur: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }

    private void fetchParticipantsDetails(List<ParticipationRequest> participantsList) {
        List<UserDTO> participantDetailsList = new ArrayList<>();
        int totalParticipants = participantsList.size();
        int[] participantsProcessed = {0};

        for (ParticipationRequest participant : participantsList) {
            long userId = participant.getClientID();
            Log.d("DetailsActivity", "UserID : " + userId);

            Call<UserDTO> userCall = microServiceApi.getUserInfo(userId);
            userCall.enqueue(new Callback<UserDTO>() {
                @Override
                public void onResponse(Call<UserDTO> call, Response<UserDTO> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        UserDTO userDTO = response.body();
                        participantDetailsList.add(userDTO);
                        Log.d("DetailsActivity", "Nom de l'utilisateur : " + userDTO.getName());
                    } else {
                        Log.e("DetailsActivity", "Échec de récupération des détails de l'utilisateur: " + response.code());
                    }
                    participantsProcessed[0]++;
                    if (participantsProcessed[0] == totalParticipants) {
                        showParticipants(participantDetailsList);
                    }
                }

                @Override
                public void onFailure(Call<UserDTO> call, Throwable t) {
                    Log.e("DetailsActivity", "Erreur lors de la récupération des détails de l'utilisateur: " + t.getMessage());
                    t.printStackTrace();
                    participantsProcessed[0]++;
                    if (participantsProcessed[0] == totalParticipants) {
                        showParticipants(participantDetailsList);
                    }
                }
            });
        }
    }

    private void showParticipants(List<UserDTO> participantsList) {
        participantAdapter = new ParticipantAdapter(participantsList);
        participantRecyclerView.setAdapter(participantAdapter);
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
