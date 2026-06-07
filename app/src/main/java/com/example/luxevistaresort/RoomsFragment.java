package com.example.luxevistaresort;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.ArrayList;
import java.util.List;
import android.content.Intent;

public class RoomsFragment extends Fragment implements RoomsListAdapter.OnRoomActionListener {

    private RecyclerView     rvRooms;
    private RoomsListAdapter adapter;
    private FirebaseHelper   firebaseHelper;

    // Full list from Firestore — never modified
    private List<RoomModel>  allRooms   = new ArrayList<>();
    // Currently displayed list — filtered copy
    private List<RoomModel>  roomList   = new ArrayList<>();

    private TextView filterAll, filterOcean, filterDeluxe, filterSuite, filterVilla;
    private SeekBar       seekbarPrice;
    private TextView      tvPriceRangeLabel;
    private SwitchMaterial switchAvailableOnly;

    // Max LKR price shown on the seekbar (500,000)
    private static final long MAX_LKR = 500_000L;

    // Active filters
    private String  activeTypeFilter    = "ALL";
    private long    maxPriceFilter      = MAX_LKR;
    private boolean availableOnlyFilter = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_rooms, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        firebaseHelper = FirebaseHelper.getInstance();

        rvRooms             = view.findViewById(R.id.rv_all_rooms);
        filterAll           = view.findViewById(R.id.filter_all);
        filterOcean         = view.findViewById(R.id.filter_ocean);
        filterDeluxe        = view.findViewById(R.id.filter_deluxe);
        filterSuite         = view.findViewById(R.id.filter_suite);
        filterVilla         = view.findViewById(R.id.filter_villa);
        seekbarPrice        = view.findViewById(R.id.seekbar_price);
        tvPriceRangeLabel   = view.findViewById(R.id.tv_price_range_label);
        switchAvailableOnly = view.findViewById(R.id.switch_available_only);

        MaterialButton btnAddRoom = view.findViewById(R.id.btn_add_room);

        adapter = new RoomsListAdapter(requireContext(), roomList, this);
        rvRooms.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRooms.setAdapter(adapter);

        firebaseHelper.seedRoomsIfEmpty();
        loadAllRooms();
        setupFilters();
        setupPriceSeekbar();
        setupAvailabilitySwitch();

