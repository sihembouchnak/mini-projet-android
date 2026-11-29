package com.example.app_assala;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityAdminDashboardBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity implements AdminRecordAdapter.Listener {

    private static final String[] COLLECTIONS = {"Products", "Users", "Orders", "CultureContent"};
    private ActivityAdminDashboardBinding binding;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private AdminRecordAdapter adapter;
    private ListenerRegistration recordsListener;
    private final List<ListenerRegistration> statsListeners = new ArrayList<>();
    private String currentSection = "Orders";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();
        User profile = FirebaseManager.getInstance().getCurrentUser();
        if (firebaseUser == null
                || !AdminAccess.isConfiguredAdmin(firebaseUser.getEmail())
                || profile == null
                || !firebaseUser.getUid().equals(profile.getUid())
                || !"admin".equals(profile.getRole())) {
            Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvAdminSub.setText(firebaseUser.getEmail());
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnLogout.setOnClickListener(v -> signOutAndReturn());
        binding.rvAdminItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminRecordAdapter(firebaseUser.getUid(), this);
        binding.rvAdminItems.setAdapter(adapter);
        binding.groupAdminSections.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnSectionProducts) {
                selectSection("Products");
            } else if (checkedId == R.id.btnSectionUsers) {
                selectSection("Users");
            } else if (checkedId == R.id.btnSectionOrders) {
                selectSection("Orders");
            } else if (checkedId == R.id.btnSectionCulture) {
                selectSection("CultureContent");
            }
        });
        binding.fabAdminAdd.setOnClickListener(v -> {
            if ("CultureContent".equals(currentSection) || "Products".equals(currentSection)) {
                showEditDialog(null, currentSection);
            }
        });
        selectSection(currentSection);
        listenToStatistics();
        ensureInitialProducts();
    }

    private void selectSection(String collection) {
        currentSection = collection;
        binding.fabAdminAdd.setVisibility(
                "CultureContent".equals(collection) || "Products".equals(collection)
                        ? View.VISIBLE : View.GONE);
        if (recordsListener != null) {
            recordsListener.remove();
        }
        recordsListener = firestore.collection(collection).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                showError(error);
                return;
            }
            List<DocumentSnapshot> documents = snapshot == null
                    ? new ArrayList<>() : snapshot.getDocuments();
            adapter.setRecords(collection, documents);
            binding.tvAdminEmpty.setVisibility(documents.isEmpty() ? View.VISIBLE : View.GONE);
            binding.rvAdminItems.setVisibility(documents.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    private void listenToStatistics() {
        statsListeners.add(firestore.collection("Users").addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                showError(error);
                return;
            }
            if (snapshot == null) return;
            int pending = 0;
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                if ("artisan".equals(document.getString("role"))
                        && "En attente de validation".equals(document.getString("statutCompte"))) {
                    pending++;
                }
            }
            binding.tvAdminUsersCount.setText(String.valueOf(snapshot.size()));
            binding.tvAdminPendingCount.setText(String.valueOf(pending));
        }));
        listenForCount("Products", binding.tvAdminProductsCount);
        listenForCount("Orders", binding.tvAdminOrdersCount);
    }

    private void listenForCount(String collection, TextView target) {
        statsListeners.add(firestore.collection(collection).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                showError(error);
                return;
            }
            if (snapshot != null) {
                target.setText(String.valueOf(snapshot.size()));
            }
        }));
    }

    private void ensureInitialProducts() {
        firestore.collection("Products").limit(1).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot != null && !snapshot.isEmpty()) return;

                    WriteBatch batch = firestore.batch();
                    FirebaseUser admin = auth.getCurrentUser();
                    String adminId = admin == null ? "" : admin.getUid();
                    addInitialProduct(batch, "margoum-tataouine",
                            "Margoum traditionnel de Tataouine", "Tissage traditionnel en laine aux motifs géométriques berbères.",
                            185.0, 8, "Tissage & Margoum", "Tataouine",
                            "Lalla Fatma Tataouine", "asset:product_margoum_tataouine", adminId);
                    addInitialProduct(batch, "dattes-tozeur",
                            "Dattes Deglet Nour de Tozeur (2 kg)", "Dattes luxueuses récoltées à la main dans les oasis de Tozeur.",
                            38.0, 50, "Gastronomie & Dattes", "Tozeur",
                            "Oasis Bio Tozeur", "asset:product_dattes_tozeur", adminId);
                    addInitialProduct(batch, "poterie-gabes",
                            "Jarre artisanale en poterie", "Poterie modelée à la main et cuite selon les traditions du Sud.",
                            68.0, 12, "Poterie", "Gabès",
                            "Atelier Mokhtar Gabès", "asset:product_poterie_gabes", adminId);
                    addInitialProduct(batch, "burnous-douz",
                            "Burnous saharien en laine", "Manteau traditionnel chaud, fait main pour les nuits du Sahara.",
                            260.0, 4, "Vêtements", "Douz",
                            "Maison du Burnous Douz", "asset:product_burnous_douz", adminId);
                    addInitialProduct(batch, "khomsa-argent",
                            "Pendentif Khomsa en argent 925", "Pendentif traditionnel gravé à la main, symbole de protection.",
                            125.0, 15, "Bijoux", "Tataouine",
                            "Bijouterie Zied Tataouine", "asset:product_khomsa_argent", adminId);
                    addInitialProduct(batch, "henne-gabes",
                            "Poudre de henné naturel de Gabès", "Henné naturel de l’oasis maritime, récolté puis pilé traditionnellement.",
                            16.0, 40, "Gastronomie & Dattes", "Gabès",
                            "Oasis Henné Gabès", "asset:product_henne_gabes", adminId);
                    addInitialProduct(batch, "chechia",
                            "Chéchia traditionnelle brodée", "Chéchia en laine foulée, confectionnée à la main.",
                            45.0, 20, "Vêtements", "Tozeur",
                            "Atelier Souk El Chaouachine", "asset:product_chechia_tunis", adminId);
                    addInitialProduct(batch, "miel-tozeur",
                            "Miel pur de la palmeraie (500 g)", "Miel d’oasis récolté au printemps dans les vergers de dattiers.",
                            52.0, 25, "Gastronomie & Dattes", "Tozeur",
                            "Oasis Bio Tozeur", "asset:product_miel_tozeur", adminId);
                    addInitialProduct(batch, "ghorfia",
                            "Couverture tissée Ghorfia", "Couverture traditionnelle aux motifs géométriques sahariens.",
                            140.0, 10, "Tissage & Margoum", "Tataouine",
                            "Atelier Ghorfia Tataouine", "asset:product_ghorfia_tataouine", adminId);
                    addInitialProduct(batch, "couscous-gabes",
                            "Couscous artisanal roulé à la main (3 kg)", "Semoule de blé dur roulée à la main et séchée au soleil de Gabès.",
                            28.0, 35, "Gastronomie & Dattes", "Gabès",
                            "Coopérative Féminine Gabès", "asset:product_couscous_gabes", adminId);
                    addInitialProduct(batch, "huile-matmata",
                            "Huile d’olive vierge extra de Matmata (1 L)", "Huile extraite à froid à partir des olives des montagnes troglodytes.",
                            32.0, 60, "Gastronomie & Dattes", "Matmata",
                            "Pressoir Traditionnel Matmata", "asset:product_huile_olive_matmata", adminId);
                    addInitialProduct(batch, "sac-cuir-douz",
                            "Sac artisanal en cuir gravé de Douz", "Sac en cuir naturel tanné végétalement et cousu à la main.",
                            110.0, 9, "Vêtements", "Douz",
                            "Maison du Burnous Douz", "asset:product_sac_cuir_douz", adminId);
                    addInitialProduct(batch, "tressage-palmier",
                            "Éventail tressé en feuilles de palmier", "Tressage écologique réalisé à la main à partir des ressources de la palmeraie.",
                            25.0, 30, "Poterie", "Tozeur",
                            "Artisans Palmier Tozeur", "asset:product_tressage_palmier_tozeur", adminId);
                    addInitialProduct(batch, "meloufa",
                            "Meloufa traditionnelle brodée", "Robe traditionnelle féminine brodée pour les fêtes et les mariages.",
                            195.0, 5, "Vêtements", "Tataouine",
                            "Atelier Broderie Tataouine", "asset:product_meloufa_tataouine", adminId);
                    addInitialProduct(batch, "bracelets-argent",
                            "Bracelets en argent massif gravés", "Paire de bracelets manchette gravés aux motifs géométriques traditionnels.",
                            165.0, 7, "Bijoux", "Tataouine",
                            "Bijouterie Zied Tataouine", "asset:product_bracelets_argent", adminId);
                    addInitialProduct(batch, "bakhour",
                            "Encens et Bakhour de Tozeur", "Mélange d’aromates sahariens, de bois de santal et de résines.",
                            22.0, 45, "Gastronomie & Dattes", "Tozeur",
                            "Parfums d’Orient Tozeur", "asset:product_bakhour_tozeur", adminId);

                    batch.commit()
                            .addOnSuccessListener(unused ->
                                    showMessage("Produits initiaux ajoutés au shop."))
                            .addOnFailureListener(this, this::showError);
                })
                .addOnFailureListener(this, this::showError);
    }

    private void addInitialProduct(WriteBatch batch, String documentId, String name,
                                   String description, double price, int stock,
                                   String category, String region, String artisanName,
                                   String imageUrl, String adminId) {
        Map<String, Object> values = new HashMap<>();
        values.put("id", documentId);
        values.put("name", name);
        values.put("description", description);
        values.put("originStory", description);
        values.put("price", price);
        values.put("stock", stock);
        values.put("category", category);
        values.put("region", region);
        values.put("artisanId", adminId);
        values.put("artisanName", artisanName);
        values.put("imageUrl", imageUrl);
        values.put("rating", 5.0);
        values.put("reviewsCount", 0);
        values.put("isAuthenticBadge", true);
        values.put("createdAt", FieldValue.serverTimestamp());
        values.put("updatedAt", FieldValue.serverTimestamp());
        batch.set(firestore.collection("Products").document(documentId), values);
    }

    @Override
    public void onPrimaryAction(DocumentSnapshot document) {
        if ("Products".equals(currentSection) || "CultureContent".equals(currentSection)) {
            showEditDialog(document, currentSection);
        } else if ("Users".equals(currentSection)) {
            updateUserStatus(document);
        } else if ("Orders".equals(currentSection)) {
            advanceOrderStatus(document);
        }
    }

    @Override
    public void onSecondaryAction(DocumentSnapshot document) {
        if ("Users".equals(currentSection)) {
            firestore.collection("Users").document(document.getId())
                    .update("statutCompte", "Supprimé")
                    .addOnSuccessListener(unused -> showMessage("Accès utilisateur désactivé."))
                    .addOnFailureListener(this, this::showError);
            return;
        }
        String title = "Users".equals(currentSection) ? "Supprimer ce compte ?"
                : "Supprimer cet élément ?";
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Cette action est irréversible.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) ->
                        firestore.collection(currentSection).document(document.getId())
                                .delete()
                                .addOnSuccessListener(unused -> showMessage("Élément supprimé."))
                                .addOnFailureListener(this, this::showError))
                .show();
    }

    private void updateUserStatus(DocumentSnapshot document) {
        String role = document.getString("role");
        String status = document.getString("statutCompte");
        String nextStatus;
        Map<String, Object> updates = new HashMap<>();
        if ("artisan".equals(role) && "En attente de validation".equals(status)) {
            nextStatus = "Actif";
            updates.put("verifiedArtisan", true);
        } else if ("Bloqué".equals(status) || "Supprimé".equals(status)) {
            boolean verified = Boolean.TRUE.equals(document.getBoolean("verifiedArtisan"));
            nextStatus = "artisan".equals(role) && !verified
                    ? "En attente de validation" : "Actif";
        } else {
            nextStatus = "Bloqué";
        }
        updates.put("statutCompte", nextStatus);
        firestore.collection("Users").document(document.getId())
                .update(updates)
                .addOnSuccessListener(unused -> showMessage("Statut du compte : " + nextStatus))
                .addOnFailureListener(this, this::showError);
    }

    private void advanceOrderStatus(DocumentSnapshot document) {
        String nextStatus = OrderStatusFlow.nextStatus(document.getString("status"));
        if (nextStatus == null) {
            showMessage("Cette commande a déjà atteint son statut final.");
            return;
        }
        firestore.collection("Orders").document(document.getId())
                .update("status", nextStatus, "updatedAt", FieldValue.serverTimestamp())
                .addOnSuccessListener(unused -> showMessage("Commande mise à jour : " + nextStatus))
                .addOnFailureListener(this, this::showError);
    }

    private void showEditDialog(DocumentSnapshot document, String collection) {
        boolean culture = "CultureContent".equals(collection);
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        fields.setPadding(padding, dp(8), padding, dp(8));

        Map<String, EditText> inputs = new HashMap<>();
        if (culture) {
            addField(fields, inputs, "titre", "Titre", text(document, "titre"), InputType.TYPE_CLASS_TEXT);
            addField(fields, inputs, "categorie", "Catégorie : Ksours, Gastronomie, Habits, Traditions",
                    text(document, "categorie"), InputType.TYPE_CLASS_TEXT);
            addField(fields, inputs, "description", "Description", text(document, "description"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            addField(fields, inputs, "imageUrl", "Image catalogue ou URL HTTPS (sans Storage)",
                    ProductImages.displayValue(text(document, "imageUrl")),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            addImagePicker(fields, inputs.get("imageUrl"));
        } else {
            addField(fields, inputs, "name", "Nom du produit", text(document, "name"), InputType.TYPE_CLASS_TEXT);
            addField(fields, inputs, "description", "Description", text(document, "description"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            addField(fields, inputs, "price", "Prix (TND)", text(document, "price"),
                    InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            addField(fields, inputs, "stock", "Stock", text(document, "stock"),
                    InputType.TYPE_CLASS_NUMBER);
            addField(fields, inputs, "category", "Catégorie", text(document, "category"), InputType.TYPE_CLASS_TEXT);
            addField(fields, inputs, "region", "Région", text(document, "region"), InputType.TYPE_CLASS_TEXT);
            addField(fields, inputs, "imageUrl", "Image catalogue ou URL HTTPS (sans Storage)",
                    ProductImages.displayValue(text(document, "imageUrl")),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            addImagePicker(fields, inputs.get("imageUrl"));
        }

        ScrollView scroll = new ScrollView(this);
        scroll.addView(fields);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(document == null
                        ? (culture ? "Ajouter un contenu culturel" : "Ajouter un produit")
                        : "Modifier")
                .setView(scroll)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> saveDocument(dialog, document, collection, inputs, culture)));
        dialog.show();
    }

    private void addField(LinearLayout parent, Map<String, EditText> fields, String key,
                          String hint, String value, int inputType) {
        EditText editText = new EditText(this);
        editText.setSingleLine((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        editText.setInputType(inputType);
        editText.setHint(hint);
        editText.setText(value);
        parent.addView(editText, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        fields.put(key, editText);
    }

    private void addImagePicker(LinearLayout parent, EditText imageField) {
        MaterialButton button =
                new MaterialButton(this);
        button.setText("Choisir une image du catalogue");
        button.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Choisir une image")
                .setItems(ProductImages.getLabels(), (dialog, which) ->
                        imageField.setText(ProductImages.getLabels()[which]))
                .setNegativeButton("Annuler", null)
                .show());
        parent.addView(button, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void saveDocument(AlertDialog dialog, DocumentSnapshot document, String collection,
                              Map<String, EditText> inputs, boolean culture) {
        Map<String, Object> values = new HashMap<>();
        for (Map.Entry<String, EditText> input : inputs.entrySet()) {
            input.getValue().setError(null);
            values.put(input.getKey(), input.getValue().getText().toString().trim());
        }

        String titleKey = culture ? "titre" : "name";
        if (values.get(titleKey) == null || ((String) values.get(titleKey)).isEmpty()) {
            inputs.get(titleKey).setError("Ce champ est obligatoire.");
            return;
        }
        String imageUrl = ProductImages.valueForLabel((String) values.get("imageUrl"));
        values.put("imageUrl", imageUrl);
        if (!imageUrl.isEmpty() && !ProductImages.isCatalogImage(imageUrl)) {
            Uri uri = Uri.parse(imageUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                inputs.get("imageUrl").setError("Saisissez une URL HTTPS valide.");
                return;
            }
        }

        if (!culture) {
            double price;
            int stock;
            String priceStr = (String) values.get("price");
            String stockStr = (String) values.get("stock");
            try {
                price = Double.parseDouble(priceStr == null ? "" : priceStr.replace(',', '.'));
            } catch (NumberFormatException exception) {
                inputs.get("price").setError("Saisissez un prix valide.");
                return;
            }
            try {
                stock = Integer.parseInt(stockStr == null ? "" : stockStr);
            } catch (NumberFormatException exception) {
                inputs.get("stock").setError("Saisissez un stock entier valide.");
                return;
            }
            if (!Double.isFinite(price) || price <= 0) {
                inputs.get("price").setError("Le prix doit être supérieur à zéro.");
                return;
            }
            if (stock < 0) {
                inputs.get("stock").setError("Le stock ne peut pas être négatif.");
                return;
            }
            if (((String) values.get("category")).isEmpty()) {
                inputs.get("category").setError("La catégorie est obligatoire.");
                return;
            }
            if (((String) values.get("region")).isEmpty()) {
                inputs.get("region").setError("La région est obligatoire.");
                return;
            }
            values.put("price", price);
            values.put("stock", stock);
            if (document == null) {
                String artisanId = auth.getCurrentUser().getUid();
                values.put("artisanId", artisanId);
                values.put("artisanName", "Administrateur Asala");
                values.put("rating", 0.0);
                values.put("reviewsCount", 0);
                values.put("isAuthenticBadge", false);
            }
        }

        DocumentReference reference = document == null
                ? firestore.collection(collection).document()
                : firestore.collection(collection).document(document.getId());
        values.put("updatedAt", FieldValue.serverTimestamp());
        if (document == null) {
            values.put("id", reference.getId());
            values.put("createdAt", FieldValue.serverTimestamp());
            if (!culture) {
                values.put("isAuthenticBadge", false);
            }
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        reference.set(values, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    dialog.dismiss();
                    showMessage("Enregistré avec succès.");
                })
                .addOnFailureListener(this, error -> {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    showError(error);
                });
    }

    private String text(DocumentSnapshot document, String field) {
        if (document == null) return "";
        Object value = document.get(field);
        return value == null ? "" : String.valueOf(value);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void signOutAndReturn() {
        FirebaseManager.getInstance().setCurrentUser(null);
        FirebaseManager.getInstance().clearCart();
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showError(Exception error) {
        String message = error == null ? null : error.getLocalizedMessage();
        if (error instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) error).getCode()
                == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            message = "Accès refusé : reconnectez-vous avec le compte administrateur autorisé.";
        }
        Toast.makeText(this, message == null ? "Opération Firebase impossible." : message,
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        if (recordsListener != null) {
            recordsListener.remove();
        }
        for (ListenerRegistration listener : statsListeners) {
            listener.remove();
        }
        super.onDestroy();
    }
}
