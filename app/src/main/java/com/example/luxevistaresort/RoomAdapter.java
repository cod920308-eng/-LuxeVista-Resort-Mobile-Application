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
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private Context context;
    private List<RoomModel> rooms;

    public RoomAdapter(Context context, List<RoomModel> rooms) {
        this.context = context;
        this.rooms   = rooms;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_room_card, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomModel room = rooms.get(position);

        holder.tvRoomType.setText(room.getType());
        holder.tvRoomName.setText(room.getName());
        holder.tvAmenities.setText(room.getAmenities());
        holder.tvRating.setText("⭐ " + room.getRating());

        Glide.with(context)
                .load(room.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_room)
                .error(R.drawable.placeholder_room)
                .centerCrop()
                .into(holder.ivRoom);

        holder.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingActivity.class);
            intent.putExtra("room_name",  room.getName());
            intent.putExtra("room_price", room.getPrice());
            intent.putExtra("room_type",  room.getType());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        ImageView ivRoom, ivFavourite;
        TextView  tvRoomType, tvRoomName, tvAmenities, tvRating;
        View      btnBook;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRoom      = itemView.findViewById(R.id.iv_room);
            ivFavourite = itemView.findViewById(R.id.iv_favourite);
            tvRoomType  = itemView.findViewById(R.id.tv_room_type);
            tvRoomName  = itemView.findViewById(R.id.tv_room_name);
            tvAmenities = itemView.findViewById(R.id.tv_amenities);
            tvRating    = itemView.findViewById(R.id.tv_rating);
            btnBook     = itemView.findViewById(R.id.btn_book);
        }
    }
}