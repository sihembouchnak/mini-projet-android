package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityCartBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.OrderItem;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding binding;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        updateCartUI();

        binding.btnCheckout.setOnClickListener(v -> {
            if (!FirebaseManager.getInstance().getCart().isEmpty()) {
                Intent intent = new Intent(this, CheckoutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(this, position -> {
            FirebaseManager.getInstance().removeFromCart(position);
            updateCartUI();
        });
        binding.rvCart.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCart.setAdapter(adapter);
    }

    private void updateCartUI() {
        List<OrderItem> cart = FirebaseManager.getInstance().getCart();
        adapter.setItems(cart);

        if (cart.isEmpty()) {
            binding.tvEmptyCart.setVisibility(View.VISIBLE);
            binding.rvCart.setVisibility(View.GONE);
            binding.cardTotal.setVisibility(View.GONE);
        } else {
            binding.tvEmptyCart.setVisibility(View.GONE);
            binding.rvCart.setVisibility(View.VISIBLE);
            binding.cardTotal.setVisibility(View.VISIBLE);
            binding.tvTotalAmount.setText(String.format("%.2f TND", FirebaseManager.getInstance().getCartTotal()));
        }
    }
}
