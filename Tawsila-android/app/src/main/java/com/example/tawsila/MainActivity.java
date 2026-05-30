package com.example.tawsila;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Pair;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_SCREEN = 5000;
    private Animation topAnim;
    private Animation bottomAnim;
    private TextView logo;
    private TextView slogan;
    private ImageView image;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_main);

        topAnim = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnim = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);

        image = findViewById(R.id.imageView);
        logo = findViewById(R.id.textView);
        slogan = findViewById(R.id.textView2);

        image.startAnimation(topAnim);
        logo.startAnimation(bottomAnim);
        slogan.startAnimation(bottomAnim);

        new Handler().postDelayed(() -> {
            Intent intent = new Intent(this, Login.class);

            @SuppressWarnings("unchecked")
            Pair<View, String>[] pairs = new Pair[]{
                    Pair.create((View) image, "logo_image"),
                    Pair.create((View) logo, "logo_text")
            };

            ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(this, pairs);
            startActivity(intent, options.toBundle());
            finish();
        }, SPLASH_SCREEN);
    }
}
