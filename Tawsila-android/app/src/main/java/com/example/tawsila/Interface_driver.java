package com.example.tawsila;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Arrays;
import java.util.List;

public class Interface_driver extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseApp.initializeApp(this);
        FirebaseMessaging.getInstance().subscribeToTopic("driver_notifications");

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_interface_driver);
        setUpBottomNavigationView();
        setUpFirebaseMessaging();

        drawerLayout = findViewById(R.id.drawer_layout);

        setContentView(R.layout.activity_interface_driver);
        setUpBottomNavigationView();

        drawerLayout = findViewById(R.id.drawer_layout);

        List<ImageItem> imageList = Arrays.asList(
                new ImageItem(R.drawable.ic_launcher_foreground, "Image 1"),
                new ImageItem(R.drawable.ic_launcher_foreground, "Image 2"),
                new ImageItem(R.drawable.ic_launcher_foreground, "Image 3"),
                new ImageItem(R.drawable.ic_launcher_foreground, "Image 3"),
                new ImageItem(R.drawable.ic_launcher_foreground, "Image 3")
        );
    }

    private void setUpFirebaseMessaging() {
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String title = intent != null ? intent.getStringExtra("title") : null;
                String body = intent != null ? intent.getStringExtra("body") : null;
                Toast.makeText(context, "Notification Received: " + title + " - " + body, Toast.LENGTH_SHORT).show();
            }
        };
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(receiver, new IntentFilter("notification_received"));
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_home);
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
                Intent intent = new Intent(this, Profil_Driver.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
