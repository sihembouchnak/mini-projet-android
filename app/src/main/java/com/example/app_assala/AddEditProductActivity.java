package com.example.app_assala;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.app_assala.databinding.ActivityAddEditProductBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class AddEditProductActivity extends AppCompatActivity {

    private ActivityAddEditProductBinding binding;
    private Product existingProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        User user = FirebaseManager.getInstance().getCurrentUser();
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !"artisan".equals(user.getRole())
                || firebaseUser == null || !user.getUid().equals(firebaseUser.getUid())) {
            Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupDropdowns();
        binding.cbAuthenticity.setEnabled(false);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnChooseImage.setOnClickListener(v -> showCatalogImagePicker());

        if (getIntent() != null && getIntent().hasExtra("EDIT_PRODUCT")) {
            existingProduct = (Product) getIntent().getSerializableExtra("EDIT_PRODUCT");
            if (existingProduct != null) {
                populateFields(existingProduct);
            }
        }

        binding.btnSaveProduct.setOnClickListener(v -> saveProduct());
        binding.btnDeleteProduct.setOnClickListener(v -> confirmDeleteProduct());
    }

    private void setupDropdowns() {
        String[] categories = new String[]{"Tissage & Margoum", "Gastronomie & Dattes", "Poterie", "Vêtements", "Bijoux"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        binding.actvCategory.setAdapter(catAdapter);
        binding.actvCategory.setText(categories[0], false);

        String[] regions = new String[]{"Tataouine", "Tozeur", "Gabès", "Douz"};
        ArrayAdapter<String> regAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, regions);
        binding.actvRegion.setAdapter(regAdapter);
        binding.actvRegion.setText(regions[0], false);
    }

    private void populateFields(Product p) {
        binding.tvFormTitle.setText("Modifier la Création");
        binding.btnDeleteProduct.setVisibility(View.VISIBLE);
        binding.etName.setText(p.getName());
        binding.etPrice.setText(String.valueOf(p.getPrice()));
        binding.etStock.setText(String.valueOf(p.getStock()));
        binding.etDescription.setText(p.getOriginStory() != null ? p.getOriginStory() : p.getDescription());
        binding.etImageUrl.setText(ProductImages.displayValue(p.getImageUrl()));
        binding.actvCategory.setText(p.getCategory(), false);
        binding.actvRegion.setText(p.getRegion(), false);
        binding.cbAuthenticity.setChecked(p.isAuthenticBadge());
    }

    private void saveProduct() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String priceStr = binding.etPrice.getText() != null ? binding.etPrice.getText().toString().trim() : "";
        String stockStr = binding.etStock.getText() != null ? binding.etStock.getText().toString().trim() : "";
        String category = binding.actvCategory.getText().toString();
        String region = binding.actvRegion.getText().toString();
        String story = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String imageInput = binding.etImageUrl.getText() != null
                ? binding.etImageUrl.getText().toString().trim() : "";
        String imageUrl = ProductImages.valueForLabel(imageInput);

        binding.tilName.setError(null);
        binding.tilPrice.setError(null);
        binding.tilStock.setError(null);
        binding.tilCategory.setError(null);
        binding.tilRegion.setError(null);
        binding.tilImage.setError(null);
        if (name.isEmpty()) {
            binding.tilName.setError("Le titre du produit est obligatoire");
            return;
        }
        binding.tilName.setError(null);

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr.replace(',', '.'));
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException exception) {
            binding.tilPrice.setError("Saisissez un prix valide.");
            binding.tilStock.setError("Saisissez un stock entier valide.");
            return;
        }
        if (!Double.isFinite(price) || price <= 0) {
            binding.tilPrice.setError("Le prix doit être supérieur à zéro.");
            return;
        }
        binding.tilPrice.setError(null);
        if (stock < 0) {
            binding.tilStock.setError("Le stock ne peut pas être négatif.");
            return;
        }
        binding.tilStock.setError(null);
        if (!isOptionSelected(binding.actvCategory, category)) {
            binding.tilCategory.setError("Choisissez une catégorie proposée.");
            return;
        }
        if (!isOptionSelected(binding.actvRegion, region)) {
            binding.tilRegion.setError("Choisissez une région proposée.");
            return;
        }
        if (!imageUrl.isEmpty() && !ProductImages.isCatalogImage(imageUrl)) {
            Uri imageUri = Uri.parse(imageUrl);
            if (!"https".equalsIgnoreCase(imageUri.getScheme()) || imageUri.getHost() == null) {
                binding.tilImage.setError("Saisissez une URL HTTPS valide.");
                return;
            }
        }
        binding.tilCategory.setError(null);
        binding.tilRegion.setError(null);
        binding.tilImage.setError(null);

        User currentUser = FirebaseManager.getInstance().getCurrentUser();
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null || firebaseUser == null
                || !currentUser.getUid().equals(firebaseUser.getUid())) {
            Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String currentUid = firebaseUser.getUid();
        String currentNom = currentUser != null && currentUser.getNom() != null
                ? currentUser.getNom() : "Artisan Asala";

        binding.btnSaveProduct.setEnabled(false);
        Map<String, Object> values = new HashMap<>();
        values.put("name", name);
        values.put("description", story);
        values.put("price", price);
        values.put("stock", stock);
        values.put("imageUrl", imageUrl);
        values.put("category", category.isEmpty() ? "Tissage & Margoum" : category);
        values.put("region", region.isEmpty() ? "Tataouine" : region);
        values.put("updatedAt", FieldValue.serverTimestamp());

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        if (existingProduct != null) {
            values.put("originStory", story);
            firestore.collection("Products").document(existingProduct.getId())
                    .set(values, SetOptions.merge())
                    .addOnSuccessListener(unused -> finishWithMessage("Produit mis à jour."))
                    .addOnFailureListener(this, error -> showSaveError(error));
        } else {
            String productId = firestore.collection("Products").document().getId();
            values.put("id", productId);
            values.put("artisanId", currentUid);
            values.put("artisanName", currentNom);
            values.put("originStory", story);
            values.put("rating", 4.5);
            values.put("reviewsCount", 1);
            values.put("isAuthenticBadge", false);
            values.put("createdAt", FieldValue.serverTimestamp());
            firestore.collection("Products").document(productId)
                    .set(values, SetOptions.merge())
                    .addOnSuccessListener(unused -> finishWithMessage("Produit publié avec succès."))
                    .addOnFailureListener(this, error -> showSaveError(error));
        }
    }

    private boolean isOptionSelected(AutoCompleteTextView field, String value) {
        if (field.getAdapter() == null) return false;
        for (int i = 0; i < field.getAdapter().getCount(); i++) {
            Object option = field.getAdapter().getItem(i);
            if (option != null && option.toString().equals(value)) {
                return true;
            }
        }
        return false;
    }

    private void showSaveError(Exception error) {
        binding.btnSaveProduct.setEnabled(true);
        String message = error == null ? null : error.getLocalizedMessage();
        Toast.makeText(this, message == null
                        ? "Enregistrement impossible. Vérifiez votre connexion et vos droits."
                        : "Enregistrement impossible : " + message,
                Toast.LENGTH_LONG).show();
    }

    private void finishWithMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDeleteProduct() {
        if (existingProduct == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ce produit ?")
                .setMessage("Cette action est irréversible.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    binding.btnDeleteProduct.setEnabled(false);
                    FirebaseFirestore.getInstance().collection("Products")
                            .document(existingProduct.getId())
                            .delete()
                            .addOnSuccessListener(unused -> finishWithMessage("Produit supprimé."))
                            .addOnFailureListener(this, error -> {
                                binding.btnDeleteProduct.setEnabled(true);
                                String message = error.getLocalizedMessage();
                                Toast.makeText(this, message == null
                                                ? "Suppression impossible."
                                                : "Suppression impossible : " + message,
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .show();
    }

    private void showCatalogImagePicker() {
        new AlertDialog.Builder(this)
                .setTitle("Choisir l’image du produit")
                .setItems(ProductImages.getLabels(), (dialog, which) ->
                        binding.etImageUrl.setText(ProductImages.getLabels()[which]))
                .setNegativeButton("Annuler", null)
                .show();
    }
}
