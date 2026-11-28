package com.example.app_assala;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_assala.databinding.ItemCartBinding;
import com.example.app_assala.models.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final Context context;
    private List<OrderItem> items = new ArrayList<>();
    private final OnRemoveClickListener removeListener;

    public interface OnRemoveClickListener {
        void onRemoveClick(int position);
    }

    public CartAdapter(Context context, OnRemoveClickListener removeListener) {
        this.context = context;
        this.removeListener = removeListener;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(LayoutInflater.from(context), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(items.get(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {

        private final ItemCartBinding binding;

        public CartViewHolder(@NonNull ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(OrderItem item, int position) {
            binding.tvItemName.setText(item.getProductName());
            binding.tvItemPrice.setText(String.format("%.2f TND", item.getPrice() * item.getQuantity()));
            binding.tvItemQuantity.setText("Qté : " + item.getQuantity());

            ProductImages.load(context, binding.ivCartItem, item.getImageUrl(), item.getImageResId(),
                    item.getProductName(), null);

            binding.btnRemove.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onRemoveClick(position);
                }
            });
        }
    }
}
