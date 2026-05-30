package com.example.tawsila;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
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

public class profil_image extends AppCompatActivity {

    private ImageView imgProfile;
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
        setContentView(R.layout.profil_image);

        imgProfile = findViewById(R.id.profile_image);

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

        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> {
            long userId = getIntent().getLongExtra("USER_ID", -1);
            String role = getIntent().getStringExtra("name");
            Log.e("YourTag", "User ID: " + userId);

            if (imgProfile.getDrawable() != null) {
                uploadImage(userId, selectedImageUri);
                navigateByRole(role, userId);
            } else {
                Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
            }
        });

        Button ignorer = findViewById(R.id.Ignorer);
        ignorer.setOnClickListener(v -> {
            String role = getIntent().getStringExtra("name");
            long userId = getIntent().getLongExtra("USER_ID", -1);
            navigateByRole(role, userId);
        });
    }

    private void navigateByRole(String role, long userId) {
        if ("DRIVER".equals(role)) {
            Intent intent = new Intent(this, Interface_driver.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        } else if ("CLIENT".equals(role)) {
            Intent intent = new Intent(this, Interface_client.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        } else if ("ADMIN".equals(role)) {
            Intent intent = new Intent(this, Interface_admin.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        }
    }

    private void uploadImage(long userId, Uri fileUri) {
        if (selectedImageUri == null) {
            Log.e("profil_image", "Please select an image first");
            return;
        }
        InputStream inputStream = null;
        try {
            inputStream = getContentResolver().openInputStream(fileUri);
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

    private static final int READ_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 123;
}
