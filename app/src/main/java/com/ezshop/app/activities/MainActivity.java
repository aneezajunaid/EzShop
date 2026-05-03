package com.ezshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.ezshop.app.R;
import com.ezshop.app.fragments.HomeFragment;
import com.ezshop.app.fragments.ExploreFragment;
import com.ezshop.app.fragments.CartFragment;
import com.ezshop.app.fragments.ProfileFragment;
import com.ezshop.app.utils.FirebaseHelper;
import com.ezshop.app.utils.SeedData;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Seed sample data on first launch
        SeedData.seedProductsIfEmpty(FirebaseHelper.getDb());

        bottomNav = findViewById(R.id.bottomNav);
        loadFragment(new HomeFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home)    fragment = new HomeFragment();
            else if (id == R.id.nav_explore) fragment = new ExploreFragment();
            else if (id == R.id.nav_cart)    fragment = new CartFragment();
            else if (id == R.id.nav_profile) fragment = new ProfileFragment();

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.flContainer, fragment)
            .commit();
    }

}
