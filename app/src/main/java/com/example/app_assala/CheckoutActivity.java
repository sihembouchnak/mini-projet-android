package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivityCheckoutBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.OrderItem;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CheckoutActivity extends AppCompatActivity {

    private ActivityCheckoutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        User user = FirebaseManager.getInstance().getCurrentUser();
        if (user == null || !"client".equals(user.getRole())
                || FirebaseAuth.getInstance().getCurrentUser() == null
                || !user.getUid().equals(FirebaseAuth.getInstance().getCurrentUser().getUid())) {
            Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvSummaryTotal.setText(String.format("Montant estimé : %.2f TND",
                FirebaseManager.getInstance().getCartTotal()));

        binding.btnConfirmOrder.setOnClickListener(v -> placeOrder(user));
    }

    private void placeOrder(User user) {
        String address = binding.etAddress.getText() == null
                ? "" : binding.etAddress.getText().toString().trim();
        String phone = binding.etPhone.getText() == null
                ? "" : binding.etPhone.getText().toString().trim();
        if (address.isEmpty() || phone.isEmpty()) {
            binding.tilAddress.setError(address.isEmpty() ? "L’adresse est obligatoire" : null);
            binding.tilPhone.setError(phone.isEmpty() ? "Le téléphone est obligatoire" : null);
            return;
        }
        String digits = phone.replaceAll("\\D", "");
        if (!digits.matches("(216)?[0-9]{8}")) {
            binding.tilPhone.setError("Saisissez un numéro tunisien valide");
            return;
        }
        binding.tilAddress.setError(null);
        binding.tilPhone.setError(null);

        List<OrderItem> cart = FirebaseManager.getInstance().getCart();
        if (cart.isEmpty()) {
            Toast.makeText(this, "Votre panier est vide.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnConfirmOrder.setEnabled(false);
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        DocumentReference orderReference = firestore.collection("Orders").document();
        firestore.runTransaction(transaction -> createOrderTransaction(
                        transaction, firestore, orderReference, cart, user, address, phone))
                .addOnCompleteListener(task -> {
                    binding.btnConfirmOrder.setEnabled(true);
                    if (!task.isSuccessful()) {
                        Exception error = task.getException();
                        String message = error != null && error.getMessage() != null
                                && !error.getMessage().trim().isEmpty()
                                ? error.getMessage()
                                : "Impossible d’enregistrer la commande.";
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        return;
                    }
                    FirebaseManager.getInstance().clearCart();
                    Toast.makeText(this, "Commande enregistrée avec succès !", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(this, OrderTrackingActivity.class);
                    startActivity(intent);
                    finish();
                });
    }

    private Void createOrderTransaction(Transaction transaction, FirebaseFirestore firestore,
                                        DocumentReference orderReference, List<OrderItem> cart,
                                        User user, String address, String phone)
            throws FirebaseFirestoreException {
        List<DocumentReference> productReferences = new ArrayList<>();
        for (OrderItem item : cart) {
            productReferences.add(firestore.collection("Products").document(item.getProductId()));
        }

        List<DocumentSnapshot> productSnapshots = new ArrayList<>();
        for (DocumentReference reference : productReferences) {
            productSnapshots.add(transaction.get(reference));
        }

        List<Map<String, Object>> orderItems = new ArrayList<>();
        Map<String, Integer> quantities = new HashMap<>();
        Set<String> artisanIds = new HashSet<>();
        List<Integer> updatedStocks = new ArrayList<>();
        double total = 0;
        for (int i = 0; i < cart.size(); i++) {
            OrderItem cartItem = cart.get(i);
            DocumentSnapshot product = productSnapshots.get(i);
            if (!product.exists()) {
                throw new FirebaseFirestoreException("Un produit du panier n’existe plus.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Long storedStock = product.getLong("stock");
            Number storedPrice = product.get("price") instanceof Number
                    ? (Number) product.get("price") : null;
            String artisanId = product.getString("artisanId");
            if (storedStock == null || storedPrice == null || artisanId == null
                    || cartItem.getQuantity() <= 0 || cartItem.getQuantity() > storedStock) {
                throw new FirebaseFirestoreException("Stock insuffisant ou données produit invalides.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }

            double price = storedPrice.doubleValue();
            if (!Double.isFinite(price) || price <= 0) {
                throw new FirebaseFirestoreException("Prix produit invalide.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            total += price * cartItem.getQuantity();
            artisanIds.add(artisanId);
            quantities.put(cartItem.getProductId(), cartItem.getQuantity());

            Map<String, Object> item = new HashMap<>();
            item.put("productId", cartItem.getProductId());
            item.put("productName", product.getString("name"));
            item.put("price", price);
            item.put("quantity", cartItem.getQuantity());
            item.put("imageUrl", product.getString("imageUrl"));
            item.put("artisanId", artisanId);
            orderItems.add(item);
            updatedStocks.add((int) (storedStock - cartItem.getQuantity()));
        }

        Map<String, Object> order = new HashMap<>();
        order.put("id", orderReference.getId());
        order.put("clientId", user.getUid());
        order.put("clientName", user.getNom());
        order.put("clientPhone", phone);
        order.put("shippingAddress", address);
        order.put("items", orderItems);
        order.put("quantities", quantities);
        order.put("artisanIds", new ArrayList<>(artisanIds));
        order.put("totalAmount", total);
        order.put("status", "En attente");
        order.put("createdAt", FieldValue.serverTimestamp());

        for (int i = 0; i < productReferences.size(); i++) {
            Map<String, Object> reservation = new HashMap<>();
            reservation.put("stock", updatedStocks.get(i));
            reservation.put("lastOrderId", orderReference.getId());
            transaction.update(productReferences.get(i), reservation);
        }
        transaction.set(orderReference, order);
        return null;
    }
}