        btnAddRoom.setOnClickListener(v -> showAddRoomDialog());
        if (!SessionManager.isAdmin()) {
            btnAddRoom.setVisibility(View.GONE);
        }
    }

    // ── Load from Firestore into allRooms, then apply filters ─────────────────
    private void loadAllRooms() {
        firebaseHelper.getAllRooms(new FirebaseHelper.OnRoomsLoadedListener() {
            @Override
            public void onSuccess(List<RoomModel> rooms) {
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    allRooms.clear();
                    allRooms.addAll(rooms);
                    applyFilters();
                });
            }
            @Override
            public void onFailure(String error) {
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Failed to load rooms: " + error,
                                Toast.LENGTH_SHORT).show());
            }
        });
    }

    // ── Apply all 3 filters together ──────────────────────────────────────────
    private void applyFilters() {
        roomList.clear();
        for (RoomModel room : allRooms) {

            // 1. Room type filter
            if (!activeTypeFilter.equals("ALL")) {
                if (!room.getType().equalsIgnoreCase(activeTypeFilter)) continue;
            }

            // 2. Price filter — parse LKR from tv_price_list format "LKR 112,000"
            long roomLkr = parseLkr(room);
            if (roomLkr > maxPriceFilter) continue;

            // 3. Availability filter
            if (availableOnlyFilter && !room.isAvailable()) continue;

            roomList.add(room);
        }
        adapter.notifyDataSetChanged();
    }

    // ── Parse LKR price from RoomModel (price stored as USD "$350") ───────────
    private long parseLkr(RoomModel room) {
        try {
            String raw = room.getPrice().replace("$", "").replace(",", "").trim();
            double usd = Double.parseDouble(raw);
            return Math.round(usd * 320.0);
        } catch (Exception e) {
            return 0L;
        }
    }

    // ── Room type filter chips ─────────────────────────────────────────────────
    private void setupFilters() {
        filterAll.setOnClickListener(v -> {
            setActiveFilter(filterAll);
            activeTypeFilter = "ALL";
            applyFilters();
        });
        filterOcean.setOnClickListener(v -> {
            setActiveFilter(filterOcean);
            activeTypeFilter = "OCEAN VIEW";
            applyFilters();
        });
        filterDeluxe.setOnClickListener(v -> {
            setActiveFilter(filterDeluxe);
            activeTypeFilter = "DELUXE";
            applyFilters();
        });
        filterSuite.setOnClickListener(v -> {
            setActiveFilter(filterSuite);
            activeTypeFilter = "PREMIUM";
            applyFilters();
        });
        filterVilla.setOnClickListener(v -> {
            setActiveFilter(filterVilla);
            activeTypeFilter = "VILLA";
            applyFilters();
        });
    }

    private void setActiveFilter(TextView active) {
        TextView[] filters = {filterAll, filterOcean, filterDeluxe, filterSuite, filterVilla};
        for (TextView f : filters) {
            f.setBackgroundResource(R.drawable.bg_filter_chip);
            f.setTextColor(getResources().getColor(R.color.text_secondary, null));
        }
        active.setBackgroundResource(R.drawable.bg_gold_badge);
        active.setTextColor(getResources().getColor(R.color.black_primary, null));
    }

    // ── Price range seekbar ────────────────────────────────────────────────────
    private void setupPriceSeekbar() {
        seekbarPrice.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Map 0–100 to 0–MAX_LKR
                maxPriceFilter = (long) (progress / 100.0 * MAX_LKR);
                // Show "Any" when at max
                if (progress == 100) {
                    tvPriceRangeLabel.setText("LKR 0 – Any");
                } else {
                    tvPriceRangeLabel.setText("LKR 0 – "
                            + String.format("%,d", maxPriceFilter));
                }
                applyFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar)  {}
        });
    }

    // ── Availability switch ────────────────────────────────────────────────────
    private void setupAvailabilitySwitch() {
        switchAvailableOnly.setOnCheckedChangeListener((btn, isChecked) -> {
            availableOnlyFilter = isChecked;
            applyFilters();
        });
    }

    // ── Add Room Dialog (admin only) ───────────────────────────────────────────
    private void showAddRoomDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_room);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText etName        = dialog.findViewById(R.id.et_room_name);
        EditText etPrice       = dialog.findViewById(R.id.et_room_price);
        EditText etAmenities   = dialog.findViewById(R.id.et_room_amenities);
        EditText etDescription = dialog.findViewById(R.id.et_room_description);
        Spinner  spinnerType   = dialog.findViewById(R.id.spinner_room_type);

        String[] roomTypes = {"OCEAN VIEW", "DELUXE", "PREMIUM", "VILLA"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item, roomTypes);
        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel_add);
        MaterialButton btnSave   = dialog.findViewById(R.id.btn_save_room);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name        = etName.getText().toString().trim();
            String priceStr    = etPrice.getText().toString().trim();
            String amenities   = etAmenities.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String type        = spinnerType.getSelectedItem().toString();

            if (name.isEmpty()) {
                etName.setError("Room name is required");
                etName.requestFocus();
                return;
            }
            if (name.length() < 3) {
                etName.setError("Name must be at least 3 characters");
                etName.requestFocus();
                return;
            }
            if (priceStr.isEmpty()) {
                etPrice.setError("Price is required");
                etPrice.requestFocus();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    etPrice.setError("Price must be greater than 0");
                    etPrice.requestFocus();
                    return;
                }
                if (price > 10000) {
                    etPrice.setError("Price seems too high");
                    etPrice.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etPrice.setError("Enter a valid price");
                etPrice.requestFocus();
                return;
            }

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            firebaseHelper.addRoom(name, type, price, amenities, description,
                    new FirebaseHelper.OnOperationListener() {
                        @Override
                        public void onSuccess(String id) {
                            if (getActivity() == null) return;
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(),
                                        "Room added!", Toast.LENGTH_SHORT).show();
                                loadAllRooms();
                                dialog.dismiss();
                            });
                        }
                        @Override
                        public void onFailure(String error) {
                            if (getActivity() == null) return;
                            requireActivity().runOnUiThread(() -> {
                                btnSave.setEnabled(true);
                                btnSave.setText("Save Room");
                                Toast.makeText(requireContext(),
                                        "Failed: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
        });

        dialog.show();
    }

    @Override
    public void onBookRoom(RoomModel room) {
        if (!SessionManager.isLoggedIn()) {
            Toast.makeText(requireContext(),
                    "Please login to book a room", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            return;
        }
        Intent intent = new Intent(requireContext(), BookingActivity.class);
        intent.putExtra("room_id",    room.getId());
        intent.putExtra("room_name",  room.getName());
        intent.putExtra("room_type",  room.getType());
        intent.putExtra("room_price", room.getPrice());
        intent.putExtra("room_image", room.getImageUrl());
        startActivity(intent);
    }

    @Override
    public void onDeleteRoom(RoomModel room, int position) {
        if (!SessionManager.isAdmin()) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Room")
                .setMessage("Are you sure you want to delete \""
                        + room.getName() + "\"?")
                .setPositiveButton("Delete", (dialogInterface, which) -> {
                    firebaseHelper.deleteRoom(room.getId(),
                            new FirebaseHelper.OnDeleteListener() {
                                @Override
                                public void onSuccess() {
                                    if (getActivity() == null) return;
                                    requireActivity().runOnUiThread(() -> {
                                        // Remove from both lists
                                        allRooms.remove(room);
                                        adapter.removeItem(position);
                                        Toast.makeText(requireContext(),
                                                "Room deleted!",
                                                Toast.LENGTH_SHORT).show();
                                    });
                                }
                                @Override
                                public void onFailure(String error) {
                                    if (getActivity() == null) return;
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(),
                                                    "Failed: " + error,
                                                    Toast.LENGTH_SHORT).show());
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}