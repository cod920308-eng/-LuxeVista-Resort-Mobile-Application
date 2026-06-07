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
import java.util.List;

public class AttractionAdapter extends RecyclerView.Adapter<AttractionAdapter.AttractionViewHolder> {

    private Context context;
    private List<AttractionModel> attractions;

    public AttractionAdapter(Context context, List<AttractionModel> attractions) {
        this.context     = context;
        this.attractions = attractions;
    }

    @NonNull
    @Override
    public AttractionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_attraction_card, parent, false);
        return new AttractionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttractionViewHolder holder, int position) {
        AttractionModel attraction = attractions.get(position);

        holder.tvCategory.setText(attraction.getCategory());
        holder.tvName.setText(attraction.getName());
        holder.tvDistance.setText("📍 " + attraction.getDistance());

        Glide.with(context)
                .load(attraction.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_attraction)
                .error(R.drawable.placeholder_attraction)
                .centerCrop()
                .into(holder.ivAttraction);
    }

    @Override
    public int getItemCount() {
        return attractions.size();
    }

    static class AttractionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAttraction;
        TextView  tvCategory, tvName, tvDistance;

        AttractionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAttraction = itemView.findViewById(R.id.iv_attraction);
            tvCategory   = itemView.findViewById(R.id.tv_attraction_category);
            tvName       = itemView.findViewById(R.id.tv_attraction_name);
            tvDistance   = itemView.findViewById(R.id.tv_attraction_distance);
        }
    }
}