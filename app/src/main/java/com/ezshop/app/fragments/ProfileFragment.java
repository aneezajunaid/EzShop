package com.ezshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ezshop.app.R;
import com.ezshop.app.activities.AddressActivity;
import com.ezshop.app.activities.LoginActivity;
import com.ezshop.app.activities.NotificationsActivity;
import com.ezshop.app.activities.OrderHistoryActivity;
import com.ezshop.app.activities.MainActivity;
import com.ezshop.app.utils.FirebaseHelper;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvOrderCount, tvWishlistCount, tvReviewCount;

    private LinearLayout menuOrders, menuAddress, menuNotifications, menuSignOut;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);
        loadUser();
        loadOrderCount();

        return view;
    }

    private void initViews(View v) {

        tvName          = v.findViewById(R.id.tvName);
        tvEmail         = v.findViewById(R.id.tvEmail);
        tvOrderCount    = v.findViewById(R.id.tvOrderCount);
        tvWishlistCount = v.findViewById(R.id.tvWishlistCount);
        tvReviewCount   = v.findViewById(R.id.tvReviewCount);

        menuOrders       = v.findViewById(R.id.menuOrders);
        menuAddress      = v.findViewById(R.id.menuAddress);
        menuNotifications= v.findViewById(R.id.menuNotifications);
        menuSignOut      = v.findViewById(R.id.menuSignOut);

        // ✅ My Orders
        menuOrders.setOnClickListener(v1 ->
                startActivity(new Intent(getActivity(), OrderHistoryActivity.class))
        );

        // ✅ Address (FIXED)
        menuAddress.setOnClickListener(v1 ->
                startActivity(new Intent(getActivity(), AddressActivity.class))
        );

        // ✅ Notifications (FIXED)
        menuNotifications.setOnClickListener(v1 ->
                startActivity(new Intent(getActivity(), NotificationsActivity.class))
        );

        // ✅ Sign out
        menuSignOut.setOnClickListener(v1 -> signOut());
    }

    private void loadUser() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        String email = doc.getString("email");

                        if (tvName != null && name != null)
                            tvName.setText(name);

                        if (tvEmail != null && email != null)
                            tvEmail.setText(email);
                    }
                });
    }

    private void loadOrderCount() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        FirebaseHelper.getDb()
                .collection(FirebaseHelper.COLLECTION_ORDERS)
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (tvOrderCount != null)
                        tvOrderCount.setText(String.valueOf(snapshot.size()));
                });
    }

    private void signOut() {
        FirebaseHelper.getAuth().signOut();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
    }
}