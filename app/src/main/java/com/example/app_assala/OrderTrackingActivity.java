package com.example.app_assala;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivityOrderTrackingBinding;
import com.example.app_assala.databinding.DialogAddReviewBinding;
import com.example.app_assala.firebase.FirebaseDataMapper;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Order;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

public class OrderTrackingActivity extends AppCompatActivity {

    private ActivityOrderTrackingBinding binding;
    private Order currentOrder;
    private ListenerRegistration ordersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddReview.setOnClickListener(v -> showAddReviewDialog());
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenToOrders();
    }

    @Override
    protected void onStop() {
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
        super.onStop();
    }

    private void listenToOrders() {
        User user = FirebaseManager.getInstance().getCurrentUser();
        if (user == null || FirebaseAuth.getInstance().getCurrentUser() == null
                || !user.getUid().equals(FirebaseAuth.getInstance().getCurrentUser().getUid())) {
            showEmptyState();
            return;
        }
        ordersListener = FirebaseFirestore.getInstance().collection("Orders")
                .whereEqualTo("clientId", user.getUid())
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Impossible de charger les commandes : "
                                + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    Order latest = null;
                    if (snapshot != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot document : snapshot.getDocuments()) {
                            Order order = FirebaseDataMapper.toOrder(document);
                            if (latest == null || order.getCreatedAt() > latest.getCreatedAt()) {
                                latest = order;
                            }
                        }
                    }
                    if (latest == null) {
                        showEmptyState();
                    } else {
                        displayOrder(latest);
                    }
                });
    }

    private void showEmptyState() {
        currentOrder = null;
        binding.cardOrderTracking.setVisibility(View.GONE);
        binding.tvEmptyOrders.setVisibility(View.VISIBLE);
        binding.btnAddReview.setEnabled(false);
    }

    private void displayOrder(Order order) {
        currentOrder = order;
        binding.cardOrderTracking.setVisibility(View.VISIBLE);
        binding.tvEmptyOrders.setVisibility(View.GONE);
        binding.btnAddReview.setEnabled(!order.getItems().isEmpty());
        binding.tvOrderId.setText("Commande #" + order.getId());
        binding.tvOrderStatus.setText(order.getStatus());

        String status = order.getStatus();
        binding.step1.setAlpha(1.0f);
        binding.step2.setAlpha("En attente".equals(status) ? 0.4f : 1.0f);
        binding.step3.setAlpha("En attente".equals(status)
                || "En cours de préparation".equals(status) ? 0.4f : 1.0f);
        binding.step4.setAlpha("Livré".equals(status) ? 1.0f : 0.4f);
    }

    private void showAddReviewDialog() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) return;
        DialogAddReviewBinding dialogBinding = DialogAddReviewBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Déposer un avis")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Envoyer", null)
                .setNegativeButton("Annuler", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> saveReview(dialog, dialogBinding)));
        dialog.show();
    }

    private void saveReview(AlertDialog dialog, DialogAddReviewBinding dialogBinding) {
        User user = FirebaseManager.getInstance().getCurrentUser();
        String comment = dialogBinding.etReviewComment.getText() == null
                ? "" : dialogBinding.etReviewComment.getText().toString().trim();
        float rating = dialogBinding.ratingBar.getRating();
        if (user == null || currentOrder == null || rating < 1 || comment.length() > 2000) {
            Toast.makeText(this, "Choisissez une note entre 1 et 5 et un commentaire valide.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> review = new HashMap<>();
        review.put("productId", currentOrder.getItems().get(0).getProductId());
        review.put("orderId", currentOrder.getId());
        review.put("clientId", user.getUid());
        review.put("clientName", user.getNom());
        review.put("rating", rating);
        review.put("comment", comment);
        review.put("createdAt", FieldValue.serverTimestamp());
        FirebaseFirestore.getInstance().collection("Reviews").add(review)
                .addOnSuccessListener(reference -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Avis enregistré.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(this, error -> Toast.makeText(this,
                        "Enregistrement de l’avis impossible : " + error.getLocalizedMessage(),
                        Toast.LENGTH_LONG).show());
    }
}
