package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

public class DriverCovoiturageActivity extends AppCompatActivity implements CovoiturageDriverAdapter.OnItemClickListener {

    private CovoiturageDriverAdapter covoiturageDriverAdapter;
    private RecyclerView recyclerView;

    private final Retrofit retrofit;
    private final MicroServiceApi microserviceApi;

    {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();
        retrofit = new Retrofit.Builder()
                .baseUrl(MicroServiceApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
                .client(client)
                .build();
        microserviceApi = retrofit.create(MicroServiceApi.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.listcovoiturage_driver);

        recyclerView = findViewById(R.id.recyclerViewClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        covoiturageDriverAdapter = new CovoiturageDriverAdapter(Collections.emptyList(), this);
        covoiturageDriverAdapter.setOnItemClickListener(this);
        recyclerView.setAdapter(covoiturageDriverAdapter);

        fetchAndDisplayCovoiturages();

        ImageView iconBack = findViewById(R.id.iconBack);
        iconBack.setOnClickListener(v -> {
            long userId = getIntent().getLongExtra("USER_ID", -1);
            Intent intent = new Intent(this, Interface_driver.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("idNaim", String.valueOf(userId));
    }

    @Override
    public void onItemClick(Covoiturage covoiturage) {
        Log.d("ItemClick", "Item clicked! covoiturageId: " + covoiturage.getId());
        long userId = getIntent().getLongExtra("USER_ID", -1);
        Intent intent = new Intent(this, ReservationListDriver.class);
        intent.putExtra("COVOITURAGE_ID", covoiturage.getId());
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    @Override
    public void onAcceptRequest(Covoiturage covoiturage) {
        // Not yet implemented
    }

    @Override
    public void onDeleteCovoiturage(Covoiturage covoiturage) {
        // Not yet implemented
    }

    private void fetchAndDisplayCovoiturages() {
        long userid = getIntent().getLongExtra("USER_ID", 0);
        Log.e("idDriver", "user id: " + userid);
        String baseUrl = MicroServiceApi.BASE_URL + "/driver/covoituragesDriver/" + userid;
        Call<List<Covoiturage>> call = microserviceApi.getFilteredCovoiturages(baseUrl);

        call.enqueue(new Callback<List<Covoiturage>>() {
            @Override
            public void onResponse(Call<List<Covoiturage>> call, Response<List<Covoiturage>> response) {
                if (response.isSuccessful()) {
                    List<Covoiturage> covoituragesList = response.body();
                    if (covoituragesList != null) {
                        Log.d("Liste", "Received " + covoituragesList.size() + " covoiturages");
                        covoiturageDriverAdapter.setFilteredData(covoituragesList);
                        recyclerView.setVisibility(View.VISIBLE);
                    } else {
                        Log.e("Liste", "Response body is null");
                    }
                } else {
                    Log.e("Liste", "Failed to fetch filtered covoiturages: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Covoiturage>> call, Throwable t) {
                Log.e("Liste", "Error: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }
}
