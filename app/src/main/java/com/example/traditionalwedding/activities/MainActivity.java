package com.example.traditionalwedding.activities;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.traditionalwedding.R;
import com.example.traditionalwedding.databinding.ActivityMainBinding;
import com.example.traditionalwedding.fragments.BudgetFragment;
import com.example.traditionalwedding.fragments.ChecklistFragment;
import com.example.traditionalwedding.fragments.DashboardFragment;
import com.example.traditionalwedding.fragments.GuestsFragment;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_NAV = "STATE_SELECTED_NAV";

    private ActivityMainBinding binding;
    private int selectedNavId = R.id.nav_dashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            selectedNavId = savedInstanceState.getInt(STATE_SELECTED_NAV, R.id.nav_dashboard);
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedNavId && getSupportFragmentManager().findFragmentById(R.id.frameContainer) != null) {
                return true;
            }
            selectedNavId = itemId;
            loadFragment(createFragment(itemId));
            return true;
        });

        binding.bottomNav.setSelectedItemId(selectedNavId);
        if (getSupportFragmentManager().findFragmentById(R.id.frameContainer) == null) {
            loadFragment(createFragment(selectedNavId));
        }
    }

    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_checklist) {
            return new ChecklistFragment();
        }
        if (itemId == R.id.nav_guests) {
            return new GuestsFragment();
        }
        if (itemId == R.id.nav_budget) {
            return new BudgetFragment();
        }
        return new DashboardFragment();
    }

    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.frameContainer, fragment)
                .commit();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(STATE_SELECTED_NAV, selectedNavId);
        super.onSaveInstanceState(outState);
    }
}
