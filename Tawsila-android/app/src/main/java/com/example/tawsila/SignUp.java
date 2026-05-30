package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.GsonBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SignUp extends AppCompatActivity {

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
        setContentView(R.layout.activity_sign_up);

        TextInputLayout nameLayout = findViewById(R.id.name);
        TextInputLayout emailLayout = findViewById(R.id.email);
        TextInputLayout passwordLayout = findViewById(R.id.password);
        TextInputLayout repasswordLayout = findViewById(R.id.repassword);
        Spinner spinnerGender = findViewById(R.id.spinnerGender);
        Button goButton = findViewById(R.id.register);
        Button loginButton = findViewById(R.id.Login);

        String[] genderArray = getResources().getStringArray(R.array.gender_options);
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genderArray);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        goButton.setOnClickListener(v -> {
            String name = nameLayout.getEditText() != null ? nameLayout.getEditText().getText().toString() : "";
            String email = emailLayout.getEditText() != null ? emailLayout.getEditText().getText().toString() : "";
            String password = passwordLayout.getEditText() != null ? passwordLayout.getEditText().getText().toString() : "";
            String repassword = repasswordLayout.getEditText() != null ? repasswordLayout.getEditText().getText().toString() : "";
            String gender = spinnerGender.getSelectedItem().toString();

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.setError("Enter a valid email address");
                return;
            } else {
                emailLayout.setError(null);
            }

            if (!password.equals(repassword)) {
                repasswordLayout.setError("Passwords do not match");
                return;
            } else {
                repasswordLayout.setError(null);
            }

            UserDTO newUserDTO = new UserDTO(name, email, password, null, gender);
            Call<okhttp3.ResponseBody> registerCall = microserviceApi.registerUser(newUserDTO);

            registerCall.enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Log.d("Registration", "Registration successful");
                    } else {
                        try {
                            String errorBody = response.errorBody() != null ? response.errorBody().string() : "";
                            Log.e("Registration", "Registration failed: " + errorBody);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Log.e("Registration", "Registration failed: " + t.getMessage());
                    t.printStackTrace();
                }
            });

            startActivity(new Intent(this, Login.class));
        });

        loginButton.setOnClickListener(v -> startActivity(new Intent(this, Login.class)));
    }
}
