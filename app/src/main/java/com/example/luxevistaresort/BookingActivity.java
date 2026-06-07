package com.example.luxevistaresort;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    private static final long              LKR_PRICE_PER_USD = 320;
    private static final SimpleDateFormat  DATE_FORMAT =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private EditText       etCheckIn, etCheckOut, etGuests, etSpecialRequests;
    private TextView       tvRoomName, tvRoomType, tvPriceLkr, tvTotalNights, tvTotalLkr;
    private ImageView      ivRoom, ivBack;
    private CardView       cardTotal;
    private MaterialButton btnConfirm;

    private String roomId, roomName, roomType, roomPrice, roomImageUrl;
    private long   priceLkr;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_room);

        if (!SessionManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to book", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db           = FirebaseFirestore.getInstance();
        roomId       = getIntent().getStringExtra("room_id");
        roomName     = getIntent().getStringExtra("room_name");
        roomType     = getIntent().getStringExtra("room_type");
        roomPrice    = getIntent().getStringExtra("room_price");
        roomImageUrl = getIntent().getStringExtra("room_image");

        initViews();
        setupRoomInfo();
        setupDatePickers();

        ivBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> confirmBooking());
    }

    private void initViews() {
        ivRoom            = findViewById(R.id.iv_booking_room);
        ivBack            = findViewById(R.id.iv_back);
        tvRoomName        = findViewById(R.id.tv_booking_room_name);
        tvRoomType        = findViewById(R.id.tv_booking_room_type);
        tvPriceLkr        = findViewById(R.id.tv_price_lkr);
        etCheckIn         = findViewById(R.id.et_check_in);
        etCheckOut        = findViewById(R.id.et_check_out);
        etGuests          = findViewById(R.id.et_guests);
        etSpecialRequests = findViewById(R.id.et_special_requests);
        cardTotal         = findViewById(R.id.card_total);
        tvTotalNights     = findViewById(R.id.tv_total_nights);
        tvTotalLkr        = findViewById(R.id.tv_total_lkr);
        btnConfirm        = findViewById(R.id.btn_confirm_booking);
    }

    private void setupRoomInfo() {
        tvRoomName.setText(roomName);
        tvRoomType.setText(roomType);
        try {
            String priceStr = roomPrice != null
                    ? roomPrice.replace("$", "").replace("LKR", "").trim() : "0";
            double priceUsd = Double.parseDouble(priceStr);
            priceLkr = Math.round(priceUsd * LKR_PRICE_PER_USD);
            tvPriceLkr.setText("LKR " + String.format("%,d", priceLkr));
        } catch (NumberFormatException e) {
            priceLkr = 0;
            tvPriceLkr.setText("LKR 0");
        }
        if (roomImageUrl != null) {
            Glide.with(this).load(roomImageUrl).centerCrop().into(ivRoom);
        }
    }

    private void setupDatePickers() {
        etCheckIn.setKeyListener(null);
        etCheckOut.setKeyListener(null);
        etCheckIn.setOnClickListener(v -> showDatePicker(true));
        etCheckOut.setOnClickListener(v -> showDatePicker(false));
        etCheckIn.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) showDatePicker(true); });
        etCheckOut.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) showDatePicker(false); });
    }

    private void showDatePicker(boolean isCheckIn) {
        Calendar cal = Calendar.getInstance();
        if (!isCheckIn) cal.add(Calendar.DAY_OF_MONTH, 1);
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    String date = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", day, month + 1, year);
                    if (isCheckIn) etCheckIn.setText(date);
                    else etCheckOut.setText(date);
                    calculateTotal();
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        picker.getDatePicker().setMinDate(System.currentTimeMillis());
        picker.show();
    }

    private void calculateTotal() {
        String checkIn  = etCheckIn.getText().toString().trim();
        String checkOut = etCheckOut.getText().toString().trim();
        if (checkIn.isEmpty() || checkOut.isEmpty()) return;
        try {
            Date inDate  = DATE_FORMAT.parse(checkIn);
            Date outDate = DATE_FORMAT.parse(checkOut);
            if (outDate.before(inDate) || outDate.equals(inDate)) {
                etCheckOut.setError("Check-out must be after check-in");
                return;
            }
            long diff   = outDate.getTime() - inDate.getTime();
            int  nights = (int) (diff / (1000 * 60 * 60 * 24));
            long total  = nights * priceLkr;
            tvTotalNights.setText(nights + " night" + (nights > 1 ? "s" : ""));
            tvTotalLkr.setText("LKR " + String.format("%,d", total));
            cardTotal.setVisibility(android.view.View.VISIBLE);
        } catch (ParseException e) {
            cardTotal.setVisibility(android.view.View.GONE);
        }
    }


    private void checkAndSendTomorrowReminder(String checkIn, String roomName) {
        try {
            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());

            // Get tomorrow's date
            java.util.Calendar tomorrow = java.util.Calendar.getInstance();
            tomorrow.add(java.util.Calendar.DAY_OF_MONTH, 1);
            String tomorrowStr = sdf.format(tomorrow.getTime());

            // If check-in is tomorrow, fire reminder immediately
            if (checkIn.equals(tomorrowStr)) {
                NotificationHelper.showNotification(
                        this,
                        "⏰ Check-in Tomorrow!",
                        "Reminder: Your stay at " + roomName +
                                " begins tomorrow. We can't wait to welcome you!"
                );
            }
        } catch (Exception e) {
            android.util.Log.e("BookingActivity", "Reminder check failed: " + e.getMessage());
        }
    }

    private void confirmBooking() {
        String checkIn   = etCheckIn.getText().toString().trim();
        String checkOut  = etCheckOut.getText().toString().trim();
        String guestsStr = etGuests.getText().toString().trim();
        String requests  = etSpecialRequests.getText().toString().trim();

        if (checkIn.isEmpty()) {
            etCheckIn.setError("Check-in date is required");
            etCheckIn.requestFocus(); return;
        }
        if (checkOut.isEmpty()) {
            etCheckOut.setError("Check-out date is required");
            etCheckOut.requestFocus(); return;
        }
        if (guestsStr.isEmpty()) {
            etGuests.setError("Number of guests is required");
            etGuests.requestFocus(); return;
        }

        int guests;
        try {
            guests = Integer.parseInt(guestsStr);
            if (guests < 1) { etGuests.setError("At least 1 guest required"); etGuests.requestFocus(); return; }
            if (guests > 10) { etGuests.setError("Maximum 10 guests allowed"); etGuests.requestFocus(); return; }
        } catch (NumberFormatException e) {
            etGuests.setError("Enter a valid number"); etGuests.requestFocus(); return;
        }

        int  nights   = 0;
        long totalLkr = 0;
        try {
            Date inDate  = DATE_FORMAT.parse(checkIn);
            Date outDate = DATE_FORMAT.parse(checkOut);
            if (outDate.before(inDate) || outDate.equals(inDate)) {
                etCheckOut.setError("Check-out must be after check-in"); return;
            }
            long diff = outDate.getTime() - inDate.getTime();
            nights    = (int) (diff / (1000 * 60 * 60 * 24));
            totalLkr  = nights * priceLkr;
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show(); return;
        }

        btnConfirm.setEnabled(false);
        btnConfirm.setText("Confirming...");

        final int   finalNights   = nights;
        final long  finalTotalLkr = totalLkr;
        final String finalCheckIn = checkIn;

        Map<String, Object> booking = new HashMap<>();
        booking.put("userId",          SessionManager.getCurrentUserId());
        booking.put("userEmail",       SessionManager.getCurrentEmail());
        booking.put("roomId",          roomId);
        booking.put("roomName",        roomName);
        booking.put("roomType",        roomType);
        booking.put("pricePerNight",   roomPrice);
        booking.put("checkIn",         checkIn);
        booking.put("checkOut",        checkOut);
        booking.put("nights",          finalNights);
        booking.put("guests",          guests);
        booking.put("totalLKR",        finalTotalLkr);
        booking.put("specialRequests", requests);
        booking.put("status",          "confirmed");
        booking.put("createdAt",       System.currentTimeMillis());

        db.collection("bookings")
                .add(booking)
                .addOnSuccessListener(ref -> {
                    // Booking confirmed notification
                    NotificationHelper.showNotification(
                            this,
                            "✅ Booking Confirmed",
                            "Your booking for " + roomName + " has been recorded. Check-in: " + finalCheckIn
                    );

                    // ← ADD THIS: immediately check if tomorrow
                    checkAndSendTomorrowReminder(finalCheckIn, roomName);

                    Toast.makeText(this, "Booking confirmed! 🎉", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(this, MainActivity.class)
                            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("Confirm Booking");
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}