package com.example.luxevistaresort;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private LinearLayout layoutNotLoggedIn, layoutLoggedIn, layoutBookingHistory;
    private LinearLayout layoutPrefsSaved, layoutPrefsEdit;
    private TextView     tvProfileName, tvProfileEmail, tvAdminBadge;
    private TextView     tvSavedRoomPref, tvSavedDietary, tvSavedInterests;
    private TextView     etArrivalDate, etDepartureDate; // now TextViews (not EditText)
    private EditText     etInterests;
    private Spinner      spinnerRoomPref, spinnerDietary;
    private CardView     cardNoBookings;
    private ProgressBar  progressBookings;
    private MaterialButton btnEditPrefs, btnSavePrefs;
    private FirebaseFirestore db;
    private String lastLoadedUserId = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        layoutNotLoggedIn    = view.findViewById(R.id.layout_profile_not_logged_in);
        layoutLoggedIn       = view.findViewById(R.id.layout_profile_logged_in);
        tvProfileName        = view.findViewById(R.id.tv_profile_name);
        tvProfileEmail       = view.findViewById(R.id.tv_profile_email);
        tvAdminBadge         = view.findViewById(R.id.tv_admin_badge);
        etArrivalDate        = view.findViewById(R.id.et_arrival_date);   // TextView in new layout
        etDepartureDate      = view.findViewById(R.id.et_departure_date); // TextView in new layout
        etInterests          = view.findViewById(R.id.et_interests);
        spinnerRoomPref      = view.findViewById(R.id.spinner_room_preference);
        spinnerDietary       = view.findViewById(R.id.spinner_dietary);
        cardNoBookings       = view.findViewById(R.id.card_no_bookings);
        progressBookings     = view.findViewById(R.id.progress_bookings);
        layoutBookingHistory = view.findViewById(R.id.layout_booking_history);
        layoutPrefsSaved     = view.findViewById(R.id.layout_prefs_saved);
        layoutPrefsEdit      = view.findViewById(R.id.layout_prefs_edit);
        tvSavedRoomPref      = view.findViewById(R.id.tv_saved_room_pref);
        tvSavedDietary       = view.findViewById(R.id.tv_saved_dietary);
        tvSavedInterests     = view.findViewById(R.id.tv_saved_interests);
        btnEditPrefs         = view.findViewById(R.id.btn_edit_preferences);
        btnSavePrefs         = view.findViewById(R.id.btn_save_preferences);

        MaterialButton btnLogin     = view.findViewById(R.id.btn_profile_login);
        MaterialButton btnRegister  = view.findViewById(R.id.btn_profile_register);
        MaterialButton btnSaveDates = view.findViewById(R.id.btn_save_travel_dates);
        CardView       cardNotif    = view.findViewById(R.id.card_notifications);
        CardView       cardLogout   = view.findViewById(R.id.card_logout);

        setupSpinners();
        checkLoginState();

        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RegisterActivity.class)));

        // Calendar icon pickers via the wrapping LinearLayouts
        view.findViewById(R.id.ll_arrival_date_picker).setOnClickListener(v ->
                showDatePicker(etArrivalDate));
        view.findViewById(R.id.ll_departure_date_picker).setOnClickListener(v ->
                showDatePicker(etDepartureDate));

        btnSaveDates.setOnClickListener(v -> saveTravelDates());

        btnEditPrefs.setOnClickListener(v -> {
            layoutPrefsSaved.setVisibility(View.GONE);
            layoutPrefsEdit.setVisibility(View.VISIBLE);
            btnEditPrefs.setText("Cancel");
            btnEditPrefs.setOnClickListener(v2 -> switchToSavedMode());
        });

        btnSavePrefs.setOnClickListener(v -> savePreferences());

        cardNotif.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        cardLogout.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext(), R.style.DarkAlertDialog)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Logout", (dialog, which) -> {
                            SessionManager.logout();
                            lastLoadedUserId = "";
                            checkLoginState();
                            Toast.makeText(requireContext(),
                                    "Logged out successfully", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    public void onResume() {
        super.onResume();
        String currentUserId = SessionManager.getCurrentUserId();
        if (!currentUserId.equals(lastLoadedUserId)) {
            checkLoginState();
        }
    }

    private void switchToSavedMode() {
        layoutPrefsEdit.setVisibility(View.GONE);
        layoutPrefsSaved.setVisibility(View.VISIBLE);
        btnEditPrefs.setText("Edit");
        btnEditPrefs.setOnClickListener(v -> {
            layoutPrefsSaved.setVisibility(View.GONE);
            layoutPrefsEdit.setVisibility(View.VISIBLE);
            btnEditPrefs.setText("Cancel");
            btnEditPrefs.setOnClickListener(v2 -> switchToSavedMode());
        });
    }

    private void setupSpinners() {
        String[] roomTypes = {"No Preference", "Ocean View", "Deluxe",
                "Premium Suite", "Garden Villa"};
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_spinner, roomTypes);
        roomAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerRoomPref.setAdapter(roomAdapter);

        String[] dietary = {"No Preference", "Vegetarian", "Vegan",
                "Halal", "Gluten-Free", "No Restriction"};
        ArrayAdapter<String> dietAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_spinner, dietary);
        dietAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerDietary.setAdapter(dietAdapter);
    }

    private void checkLoginState() {
        if (SessionManager.isLoggedIn()) {
            layoutNotLoggedIn.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);
            tvProfileEmail.setText(SessionManager.getCurrentEmail());
            tvAdminBadge.setVisibility(
                    SessionManager.isAdmin() ? View.VISIBLE : View.GONE);
            tvProfileName.setText(SessionManager.isAdmin() ? "Admin" : "Guest");
            lastLoadedUserId = SessionManager.getCurrentUserId();
            loadUserData();
            loadBookingHistory();
        } else {
            layoutNotLoggedIn.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
            lastLoadedUserId = "";
        }
    }

    private void loadUserData() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null || uid.isEmpty()) return;

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && getActivity() != null) {
                        // Name
                        String name = doc.getString("name");
                        if (name != null && !name.isEmpty()) {
                            tvProfileName.setText(
                                    SessionManager.isAdmin() ? name + " (Admin)" : name);
                        }

                        // Travel dates — set into TextViews
                        String arrival   = doc.getString("arrivalDate");
                        String departure = doc.getString("departureDate");
                        if (arrival   != null) etArrivalDate.setText(arrival);
                        if (departure != null) etDepartureDate.setText(departure);

                        // Preferences
                        String roomPref  = doc.getString("roomPreference");
                        String dietary   = doc.getString("dietaryPref");
                        String interests = doc.getString("interests");

                        String roomVal = roomPref  != null ? roomPref  : "No Preference";
                        String dietVal = dietary   != null ? dietary   : "No Preference";
                        String intVal  = interests != null ? interests : "None set";

                        tvSavedRoomPref.setText(roomVal);
                        tvSavedDietary.setText(dietVal);
                        tvSavedInterests.setText(intVal.isEmpty() ? "None set" : intVal);

                        setSpinnerValue(spinnerRoomPref, roomVal);
                        setSpinnerValue(spinnerDietary,  dietVal);
                        if (interests != null) etInterests.setText(interests);

                        layoutPrefsSaved.setVisibility(View.VISIBLE);
                        layoutPrefsEdit.setVisibility(View.GONE);
                        btnEditPrefs.setText("Edit");
                    }
                });
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter == null) return;
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void saveTravelDates() {
        String arrival   = etArrivalDate.getText().toString().trim();
        String departure = etDepartureDate.getText().toString().trim();
        if (arrival.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Please select arrival date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (departure.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Please select departure date", Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = SessionManager.getCurrentUserId();
        Map<String, Object> updates = new HashMap<>();
        updates.put("arrivalDate",   arrival);
        updates.put("departureDate", departure);
        db.collection("users").document(uid)
                .set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(unused ->
                        Toast.makeText(requireContext(),
                                "Travel dates saved! ✅", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to save", Toast.LENGTH_SHORT).show());
    }

    private void savePreferences() {
        String roomPref  = spinnerRoomPref.getSelectedItem().toString();
        String dietary   = spinnerDietary.getSelectedItem().toString();
        String interests = etInterests.getText().toString().trim();

        String uid = SessionManager.getCurrentUserId();
        Map<String, Object> updates = new HashMap<>();
        updates.put("roomPreference", roomPref);
        updates.put("dietaryPref",    dietary);
        updates.put("interests",      interests);

        db.collection("users").document(uid)
                .set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    tvSavedRoomPref.setText(roomPref);
                    tvSavedDietary.setText(dietary);
                    tvSavedInterests.setText(
                            interests.isEmpty() ? "None set" : interests);
                    switchToSavedMode();
                    Toast.makeText(requireContext(),
                            "Preferences saved! ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to save", Toast.LENGTH_SHORT).show());
    }

    private void loadBookingHistory() {
        String uid = SessionManager.getCurrentUserId();
        if (uid == null || uid.isEmpty()) return;

        progressBookings.setVisibility(View.VISIBLE);
        cardNoBookings.setVisibility(View.GONE);
        layoutBookingHistory.removeAllViews();

        db.collection("bookings")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (getActivity() == null || !isAdded()) return;
                    progressBookings.setVisibility(View.GONE);

                    // Filter out cancelled bookings
                    java.util.List<QueryDocumentSnapshot> active = new java.util.ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String status = doc.getString("status");
                        if (!"cancelled".equalsIgnoreCase(status)) {
                            active.add(doc);
                        }
                    }

                    if (active.isEmpty()) {
                        cardNoBookings.setVisibility(View.VISIBLE);
                        return;
                    }

                    layoutBookingHistory.removeAllViews();
                    for (QueryDocumentSnapshot doc : active) {
                        View itemView = LayoutInflater.from(requireContext())
                                .inflate(R.layout.item_booking_history,
                                        layoutBookingHistory, false);

                        // Hide edit/cancel buttons in profile
                        View actions = itemView.findViewById(R.id.layout_booking_actions);
                        if (actions != null) actions.setVisibility(View.GONE);

                        TextView tvRoomName = itemView.findViewById(R.id.tv_history_room_name);
                        TextView tvRoomType = itemView.findViewById(R.id.tv_history_room_type);
                        TextView tvCheckIn  = itemView.findViewById(R.id.tv_history_checkin);
                        TextView tvCheckOut = itemView.findViewById(R.id.tv_history_checkout);
                        TextView tvTotal    = itemView.findViewById(R.id.tv_history_total);
                        TextView tvStatus   = itemView.findViewById(R.id.tv_history_status);

                        tvRoomName.setText(doc.getString("roomName") != null ? doc.getString("roomName") : "Room");
                        tvRoomType.setText(doc.getString("roomType") != null ? doc.getString("roomType") : "");
                        tvCheckIn.setText(doc.getString("checkIn")   != null ? doc.getString("checkIn")  : "-");
                        tvCheckOut.setText(doc.getString("checkOut") != null ? doc.getString("checkOut") : "-");
                        Long totalLkr = doc.getLong("totalLKR");
                        tvTotal.setText(totalLkr != null ? "LKR " + String.format("%,d", totalLkr) : "-");
                        String status = doc.getString("status");
                        tvStatus.setText(status != null ? status : "confirmed");

                        layoutBookingHistory.addView(itemView);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getActivity() == null || !isAdded()) return;
                    progressBookings.setVisibility(View.GONE);
                    cardNoBookings.setVisibility(View.VISIBLE);
                });
    }

    // Works for both TextView and EditText since TextView is the parent class
    private void showDatePicker(TextView targetField) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(requireContext(),
                (view, year, month, day) -> {
                    String date = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", day, month + 1, year);
                    targetField.setText(date);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }
}