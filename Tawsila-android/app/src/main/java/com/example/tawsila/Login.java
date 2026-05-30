package com.example.tawsila;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.GsonBuilder;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Login extends AppCompatActivity {

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);
    private SharedPreferences sharedPreferences;
    private static final String REMEMBER_ME_KEY = "rememberMe";
    private static final String USERNAME_KEY = "username";
    private static final String PASSWORD_KEY = "password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_login);

        sharedPreferences = getPreferences(Context.MODE_PRIVATE);

        TextInputLayout usernameLayout = findViewById(R.id.username);
        TextInputLayout passwordLayout = findViewById(R.id.password);
        TextInputEditText usernameEditText = usernameLayout.findViewById(R.id.editTextUsername);
        TextInputEditText passwordEditText = passwordLayout.findViewById(R.id.editTextPassword);
        CheckBox rememberMeCheckBox = findViewById(R.id.checkBoxRememberMe);

        if (sharedPreferences.getBoolean(REMEMBER_ME_KEY, false)) {
            usernameEditText.setText(sharedPreferences.getString(USERNAME_KEY, ""));
            passwordEditText.setText(sharedPreferences.getString(PASSWORD_KEY, ""));
            rememberMeCheckBox.setChecked(true);
        }

        Button loginButton = findViewById(R.id.goButton);
        loginButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            if (username.isEmpty()) {
                usernameLayout.setError("Enter a username");
                return;
            } else {
                usernameLayout.setError(null);
            }

            if (password.isEmpty()) {
                passwordLayout.setError("Passwords cannot be empty");
                return;
            } else {
                passwordLayout.setError(null);
            }

            AuthRequest authRequest = new AuthRequest(username, password);
            Call<Map<String, Object>> loginCall = microserviceApi.getToken(authRequest);

            loginCall.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful()) {
                        Map<String, Object> data = response.body();
                        Log.d("Login", "Response Map: " + data);

                        String token = data != null && data.get("token") instanceof String ? (String) data.get("token") : null;
                        Long userId = null;
                        if (data != null && data.get("userId") instanceof Number) {
                            userId = ((Number) data.get("userId")).longValue();
                        }

                        String role = null;
                        if (data != null && data.get("role") instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> roleData = (Map<String, Object>) data.get("role");
                            if (roleData != null && roleData.get("name") instanceof String) {
                                role = (String) roleData.get("name");
                            }
                        }
                        Log.d("Login", "Role: " + role);

                        if (token != null && userId != null) {
                            final long finalUserId = userId;
                            final String finalToken = token;
                            final String finalRole = role;

                            Call<UserDTO> getUserInfoCall = microserviceApi.getUserInfo(finalUserId);
                            getUserInfoCall.enqueue(new Callback<UserDTO>() {
                                @Override
                                public void onResponse(Call<UserDTO> call, Response<UserDTO> response) {
                                    if (response.isSuccessful()) {
                                        UserDTO user = response.body();

                                        if (rememberMeCheckBox.isChecked()) {
                                            Log.d("Login", "Remember Me is checked. Saving credentials.");
                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                            editor.putBoolean(REMEMBER_ME_KEY, true);
                                            editor.putString(USERNAME_KEY, username);
                                            editor.putString(PASSWORD_KEY, password);
                                            editor.apply();
                                        } else {
                                            Log.d("Login", "Remember Me is unchecked. Clearing credentials.");
                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                            editor.remove(REMEMBER_ME_KEY);
                                            editor.remove(USERNAME_KEY);
                                            editor.remove(PASSWORD_KEY);
                                            editor.apply();
                                        }

                                        if (user == null || user.getProfileImage() == null) {
                                            Intent intent = new Intent(Login.this, profil_image.class);
                                            intent.putExtra("USER_TOKEN", finalToken);
                                            intent.putExtra("USER_ID", finalUserId);
                                            intent.putExtra("name", finalRole);
                                            startActivity(intent);
                                        } else {
                                            if ("DRIVER".equals(finalRole)) {
                                                Intent intent = new Intent(Login.this, Interface_driver.class);
                                                intent.putExtra("USER_TOKEN", finalToken);
                                                intent.putExtra("USER_ID", finalUserId);
                                                startActivity(intent);
                                            } else if ("CLIENT".equals(finalRole)) {
                                                Intent intent = new Intent(Login.this, Interface_client.class);
                                                intent.putExtra("USER_TOKEN", finalToken);
                                                intent.putExtra("USER_ID", finalUserId);
                                                startActivity(intent);
                                            } else if ("ADMIN".equals(finalRole)) {
                                                Intent intent = new Intent(Login.this, Interface_admin.class);
                                                intent.putExtra("USER_TOKEN", finalToken);
                                                intent.putExtra("USER_ID", finalUserId);
                                                startActivity(intent);
                                            }
                                        }
                                    } else {
                                        Log.e("Login", "Failed to retrieve user information. Code: " + response.code());
                                        Log.e("Login", "Response: " + response.raw());
                                    }
                                }

                                @Override
                                public void onFailure(Call<UserDTO> call, Throwable t) {
                                    Log.e("Login", "Network error: " + t.getMessage(), t);
                                }
                            });
                        } else {
                            Log.e("Login", "Token or user ID not found in the response");
                        }
                    } else {
                        try {
                            String errorBody = response.errorBody() != null ? response.errorBody().string() : "";
                            Log.e("Login", "Login failed: " + errorBody);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (response.code() == 401) {
                            Toast.makeText(Login.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Log.e("Login", "Login failed: " + t.getMessage());
                    t.printStackTrace();
                }
            });
        });

        Button goSignupButton = findViewById(R.id.goSignup);
        goSignupButton.setOnClickListener(v -> startActivity(new Intent(this, SignUp.class)));
    }
}
