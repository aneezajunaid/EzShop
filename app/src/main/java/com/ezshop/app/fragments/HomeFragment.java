package com.ezshop.app.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.firebase.firestore.DocumentSnapshot;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;
import com.ezshop.app.R;
import com.ezshop.app.activities.ExploreActivity;
import com.ezshop.app.activities.ProductDetailActivity;
import com.ezshop.app.adapters.BannerAdapter;
import com.ezshop.app.adapters.ProductCardAdapter;
import com.ezshop.app.adapters.ProductRowAdapter;
import com.ezshop.app.models.Product;
import com.ezshop.app.utils.Constants;
import com.ezshop.app.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvWelcome, tvBalance, btnTopUp, tvSeeAllBest, tvSeeAllRec;
    private RecyclerView rvBestSellers, rvRecommendations;
    private ViewPager2 vpBanner;
    private DotsIndicator dotsIndicator;
    private LinearLayout llCategories;

    private ProductCardAdapter bestSellersAdapter;
    private ProductRowAdapter recommendationsAdapter;
    private List<Product> bestSellers = new ArrayList<>();
    private List<Product> recommendations = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initViews(view);
        setupAdapters();
        setupBanner(view);
        setupCategories();
        loadProducts();
        loadUserBalance();
        return view;
    }

    private void initViews(View v) {
        tvWelcome         = v.findViewById(R.id.tvWelcome);
        tvBalance         = v.findViewById(R.id.tvBalance);
        btnTopUp          = v.findViewById(R.id.btnTopUp);
        tvSeeAllBest      = v.findViewById(R.id.tvSeeAllBest);
        tvSeeAllRec       = v.findViewById(R.id.tvSeeAllRec);
        rvBestSellers     = v.findViewById(R.id.rvBestSellers);
        rvRecommendations = v.findViewById(R.id.rvRecommendations);
        vpBanner          = v.findViewById(R.id.vpBanner);
        dotsIndicator     = v.findViewById(R.id.dotsIndicator);
        llCategories      = v.findViewById(R.id.llCategories);

        View etSearch = v.findViewById(R.id.etSearch);
        if (etSearch != null) etSearch.setOnClickListener(x -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), ExploreActivity.class));
            }
        });

        tvSeeAllBest.setOnClickListener(x -> startActivity(new Intent(getActivity(), ExploreActivity.class)));
        tvSeeAllRec.setOnClickListener(x  -> startActivity(new Intent(getActivity(), ExploreActivity.class)));

        btnTopUp.setOnClickListener(x ->
                android.widget.Toast.makeText(getContext(), "Top Up feature coming soon!", android.widget.Toast.LENGTH_SHORT).show()
        );
    }

    private void setupAdapters() {
        bestSellersAdapter = new ProductCardAdapter(getContext(), bestSellers, product -> openDetail(product));
        LinearLayoutManager llm = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        rvBestSellers.setLayoutManager(llm);
        rvBestSellers.setAdapter(bestSellersAdapter);

        recommendationsAdapter = new ProductRowAdapter(getContext(), recommendations, product -> openDetail(product));
        rvRecommendations.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRecommendations.setAdapter(recommendationsAdapter);
        rvRecommendations.setNestedScrollingEnabled(false);
    }

    private void setupBanner(View v) {
        List<BannerAdapter.BannerItem> bannerList = new ArrayList<>();
        BannerAdapter bannerAdapter = new BannerAdapter(getContext(), bannerList);
        vpBanner.setAdapter(bannerAdapter);
        dotsIndicator.attachTo(vpBanner);

        FirebaseHelper.getDb()
                .collection("banners")
                .orderBy("order")
                .get()
                .addOnSuccessListener(snapshot -> {
                    bannerList.clear();
                    if (!snapshot.isEmpty()) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                            bannerList.add(new BannerAdapter.BannerItem(
                                    doc.getString("tag")      != null ? doc.getString("tag")      : "",
                                    doc.getString("title")    != null ? doc.getString("title")    : "",
                                    doc.getString("discount") != null ? doc.getString("discount") : "",
                                    doc.getString("imageUrl") != null ? doc.getString("imageUrl") : ""
                            ));
                        }
                    } else {
                        bannerList.add(new BannerAdapter.BannerItem("V1 5G", "Get. Set. Turbo", "$58",       ""));
                        bannerList.add(new BannerAdapter.BannerItem("NEW",   "New Arrivals",    "$20 off",   ""));
                        bannerList.add(new BannerAdapter.BannerItem("SALE",  "Best Deals",      "Up to 30%", ""));
                    }
                    bannerAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    bannerList.add(new BannerAdapter.BannerItem("V1 5G", "Get. Set. Turbo", "$58", ""));
                    bannerAdapter.notifyDataSetChanged();
                });
    }

    private void setupCategories() {
        llCategories.removeAllViews();
        for (String cat : Constants.CATEGORIES) {
            TextView chip = new TextView(getContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (int) (40 * getResources().getDisplayMetrics().density)
            );
            params.setMargins(0, 0, (int)(10 * getResources().getDisplayMetrics().density), 0);
            chip.setLayoutParams(params);
            chip.setText(cat);
            chip.setTextSize(13);
            chip.setTextColor(Color.parseColor("#1A1A2E"));
            chip.setPadding(28, 0, 28, 0);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setBackground(requireContext().getDrawable(R.drawable.bg_chip));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(x -> filterByCategory(cat));
            llCategories.addView(chip);
        }
    }

    private void loadProducts() {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    bestSellers.clear();
                    recommendations.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Product p = doc.toObject(Product.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            if (p.isBestSeller()) bestSellers.add(p);
                            recommendations.add(p);
                        }
                    }
                    bestSellersAdapter.notifyDataSetChanged();
                    recommendationsAdapter.notifyDataSetChanged();
                });
    }

    private void loadUserBalance() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Double balance = doc.getDouble("balance");
                        if (balance != null) tvBalance.setText(String.format("$ %.3f", balance));
                        String name = doc.getString("name");
                        if (name != null) tvWelcome.setText("Welcome Back, " + name.split(" ")[0] + " 👋");
                    }
                });
    }

    private void openDetail(Product product) {
        if (getActivity() == null) return;
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        intent.putExtra(com.ezshop.app.utils.Constants.EXTRA_PRODUCT_ID, product.getId());
        startActivity(intent);
    }

    private void filterByCategory(String category) {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(snapshot -> {
                    recommendations.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Product p = doc.toObject(Product.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            recommendations.add(p);
                        }
                    }
                    recommendationsAdapter.notifyDataSetChanged();
                });
    }
}