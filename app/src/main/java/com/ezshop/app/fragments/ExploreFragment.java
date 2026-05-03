package com.ezshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.ezshop.app.R;
import com.ezshop.app.activities.ProductDetailActivity;
import com.ezshop.app.adapters.ProductRowAdapter;
import com.ezshop.app.models.Product;
import com.ezshop.app.utils.Constants;
import com.ezshop.app.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {

    private EditText etSearch;
    private LinearLayout llCategories;
    private ChipGroup chipGroupTrending;
    private RecyclerView rvProducts;
    private TextView tvSeeAll;

    private ProductRowAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> allProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);
        initViews(view);
        setupSearch();
        setupCategories();
        setupTrendingChips();
        loadProducts();
        return view;
    }

    private void initViews(View v) {
        etSearch          = v.findViewById(R.id.etSearch);
        llCategories      = v.findViewById(R.id.llCategories);
        chipGroupTrending = v.findViewById(R.id.chipGroupTrending);
        rvProducts        = v.findViewById(R.id.rvProducts);
        tvSeeAll          = v.findViewById(R.id.tvSeeAll);

        adapter = new ProductRowAdapter(getContext(), productList, product -> {
            if (getActivity() == null) return;
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            startActivity(intent);
        });
        rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        rvProducts.setAdapter(adapter);
        rvProducts.setNestedScrollingEnabled(false);

        tvSeeAll.setOnClickListener(v2 -> {
            productList.clear();
            productList.addAll(allProducts);
            adapter.notifyDataSetChanged();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { filterProducts(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategories() {
        llCategories.removeAllViews();
        int cols = 3;
        LinearLayout row = null;
        for (int i = 0; i < Constants.CATEGORIES.length; i++) {
            if (i % cols == 0) {
                row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.setMargins(0, 0, 0, (int)(10 * getResources().getDisplayMetrics().density));
                row.setLayoutParams(rowParams);
                llCategories.addView(row);
            }
            final String cat = Constants.CATEGORIES[i];
            TextView chip = new TextView(getContext());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                    (int)(42 * getResources().getDisplayMetrics().density), 1f);
            p.setMargins(0, 0, i % cols == cols - 1 ? 0 : (int)(8 * getResources().getDisplayMetrics().density), 0);
            chip.setLayoutParams(p);
            chip.setText(cat);
            chip.setTextSize(13);
            chip.setTextColor(android.graphics.Color.parseColor("#1A1A2E"));
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setBackground(requireContext().getDrawable(R.drawable.bg_chip));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(x -> filterByCategory(cat));
            if (row != null) row.addView(chip);
        }
    }

    private void setupTrendingChips() {
        chipGroupTrending.removeAllViews();
        for (String trend : Constants.TRENDING_SEARCHES) {
            Chip chip = new Chip(getContext());
            chip.setText(trend);
            chip.setChipBackgroundColorResource(R.color.bgWhite);
            chip.setChipStrokeColorResource(R.color.chipBorder);
            chip.setChipStrokeWidth(2f);
            chip.setTextColor(android.graphics.Color.parseColor("#1A1A2E"));
            chip.setOnClickListener(v -> {
                etSearch.setText(trend);
                filterProducts(trend);
            });
            chipGroupTrending.addView(chip);
        }
    }

    private void loadProducts() {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    allProducts.clear();
                    productList.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        Product p = doc.toObject(Product.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            allProducts.add(p);
                            if (p.isTrending()) productList.add(p);
                        }
                    }
                    if (productList.isEmpty()) productList.addAll(allProducts);
                    adapter.notifyDataSetChanged();
                });
    }

    private void filterProducts(String query) {
        productList.clear();
        if (query.isEmpty()) {
            productList.addAll(allProducts);
        } else {
            for (Product p : allProducts) {
                if (p.getName().toLowerCase().contains(query.toLowerCase()) ||
                        (p.getCategory() != null && p.getCategory().toLowerCase().contains(query.toLowerCase())) ||
                        (p.getStoreName() != null && p.getStoreName().toLowerCase().contains(query.toLowerCase()))) {
                    productList.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void filterByCategory(String category) {
        productList.clear();
        for (Product p : allProducts) {
            if (category.equalsIgnoreCase(p.getCategory())) productList.add(p);
        }
        adapter.notifyDataSetChanged();
    }
}