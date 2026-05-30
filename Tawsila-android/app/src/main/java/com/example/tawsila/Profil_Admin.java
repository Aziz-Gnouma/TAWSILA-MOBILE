package com.example.tawsila;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.GsonBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Profil_Admin extends AppCompatActivity {

    private ImageView imgProfile;
    private TextView fullNameEditText;
    private TextView emailEditText;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil_admin);

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("userId", "userID: " + userId);

        imgProfile = findViewById(R.id.profile_image);
        fullNameEditText = findViewById(R.id.full_name);
        emailEditText = findViewById(R.id.email);

        setUpBottomNavigationView();

        Call<UserDTO> getUserInfoCall = microserviceApi.getUserInfo(userId);
        getUserInfoCall.enqueue(new Callback<UserDTO>() {
            @Override
            public void onResponse(Call<UserDTO> call, Response<UserDTO> response) {
                if (response.isSuccessful()) {
                    UserDTO user = response.body();
                    if (user != null) {
                        fullNameEditText.setText(user.getName());
                        emailEditText.setText(user.getEmail());
                        handleProfileImage(user.getProfileImage());
                    }
                } else {
                    Log.e("YourTag", "Failed to retrieve user information. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<UserDTO> call, Throwable t) {
                Log.e("YourTag", "Network error: " + t.getMessage(), t);
            }
        });

        Button goUpdate = findViewById(R.id.goUpdate);
        goUpdate.setOnClickListener(v -> {
            Intent intent = new Intent(this, driver_profile.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        Button logoutButton = findViewById(R.id.logout);
        logoutButton.setOnClickListener(v -> {
            startActivity(new Intent(this, Login.class));
            finish();
        });
    }

    private void handleProfileImage(Object profileImage) {
        if (profileImage instanceof byte[]) {
            byte[] bytes = (byte[]) profileImage;
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            imgProfile.setImageBitmap(bitmap);
        } else if (profileImage instanceof String) {
            byte[] decodedBytes = Base64.decode((String) profileImage, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            imgProfile.setImageBitmap(bitmap);
        }
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.profile_image);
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
