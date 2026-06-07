package com.example.luxevistaresort;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ServiceReservationAdapter
        extends RecyclerView.Adapter<ServiceReservationAdapter.ViewHolder> {

    private final Context context;
    private final List<ServiceBookingModel> list;

    public ServiceReservationAdapter(Context context, List<ServiceBookingModel> list) {
        this.context = context;
        this.list    = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_service_reservation_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ServiceBookingModel m = list.get(position);
        h.tvName.setText(m.getServiceName());
        h.tvCategory.setText(m.getServiceCategory());
        h.tvStatus.setText(m.getStatus());
        h.tvDate.setText(m.getBookingDate());
        h.tvTime.setText(m.getBookingTime());
        h.tvPrice.setText(m.getServicePrice());
        h.tvDuration.setText(m.getServiceDuration());
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvStatus, tvDate, tvTime, tvPrice, tvDuration;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName     = v.findViewById(R.id.tv_res_service_name);
            tvCategory = v.findViewById(R.id.tv_res_category);
            tvStatus   = v.findViewById(R.id.tv_res_status);
            tvDate     = v.findViewById(R.id.tv_res_date);
            tvTime     = v.findViewById(R.id.tv_res_time);
            tvPrice    = v.findViewById(R.id.tv_res_price);
            tvDuration = v.findViewById(R.id.tv_res_duration);
        }
    }
}