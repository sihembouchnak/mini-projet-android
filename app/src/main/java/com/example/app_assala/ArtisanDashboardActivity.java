package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityArtisanDashboardBinding;
import com.example.app_assala.firebase.FirebaseDataMapper;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Order;
import com.example.app_assala.models.OrderItem;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ArtisanDashboardActivity extends AppCompatActivity {

    private ActivityArtisanDashboardBinding binding;
    private ProductAdapter productAdapter;
    private ArtisanOrderAdapter orderAdapter;
    private boolean showingProducts = true;
    private ListenerRegistration productsListener;
    private ListenerRegistration ordersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArtisanDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        User user = FirebaseManager.getInstance().getCurrentUser();
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !"artisan".equals(user.getRole())
                || firebaseUser == null || !user.getUid().equals(firebaseUser.getUid())) {
            Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupHeader(user);
        setupAdapters();
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnLogout.setOnClickListener(v -> signOutAndReturn());
        binding.toggleGroupArtisan.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnViewProducts) {
                showingProducts = true;
                binding.rvArtisanList.setAdapter(productAdapter);
            } else if (checkedId == R.id.btnViewOrders) {
                showingProducts = false;
                binding.rvArtisanList.setAdapter(orderAdapter);
            }
        });
        binding.fabAddProduct.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditProductActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenToArtisanData();
    }

    @Override
    protected void onStop() {
        removeListeners();
        super.onStop();
    }

    private void setupHeader(User user) {
        binding.tvArtisanHeader.setText("Espace Artisan • " + user.getNom());
        binding.tvArtisanSub.setText(user.getRegion() != null ? user.getRegion() : "Sud Tunisien");
    }

    private void setupAdapters() {
        productAdapter = new ProductAdapter(this, product -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            intent.putExtra("EDIT_PRODUCT", product);
            startActivity(intent);
        });
        orderAdapter = new ArtisanOrderAdapter(this, this::advanceOrderStatus);
        binding.rvArtisanList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvArtisanList.setAdapter(productAdapter);
    }

    private void listenToArtisanData() {
        User user = FirebaseManager.getInstance().getCurrentUser();
        if (user == null) return;
        removeListeners();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        productsListener = firestore.collection("Products")
                .whereEqualTo("artisanId", user.getUid())
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        showError(error);
                        return;
                    }
                    List<Product> products = new ArrayList<>();
                    if (snapshot != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot document : snapshot.getDocuments()) {
                            products.add(FirebaseDataMapper.toProduct(document));
                        }
                    }
                    binding.tvStatProductsCount.setText(String.valueOf(products.size()));
                    productAdapter.setProducts(products);
                });

        ordersListener = firestore.collection("Orders")
                .whereArrayContains("artisanIds", user.getUid())
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        showError(error);
                        return;
                    }
                    List<Order> orders = new ArrayList<>();
                    double revenue = 0;
                    if (snapshot != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot document : snapshot.getDocuments()) {
                            Order order = FirebaseDataMapper.toOrder(document);
                            double artisanTotal = 0;
                            for (OrderItem item : order.getItems()) {
                                if (user.getUid().equals(item.getArtisanId())) {
                                    artisanTotal += item.getPrice() * item.getQuantity();
                                }
                            }
                            order.setTotalAmount(artisanTotal);
                            revenue += artisanTotal;
                            orders.add(order);
                        }
                    }
                    binding.tvStatRevenue.setText(String.format("%.2f TND", revenue));
                    orderAdapter.setOrders(orders);
                });
    }

    private void removeListeners() {
        if (productsListener != null) {
            productsListener.remove();
            productsListener = null;
        }
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
    }

    private void advanceOrderStatus(Order order) {
        String nextStatus = OrderStatusFlow.nextStatus(order.getStatus());
        if (nextStatus == null) {
            Toast.makeText(this, "Cette commande a déjà atteint son statut final.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("Orders").document(order.getId())
                .update("status", nextStatus, "updatedAt", FieldValue.serverTimestamp())
                .addOnSuccessListener(unused -> Toast.makeText(this,
                        "Statut de la commande mis à jour : " + nextStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(this, this::showError);
    }

    private void showError(Exception error) {
        String message = error.getLocalizedMessage();
        Toast.makeText(this, message == null ? "Opération Firebase impossible." : message,
                Toast.LENGTH_LONG).show();
    }

    private void signOutAndReturn() {
        removeListeners();
        FirebaseManager.getInstance().setCurrentUser(null);
        FirebaseManager.getInstance().clearCart();
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
