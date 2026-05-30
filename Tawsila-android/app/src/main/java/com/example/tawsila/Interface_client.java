package com.example.tawsila;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.FirebaseApp;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class Interface_client extends AppCompatActivity {

    private EditText editTextDate;
    private AutoCompleteTextView sourceAutoCompleteTextView;
    private AutoCompleteTextView destinationAutoCompleteTextView;
    private Button buttonRecherche;

    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_interface_client);
        setUpBottomNavigationView();

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("id", "user id: " + userId);

        editTextDate = findViewById(R.id.editTextDate);
        buttonRecherche = findViewById(R.id.buttonRecherche);
        sourceAutoCompleteTextView = findViewById(R.id.editTextSource);
        destinationAutoCompleteTextView = findViewById(R.id.editTextDestination);

        editTextDate.setHintTextColor(Color.WHITE);

        new FetchCitiesTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

        sourceAutoCompleteTextView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCity = sourceAutoCompleteTextView.getAdapter().getItem(position).toString();
            Toast.makeText(this, "Selected city: " + selectedCity, Toast.LENGTH_SHORT).show();
        });

        destinationAutoCompleteTextView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCity = destinationAutoCompleteTextView.getAdapter().getItem(position).toString();
            Toast.makeText(this, "Selected city: " + selectedCity, Toast.LENGTH_SHORT).show();
        });

        buttonRecherche.setOnClickListener(v -> {
            String source = sourceAutoCompleteTextView.getText().toString();
            String destination = destinationAutoCompleteTextView.getText().toString();
            String date = editTextDate.getText().toString();
            navigateToNextActivity(source, destination, date);
        });

        editTextDate.setOnClickListener(v -> showDatePickerDialog());
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.bottom_home) {
                Intent intent = new Intent(this, Interface_client.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_trajet) {
                Intent intent = new Intent(this, ListeReservationActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_maps) {
                Intent intent = new Intent(this, Maps.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.bottom_chat) {
                Intent intent = new Intent(this, ChatBotActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("role", "CLIENT");
                startActivity(intent);
                return true;
            } else if (id == R.id.bottom_profil) {
                Intent intent = new Intent(this, Profil.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format("%02d-%02d-%04d", selectedDay, selectedMonth + 1, selectedYear);
                    editTextDate.setText(formattedDate);
                }, year, month, dayOfMonth);

        datePickerDialog.show();
    }

    private void navigateToNextActivity(String source, String destination, String date) {
        String currentDate = date.isEmpty() ? String.format("%02d-%02d-%04d",
                Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
                Calendar.getInstance().get(Calendar.MONTH) + 1,
                Calendar.getInstance().get(Calendar.YEAR)) : date;

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("id", "user id: " + userId);

        Intent intent = new Intent(this, ListeCovoiturageActivity.class);
        intent.putExtra("SOURCE", source);
        intent.putExtra("DESTINATION", destination);
        intent.putExtra("DATE", currentDate);
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        Intent intent = new Intent(this, Interface_client.class);
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
        finish();
    }

    private class FetchCitiesTask extends AsyncTask<Void, Void, List<String>> {

        @Override
        protected List<String> doInBackground(Void... params) {
            try {
                URL url = new URL("https://overpass-api.de/api/interpreter?data=%5Bout%3Ajson%5D%5Btimeout%3A25%5D%3Barea%5B%22ISO3166-1%22%3D%22TN%22%5D%5Badmin_level%3D2%5D-%3E.searchArea%3B(node%5B%22place%22%3D%22city%22%5D%28area.searchArea%29%3Bway%5B%22place%22%3D%22city%22%5D%28area.searchArea%29%3Brel%5B%22place%22%3D%22city%22%5D%28area.searchArea%29%3B%29%3Bout%20center%3B");
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                JSONObject json = new JSONObject(response.toString());
                JSONArray elements = json.getJSONArray("elements");
                List<String> cities = new ArrayList<>();
                for (int i = 0; i < elements.length(); i++) {
                    String cityName = elements.getJSONObject(i).getJSONObject("tags").optString("name:fr");
                    if (!cityName.isEmpty()) {
                        cities.add(cityName);
                    }
                }
                Log.d("FetchCitiesTask", "Cities: " + cities);
                return cities;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<String> result) {
            if (result != null) {
                sourceAutoCompleteTextView.setAdapter(new ArrayAdapter<>(Interface_client.this, android.R.layout.simple_dropdown_item_1line, result));
                destinationAutoCompleteTextView.setAdapter(new ArrayAdapter<>(Interface_client.this, android.R.layout.simple_dropdown_item_1line, result));
                sourceAutoCompleteTextView.setThreshold(1);
                destinationAutoCompleteTextView.setThreshold(1);
            } else {
                Toast.makeText(Interface_client.this, "Failed to fetch cities", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
