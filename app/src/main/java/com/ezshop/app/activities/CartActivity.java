package com.ezshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.ezshop.app.R;
import com.ezshop.app.adapters.CartAdapter;
import com.ezshop.app.adapters.ProductRowAdapter;
import com.ezshop.app.models.CartItem;
import com.ezshop.app.models.Product;
import com.ezshop.app.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot; // Added this import

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems, rvLastSeen;
    private TextView tvTotal;
    private MaterialButton btnCheckout;
    private ImageButton btnBack;

    private CartAdapter cartAdapter;
    private ProductRowAdapter lastSeenAdapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private List<Product> lastSeenProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        initViews();
        loadCart();
        loadLastSeen();
    }

    private void initViews() {
        rvCartItems  = findViewById(R.id.rvCartItems);
        rvLastSeen   = findViewById(R.id.rvLastSeen);
        tvTotal      = findViewById(R.id.tvTotal);
        btnCheckout  = findViewById(R.id.btnCheckout);
        btnBack      = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        cartAdapter = new CartAdapter(this, cartItems, this::onQtyChanged, this::onItemDeleted);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(cartAdapter);

        lastSeenAdapter = new ProductRowAdapter(this, lastSeenProducts, product -> {
            Intent i = new Intent(this, ProductDetailActivity.class);
            i.putExtra("product_id", product.getId());
            startActivity(i);
        });
        LinearLayoutManager llm = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvLastSeen.setLayoutManager(llm);
        rvLastSeen.setAdapter(lastSeenAdapter);

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, CheckoutActivity.class));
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
                    // Changed 'var' to 'DocumentSnapshot'
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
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
                .limit(5)
                .get()
                .addOnSuccessListener(snapshot -> {
                    lastSeenProducts.clear();
                    // Changed 'var' to 'DocumentSnapshot'
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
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
        if (newQty <= 0) {
            onItemDeleted(item);
            return;
        }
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
                .delete()
                .addOnSuccessListener(a ->
                        Toast.makeText(this, "Removed from cart", Toast.LENGTH_SHORT).show()
                );
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalPrice();
        }
        tvTotal.setText(String.format("$ %.2f", total));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateTotal();
    }
}