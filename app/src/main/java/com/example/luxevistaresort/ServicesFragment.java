package com.example.luxevistaresort;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ServicesFragment extends Fragment
        implements ServicesAdapter.OnServiceActionListener {

    private RecyclerView    rvServices, rvReservations;
    private TextView        tabOurServices, tabMyReservations;
    private LinearLayout    layoutReservationsSection;
    private LinearLayout    llEmptyReservations;
    private ProgressBar     pbReservations;
    private CalendarView    calendarView;
    private TextView        tvSelectedCalendarDate, tvClearFilter;

    private ServicesAdapter           servicesAdapter;
    private ServiceReservationAdapter reservationAdapter;

    private List<ServiceModel>        serviceList;
    private List<ServiceBookingModel> reservationList;     // full list from Firestore
    private List<ServiceBookingModel> filteredList;        // filtered by selected date

    private boolean showingServices = true;
    private String  activeFilterDate = null; // "dd/MM/yyyy" or null = show all

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_services, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind views
        rvServices                = view.findViewById(R.id.rv_services);
        rvReservations            = view.findViewById(R.id.rv_reservations);
        tabOurServices            = view.findViewById(R.id.tab_our_services);
        tabMyReservations         = view.findViewById(R.id.tab_my_reservations);
        layoutReservationsSection = view.findViewById(R.id.layout_reservations_section);
        llEmptyReservations       = view.findViewById(R.id.ll_empty_reservations);
        pbReservations            = view.findViewById(R.id.pb_reservations);
        calendarView              = view.findViewById(R.id.calendar_view);
        tvSelectedCalendarDate    = view.findViewById(R.id.tv_selected_calendar_date);
        tvClearFilter             = view.findViewById(R.id.tv_clear_filter);

        // Setup Our Services
        serviceList     = getSampleServices();
        servicesAdapter = new ServicesAdapter(requireContext(), serviceList, this);
        rvServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvServices.setAdapter(servicesAdapter);

        // Setup My Reservations (empty until tab tapped)
        reservationList = new ArrayList<>();
        filteredList    = new ArrayList<>();
        reservationAdapter = new ServiceReservationAdapter(requireContext(), filteredList);
        rvReservations.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvReservations.setAdapter(reservationAdapter);

        // Tab clicks
        tabOurServices.setOnClickListener(v -> switchTab(true));
        tabMyReservations.setOnClickListener(v -> switchTab(false));

        // Calendar date selected
        calendarView.setOnDateChangeListener((cal, year, month, day) -> {
            String selected = String.format(Locale.getDefault(),
                    "%02d/%02d/%04d", day, month + 1, year);
            activeFilterDate = selected;
            tvSelectedCalendarDate.setText("Showing: " + selected);
            tvClearFilter.setVisibility(View.VISIBLE);
            applyDateFilter();
        });

        // Clear filter
        tvClearFilter.setOnClickListener(v -> {
            activeFilterDate = null;
            tvSelectedCalendarDate.setText("Showing all reservations");
            tvClearFilter.setVisibility(View.GONE);
            applyDateFilter();
        });
    }

    // ── Tab switching ─────────────────────────────────────────────────────────
    private void switchTab(boolean toServices) {
        showingServices = toServices;

        if (toServices) {
            tabOurServices.setBackgroundResource(R.drawable.bg_gold_badge);
            tabOurServices.setTextColor(
                    requireContext().getColor(R.color.black_primary));
            tabMyReservations.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            tabMyReservations.setTextColor(
                    requireContext().getColor(R.color.text_secondary));

            rvServices.setVisibility(View.VISIBLE);
            layoutReservationsSection.setVisibility(View.GONE);

        } else {
            tabMyReservations.setBackgroundResource(R.drawable.bg_gold_badge);
            tabMyReservations.setTextColor(
                    requireContext().getColor(R.color.black_primary));
            tabOurServices.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            tabOurServices.setTextColor(
                    requireContext().getColor(R.color.text_secondary));

            rvServices.setVisibility(View.GONE);
            layoutReservationsSection.setVisibility(View.VISIBLE);

            loadMyReservations();
        }
    }

    // ── Load reservations from Firestore ──────────────────────────────────────
    private void loadMyReservations() {
        if (!SessionManager.isLoggedIn()) {
            Toast.makeText(requireContext(),
                    "Please login to view reservations", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            return;
        }

        pbReservations.setVisibility(View.VISIBLE);
        rvReservations.setVisibility(View.GONE);
        llEmptyReservations.setVisibility(View.GONE);

        String userId = SessionManager.getCurrentUserId();

        FirebaseFirestore.getInstance()
                .collection("service_bookings")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt",
                        com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshots -> {
                    reservationList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        ServiceBookingModel m = doc.toObject(ServiceBookingModel.class);
                        m.setId(doc.getId());
                        reservationList.add(m);
                    }
                    pbReservations.setVisibility(View.GONE);

                    // Highlight booked dates on calendar
                    highlightBookedDates();

                    // Apply any active filter
                    applyDateFilter();
                })
                .addOnFailureListener(e -> {
                    pbReservations.setVisibility(View.GONE);
                    Toast.makeText(requireContext(),
                            "Failed to load reservations: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // ── Filter list by selected date ──────────────────────────────────────────
    private void applyDateFilter() {
        filteredList.clear();

        if (activeFilterDate == null) {
            // Show all
            filteredList.addAll(reservationList);
        } else {
            // Show only matching date
            for (ServiceBookingModel m : reservationList) {
                if (activeFilterDate.equals(m.getBookingDate())) {
                    filteredList.add(m);
                }
            }
        }

        reservationAdapter.notifyDataSetChanged();

        if (filteredList.isEmpty()) {
            llEmptyReservations.setVisibility(View.VISIBLE);
            rvReservations.setVisibility(View.GONE);
            // Update empty message depending on context
            if (activeFilterDate != null) {
                tvSelectedCalendarDate.setText("No bookings on " + activeFilterDate);
            }
        } else {
            rvReservations.setVisibility(View.VISIBLE);
            llEmptyReservations.setVisibility(View.GONE);
        }
    }

    // ── Jump calendar to the date of first upcoming booking ───────────────────
    private void highlightBookedDates() {
        if (reservationList.isEmpty()) return;

        // Find the nearest upcoming booking date and scroll calendar to it
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Date today = new Date();
        Date nearest = null;

        for (ServiceBookingModel m : reservationList) {
            try {
                Date d = sdf.parse(m.getBookingDate());
                if (d != null && !d.before(today)) {
                    if (nearest == null || d.before(nearest)) {
                        nearest = d;
                    }
                }
            } catch (ParseException ignored) {}
        }

        if (nearest != null) {
            calendarView.setDate(nearest.getTime(), true, true);
        }
    }

    // ── Reserve button from ServicesAdapter ───────────────────────────────────
    @Override
    public void onReserveService(ServiceModel service) {
        if (!SessionManager.isLoggedIn()) {
            Toast.makeText(requireContext(),
                    "Please login to reserve services", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            return;
        }
        Intent intent = new Intent(requireContext(), ServiceBookingActivity.class);
        intent.putExtra(ServiceBookingActivity.EXTRA_SERVICE_ID,       service.getId());
        intent.putExtra(ServiceBookingActivity.EXTRA_SERVICE_NAME,     service.getName());
        intent.putExtra(ServiceBookingActivity.EXTRA_SERVICE_CATEGORY, service.getCategory());
        intent.putExtra(ServiceBookingActivity.EXTRA_SERVICE_PRICE,    service.getPrice());
        intent.putExtra(ServiceBookingActivity.EXTRA_SERVICE_DURATION, service.getDuration());
        startActivity(intent);
    }

    // ── Reload when returning from ServiceBookingActivity ─────────────────────
    @Override
    public void onResume() {
        super.onResume();
        if (!showingServices) {
            loadMyReservations();
        }
    }

    // ── Sample services ───────────────────────────────────────────────────────
    private List<ServiceModel> getSampleServices() {
        List<ServiceModel> list = new ArrayList<>();
        list.add(new ServiceModel("1", "Deep Tissue Massage", "SPA",
                "Relax and rejuvenate with our signature deep tissue massage performed by expert therapists.",
                "Rs 6000", "60 minutes",
                "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?w=600", true));
        list.add(new ServiceModel("2", "Fine Dining Experience", "DINING",
                "Savour world-class cuisine crafted by our award-winning chefs in an exclusive beachfront setting.",
                "Rs 8000", "2 hours",
                "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=600", true));
        list.add(new ServiceModel("3", "Poolside Cabana", "POOL",
                "Enjoy exclusive access to a private poolside cabana with dedicated butler service.",
                "Rs 8500", "Full Day",
                "https://modularwalls.com.au/wp-content/uploads/2022/02/2560x1920-VogueWall-Elise-and-Matt-Pool-Area-Cabana-Blog.jpg", true));
        list.add(new ServiceModel("4", "Guided Beach Tour", "BEACH TOUR",
                "Explore hidden gems along our pristine coastline with an experienced local guide.",
                "Rs 5000", "3 hours",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600", true));
        list.add(new ServiceModel("5", "Aromatherapy Session", "SPA",
                "Restore your senses with our calming aromatherapy session using premium essential oils.",
                "Rs 6000", "45 minutes",
                "https://images.unsplash.com/photo-1519823551278-64ac92734fb1?w=600", true));
        list.add(new ServiceModel("6", "Sunset Yacht Cruise", "BOAT TOUR",
                "Sail into the horizon on our luxury yacht while enjoying champagne and canapés.",
                "Rs 8500", "2 hours",
                "https://images.unsplash.com/photo-1567899378494-47b22a2ae96a?w=600", true));
        list.add(new ServiceModel("7", "Water Sports Package", "ADVENTURE",
                "Dive into thrilling water sports including surfing, snorkelling and jet skiing.",
                "Rs 6800", "Half Day",
                "https://images.unsplash.com/photo-1502680390469-be75c86b636f?w=600", true));
        list.add(new ServiceModel("8", "Personal Concierge", "CONCIERGE",
                "Let our dedicated concierge team handle every detail of your perfect stay.",
                "Rs 4500", "Per Day",
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600", true));
        return list;
    }
}