package com.example.luxevistaresort;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // ← MUST be first
        setContentView(R.layout.activity_main);

        // Create notification channel
        NotificationHelper.createChannel(this);

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if      (id == R.id.nav_home)     selectedFragment = new HomeFragment();
            else if (id == R.id.nav_rooms)    selectedFragment = new RoomsFragment();
            else if (id == R.id.nav_services) selectedFragment = new ServicesFragment();
            else if (id == R.id.nav_bookings) selectedFragment = new BookingsFragment();
            else if (id == R.id.nav_profile)  selectedFragment = new ProfileFragment();

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });

        scheduleReminders();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void scheduleReminders() {
        PeriodicWorkRequest reminderWork =
                new PeriodicWorkRequest.Builder(ReminderWorker.class, 24, TimeUnit.HOURS)
                        .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "booking_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWork
        );
    }

    public void navigateToRooms()    { bottomNavigationView.setSelectedItemId(R.id.nav_rooms); }
    public void navigateToServices() { bottomNavigationView.setSelectedItemId(R.id.nav_services); }
    public void navigateToBookings() { bottomNavigationView.setSelectedItemId(R.id.nav_bookings); }
    public void navigateToProfile()  { bottomNavigationView.setSelectedItemId(R.id.nav_profile); }
}