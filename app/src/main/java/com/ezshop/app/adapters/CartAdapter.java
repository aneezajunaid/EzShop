package com.ezshop.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ezshop.app.R;
import com.ezshop.app.models.CartItem;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnQtyChangedListener {
        void onQtyChanged(CartItem item, int newQty);
    }

    public interface OnDeleteListener {
        void onDelete(CartItem item);
    }

    private Context context;
    private List<CartItem> cartItems;
    private OnQtyChangedListener qtyListener;
    private OnDeleteListener deleteListener;

    public CartAdapter(Context context, List<CartItem> cartItems,
                       OnQtyChangedListener qtyListener, OnDeleteListener deleteListener) {
        this.context        = context;
        this.cartItems      = cartItems;
        this.qtyListener    = qtyListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.tvName.setText(item.getName());
        holder.tvVariant.setText(item.getVariant() != null ? item.getVariant() : "");
        holder.tvPrice.setText(item.getFormattedPrice());
        holder.tvQty.setText(String.valueOf(item.getQuantity()));

        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(context).load(item.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(holder.ivProduct);
        } else {
            holder.ivProduct.setBackgroundResource(R.drawable.bg_image_placeholder);
        }

        holder.btnPlus.setOnClickListener(v -> {
            int newQty = item.getQuantity() + 1;
            item.setQuantity(newQty);
            holder.tvQty.setText(String.valueOf(newQty));
            if (qtyListener != null) qtyListener.onQtyChanged(item, newQty);
        });

        holder.btnMinus.setOnClickListener(v -> {
            int newQty = item.getQuantity() - 1;
            if (newQty <= 0) {
                if (deleteListener != null) deleteListener.onDelete(item);
            } else {
                item.setQuantity(newQty);
                holder.tvQty.setText(String.valueOf(newQty));
                if (qtyListener != null) qtyListener.onQtyChanged(item, newQty);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(item);
        });
    }

    @Override
    public int getItemCount() { return cartItems.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvVariant, tvPrice, tvQty;
        ImageButton btnPlus, btnMinus, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName    = itemView.findViewById(R.id.tvName);
            tvVariant = itemView.findViewById(R.id.tvVariant);
            tvPrice   = itemView.findViewById(R.id.tvPrice);
            tvQty     = itemView.findViewById(R.id.tvQty);
            btnPlus   = itemView.findViewById(R.id.btnPlus);
            btnMinus  = itemView.findViewById(R.id.btnMinus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
