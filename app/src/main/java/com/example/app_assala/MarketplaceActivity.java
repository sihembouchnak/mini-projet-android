package com.example.app_assala;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.app_assala.databinding.ActivityMarketplaceBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.firebase.FirebaseDataMapper;
import com.example.app_assala.models.OrderItem;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

public class MarketplaceActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private static final long HERO_SLIDE_INTERVAL_MS = 5000L;
    private static final String FACEBOOK_VIDEO_URL =
            "https://www.facebook.com/reel/1675617794283404/";
    private static final int[] HERO_IMAGES = {
            R.drawable.product_meloufa_tataouine,
            R.drawable.product_poterie_gabes,
            R.drawable.product_burnous_douz,
            R.drawable.product_tressage_palmier_tozeur
    };
    private static final String[] HERO_TITLES = {
            "Les maisons et leurs histoires",
            "Les ksour, mémoire du Sud",
            "Aux portes du Sahara",
            "La richesse des oasis"
    };
    private static final String[] HERO_CAPTIONS = {
            "Un patrimoine vivant, transmis de génération en génération.",
            "Des villages de pierre qui racontent l’histoire de la région.",
            "Découvrez les paysages et les traditions du désert tunisien.",
            "Des palmeraies généreuses au cœur des savoir-faire locaux."
    };

    private ActivityMarketplaceBinding binding;
    private ProductAdapter adapter;
    private final List<Product> products = new ArrayList<>();
    private ListenerRegistration productsListener;
    private final Handler heroHandler = new Handler(Looper.getMainLooper());
    private int heroIndex;
    private final Runnable heroSlideRunnable = new Runnable() {
        @Override
        public void run() {
            heroIndex = (heroIndex + 1) % HERO_IMAGES.length;
            showHeroSlide(true);
            heroHandler.postDelayed(this, HERO_SLIDE_INTERVAL_MS);
        }
    };

    private String selectedRegion = "Toutes";
    private String selectedCategory = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMarketplaceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupHeader();
        setupRecyclerView();
        setupSearchAndFilters();
        setupBottomNavigation();
        showHeroSlide(false);
        binding.cardHero.setOnClickListener(v ->
                startActivity(new Intent(this, CultureActivity.class)));
        binding.ibCart.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
        });

        binding.ibProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });

        binding.cardVideo.setOnClickListener(v -> openVideo());
        binding.cardFacebookVideo.setOnClickListener(v -> openVideo());
        binding.cardCulture.setOnClickListener(v ->
                startActivity(new Intent(this, CultureActivity.class)));
        binding.cardAssistant.setOnClickListener(v ->
                startActivity(new Intent(this, ChatActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
        setupHeader();
        binding.bottomNavigation.setSelectedItemId(R.id.nav_catalog);
    }

    @Override
    protected void onStart() {
        super.onStart();
        heroHandler.removeCallbacks(heroSlideRunnable);
        heroHandler.postDelayed(heroSlideRunnable, HERO_SLIDE_INTERVAL_MS);
        loadProducts();
    }

    @Override
    protected void onStop() {
        heroHandler.removeCallbacks(heroSlideRunnable);
        binding.ivHeroImage.animate().cancel();
        if (productsListener != null) {
            productsListener.remove();
            productsListener = null;
        }
        super.onStop();
    }

    private void setupHeader() {
        User user = FirebaseManager.getInstance().getCurrentUser();
        if (user != null && user.getNom() != null) {
            binding.tvWelcomeUser.setText("Bonjour, " + user.getNom() + " 👋");

            if ("admin".equalsIgnoreCase(user.getRole())) {
                binding.btnDashboardAccess.setVisibility(View.VISIBLE);
                binding.btnDashboardAccess.setText("Tableau de bord");
                binding.btnDashboardAccess.setOnClickListener(v -> {
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                });
            } else if ("artisan".equalsIgnoreCase(user.getRole())) {
                binding.btnDashboardAccess.setVisibility(View.VISIBLE);
                binding.btnDashboardAccess.setText("Espace Artisan");
                binding.btnDashboardAccess.setOnClickListener(v -> {
                    startActivity(new Intent(this, ArtisanDashboardActivity.class));
                });
            } else {
                binding.btnDashboardAccess.setVisibility(View.GONE);
            }
        } else {
            binding.btnDashboardAccess.setVisibility(View.GONE);
        }
    }

    private void openVideo() {
        Uri videoUri = Uri.parse(FACEBOOK_VIDEO_URL);
        Intent intent = new Intent(Intent.ACTION_VIEW, videoUri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(Intent.createChooser(intent, "Ouvrir la vidéo"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.video_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void showHeroSlide(boolean animate) {
        if (!animate) {
            binding.ivHeroImage.setImageResource(HERO_IMAGES[heroIndex]);
            binding.ivPageBackground.setImageResource(HERO_IMAGES[heroIndex]);
            binding.tvHeroTitle.setText(HERO_TITLES[heroIndex]);
            binding.tvHeroCaption.setText(HERO_CAPTIONS[heroIndex]);
            binding.tvHeroCounter.setText(String.format(
                    Locale.ROOT, "%02d / %02d", heroIndex + 1, HERO_IMAGES.length));
            return;
        }

        binding.ivHeroImage.animate().cancel();
        binding.ivHeroImage.animate()
                .alpha(0f)
                .setDuration(180)
                .withEndAction(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    binding.ivHeroImage.setImageResource(HERO_IMAGES[heroIndex]);
                    binding.ivPageBackground.animate().cancel();
                    binding.ivPageBackground.animate()
                            .alpha(0f)
                            .setDuration(180)
                            .withEndAction(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                binding.ivPageBackground.setImageResource(HERO_IMAGES[heroIndex]);
                                binding.ivPageBackground.animate()
                                        .alpha(0.08f)
                                        .setDuration(520)
                                        .start();
                            })
                            .start();
                    binding.tvHeroTitle.setText(HERO_TITLES[heroIndex]);
                    binding.tvHeroCaption.setText(HERO_CAPTIONS[heroIndex]);
                    binding.tvHeroCounter.setText(String.format(
                            Locale.ROOT, "%02d / %02d", heroIndex + 1, HERO_IMAGES.length));
                    binding.ivHeroImage.animate().alpha(1f).setDuration(320).start();
                })
                .start();
    }

    private void updateCartBadge() {
        List<OrderItem> cart = FirebaseManager.getInstance().getCart();
        int totalItems = 0;
        for (OrderItem item : cart) {
            totalItems += item.getQuantity();
        }
        if (totalItems > 0) {
            binding.tvCartBadge.setVisibility(View.VISIBLE);
            binding.tvCartBadge.setText(String.valueOf(totalItems));
        } else {
            binding.tvCartBadge.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this, this);
        adapter.setAddToCartListener(product -> {
            if (FirebaseManager.getInstance().addToCart(product, 1)) {
                Toast.makeText(this, product.getName() + " ajouté au panier.", Toast.LENGTH_SHORT).show();
                updateCartBadge();
            } else {
                Toast.makeText(this, "Ce produit ne peut pas être ajouté au panier.",
                        Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_catalog) {
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, OrderTrackingActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupSearchAndFilters() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.cgRegions.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedRegion = "Toutes";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipTozeur) selectedRegion = "Tozeur";
                else if (id == R.id.chipTataouine) selectedRegion = "Tataouine";
                else if (id == R.id.chipGabes) selectedRegion = "Gabès";
                else if (id == R.id.chipDouz) selectedRegion = "Douz";
                else selectedRegion = "Toutes";
            }
            filterProducts();
        });

        binding.cgCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = "Toutes";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipCatMargoum) selectedCategory = "Tissage & Margoum";
                else if (id == R.id.chipCatDattes) selectedCategory = "Gastronomie & Dattes";
                else if (id == R.id.chipCatPoterie) selectedCategory = "Poterie";
                else if (id == R.id.chipCatVetements) selectedCategory = "Vêtements";
                else if (id == R.id.chipCatBijoux) selectedCategory = "Bijoux";
                else selectedCategory = "Toutes";
            }
            filterProducts();
        });
    }

    private void loadProducts() {
        if (productsListener != null) {
            productsListener.remove();
        }
        productsListener = FirebaseFirestore.getInstance().collection("Products")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Impossible de charger les produits : "
                                + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    products.clear();
                    if (snapshot != null) {
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            products.add(FirebaseDataMapper.toProduct(document));
                        }
                    }
                    filterProducts();
                });
    }

    private void filterProducts() {
        String searchQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            boolean matchesSearch = searchQuery.isEmpty()
                    || value(product.getName()).toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT))
                    || value(product.getDescription()).toLowerCase(Locale.ROOT)
                    .contains(searchQuery.toLowerCase(Locale.ROOT));

            boolean matchesRegion = selectedRegion.equals("Toutes") ||
                    (product.getRegion() != null && product.getRegion().equalsIgnoreCase(selectedRegion));

            boolean matchesCategory = selectedCategory.equals("Toutes") ||
                    (product.getCategory() != null && product.getCategory().equalsIgnoreCase(selectedCategory));

            if (matchesSearch && matchesRegion && matchesCategory && product.getStock() > 0) {
                filteredProducts.add(product);
            }
        }

        if (filteredProducts.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.rvProducts.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvProducts.setVisibility(View.VISIBLE);
        }

        adapter.setProducts(filteredProducts);
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("PRODUCT", product);
        startActivity(intent);
    }
}
