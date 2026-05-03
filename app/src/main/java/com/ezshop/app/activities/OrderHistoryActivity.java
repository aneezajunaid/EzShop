package com.ezshop.app.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ezshop.app.R;
import com.ezshop.app.adapters.OrderAdapter;
import com.ezshop.app.models.Order;
import com.ezshop.app.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private ImageButton btnBack;
    private TextView tvEmpty;

    private OrderAdapter adapter;
    private List<Order> orders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        rvOrders = findViewById(R.id.rvOrders);
        btnBack  = findViewById(R.id.btnBack);
        tvEmpty  = findViewById(R.id.tvEmpty); // 👈 add this in XML

        btnBack.setOnClickListener(v -> finish());

        adapter = new OrderAdapter(this, orders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);

        loadOrders();
    }

    private void loadOrders() {
        String uid = FirebaseHelper.getCurrentUserId();

        if (uid == null) {
            Log.e("ORDER_DEBUG", "User not logged in");
            return;
        }

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_ORDERS)
                .whereEqualTo("userId", uid)
                // ⚠️ TEMP: remove orderBy if index not created
                //.orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {

                    orders.clear();

                    if (snapshot.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvOrders.setVisibility(View.GONE);
                        return;
                    }

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Order order = doc.toObject(Order.class);

                        if (order != null) {
                            order.setId(doc.getId());
                            orders.add(order);
                        }
                    }

                    tvEmpty.setVisibility(View.GONE);
                    rvOrders.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("ORDER_DEBUG", "Error loading orders", e);
                    tvEmpty.setText("Failed to load orders");
                    tvEmpty.setVisibility(View.VISIBLE);
                });
    }
}