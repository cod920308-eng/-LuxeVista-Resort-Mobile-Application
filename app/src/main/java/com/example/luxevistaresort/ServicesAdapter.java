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

public class ServicesAdapter extends RecyclerView.Adapter<ServicesAdapter.ServiceViewHolder> {

    public interface OnServiceActionListener {
        void onReserveService(ServiceModel service);
    }

    private Context                 context;
    private List<ServiceModel>      services;
    private OnServiceActionListener listener;

    public ServicesAdapter(Context context, List<ServiceModel> services,
                           OnServiceActionListener listener) {
        this.context  = context;
        this.services = services;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_service_card, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        ServiceModel service = services.get(position);

        holder.tvCategory.setText(service.getCategory());
        holder.tvName.setText(service.getName());
        holder.tvDescription.setText(service.getDescription());
        holder.tvPrice.setText(service.getPrice());
        holder.tvDuration.setText(service.getDuration());
        holder.tvAvailability.setText(service.isAvailable() ? "Available" : "Unavailable");
        holder.tvAvailability.setTextColor(context.getResources().getColor(
                service.isAvailable() ? R.color.success : R.color.error, null));

        Glide.with(context)
                .load(service.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_room)
                .centerCrop()
                .into(holder.ivService);

        holder.btnBook.setOnClickListener(v -> listener.onReserveService(service));
    }

    @Override
    public int getItemCount() { return services.size(); }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        ImageView      ivService;
        TextView       tvCategory, tvName, tvDescription,
                       tvPrice, tvDuration, tvAvailability;
        MaterialButton btnBook;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivService      = itemView.findViewById(R.id.iv_service);
            tvCategory     = itemView.findViewById(R.id.tv_service_category);
            tvName         = itemView.findViewById(R.id.tv_service_name);
            tvDescription  = itemView.findViewById(R.id.tv_service_description);
            tvPrice        = itemView.findViewById(R.id.tv_service_price);
            tvDuration     = itemView.findViewById(R.id.tv_service_duration);
            tvAvailability = itemView.findViewById(R.id.tv_availability);
            btnBook        = itemView.findViewById(R.id.btn_book_service);
        }
    }
}
