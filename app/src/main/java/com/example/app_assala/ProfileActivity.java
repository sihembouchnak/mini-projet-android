package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivityProfileBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        User user = FirebaseManager.getInstance().getCurrentUser();
        if (user != null) {
            binding.tvProfileName.setText(user.getNom() != null ? user.getNom() : "Utilisateur Asala");
            binding.tvProfileRoleRegion.setText((user.getRole() != null ? user.getRole().toUpperCase() : "CLIENT")
                    + " • Région " + (user.getRegion() != null ? user.getRegion() : "Sud"));

            if ("admin".equalsIgnoreCase(user.getRole())) {
                binding.btnOpenDashboard.setVisibility(View.VISIBLE);
                binding.btnOpenDashboard.setText("Console Administrateur");
                binding.btnOpenDashboard.setOnClickListener(v -> {
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                });
            } else if ("artisan".equalsIgnoreCase(user.getRole())) {
                binding.btnOpenDashboard.setVisibility(View.VISIBLE);
                binding.btnOpenDashboard.setText("Espace Artisan");
                binding.btnOpenDashboard.setOnClickListener(v -> {
                    startActivity(new Intent(this, ArtisanDashboardActivity.class));
                });
            } else {
                binding.btnOpenDashboard.setVisibility(View.GONE);
            }
        } else {
            binding.btnOpenDashboard.setVisibility(View.GONE);
        }

        binding.btnTrackOrders.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrderTrackingActivity.class);
            startActivity(intent);
        });

        binding.btnSwitchRole.setOnClickListener(v -> {
            FirebaseManager.getInstance().setCurrentUser(null);
            FirebaseManager.getInstance().clearCart();
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
