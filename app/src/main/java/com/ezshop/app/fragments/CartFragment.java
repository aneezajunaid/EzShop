package com.ezshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.ezshop.app.R;
import com.ezshop.app.activities.CheckoutActivity;
import com.ezshop.app.activities.ProductDetailActivity;
import com.ezshop.app.adapters.CartAdapter;
import com.ezshop.app.adapters.ProductCardAdapter;
import com.ezshop.app.models.CartItem;
import com.ezshop.app.models.Product;
import com.ezshop.app.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView rvCartItems, rvLastSeen;
    private TextView tvTotal;
    private MaterialButton btnCheckout;

    private CartAdapter cartAdapter;
    private ProductCardAdapter lastSeenAdapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private List<Product> lastSeenProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_cart, container, false);
        initViews(view);
        loadCart();
        loadLastSeen();
        return view;
    }

    private void initViews(View v) {
        rvCartItems = v.findViewById(R.id.rvCartItems);
        rvLastSeen  = v.findViewById(R.id.rvLastSeen);
        tvTotal     = v.findViewById(R.id.tvTotal);
        btnCheckout = v.findViewById(R.id.btnCheckout);

        View btnBack = v.findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setVisibility(View.GONE);

        cartAdapter = new CartAdapter(requireContext(), cartItems,
                (item, qty) -> onQtyChanged(item, qty),
                item -> onItemDeleted(item));
        rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCartItems.setAdapter(cartAdapter);

        lastSeenAdapter = new ProductCardAdapter(getContext(), lastSeenProducts, product -> {
            if (getActivity() == null) return;
            Intent i = new Intent(getActivity(), ProductDetailActivity.class);
            i.putExtra("product_id", product.getId());
            startActivity(i);
        });
        rvLastSeen.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvLastSeen.setAdapter(lastSeenAdapter);

        btnCheckout.setOnClickListener(x -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(getActivity(), CheckoutActivity.class));
        });
    }

    private void loadCart() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) return;
                    cartItems.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        CartItem item = doc.toObject(CartItem.class);
                        if (item != null) {
                            item.setId(doc.getId());
                            cartItems.add(item);
                        }
                    }
                    cartAdapter.notifyDataSetChanged();
                    updateTotal();
                });
    }

    private void loadLastSeen() {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .limit(6)
                .get()
                .addOnSuccessListener(snapshot -> {
                    lastSeenProducts.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        Product p = doc.toObject(Product.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            lastSeenProducts.add(p);
                        }
                    }
                    lastSeenAdapter.notifyDataSetChanged();
                });
    }

    private void onQtyChanged(CartItem item, int newQty) {
        if (newQty <= 0) { onItemDeleted(item); return; }
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .document(item.getId())
                .update("quantity", newQty)
                .addOnSuccessListener(a -> updateTotal());
    }

    private void onItemDeleted(CartItem item) {
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .document(item.getId())
                .delete();
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) total += item.getTotalPrice();
        if (tvTotal != null) tvTotal.setText(String.format("$ %.2f", total));
    }
}