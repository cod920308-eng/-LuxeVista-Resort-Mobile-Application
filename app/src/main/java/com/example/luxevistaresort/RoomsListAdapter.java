package com.example.luxevistaresort;

import android.content.Context;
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

public class RoomsListAdapter extends RecyclerView.Adapter<RoomsListAdapter.RoomListViewHolder> {

    private static final double USD_TO_LKR = 320.0;

    public interface OnRoomActionListener {
        void onBookRoom(RoomModel room);
        void onDeleteRoom(RoomModel room, int position);
    }

    private Context              context;
    private List<RoomModel>      rooms;
    private OnRoomActionListener listener;

    public RoomsListAdapter(Context context, List<RoomModel> rooms,
                            OnRoomActionListener listener) {
        this.context  = context;
        this.rooms    = rooms;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_room_list, parent, false);
        return new RoomListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomListViewHolder holder, int position) {
        RoomModel room = rooms.get(position);

        holder.tvRoomType.setText(room.getType());
        holder.tvRoomName.setText(room.getName());
        holder.tvAmenities.setText(room.getAmenities());
        holder.tvRating.setText("⭐ " + room.getRating());
        holder.tvDescription.setText(room.getDescription());

        // ─── Price: LKR primary + USD secondary ───
        String priceStr = room.getPrice().replace("$", "").trim();
        try {
            double usd = Double.parseDouble(priceStr);
            long   lkr = Math.round(usd * USD_TO_LKR);
            holder.tvPrice.setText("LKR " + String.format("%,d", lkr));

        } catch (NumberFormatException e) {
            holder.tvPrice.setText(room.getPrice());
            holder.tvPriceUsd.setText("");
        }

        // ─── Load image ───
        Glide.with(context)
                .load(room.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_room)
                .error(R.drawable.placeholder_room)
                .centerCrop()
                .into(holder.ivRoom);

        // ─── Book button ───
        holder.btnBook.setOnClickListener(v -> listener.onBookRoom(room));

        // ─── Delete button ───
        holder.btnDelete.setOnClickListener(v ->
                listener.onDeleteRoom(room, holder.getAdapterPosition()));

        // ─── Hide delete for non-admins ───
        holder.btnDelete.setVisibility(
                SessionManager.isAdmin() ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() { return rooms.size(); }

    public void removeItem(int position) {
        if (position >= 0 && position < rooms.size()) {
            rooms.remove(position);
            notifyItemRemoved(position);
        }
    }

    static class RoomListViewHolder extends RecyclerView.ViewHolder {
        ImageView      ivRoom;
        TextView       tvRoomType, tvRoomName, tvAmenities,
                tvPrice, tvPriceUsd, tvRating, tvDescription;
        MaterialButton btnBook, btnDelete;

        RoomListViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRoom        = itemView.findViewById(R.id.iv_room_list);
            tvRoomType    = itemView.findViewById(R.id.tv_room_type_list);
            tvRoomName    = itemView.findViewById(R.id.tv_room_name_list);
            tvAmenities   = itemView.findViewById(R.id.tv_amenities_list);
            tvPrice       = itemView.findViewById(R.id.tv_price_list);

            tvRating      = itemView.findViewById(R.id.tv_rating_list);
            tvDescription = itemView.findViewById(R.id.tv_description_list);
            btnBook       = itemView.findViewById(R.id.btn_book_room);
            btnDelete     = itemView.findViewById(R.id.btn_delete_room);
        }
    }
}