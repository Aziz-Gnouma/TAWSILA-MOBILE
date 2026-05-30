package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class NotificationListActivity extends AppCompatActivity {

    private NotificationAdapter notificationAdapter;
    private final List<Notification> notifications = new ArrayList<>();
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_list);

        RecyclerView recyclerView = findViewById(R.id.notificationRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationAdapter = new NotificationAdapter(notifications);
        recyclerView.setAdapter(notificationAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference().child("notifications");

        handleFcmNotification(getIntent());
        setUpBottomNavigationView();
        fetchMessages();
    }

    private void fetchMessages() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                notifications.clear();
                for (DataSnapshot messageSnapshot : snapshot.getChildren()) {
                    String title = messageSnapshot.child("title").getValue(String.class);
                    String body = messageSnapshot.child("body").getValue(String.class);
                    if (title != null && body != null) {
                        updateNotificationList(new Notification(title, body));
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                error.toException().printStackTrace();
            }
        });
    }

    private void updateNotificationList(Notification newNotification) {
        notifications.add(newNotification);
        notificationAdapter.notifyDataSetChanged();
    }

    private void handleFcmNotification(Intent intent) {
        if (intent == null) return;
        String title = intent.getStringExtra("title");
        String body = intent.getStringExtra("body");
        if (title != null && body != null) {
            updateNotificationList(new Notification(title, body));
        }
    }

    private void setUpBottomNavigationView() {
        long userId = getIntent().getLongExtra("USER_ID", -1);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_chat);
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
                Intent intent = new Intent(this, Profil.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }
}
