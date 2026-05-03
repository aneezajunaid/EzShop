package com.ezshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.ezshop.app.R;
import com.ezshop.app.adapters.CartAdapter;
import com.ezshop.app.models.CartItem;
import com.ezshop.app.models.Order;
import com.ezshop.app.utils.Constants;
import com.ezshop.app.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private EditText etShipping;
    private RadioButton rbEzpay, rbBCA, rbPaypal;
    private MaterialButton btnOrderNow;
    private ImageButton btnBack;

    private List<CartItem> cartItems = new ArrayList<>();
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        initViews();
        loadCart();
    }

    private void initViews() {
        rvProducts  = findViewById(R.id.rvProducts);
        etShipping  = findViewById(R.id.etShipping);
        rbEzpay     = findViewById(R.id.rbEzpay);
        rbBCA       = findViewById(R.id.rbBCA);
        rbPaypal    = findViewById(R.id.rbPaypal);
        btnOrderNow = findViewById(R.id.btnOrderNow);
        btnBack     = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        rbEzpay.setOnClickListener(v -> { rbBCA.setChecked(false); rbPaypal.setChecked(false); });
        rbBCA.setOnClickListener(v ->   { rbEzpay.setChecked(false); rbPaypal.setChecked(false); });
        rbPaypal.setOnClickListener(v ->{ rbEzpay.setChecked(false); rbBCA.setChecked(false); });

        adapter = new CartAdapter(this, cartItems, (item, qty) -> {}, item -> {});
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setAdapter(adapter);

        btnOrderNow.setOnClickListener(v -> placeOrder());
    }

    private void loadCart() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    cartItems.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        CartItem item = doc.toObject(CartItem.class);
                        if (item != null) {
                            item.setId(doc.getId());
                            cartItems.add(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private String getSelectedPayment() {
        if (rbBCA.isChecked())    return Constants.PAYMENT_BCA;
        if (rbPaypal.isChecked()) return Constants.PAYMENT_PAYPAL;
        return Constants.PAYMENT_EZPAY;
    }

    private void placeOrder() {
        String address = etShipping.getText().toString().trim();
        if (address.isEmpty()) {
            etShipping.setError("Enter your shipping address");
            return;
        }
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        double total = 0;
        for (CartItem item : cartItems) total += item.getTotalPrice();

        double discount  = total * Constants.PROMO_DISCOUNT;
        double finalTotal = total - discount;

        String firstProductName  = cartItems.get(0).getName();
        String firstProductImage = cartItems.get(0).getImageUrl();

        Map<String, Object> order = new HashMap<>();
        order.put("userId",            FirebaseHelper.getCurrentUserId());
        order.put("totalAmount",       finalTotal);
        order.put("shippingAddress",   address);
        order.put("paymentMethod",     getSelectedPayment());
        order.put("promoCode",         Constants.PROMO_CODE);
        order.put("discount",          discount);
        order.put("status",            Constants.ORDER_STATUS_PENDING);
        order.put("createdAt",         new Date());
        order.put("firstProductName",  firstProductName);
        order.put("firstProductImage", firstProductImage);

        List<Map<String, Object>> itemMaps = new ArrayList<>();
        for (CartItem c : cartItems) {
            Map<String, Object> m = new HashMap<>();
            m.put("productId", c.getProductId());
            m.put("name",      c.getName());
            m.put("price",     c.getPrice());
            m.put("quantity",  c.getQuantity());
            m.put("variant",   c.getVariant());
            m.put("imageUrl",  c.getImageUrl());
            itemMaps.add(m);
        }
        order.put("items", itemMaps);

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_ORDERS)
                .add(order)
                .addOnSuccessListener(ref -> {
                    clearCart();
                    Toast.makeText(this, "Order placed successfully! 🎉", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(this, OrderHistoryActivity.class));
                    finishAffinity();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to place order: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void clearCart() {
        String uid = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_CART)
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        doc.getReference().delete();
                    }
                });
    }
}