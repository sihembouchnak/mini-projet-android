package com.example.app_assala;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_assala.databinding.ItemProductBinding;
import com.example.app_assala.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;
    private OnAddToCartListener addToCartListener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setAddToCartListener(OnAddToCartListener listener) {
        addToCartListener = listener;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(LayoutInflater.from(context), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.bind(p);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {

        private final ItemProductBinding binding;

        public ProductViewHolder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Product p) {
            binding.tvProductName.setText(p.getName());
            binding.tvProductDescription.setText(
                    p.getDescription() == null || p.getDescription().trim().isEmpty()
                            ? p.getOriginStory() : p.getDescription());
            binding.tvCategory.setText(p.getCategory() == null ? "" : p.getCategory());
            binding.tvRegion.setText(p.getRegion() == null ? "" : p.getRegion());
            binding.tvArtisanName.setText("Par " + (p.getArtisanName() != null ? p.getArtisanName() : "Artisan du Sud"));
            binding.tvPrice.setText(String.format("%.2f TND", p.getPrice()));
            binding.tvRating.setText(p.getReviewsCount() > 0
                    ? String.format("★ %.1f", p.getRating()) : "Nouveau");
            binding.ivProduct.setContentDescription(p.getName());
            binding.ivProduct.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            binding.llBadge.setVisibility(p.isAuthenticBadge() ? View.VISIBLE : View.GONE);

            ProductImages.load(context, binding.ivProduct, p.getImageUrl(), p.getImageResId(),
                    p.getName(), p.getCategory());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(p);
                }
            });
            binding.btnQuickAdd.setVisibility(addToCartListener == null ? View.GONE : View.VISIBLE);
            binding.btnQuickAdd.setOnClickListener(v -> {
                if (addToCartListener != null) addToCartListener.onAddToCart(p);
            });
        }
    }
}
