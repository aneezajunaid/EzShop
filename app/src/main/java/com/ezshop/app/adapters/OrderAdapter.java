package com.ezshop.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ezshop.app.R;
import com.ezshop.app.models.Order;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private Context context;
    private List<Order> orders;

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders  = orders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        String shortId = order.getId() != null && order.getId().length() > 8
            ? order.getId().substring(0, 8).toUpperCase()
            : (order.getId() != null ? order.getId() : "N/A");
        holder.tvOrderId.setText("Order #" + shortId);
        holder.tvStatus.setText(order.getStatus() != null ? order.getStatus() : "Pending");
        holder.tvTotal.setText("Total: " + order.getFormattedTotal());
        holder.tvProductName.setText(order.getFirstProductName() != null ? order.getFirstProductName() : "Order");

        if (order.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
            holder.tvDate.setText(sdf.format(order.getCreatedAt()));
        }

        String img = order.getFirstProductImage();
        if (img != null && !img.isEmpty()) {
            Glide.with(context).load(img)
                .placeholder(R.drawable.bg_image_placeholder)
                .into(holder.ivProduct);
        }

        // Color-code status
        switch (order.getStatus() != null ? order.getStatus() : "") {
            case "Delivered":   holder.tvStatus.setTextColor(context.getColor(R.color.statusGreen));  break;
            case "Processing":
            case "Shipped":     holder.tvStatus.setTextColor(context.getColor(R.color.statusOrange)); break;
            case "Cancelled":   holder.tvStatus.setTextColor(context.getColor(R.color.statusRed));    break;
            default:            holder.tvStatus.setTextColor(context.getColor(R.color.textSecondary));
        }
    }

    @Override
    public int getItemCount() { return orders.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvDate, tvProductName, tvTotal;
        ImageView ivProduct;

        ViewHolder(View itemView) {
            super(itemView);
            tvOrderId    = itemView.findViewById(R.id.tvOrderId);
            tvStatus     = itemView.findViewById(R.id.tvStatus);
            tvDate       = itemView.findViewById(R.id.tvDate);
            tvProductName= itemView.findViewById(R.id.tvProductName);
            tvTotal      = itemView.findViewById(R.id.tvTotal);
            ivProduct    = itemView.findViewById(R.id.ivProduct);
        }
    }
}
