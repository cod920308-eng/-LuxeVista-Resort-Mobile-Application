package com.example.luxevistaresort;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ServiceBookingActivity extends AppCompatActivity {

    public static final String EXTRA_SERVICE_ID       = "service_id";
    public static final String EXTRA_SERVICE_NAME     = "service_name";
    public static final String EXTRA_SERVICE_CATEGORY = "service_category";
    public static final String EXTRA_SERVICE_PRICE    = "service_price";
    public static final String EXTRA_SERVICE_DURATION = "service_duration";

    private TextView       tvServiceName, tvServicePrice,
            tvServiceDuration, tvServiceCategory,
            tvSelectedDate, tvSelectedTime;
    private MaterialButton btnConfirm;

    private String selectedDate = "";
    private String selectedTime = "";
    private String serviceId, serviceName, serviceCategory,
            servicePrice, serviceDuration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_booking);

        serviceId       = getIntent().getStringExtra(EXTRA_SERVICE_ID);
        serviceName     = getIntent().getStringExtra(EXTRA_SERVICE_NAME);
        serviceCategory = getIntent().getStringExtra(EXTRA_SERVICE_CATEGORY);
        servicePrice    = getIntent().getStringExtra(EXTRA_SERVICE_PRICE);
        serviceDuration = getIntent().getStringExtra(EXTRA_SERVICE_DURATION);

        tvServiceName     = findViewById(R.id.tv_booking_service_name);
        tvServicePrice    = findViewById(R.id.tv_booking_service_price);
        tvServiceDuration = findViewById(R.id.tv_booking_service_duration);
        tvServiceCategory = findViewById(R.id.tv_service_category_label);
        tvSelectedDate    = findViewById(R.id.tv_selected_date);
        tvSelectedTime    = findViewById(R.id.tv_selected_time);
        btnConfirm        = findViewById(R.id.btn_confirm_service);

        ImageButton btnBack = findViewById(R.id.btn_back);

        tvServiceName.setText(serviceName);
        tvServicePrice.setText(servicePrice);
        tvServiceDuration.setText(serviceDuration);
        tvServiceCategory.setText(serviceCategory);

        btnBack.setOnClickListener(v -> finish());
        findViewById(R.id.ll_date_picker).setOnClickListener(v -> showDatePicker());
        findViewById(R.id.ll_time_picker).setOnClickListener(v -> showTimePicker());
        btnConfirm.setOnClickListener(v -> confirmReservation());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    selectedDate = String.format("%02d/%02d/%04d", day, month + 1, year);
                    tvSelectedDate.setText(selectedDate);
                    tvSelectedDate.setTextColor(
                            getResources().getColor(R.color.text_primary, null));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this,
                android.R.style.Theme_Holo_Dialog,
                (view, hour, minute) -> {
                    String amPm = hour >= 12 ? "PM" : "AM";
                    int h12 = hour % 12 == 0 ? 12 : hour % 12;
                    selectedTime = String.format("%02d:%02d %s", h12, minute, amPm);
                    tvSelectedTime.setText(selectedTime);
                    tvSelectedTime.setTextColor(
                            getResources().getColor(R.color.text_primary, null));
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false).show();
    }

    private void confirmReservation() {
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show(); return;
        }
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show(); return;
        }

        Map<String, Object> booking = new HashMap<>();
        booking.put("userId",          SessionManager.getCurrentUserId());
        booking.put("userEmail",       SessionManager.getCurrentEmail());
        booking.put("serviceId",       serviceId);
        booking.put("serviceName",     serviceName);
        booking.put("serviceCategory", serviceCategory);
        booking.put("servicePrice",    servicePrice);
        booking.put("serviceDuration", serviceDuration);
        booking.put("bookingDate",     selectedDate);
        booking.put("bookingTime",     selectedTime);
        booking.put("status",          "Confirmed");
        booking.put("createdAt",       System.currentTimeMillis());
        booking.put("type",            "SERVICE");

        btnConfirm.setEnabled(false);
        btnConfirm.setText("Processing...");

        FirebaseFirestore.getInstance()
                .collection("service_bookings")
                .add(booking)
                .addOnSuccessListener(ref -> {
                    // ── Service reservation notification ──
                    NotificationHelper.showNotification(
                            this,
                            "🛎️ Service Reserved",
                            "You have reserved " + serviceName + " on " + selectedDate +
                                    " at " + selectedTime + ". We look forward to serving you!"
                    );

                    Toast.makeText(this, "Reservation confirmed! 🎉", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("CONFIRM RESERVATION");
                });
    }
}