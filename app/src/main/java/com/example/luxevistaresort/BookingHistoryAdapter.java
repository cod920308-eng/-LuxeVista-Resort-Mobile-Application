package com.example.luxevistaresort;

import android.app.DatePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BookingHistoryAdapter extends RecyclerView.Adapter<BookingHistoryAdapter.ViewHolder> {

    private final List<BookingModel> bookings = new ArrayList<>();
    private OnBookingChangedListener listener;

    public interface OnBookingChangedListener {
        void onBookingChanged();
    }

    public BookingHistoryAdapter(List<BookingModel> initial) {
        if (initial != null) bookings.addAll(initial);
    }

    public void setOnBookingChangedListener(OnBookingChangedListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel b = bookings.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvRoomName.setText(b.getRoomName() != null ? b.getRoomName() : "Room");
        holder.tvRoomType.setText(b.getRoomType() != null ? b.getRoomType() : "");
        holder.tvCheckIn.setText(b.getCheckIn()   != null ? b.getCheckIn()  : "-");
        holder.tvCheckOut.setText(b.getCheckOut() != null ? b.getCheckOut() : "-");
        holder.tvTotal.setText("LKR " + String.format("%,d", b.getTotalLKR()));
        holder.tvStatus.setText(b.getStatus()     != null ? b.getStatus()   : "confirmed");

        // ── DELETE ──
        holder.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(ctx, R.style.DarkAlertDialog)
                        .setTitle("Cancel Booking")
                        .setMessage("Are you sure you want to cancel this booking for " + b.getRoomName() + "?")
                        .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                            FirebaseFirestore.getInstance()
                                    .collection("bookings")
                                    .document(b.getId())
                                    .delete()
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(ctx, "Booking cancelled", Toast.LENGTH_SHORT).show();
                                        if (listener != null) listener.onBookingChanged();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(ctx, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        })
                        .setNegativeButton("No", null)
                        .show()
        );

        // ── EDIT ──
        holder.btnEdit.setOnClickListener(v -> showEditDialog(ctx, b));
    }

    private void showEditDialog(Context ctx, BookingModel b) {
        View dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_edit_booking, null);

        TextView tvCheckIn  = dialogView.findViewById(R.id.et_edit_checkin);
        TextView tvCheckOut = dialogView.findViewById(R.id.et_edit_checkout);

        tvCheckIn.setText(b.getCheckIn());
        tvCheckOut.setText(b.getCheckOut());

        // Check-in date picker
        tvCheckIn.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                java.util.Date d = sdf.parse(tvCheckIn.getText().toString());
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) {}
            new DatePickerDialog(ctx, (view, y, m, d) ->
                    tvCheckIn.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m+1, y)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

// Check-out date picker
        tvCheckOut.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                java.util.Date d = sdf.parse(tvCheckOut.getText().toString());
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) {}
            new DatePickerDialog(ctx, (view, y, m, d) ->
                    tvCheckOut.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m+1, y)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        new AlertDialog.Builder(ctx, R.style.DarkAlertDialog)
                .setTitle("Edit Booking")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newCheckIn  = tvCheckIn.getText().toString().trim();
                    String newCheckOut = tvCheckOut.getText().toString().trim();

                    if (newCheckIn.isEmpty() || newCheckOut.isEmpty()) {
                        Toast.makeText(ctx, "Dates cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // ── Recalculate nights and totalLKR ──
                    int newNights = 0;
                    long newTotalLKR = 0;
                    try {
                        java.text.SimpleDateFormat sdf =
                                new java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        java.util.Date inDate  = sdf.parse(newCheckIn);
                        java.util.Date outDate = sdf.parse(newCheckOut);

                        if (outDate.before(inDate) || outDate.equals(inDate)) {
                            Toast.makeText(ctx, "Check-out must be after check-in", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        long diff = outDate.getTime() - inDate.getTime();
                        newNights = (int) (diff / (1000 * 60 * 60 * 24));

                        // Parse pricePerNight from BookingModel
                        String priceStr = b.getPricePerNight() != null
                                ? b.getPricePerNight().replace("$", "").replace("LKR", "").trim()
                                : "0";
                        double priceUsd = Double.parseDouble(priceStr);
                        long priceLkr   = Math.round(priceUsd * 320.0);
                        newTotalLKR     = newNights * priceLkr;

                    } catch (Exception e) {
                        Toast.makeText(ctx, "Invalid date format", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("checkIn",  newCheckIn);
                    updates.put("checkOut", newCheckOut);
                    updates.put("nights",   newNights);
                    updates.put("totalLKR", newTotalLKR);

                    FirebaseFirestore.getInstance()
                            .collection("bookings")
                            .document(b.getId())
                            .update(updates)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(ctx, "Booking updated ✅", Toast.LENGTH_SHORT).show();
                                if (listener != null) listener.onBookingChanged();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(ctx, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() { return bookings.size(); }

    public void updateList(List<BookingModel> newList) {
        bookings.clear();
        if (newList != null) bookings.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView       tvRoomName, tvRoomType, tvCheckIn, tvCheckOut, tvTotal, tvStatus;
        MaterialButton btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName  = itemView.findViewById(R.id.tv_history_room_name);
            tvRoomType  = itemView.findViewById(R.id.tv_history_room_type);
            tvCheckIn   = itemView.findViewById(R.id.tv_history_checkin);
            tvCheckOut  = itemView.findViewById(R.id.tv_history_checkout);
            tvTotal     = itemView.findViewById(R.id.tv_history_total);
            tvStatus    = itemView.findViewById(R.id.tv_history_status);
            btnEdit     = itemView.findViewById(R.id.btn_edit_booking);
            btnDelete   = itemView.findViewById(R.id.btn_delete_booking);
        }
    }
}