package com.example.luxevistaresort;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingsFragment extends Fragment {

    private LinearLayout layoutNotLoggedIn, layoutLoggedIn, layoutEmpty;
    private RecyclerView recyclerView;
    private TextView tabUpcoming, tabPast;
    private FirebaseFirestore db;
    private final List<BookingModel> bookingList = new ArrayList<>();
    private BookingHistoryAdapter adapter;
    private boolean showingUpcoming = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        layoutNotLoggedIn = view.findViewById(R.id.layout_not_logged_in);
        layoutLoggedIn    = view.findViewById(R.id.layout_logged_in);
        layoutEmpty       = view.findViewById(R.id.layout_empty);
        recyclerView      = view.findViewById(R.id.rv_bookings);
        tabUpcoming       = view.findViewById(R.id.tab_upcoming);
        tabPast           = view.findViewById(R.id.tab_past);

        MaterialButton btnLoginNow    = view.findViewById(R.id.btn_login_now);
        MaterialButton btnBrowseRooms = view.findViewById(R.id.btn_browse_rooms);

        // FIX: Create adapter with empty list - never pass the same list reference
        adapter = new BookingHistoryAdapter(new ArrayList<>());
        adapter.setOnBookingChangedListener(() -> loadBookings()); // ← ADD THIS
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // FIX: Set correct initial tab state visually
        setTabActive(tabUpcoming, tabPast);

        btnLoginNow.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));

        btnBrowseRooms.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToRooms();
            }
        });

        tabUpcoming.setOnClickListener(v -> {
            showingUpcoming = true;
            setTabActive(tabUpcoming, tabPast);
            loadBookings();
        });

        tabPast.setOnClickListener(v -> {
            showingUpcoming = false;
            setTabActive(tabPast, tabUpcoming);
            loadBookings();
        });

        // FIX: Always check login state on view creation
        checkLoginState();
    }

    @Override
    public void onResume() {
        super.onResume();
        // FIX: Always refresh when user navigates back to this tab
        checkLoginState();
    }

    private void checkLoginState() {
        if (SessionManager.isLoggedIn()) {
            layoutNotLoggedIn.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);
            loadBookings();
        } else {
            layoutNotLoggedIn.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
        }
    }

    private void loadBookings() {
        String userId = SessionManager.getCurrentUserId();
        if (userId == null || userId.isEmpty()) return;

        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(new Date());

        // FIX: Show empty state while loading, hide recycler
        layoutEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        db.collection("bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (getActivity() == null || !isAdded()) return;

                    // FIX: Always clear list before adding new results
                    bookingList.clear();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        BookingModel b = doc.toObject(BookingModel.class);
                        b.setId(doc.getId());
                        boolean isUpcoming = isDateUpcoming(b.getCheckOut(), today);
                        if (showingUpcoming == isUpcoming) {
                            bookingList.add(b);
                        }
                    }

                    // FIX: Update adapter with fresh list
                    adapter.updateList(bookingList);

                    if (bookingList.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getActivity() == null || !isAdded()) return;
                    android.util.Log.e("BookingsFragment", "Query failed: " + e.getMessage());
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                });
    }

    private boolean isDateUpcoming(String checkOut, String today) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date outDate   = sdf.parse(checkOut);
            Date todayDate = sdf.parse(today);
            return outDate != null && !outDate.before(todayDate);
        } catch (Exception e) {
            return true;
        }
    }

    private void setTabActive(TextView active, TextView inactive) {
        active.setBackgroundResource(R.drawable.bg_gold_badge);
        active.setTextColor(getResources().getColor(R.color.black_primary, null));
        inactive.setBackgroundResource(R.drawable.bg_filter_chip);
        inactive.setTextColor(getResources().getColor(R.color.text_secondary, null));
    }
}