package com.example.tawsila;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Base64;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DetailActivity extends AppCompatActivity {

    private ApiParticipation apiParticipation;
    private Button confirmerButton;
    private Covoiturage covoiturage;
    private MapView map;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_covoiturage_detail);

        apiParticipation = RetrofitClient.getClient(ApiParticipation.BASE_URL).create(ApiParticipation.class);

        confirmerButton = findViewById(R.id.confirmButton);
        confirmerButton.setOnClickListener(v -> {
            confirmerButton.setEnabled(false);
            postConfirmation();
        });

        covoiturage = getIntent().getParcelableExtra("covoiturage");

        if (covoiturage != null) {
            updateUI(covoiturage);

            ImageView iconBack = findViewById(R.id.iconBack);
            iconBack.setOnClickListener(v -> {
                long userId = getIntent().getLongExtra("USER_ID", -1);
                Intent result = new Intent();
                result.putExtra("USER_ID", userId);
                setResult(RESULT_OK, result);
                finish();
            });
        }

        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue(getPackageName());
        map = findViewById(R.id.mapView);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(7.0);
        map.getController().setCenter(new GeoPoint(34.0, 9.0)); // Tunisia center
        displayRoute();

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("id ", "user id: " + userId);
    }

    private void updateUI(Covoiturage covoiturage) {
        TextView departTextView = findViewById(R.id.departTextView);
        departTextView.setText("Depart: " + (covoiturage.getDepart() != null ? covoiturage.getDepart() : ""));

        TextView destinationTextView = findViewById(R.id.destinationTextView);
        destinationTextView.setText("Destination: " + (covoiturage.getDestination() != null ? covoiturage.getDestination() : ""));

        long userId = covoiturage.getDriver();
        Call<UserDTO> call = microserviceApi.getUserInfo(userId);
        call.enqueue(new Callback<UserDTO>() {
            @Override
            public void onResponse(Call<UserDTO> call, retrofit2.Response<UserDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserDTO user = response.body();
                    TextView nameTextView = findViewById(R.id.driverName);
                    nameTextView.setText(user.getName() != null ? user.getName() : "");

                    ImageView profileImageView = findViewById(R.id.profile_image);
                    handleProfileImage(profileImageView, user.getProfileImage());
                }
            }

            @Override
            public void onFailure(Call<UserDTO> call, Throwable t) {
                Log.e("DetailActivity", "Failed to fetch user: " + t.getMessage());
            }
        });
    }

    private void handleProfileImage(ImageView imageView, Object profileImage) {
        if (profileImage instanceof byte[]) {
            byte[] bytes = (byte[]) profileImage;
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            imageView.setImageBitmap(bitmap);
        } else if (profileImage instanceof String) {
            byte[] decodedBytes = Base64.decode((String) profileImage, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            imageView.setImageBitmap(bitmap);
        }
    }

    private void postConfirmation() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("id", "user id: " + userId);

        ParticipationRequest participationRequest = new ParticipationRequest(
                "2", userId, covoiturage != null ? covoiturage.getId() : 0, 1);

        String jsonBody = new Gson().toJson(participationRequest);
        Log.d("Confirmation", "API Method: POST\nAPI Body: " + jsonBody);

        String baseUrl = MicroServiceApi.BASE_URLF + "/participation";
        String dynamicUrl = baseUrl + "?clientID=" + participationRequest.getClientID()
                + "&carpoolingID=" + participationRequest.getCarpoolingID()
                + "&etat=" + participationRequest.getEtat();
        Log.d("api", "API :\n" + dynamicUrl);

        Call<ResponseBody> call = apiParticipation.postReservation(dynamicUrl);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, retrofit2.Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("Confirmation", "Confirmation successful.");
                    showToast("Confirmation successful");
                    Intent intent = new Intent(DetailActivity.this, ListeReservationActivity.class);
                    intent.putExtra("USER_ID", userId);
                    startActivity(intent);
                    finish();
                } else {
                    handleFailure(response);
                }
                confirmerButton.setEnabled(true);
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                handleException(t);
                confirmerButton.setEnabled(true);
            }
        });
    }

    private void showToast(final String message) {
        runOnUiThread(() -> Toast.makeText(DetailActivity.this, message, Toast.LENGTH_SHORT).show());
    }

    private void handleFailure(retrofit2.Response<ResponseBody> response) {
        Log.e("Confirmation", "Confirmation failed. HTTP status code: " + response.code());
        showToast("Confirmation failed. Check logs for details");
    }

    private void handleException(Throwable e) {
        Log.e("Confirmation", "Confirmation failed", e);
        Log.e("Confirmation", "Error message: " + (e.getMessage() != null ? e.getMessage() : "Unknown error"));
        showToast("Confirmation failed. Check logs for details");
    }

    private void displayRoute() {
        if (covoiturage == null) return;
        String depart = covoiturage.getDepart() != null ? covoiturage.getDepart() : "";
        String destination = covoiturage.getDestination() != null ? covoiturage.getDestination() : "";

        new AsyncTask<String, Void, List<GeoPoint>>() {
            @Override
            protected List<GeoPoint> doInBackground(String... params) {
                try {
                    return getRouteCoordinates(params[0], params[1]);
                } catch (Exception e) {
                    Log.e("displayRoute", "Error in displaying route.", e);
                    return new ArrayList<>();
                }
            }

            @Override
            protected void onPostExecute(List<GeoPoint> routeCoordinates) {
                Log.e("displayRoute", "Route coordinates " + routeCoordinates);
                if (!routeCoordinates.isEmpty()) {
                    Polyline polyline = new Polyline();
                    polyline.setColor(Color.BLUE);
                    polyline.setWidth(15f);
                    for (GeoPoint point : routeCoordinates) {
                        polyline.addPoint(point);
                    }
                    map.getOverlays().add(polyline);
                    addMarker(routeCoordinates.get(0), "Departure", "Start Point");
                    addMarker(routeCoordinates.get(routeCoordinates.size() - 1), "Destination", "End Point");
                    BoundingBox boundingBox = BoundingBox.fromGeoPoints(routeCoordinates);
                    map.zoomToBoundingBox(boundingBox, true);
                } else {
                    Log.e("displayRoute", "Route coordinates are empty or not available.");
                    showToast("Failed to retrieve route coordinates.");
                }
            }
        }.execute(depart, destination);
    }

    private List<GeoPoint> getRouteCoordinates(String source, String destination) {
        try {
            GeoPoint sourcePoint = getCoordinates(source);
            GeoPoint destinationPoint = getCoordinates(destination);
            Log.e("displayRoute", " " + sourcePoint);
            Log.e("displayRoute", " " + destinationPoint);

            if (sourcePoint.getLatitude() == 0.0 && sourcePoint.getLongitude() == 0.0) {
                throw new IllegalArgumentException("Invalid source coordinates");
            }
            if (destinationPoint.getLatitude() == 0.0 && destinationPoint.getLongitude() == 0.0) {
                throw new IllegalArgumentException("Invalid destination coordinates");
            }

            // Using OSRM — free, no API key required
            String url = "https://router.project-osrm.org/route/v1/driving/"
                    + sourcePoint.getLongitude() + "," + sourcePoint.getLatitude() + ";"
                    + destinationPoint.getLongitude() + "," + destinationPoint.getLatitude()
                    + "?overview=full&geometries=polyline";

            Log.d("RouteURL", "OSRM Request URL: " + url);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> chain.proceed(
                            chain.request().newBuilder()
                                    .header("User-Agent", getClass().getPackage().getName())
                                    .build()))
                    .build();
            Request request = new Request.Builder().url(url).build();
            Response response = client.newCall(request).execute();

            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response.code());

            String responseBody = response.body() != null ? response.body().string() : null;
            Log.d("OSRMResponse", "Response Body: " + responseBody);

            if (responseBody != null && !responseBody.isEmpty()) {
                Gson gson = new Gson();
                OsrmRouteResponse osrmResponse = gson.fromJson(responseBody, OsrmRouteResponse.class);
                String encodedPolyline = "";
                if (osrmResponse.routes != null && !osrmResponse.routes.isEmpty()) {
                    encodedPolyline = osrmResponse.routes.get(0).geometry;
                }
                List<LatLng> decodedLatLngs = PolyUtil.decode(encodedPolyline);
                List<GeoPoint> geoPointsList = new ArrayList<>();
                for (LatLng latLng : decodedLatLngs) {
                    geoPointsList.add(new GeoPoint(latLng.latitude, latLng.longitude));
                }
                Log.d("GeoPoints", "GeoPoints: " + geoPointsList);
                return geoPointsList;
            } else {
                throw new IOException("Empty response body");
            }
        } catch (Exception e) {
            Log.e("getRoute", "Error retrieving route coordinates", e);
            return new ArrayList<>();
        }
    }

    private static final java.util.Map<String, GeoPoint> CITY_COORDS = new java.util.HashMap<String, GeoPoint>() {{
        put("tunis",    new GeoPoint(36.8190, 10.1658));
        put("sousse",   new GeoPoint(35.8256, 10.6369));
        put("sfax",     new GeoPoint(34.7400, 10.7600));
        put("bizerte",  new GeoPoint(37.2744,  9.8739));
        put("nabeul",   new GeoPoint(36.4561, 10.7376));
        put("kairouan", new GeoPoint(35.6781, 10.0963));
        put("monastir", new GeoPoint(35.7643, 10.8113));
        put("gabes",    new GeoPoint(33.8831, 10.0982));
        put("ariana",   new GeoPoint(36.8665, 10.1647));
        put("gafsa",    new GeoPoint(34.4250,  8.7842));
        put("beja",     new GeoPoint(36.7256,  9.1817));
        put("jendouba", new GeoPoint(36.5011,  8.7757));
        put("tozeur",   new GeoPoint(33.9197,  8.1335));
        put("tataouine",new GeoPoint(32.9294, 10.4517));
        put("mahdia",   new GeoPoint(35.5047, 11.0622));
        put("hammamet", new GeoPoint(36.4000, 10.6167));
    }};

    private GeoPoint getCoordinates(String address) {
        // Try local city lookup first (fast, no network)
        String key = address.trim().toLowerCase();
        if (CITY_COORDS.containsKey(key)) {
            return CITY_COORDS.get(key);
        }
        // Fallback to Nominatim
        try {
            String encodedAddress = Uri.encode(address);
            String nominatimUrl = "https://nominatim.openstreetmap.org/search?q=" + encodedAddress + "&format=json&limit=1";

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(nominatimUrl)
                    .header("User-Agent", getPackageName())
                    .header("Accept-Language", "fr")
                    .build();
            Response response = client.newCall(request).execute();

            String responseBody = response.body() != null ? response.body().string() : null;
            if (responseBody != null) {
                JSONArray jsonArray = new JSONArray(responseBody);
                if (jsonArray.length() > 0) {
                    double lat = jsonArray.getJSONObject(0).getDouble("lat");
                    double lon = jsonArray.getJSONObject(0).getDouble("lon");
                    return new GeoPoint(lat, lon);
                }
            }
        } catch (Exception e) {
            Log.e("getCoordinates", "Exception for address: " + address, e);
        }
        return new GeoPoint(0.0, 0.0);
    }

    private void addMarker(GeoPoint geoPoint, String title, String snippet) {
        Marker marker = new Marker(map);
        marker.setPosition(geoPoint);
        marker.setTitle(title);
        marker.setSnippet(snippet);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
    }

    static class OsrmRouteResponse {
        List<OsrmRoute> routes;
    }

    static class OsrmRoute {
        String geometry;
    }
}
