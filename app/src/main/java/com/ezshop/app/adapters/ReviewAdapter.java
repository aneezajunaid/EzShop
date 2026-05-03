package com.ezshop.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ezshop.app.R;
import com.ezshop.app.models.Review;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private List<Review> reviews;

    public ReviewAdapter(List<Review> reviews) {
        this.reviews = reviews;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.tvReviewerName.setText(review.getReviewerName() != null ? review.getReviewerName() : "Anonymous");
        holder.tvReview.setText(review.getComment() != null ? review.getComment() : "");
        holder.tvDate.setText(review.getDate() != null ? review.getDate() : "");

        // Show/hide 5th star based on rating
        if (review.getRating() >= 5) {
            holder.ivStar5.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.ivStar5.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }

    @Override
    public int getItemCount() { return reviews.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReviewerName, tvDate, tvReview;
        ImageView ivStar5;

        ViewHolder(View itemView) {
            super(itemView);
            tvReviewerName = itemView.findViewById(R.id.tvReviewerName);
            tvDate         = itemView.findViewById(R.id.tvDate);
            tvReview       = itemView.findViewById(R.id.tvReview);
            ivStar5        = itemView.findViewById(R.id.ivStar5);
        }
    }
}
