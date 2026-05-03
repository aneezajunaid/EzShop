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
import com.ezshop.app.models.Product;
import java.util.List;

public class ProductRowAdapter extends RecyclerView.Adapter<ProductRowAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onClick(Product product);
    }

    private Context context;
    private List<Product> products;
    private OnProductClickListener listener;

    public ProductRowAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        this.context  = context;
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(product.getFormattedPrice());
        holder.tvRating.setText(product.getFormattedRating());
        holder.tvLocation.setText(product.getLocation() != null ? product.getLocation() : "");

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context).load(product.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(holder.ivProduct);
        } else {
            holder.ivProduct.setBackgroundResource(R.drawable.bg_image_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(product);
        });
    }

    @Override
    public int getItemCount() { return products.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvPrice, tvRating, tvLocation;

        ViewHolder(View itemView) {
            super(itemView);
            ivProduct  = itemView.findViewById(R.id.ivProduct);
            tvName     = itemView.findViewById(R.id.tvName);
            tvPrice    = itemView.findViewById(R.id.tvPrice);
            tvRating   = itemView.findViewById(R.id.tvRating);
            tvLocation = itemView.findViewById(R.id.tvLocation);
        }
    }
}
