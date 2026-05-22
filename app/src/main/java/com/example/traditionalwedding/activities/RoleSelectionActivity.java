package com.example.traditionalwedding.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.traditionalwedding.databinding.ActivityRoleSelectionBinding;
import com.example.traditionalwedding.utils.Constants;
import com.example.traditionalwedding.utils.PreferenceHelper;

public class RoleSelectionActivity extends AppCompatActivity {

    private ActivityRoleSelectionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.cardGroom.setOnClickListener(v -> saveRoleAndOpenApp(Constants.ROLE_GROOM));
        binding.cardBride.setOnClickListener(v -> saveRoleAndOpenApp(Constants.ROLE_BRIDE));
        binding.txtSkip.setOnClickListener(v -> saveRoleAndOpenApp(Constants.ROLE_GROOM));
    }

    private void saveRoleAndOpenApp(String role) {
        PreferenceHelper.saveRole(this, role);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
