package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddMaps extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        TextInputLayout textInputLayoutArrivee = findViewById(R.id.textInputLayoutArrivee);
        TextInputEditText editTextArrivee = findViewById(R.id.editTextArrivee);

        textInputLayoutArrivee.setEndIconOnClickListener(v -> {
            startActivity(new Intent(this, Maps.class));
        });
    }
}
