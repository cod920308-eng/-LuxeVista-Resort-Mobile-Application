package com.example.luxevistaresort;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class HeroBannerAdapter
        extends RecyclerView.Adapter<HeroBannerAdapter.HeroViewHolder> {

    private final Context         context;
    private final List<RoomModel> rooms;

    public HeroBannerAdapter(Context context, List<RoomModel> rooms) {
        this.context = context;
        this.rooms   = rooms;
    }

    @NonNull
    @Override
    public HeroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_hero_banner, parent, false);
        return new HeroViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HeroViewHolder h, int position) {
        RoomModel room = rooms.get(position);

        h.tvRoomName.setText(room.getName());
        h.tvRoomMeta.setText("📍 Beachfront · King Bed · " + room.getAmenities());

        // Convert USD to LKR for display
        try {
            double usd = Double.parseDouble(
                    room.getPrice().replace("$", "").replace(",", "").trim());
            long lkr = Math.round(usd * 320.0);
            h.tvPrice.setText("LKR " + String.format("%,d", lkr) + "/night");
        } catch (Exception e) {
            h.tvPrice.setText(room.getPrice() + "/night");
        }

        Glide.with(context)
                .load(room.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_hero)
                .centerCrop()
                .into(h.ivHero);

        h.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingActivity.class);
            intent.putExtra("room_name",  room.getName());
            intent.putExtra("room_price", room.getPrice());
            intent.putExtra("room_type",  room.getType());
            intent.putExtra("room_image", room.getImageUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return rooms.size(); }

    static class HeroViewHolder extends RecyclerView.ViewHolder {
        ImageView      ivHero;
        TextView       tvRoomName, tvRoomMeta, tvPrice;
        MaterialButton btnBook;

        HeroViewHolder(@NonNull View v) {
            super(v);
            ivHero     = v.findViewById(R.id.iv_hero);
            tvRoomName = v.findViewById(R.id.tv_hero_room_name);
            tvRoomMeta = v.findViewById(R.id.tv_hero_room_meta);
            tvPrice    = v.findViewById(R.id.tv_hero_price);
            btnBook    = v.findViewById(R.id.btn_hero_book);
        }
    }
}