package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;

import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ListeCovoiturageActivity extends AppCompatActivity implements CovoiturageAdapter.OnItemClickListener {

    private CovoiturageAdapter covoiturageAdapter;
    private RecyclerView recyclerView;
    private TextView textSource;
    private TextView textDestination;
    private TextView textDate;

    private final MicroServiceApi microserviceApi;

    {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(MicroServiceApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
                .client(client)
                .build();
        microserviceApi = retrofit.create(MicroServiceApi.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_covoiturage);

        recyclerView = findViewById(R.id.recyclerViewClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        covoiturageAdapter = new CovoiturageAdapter(java.util.Collections.emptyList(), this);
        covoiturageAdapter.setOnItemClickListener(this);
        recyclerView.setAdapter(covoiturageAdapter);

        String source = getIntent().getStringExtra("SOURCE") != null ? getIntent().getStringExtra("SOURCE") : "defaultSource";
        String destination = getIntent().getStringExtra("DESTINATION") != null ? getIntent().getStringExtra("DESTINATION") : "defaultDestination";
        String date = getIntent().getStringExtra("DATE") != null ? getIntent().getStringExtra("DATE") : "defaultDate";

        textSource = findViewById(R.id.Source);
        textDestination = findViewById(R.id.Destination);
        textDate = findViewById(R.id.Date);

        textSource.setText(source);
        textDestination.setText(destination);
        textDate.setText(date);

        fetchAndDisplayCovoiturages(source, destination, date);

        ImageView iconBack = findViewById(R.id.iconBack);
        iconBack.setOnClickListener(v -> {
            long userId = getIntent().getLongExtra("USER_ID", -1);
            Intent result = new Intent();
            result.putExtra("USER_ID", userId);
            result.putExtra("SOURCE", source);
            result.putExtra("DESTINATION", destination);
            result.putExtra("DATE", date);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    @Override
    public void onItemClick(Covoiturage covoiturage) {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra("covoiturage", covoiturage);
        intent.putExtra("USER_ID", userId);
        Log.e("id ", "user id: " + userId);
        startActivity(intent);
    }

    private void fetchAndDisplayCovoiturages(String source, String destination, String date) {
        String baseUrl = MicroServiceApi.BASE_URL + "/driver/covsddd/";
        String url = baseUrl + "?depart=" + source + "&destination=" + destination + "&date=" + date;
        Call<List<Covoiturage>> call = microserviceApi.getFilteredCovoiturages(url);

        call.enqueue(new Callback<List<Covoiturage>>() {
            @Override
            public void onResponse(Call<List<Covoiturage>> call, Response<List<Covoiturage>> response) {
                if (response.isSuccessful()) {
                    List<Covoiturage> covoituragesList = response.body();
                    if (covoituragesList != null) {
                        Log.d("Liste", "Received " + covoituragesList.size() + " covoiturages");
                        covoiturageAdapter.setFilteredData(covoituragesList);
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
