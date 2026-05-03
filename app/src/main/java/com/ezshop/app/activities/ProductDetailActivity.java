package com.ezshop.app.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;
import com.ezshop.app.R;
import com.ezshop.app.adapters.ImagePagerAdapter;
import com.ezshop.app.adapters.ReviewAdapter;
import com.ezshop.app.models.CartItem;
import com.ezshop.app.models.Product;
import com.ezshop.app.models.Review;
import com.ezshop.app.utils.Constants;
import com.ezshop.app.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {

    private ViewPager2 vpImages;
    private DotsIndicator dotsIndicator;
    private TextView tvName, tvPrice, tvRating, tvCondition, tvWeight, tvCategory,
            tvStorefront, tvDescription, tvMoreInfo, tvStoreName, tvStoreStatus,
            tvStoreLocation, tvStoreRating;
    private LinearLayout llColors;
    private RecyclerView rvReviews;
    private MaterialButton btnAddToCart, btnFollow;
    private ImageButton btnBack, btnChat, btnShare;
    private ImageView ivStore;

    private String productId;
    private Product product;
    private String selectedColor = "";
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        initViews();
        setupRecyclerView();
        loadProduct();
    }

    private void initViews() {
        vpImages        = findViewById(R.id.vpImages);
        dotsIndicator   = findViewById(R.id.dotsIndicator);
        tvName          = findViewById(R.id.tvName);
        tvPrice         = findViewById(R.id.tvPrice);
        tvRating        = findViewById(R.id.tvRating);
        tvCondition     = findViewById(R.id.tvCondition);
        tvWeight        = findViewById(R.id.tvWeight);
        tvCategory      = findViewById(R.id.tvCategory);
        tvStorefront    = findViewById(R.id.tvStorefront);
        tvDescription   = findViewById(R.id.tvDescription);
        tvMoreInfo      = findViewById(R.id.tvMoreInfo);
        tvStoreName     = findViewById(R.id.tvStoreName);
        tvStoreStatus   = findViewById(R.id.tvStoreStatus);
        tvStoreLocation = findViewById(R.id.tvStoreLocation);
        tvStoreRating   = findViewById(R.id.tvStoreRating);
        llColors        = findViewById(R.id.llColors);
        rvReviews       = findViewById(R.id.rvReviews);
        btnAddToCart    = findViewById(R.id.btnAddToCart);
        btnFollow       = findViewById(R.id.btnFollow);
        btnBack         = findViewById(R.id.btnBack);
        btnChat         = findViewById(R.id.btnChat);
        btnShare        = findViewById(R.id.btnShare);
        ivStore         = findViewById(R.id.ivStore);

        btnBack.setOnClickListener(v -> finish());
        btnAddToCart.setOnClickListener(v -> addToCart());
        btnFollow.setOnClickListener(v ->
                Toast.makeText(this, "Following " + (product != null ? product.getStoreName() : "store"), Toast.LENGTH_SHORT).show()
        );

        tvMoreInfo.setOnClickListener(v -> {
            tvDescription.setMaxLines(tvDescription.getMaxLines() == 3 ? Integer.MAX_VALUE : 3);
            tvMoreInfo.setText(tvDescription.getMaxLines() == 3 ? "More Information" : "Less Information");
        });
    }

    private void setupRecyclerView() {
        reviewAdapter = new ReviewAdapter(reviewList);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        rvReviews.setAdapter(reviewAdapter);
        rvReviews.setNestedScrollingEnabled(false);
    }

    private void loadProduct() {
        if (productId == null) { finish(); return; }

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .document(productId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        product = doc.toObject(Product.class);
                        if (product != null) {
                            product.setId(doc.getId());
                            populateUI();
                            loadReviews();
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading product", Toast.LENGTH_SHORT).show()
                );
    }

    private void populateUI() {
        tvName.setText(product.getName());
        tvPrice.setText(product.getFormattedPrice());
        tvRating.setText(product.getFormattedRating());
        tvCondition.setText(": " + (product.getCondition() != null ? product.getCondition() : "New"));
        tvWeight.setText(": " + (product.getWeight() != null ? product.getWeight() : "N/A"));
        tvCategory.setText(": " + (product.getCategory() != null ? product.getCategory() : "N/A"));
        tvStorefront.setText(": " + (product.getStorefront() != null ? product.getStorefront() : "N/A"));
        tvDescription.setText(product.getDescription() != null ? product.getDescription() : "");
        tvStoreName.setText(product.getStoreName() != null ? product.getStoreName() : "EzShop Store");
        tvStoreLocation.setText(" · " + (product.getLocation() != null ? product.getLocation() : "Jakarta"));
        tvStoreRating.setText(String.format("%.1f Rating Store", product.getRating()));

        List<String> images = new ArrayList<>();
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            images.addAll(product.getImageUrls());
        } else {
            images.add(product.getImageUrl() != null ? product.getImageUrl() : "");
        }
        ImagePagerAdapter pagerAdapter = new ImagePagerAdapter(this, images);
        vpImages.setAdapter(pagerAdapter);
        dotsIndicator.attachTo(vpImages);

        setupColors();
    }

    private void setupColors() {
        llColors.removeAllViews();
        List<String> colors = product.getColors();
        if (colors == null || colors.isEmpty()) {
            colors = Arrays.asList("White", "Black", "Blue", "Yellow");
        }

        String[] colorHexMap = { "#FFFFFF", "#1565C0", "#1A1A1A", "#FFA000", "#E0E0E0" };

        for (int i = 0; i < colors.size(); i++) {
            final String colorName = colors.get(i);
            View colorView = new View(this);
            int size   = (int) (40 * getResources().getDisplayMetrics().density);
            int margin = (int) (8  * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(0, 0, margin, 0);
            colorView.setLayoutParams(params);

            int hex;
            try {
                hex = Color.parseColor(colorHexMap[i % colorHexMap.length]);
            } catch (Exception e) {
                hex = Color.LTGRAY;
            }

            android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
            circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            circle.setColor(hex);
            if (i == 0) {
                circle.setStroke(3, Color.BLACK);
                selectedColor = colorName;
            }
            colorView.setBackground(circle);
            colorView.setOnClickListener(v -> {
                selectedColor = colorName;
                setupColors();
                Toast.makeText(this, colorName + " selected", Toast.LENGTH_SHORT).show();
            });
            llColors.addView(colorView);
        }
    }

    private void loadReviews() {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_REVIEWS)
                .whereEqualTo("productId", productId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    reviewList.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        Review review = doc.toObject(Review.class);
                        if (review != null) {
                            review.setId(doc.getId());
                            reviewList.add(review);
                        }
                    }
                    reviewAdapter.notifyDataSetChanged();
                });
    }

    private void addToCart() {
        if (!FirebaseHelper.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }
        if (product == null) return;

        String userId = FirebaseHelper.getCurrentUserId();
        CartItem item = new CartItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getImageUrl() != null ? product.getImageUrl() : "",
                selectedColor,
                1,
                userId
        );

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .whereEqualTo("userId", userId)
                .whereEqualTo("productId", product.getId())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.isEmpty()) {
                        DocumentSnapshot existing = snapshot.getDocuments().get(0);  // ✅ fixed
                        long qty = (long) existing.get("quantity");
                        existing.getReference().update("quantity", qty + 1);
                        Toast.makeText(this, "Quantity updated in cart!", Toast.LENGTH_SHORT).show();
                    } else {
                        FirebaseHelper.getDb()
                                .collection(FirebaseHelper.COLLECTION_CART)
                                .add(item)
                                .addOnSuccessListener(ref ->
                                        Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
                                );
                    }
                });
    }
}