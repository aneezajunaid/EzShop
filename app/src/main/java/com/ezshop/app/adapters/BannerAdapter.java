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
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.ezshop.app.R;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.ViewHolder> {

    public static class BannerItem {
        public String tag;
        public String title;
        public String discount;
        public String imageUrl;

        public BannerItem(String tag, String title, String discount, String imageUrl) {
            this.tag      = tag;
            this.title    = title;
            this.discount = discount;
            this.imageUrl = imageUrl;
        }
    }

    private Context context;
    private List<BannerItem> banners;

    public BannerAdapter(Context context, List<BannerItem> banners) {
        this.context = context;
        this.banners = banners;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_banner, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BannerItem banner = banners.get(position);

        holder.tvBannerTag.setText(banner.tag != null ? banner.tag : "");
        holder.tvBannerTitle.setText(banner.title != null ? banner.title : "");
        holder.tvBannerDiscount.setText(banner.discount != null ? banner.discount : "");

        if (banner.imageUrl != null && !banner.imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(banner.imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.bg_image_placeholder)
                    .error(R.drawable.bg_image_placeholder)
                    .into(holder.ivBanner);
        } else {
            holder.ivBanner.setBackgroundResource(R.drawable.bg_image_placeholder);
        }
    }

    @Override
    public int getItemCount() { return banners.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBannerTag, tvBannerTitle, tvBannerDiscount;
        ImageView ivBanner;

        ViewHolder(View itemView) {
            super(itemView);
            tvBannerTag      = itemView.findViewById(R.id.tvBannerTag);
            tvBannerTitle    = itemView.findViewById(R.id.tvBannerTitle);
            tvBannerDiscount = itemView.findViewById(R.id.tvBannerDiscount);
            ivBanner         = itemView.findViewById(R.id.ivBanner);
        }
    }
}