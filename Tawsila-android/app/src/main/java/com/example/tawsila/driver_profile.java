package com.example.tawsila;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.GsonBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import kotlin.Unit;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class driver_profile extends AppCompatActivity {

    private ImageView imgProfile;
    private TextView fullNameEditText;
    private EditText usernameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private Uri selectedImageUri;

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build();

    private final MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);

    private final ActivityResultLauncher<Intent> startForProfileImageResult =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                int resultCode = result.getResultCode();
                Intent data = result.getData();
                if (resultCode == Activity.RESULT_OK && data != null) {
                    Uri fileUri = data.getData();
                    selectedImageUri = fileUri;
                    imgProfile.setImageURI(fileUri);
                } else if (resultCode == ImagePicker.RESULT_ERROR) {
                    Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_driver_profile);

        long userId = getIntent().getLongExtra("USER_ID", -1);
        Log.e("YourTag", "userID: " + userId);

        imgProfile = findViewById(R.id.profile_image);
        fullNameEditText = findViewById(R.id.full_name);
        usernameEditText = findViewById(R.id.username);
        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);

        FloatingActionButton uploadButton = findViewById(R.id.floatingActionButton4);
        uploadButton.setOnClickListener(v ->
                ImagePicker.with(this)
                        .compress(1024)
                        .maxResultSize(1080, 1080)
                        .createIntent(intent -> {
                            startForProfileImageResult.launch(intent);
                            return Unit.INSTANCE;
                        })
        );

        Call<UserDTO> getUserInfoCall = microserviceApi.getUserInfo(userId);
        getUserInfoCall.enqueue(new Callback<UserDTO>() {
            @Override
            public void onResponse(Call<UserDTO> call, Response<UserDTO> response) {
                if (response.isSuccessful()) {
                    UserDTO user = response.body();
                    if (user != null) {
                        fullNameEditText.setText(user.getName());
                        usernameEditText.setText(user.getName());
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

        Button updateButton = findViewById(R.id.update);
        updateButton.setOnClickListener(v -> {
            String fullName = usernameEditText.getText().toString();
            String email = emailEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            if (selectedImageUri != null) {
                uploadImage(userId, selectedImageUri);
            }

            UserDTO updatedUser;
            if (!password.isEmpty()) {
                updatedUser = new UserDTO(fullName, email, password, null);
            } else {
                updatedUser = new UserDTO(fullName, email, null, null);
            }

            Call<okhttp3.ResponseBody> callUpdate = microserviceApi.updateUser(userId, updatedUser);
            callUpdate.enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(driver_profile.this, "User information updated successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(driver_profile.this, Profil.class);
                        intent.putExtra("USER_ID", userId);
                        startActivity(intent);
                    } else {
                        Toast.makeText(driver_profile.this, "Failed to update user information", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Toast.makeText(driver_profile.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        Button ignorer = findViewById(R.id.ignorer);
        ignorer.setOnClickListener(v -> {
            Intent intent = new Intent(this, Profil.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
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

    private void uploadImage(long userId, Uri fileUri) {
        if (selectedImageUri == null) {
            Log.e("profil_image", "Please select an image first");
            return;
        }
        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            if (inputStream != null) {
                byte[] byteArray = toByteArray(inputStream);
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), byteArray);
                MultipartBody.Part body = MultipartBody.Part.createFormData("file", "image_file", requestFile);

                Call<okhttp3.ResponseBody> call = microserviceApi.setImageById(userId, body);
                call.enqueue(new Callback<okhttp3.ResponseBody>() {
                    @Override
                    public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Log.i("profil_image", "Image uploaded successfully");
                        } else {
                            Log.e("profil_image", "Unsuccessful response: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                        Log.e("profil_image", "Error: " + t.getMessage());
                    }
                });
                inputStream.close();
            }
        } catch (Exception e) {
            Log.e("profil_image", "Invalid InputStream for selected image");
        }
    }

    private byte[] toByteArray(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[16384];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }
}
