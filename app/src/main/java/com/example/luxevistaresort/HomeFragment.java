package com.example.luxevistaresort;

import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView   rvAttractions, rvHero;
    private TextView       tvGreeting;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragement_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        firebaseHelper = FirebaseHelper.getInstance();

        tvGreeting    = view.findViewById(R.id.tv_greeting);
        rvAttractions = view.findViewById(R.id.rv_attractions);
        rvHero        = view.findViewById(R.id.rv_hero_banner);

        setGreeting();
        setupServiceChips(view);
        setupAttractionsRecycler();
        loadHeroBannerFromFirebase();
        setupOffersBanner(view);
        setupSearch(view);
        setupViewAllButtons(view);
        setupTopBarClicks(view);
    }

    // ── Greeting with gold name ───────────────────────────────────────────────
    private void setGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String g = hour < 12 ? "Good Morning" : hour < 17 ? "Good Afternoon" : "Good Evening";
        String name = SessionManager.isLoggedIn()
                ? SessionManager.getCurrentEmail().split("@")[0] : "Guest";
        name = name.substring(0, 1).toUpperCase() + name.substring(1);

        String full = g + ", " + name + " 👋";
        SpannableString spannable = new SpannableString(full);
        int start = full.indexOf(name);
        int end   = start + name.length();
        spannable.setSpan(
                new ForegroundColorSpan(
                        requireContext().getColor(R.color.gold_primary)),
                start, end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        tvGreeting.setText(spannable);
    }

    // ── View All buttons ──────────────────────────────────────────────────────
    private void setupViewAllButtons(View view) {
        view.findViewById(R.id.tv_view_all_services).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).navigateToServices();
        });

        view.findViewById(R.id.tv_view_all_attractions).setOnClickListener(v -> {
            setupAttractionsRecyclerExpanded();
            view.findViewById(R.id.tv_view_all_attractions).setVisibility(View.GONE);
        });
    }

    // ── Hero banner — load top rated rooms from Firebase ─────────────────────
    private void loadHeroBannerFromFirebase() {
        firebaseHelper.getAllRooms(new FirebaseHelper.OnRoomsLoadedListener() {
            @Override
            public void onSuccess(List<RoomModel> rooms) {
                if (getActivity() == null || !isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    Collections.sort(rooms,
                            (a, b) -> Float.compare(b.getRating(), a.getRating()));
                    List<RoomModel> heroRooms =
                            rooms.subList(0, Math.min(3, rooms.size()));
                    setupHeroBanner(heroRooms);
                });
            }
            @Override
            public void onFailure(String error) {
                if (getActivity() == null || !isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    List<RoomModel> fallback = getSampleRooms();
                    Collections.sort(fallback,
                            (a, b) -> Float.compare(b.getRating(), a.getRating()));
                    setupHeroBanner(fallback.subList(0, Math.min(3, fallback.size())));
                });
            }
        });
    }

    // ── Hero banner snap slider ───────────────────────────────────────────────
    private void setupHeroBanner(List<RoomModel> heroRooms) {
        HeroBannerAdapter heroAdapter =
                new HeroBannerAdapter(requireContext(), heroRooms);
        rvHero.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false));
        if (rvHero.getOnFlingListener() == null) {
            new androidx.recyclerview.widget.PagerSnapHelper()
                    .attachToRecyclerView(rvHero);
        }
        rvHero.setAdapter(heroAdapter);
    }

    // ── Exclusive Offers banner ───────────────────────────────────────────────
    private void setupOffersBanner(View view) {
        view.findViewById(R.id.btn_claim_offer).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).navigateToProfile();
        });

        LinearLayout offersContainer =
                view.findViewById(R.id.ll_home_offers_container);
        if (offersContainer == null) return;

        addOfferRow(offersContainer,
                R.drawable.ic_heart,
                "Free Breakfast Upgrade",
                "Book 3+ nights, get breakfast included");

        addOfferRow(offersContainer,
                R.drawable.ic_services,
                "Yacht Cruise Package",
                "Book yacht + cabana, save $50");
    }

    private void addOfferRow(LinearLayout container, int iconRes,
                             String title, String subtitle) {
        View divider = new View(requireContext());
        LinearLayout.LayoutParams divParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
        divParams.setMargins(0, 24, 0, 24);
        divider.setBackgroundColor(requireContext().getColor(R.color.divider));
        container.addView(divider, divParams);

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(requireContext());
        int dp38 = (int) (38 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp38, dp38);
        icon.setLayoutParams(iconParams);
        icon.setImageResource(iconRes);
        icon.setBackgroundResource(R.drawable.bg_icon_circle_dark);
        int p = (int) (8 * getResources().getDisplayMetrics().density);
        icon.setPadding(p, p, p, p);
        androidx.core.widget.ImageViewCompat.setImageTintList(
                icon, android.content.res.ColorStateList.valueOf(
                        requireContext().getColor(R.color.gold_primary)));

        LinearLayout textBlock = new LinearLayout(requireContext());
        textBlock.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        int ml = (int) (12 * getResources().getDisplayMetrics().density);
        textParams.setMarginStart(ml);
        textBlock.setLayoutParams(textParams);

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(title);
        tvTitle.setTextColor(requireContext().getColor(R.color.text_primary));
        tvTitle.setTextSize(14);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvSub = new TextView(requireContext());
        tvSub.setText(subtitle);
        tvSub.setTextColor(requireContext().getColor(R.color.text_secondary));
        tvSub.setTextSize(12);

        textBlock.addView(tvTitle);
        textBlock.addView(tvSub);
        row.addView(icon);
        row.addView(textBlock);
        container.addView(row);
    }

    // ── Search bar ────────────────────────────────────────────────────────────
    private void setupSearch(View view) {
        EditText etSearch = view.findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                String q = s.toString().trim().toLowerCase();
                if (q.isEmpty() || getActivity() == null) return;

                if (q.contains("room") || q.contains("suite") ||
                        q.contains("villa") || q.contains("deluxe") ||
                        q.contains("ocean") || q.contains("book")) {
                    ((MainActivity) getActivity()).navigateToRooms();

                } else if (q.contains("spa") || q.contains("dining") ||
                        q.contains("pool") || q.contains("tour") ||
                        q.contains("service") || q.contains("massage") ||
                        q.contains("cabana") || q.contains("yacht")) {
                    ((MainActivity) getActivity()).navigateToServices();

                } else if (q.contains("booking") || q.contains("reservation") ||
                        q.contains("check")) {
                    ((MainActivity) getActivity()).navigateToBookings();

                } else if (q.contains("profile") || q.contains("account") ||
                        q.contains("offer") || q.contains("promo")) {
                    ((MainActivity) getActivity()).navigateToProfile();
                }
            }
        });
    }

    // ── Top bar clicks ────────────────────────────────────────────────────────
    private void setupTopBarClicks(View view) {
        view.findViewById(R.id.iv_profile).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).navigateToProfile();
        });
        view.findViewById(R.id.iv_notification).setOnClickListener(v ->
                startActivity(new android.content.Intent(
                        requireContext(), NotificationsActivity.class)));
    }

    // ── Service chips ─────────────────────────────────────────────────────────
    private void setupServiceChips(View view) {
        setupChip(view, R.id.chip_spa,       R.drawable.ic_spa,      "Spa");
        setupChip(view, R.id.chip_dining,    R.drawable.ic_services, "Dining");
        setupChip(view, R.id.chip_pool,      R.drawable.ic_rooms,    "Pool");
        setupChip(view, R.id.chip_beach,     R.drawable.ic_bookings, "Beach Tour");
        setupChip(view, R.id.chip_concierge, R.drawable.ic_profile,  "Concierge");
    }

    private void setupChip(View parent, int chipId, int iconRes, String label) {
        View chip = parent.findViewById(chipId);
        ((ImageView) chip.findViewById(R.id.iv_service_icon))
                .setImageResource(iconRes);
        ((TextView) chip.findViewById(R.id.tv_service_label))
                .setText(label);
        chip.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).navigateToServices();
        });
    }

    // ── Attractions ───────────────────────────────────────────────────────────
    private void setupAttractionsRecycler() {
        List<AttractionModel> list = getAllAttractions();
        AttractionAdapter adapter = new AttractionAdapter(
                requireContext(), list.subList(0, Math.min(4, list.size())));
        rvAttractions.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvAttractions.setAdapter(adapter);
    }

    private void setupAttractionsRecyclerExpanded() {
        rvAttractions.setAdapter(
                new AttractionAdapter(requireContext(), getAllAttractions()));
    }

    private List<AttractionModel> getAllAttractions() {
        List<AttractionModel> list = new ArrayList<>();
        list.add(new AttractionModel("Surfing Lessons",   "WATER SPORT", "0.5 km",
                "https://images.unsplash.com/photo-1502680390469-be75c86b636f?w=400"));
        list.add(new AttractionModel("Beach Bonfire",     "EXPERIENCE",  "0.2 km",
                "https://images.stockcake.com/public/7/d/c/7dc26f67-1ad1-40e0-8785-a2cd8746ee63_large/beach-bonfire-gathering-stockcake.jpg"));
        list.add(new AttractionModel("Snorkeling Tour",   "ADVENTURE",   "1.0 km",
                "https://media-cdn.tripadvisor.com/media/attractions-splice-spp-674x446/15/7b/66/0c.jpg"));
        list.add(new AttractionModel("Sunset Cruise",     "BOAT TOUR",   "Marina",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400"));
        list.add(new AttractionModel("Coral Reef Diving", "ADVENTURE",   "2.0 km",
                "https://images.unsplash.com/photo-1559827260-dc66d52bef19?w=400"));
        list.add(new AttractionModel("Fishing Trip",      "EXPERIENCE",  "1.5 km",
                "https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?w=400"));
        list.add(new AttractionModel("Jungle Trekking",   "ADVENTURE",   "3.0 km",
                "https://images.unsplash.com/photo-1448375240586-882707db888b?w=400"));
        list.add(new AttractionModel("Local Market Tour", "CULTURE",     "1.2 km",
                "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400"));
        return list;
    }

    // ── Fallback sample rooms for hero ────────────────────────────────────────
    private List<RoomModel> getSampleRooms() {
        List<RoomModel> list = new ArrayList<>();
        list.add(new RoomModel("Ocean View Suite",   "OCEAN VIEW", "$350",
                "🛏 King Bed · 🛁 Jacuzzi", 4.9f,
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600"));
        list.add(new RoomModel("Presidential Suite", "PREMIUM",    "$680",
                "🛏 King Bed · 🏊 Pool", 4.9f,
                "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=600"));
        list.add(new RoomModel("Garden Villa",       "VILLA",      "$450",
                "🛏 Twin Beds · 🌿 Garden", 4.8f,
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=600"));
        return list;
    }
}