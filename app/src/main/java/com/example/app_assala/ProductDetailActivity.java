package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivityProductDetailBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Product;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private Product product;
    private int selectedQuantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent() != null && getIntent().hasExtra("PRODUCT")) {
            product = (Product) getIntent().getSerializableExtra("PRODUCT");
        }

        if (product != null) {
            displayProductDetails();
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnMinus.setOnClickListener(v -> {
            if (selectedQuantity > 1) {
                selectedQuantity--;
                binding.tvQuantity.setText(String.valueOf(selectedQuantity));
            }
        });

        binding.btnPlus.setOnClickListener(v -> {
            if (selectedQuantity < (product != null ? product.getStock() : 10)) {
                selectedQuantity++;
                binding.tvQuantity.setText(String.valueOf(selectedQuantity));
            }
        });

        binding.btnAddToCart.setOnClickListener(v -> {
            if (product != null) {
                boolean added = FirebaseManager.getInstance().addToCart(product, selectedQuantity);
                if (added) {
                    Toast.makeText(this, selectedQuantity + "x " + product.getName() + " ajouté(s) au panier.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, CartActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, R.string.access_denied, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void displayProductDetails() {
        binding.tvTitle.setText(product.getName());
        binding.ivProductMain.setContentDescription(product.getName());
        binding.tvCategory.setText(product.getCategory() != null ? product.getCategory().toUpperCase() : "");
        binding.tvPrice.setText(String.format("%.2f TND", product.getPrice()));
        String story = product.getOriginStory();
        binding.tvStory.setText(story == null || story.trim().isEmpty()
                ? product.getDescription() : story);

        String details = "• Région d'origine : " + product.getRegion() +
                "\n• Artisan créateur : " + (product.getArtisanName() != null ? product.getArtisanName() : "Maître Artisan") +
                "\n• Badge d'Authenticité Numérique Asala Certifiée";
        binding.tvAuthenticityDetails.setText(details);

        ProductImages.load(this, binding.ivProductMain, product.getImageUrl(), product.getImageResId(),
                product.getName(), product.getCategory());
    }
}
