package com.example.tawsila;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class driver_trajet extends AppCompatActivity {

    private EditText editDepart;
    private EditText editDestination;
    private EditText editPrice;
    private EditText editDate;
    private EditText editPlace;
    private EditText editPhone;
    private EditText editBagage;
    private EditText editMarque;
    private EditText editHeureDepart;
    private EditText editHeureArrivee;
    private AutoCompleteTextView sourceAutoCompleteTextView;
    private AutoCompleteTextView destinationAutoCompleteTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.driver_trajet);

        editDepart = findViewById(R.id.editDepart);
        editDestination = findViewById(R.id.editDestination);
        editPrice = findViewById(R.id.editPrice);
        editDate = findViewById(R.id.editDate);
        editPlace = findViewById(R.id.editPlace);
        editPhone = findViewById(R.id.editPhone);
        editBagage = findViewById(R.id.editBagage);
        editMarque = findViewById(R.id.editMarque);
        editHeureDepart = findViewById(R.id.editheureDepart);
        editHeureArrivee = findViewById(R.id.editheureArrivee);

        setUpBottomNavigationView();

        sourceAutoCompleteTextView = findViewById(R.id.editDepart);
        destinationAutoCompleteTextView = findViewById(R.id.editDestination);

        new FetchCitiesTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

        editDate.setOnClickListener(v -> showDatePicker());
        editHeureDepart.setOnClickListener(v -> showTimePicker(editHeureDepart));
        editHeureArrivee.setOnClickListener(v -> showTimePicker(editHeureArrivee));

        Button btnAddCovoiturage = findViewById(R.id.buttonAjouterCours);
        btnAddCovoiturage.setOnClickListener(v -> {
            String depart = sourceAutoCompleteTextView.getText().toString().trim();
            String destination = destinationAutoCompleteTextView.getText().toString().trim();
            String priceStr = editPrice.getText().toString().trim();
            String date = editDate.getText().toString().trim();
            String placeStr = editPlace.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String bagage = editBagage.getText().toString().trim();
            String marque = editMarque.getText().toString().trim();
            String heureDepart = editHeureDepart.getText().toString().trim();
            String heureArrive = editHeureArrivee.getText().toString().trim();

            if (!depart.isEmpty() && !destination.isEmpty() && !phone.isEmpty() && !bagage.isEmpty() && !marque.isEmpty()) {
                try {
                    int price = Integer.parseInt(priceStr);
                    int place = Integer.parseInt(placeStr);

                    JSONObject covoiturageData = new JSONObject();
                    covoiturageData.put("driver", getIntent().getLongExtra("USER_ID", 0));
                    covoiturageData.put("depart", depart);
                    covoiturageData.put("destination", destination);
                    covoiturageData.put("price", price);
                    covoiturageData.put("date", date);
                    covoiturageData.put("place", String.valueOf(place));
                    covoiturageData.put("phone", phone);
                    covoiturageData.put("bagage", bagage);
                    covoiturageData.put("marque", marque);
                    covoiturageData.put("heureDepart", heureDepart);
                    covoiturageData.put("heureArrive", heureArrive);

                    String url = MicroServiceApi.BASE_URL + "/driver/covoiturages";
                    Log.d("COVOITURAGE_DATA : ", covoiturageData.toString());

                    JsonObjectRequest request = new JsonObjectRequest(
                            Request.Method.POST, url, covoiturageData,
                            response -> {
                                long userId = getIntent().getLongExtra("USER_ID", -1);
                                Toast.makeText(this, "Covoiturage ajouté avec succès!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(this, Interface_driver.class);
                                intent.putExtra("USER_ID", userId);
                                startActivity(intent);
                            },
                            error -> {
                                if (error.networkResponse != null) {
                                    int statusCode = error.networkResponse.statusCode;
                                    String data = new String(error.networkResponse.data, Charset.defaultCharset());
                                    Toast.makeText(this, "Erreur lors de l'ajout du covoiturage: Status code " + statusCode + ", Data: " + data, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this, "Erreur lors de l'ajout du covoiturage: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                    );
                    Volley.newRequestQueue(this).add(request);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Veuillez remplir tous les champs!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Veuillez remplir tous les champs!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar currentDate = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(Calendar.YEAR, year);
            selectedDate.set(Calendar.MONTH, month);
            selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            editDate.setText(dateFormat.format(selectedDate.getTime()));
        }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker(EditText editText) {
        Calendar currentTime = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            Calendar selectedTime = Calendar.getInstance();
            selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedTime.set(Calendar.MINUTE, minute);
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            editText.setText(timeFormat.format(selectedTime.getTime()));
        }, currentTime.get(Calendar.HOUR_OF_DAY), currentTime.get(Calendar.MINUTE), true).show();
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_Add);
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
                Intent intent = new Intent(getApplicationContext(), Profil.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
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
                while ((line = reader.readLine()) != null) response.append(line);

                JSONObject json = new JSONObject(response.toString());
                JSONArray elements = json.getJSONArray("elements");
                List<String> cities = new ArrayList<>();
                for (int i = 0; i < elements.length(); i++) {
                    String cityName = elements.getJSONObject(i).getJSONObject("tags").optString("name:fr");
                    if (!cityName.isEmpty()) cities.add(cityName);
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
                sourceAutoCompleteTextView.setAdapter(new ArrayAdapter<>(driver_trajet.this, android.R.layout.simple_dropdown_item_1line, result));
                destinationAutoCompleteTextView.setAdapter(new ArrayAdapter<>(driver_trajet.this, android.R.layout.simple_dropdown_item_1line, result));
                sourceAutoCompleteTextView.setThreshold(1);
                destinationAutoCompleteTextView.setThreshold(1);
            } else {
                Toast.makeText(driver_trajet.this, "Failed to fetch cities", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
