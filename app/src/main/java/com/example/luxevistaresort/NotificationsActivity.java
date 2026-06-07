package com.example.luxevistaresort;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        ImageView ivBack       = findViewById(R.id.iv_notif_back);
        LinearLayout container = findViewById(R.id.layout_notif_container);
        TextView tvEmpty       = findViewById(R.id.tv_notif_empty);

        ivBack.setOnClickListener(v -> finish());

        if (!SessionManager.isLoggedIn()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("Please login to view notifications");
            return;
        }

        // ← Removed orderBy to avoid composite index requirement
        FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereEqualTo("userId", SessionManager.getCurrentUserId())
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    // Sort manually by createdAt descending
                    java.util.List<QueryDocumentSnapshot> docs = new java.util.ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) docs.add(doc);
                    docs.sort((a, b) -> {
                        Long ta = a.getLong("createdAt");
                        Long tb = b.getLong("createdAt");
                        if (ta == null || tb == null) return 0;
                        return Long.compare(tb, ta);
                    });

                    for (QueryDocumentSnapshot doc : docs) {
                        View item = LayoutInflater.from(this)
                                .inflate(R.layout.item_notification, container, false);

                        TextView tvTitle   = item.findViewById(R.id.tv_notif_title);
                        TextView tvMessage = item.findViewById(R.id.tv_notif_message);
                        TextView tvTime    = item.findViewById(R.id.tv_notif_time);

                        tvTitle.setText(doc.getString("title") != null
                                ? doc.getString("title") : "LuxeVista");
                        tvMessage.setText(doc.getString("message") != null
                                ? doc.getString("message") : "");

                        Long ts = doc.getLong("createdAt");
                        if (ts != null) {
                            tvTime.setText(new SimpleDateFormat(
                                    "dd MMM yyyy, hh:mm a", Locale.getDefault())
                                    .format(new Date(ts)));
                        }

                        doc.getReference().update("read", true);
                        container.addView(item);
                    }
                })
                .addOnFailureListener(e -> {
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Failed to load notifications");
                    android.util.Log.e("NotificationsActivity",
                            "Failed: " + e.getMessage());
                });
    }
}