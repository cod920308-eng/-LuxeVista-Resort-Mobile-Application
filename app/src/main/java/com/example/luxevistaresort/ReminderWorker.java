package com.example.luxevistaresort;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context ctx, @NonNull WorkerParameters params) {
        super(ctx, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        if (!SessionManager.isLoggedIn()) return Result.success();

        // Get tomorrow's date string
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        String tomorrowStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(tomorrow.getTime());

        String userId = SessionManager.getCurrentUserId();

        // Check bookings due tomorrow
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .whereEqualTo("userId", userId)
                .whereEqualTo("checkIn", tomorrowStr)
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String roomName = doc.getString("roomName");
                        NotificationHelper.showNotification(
                                getApplicationContext(),
                                "⏰ Check-in Tomorrow!",
                                "Reminder: Your stay at " + roomName +
                                        " begins tomorrow. We can't wait to welcome you!"
                        );
                    }
                });

        // Check service reservations due tomorrow
        FirebaseFirestore.getInstance()
                .collection("serviceBookings")
                .whereEqualTo("userId", userId)
                .whereEqualTo("bookingDate", tomorrowStr)
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String serviceName = doc.getString("serviceName");
                        NotificationHelper.showNotification(
                                getApplicationContext(),
                                "🛎️ Service Tomorrow!",
                                "Reminder: Your " + serviceName +
                                        " reservation is scheduled for tomorrow."
                        );
                    }
                });

        return Result.success();
    }
}