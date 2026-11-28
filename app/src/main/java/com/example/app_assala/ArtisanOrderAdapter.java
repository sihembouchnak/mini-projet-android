package com.example.app_assala;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_assala.databinding.ItemArtisanOrderBinding;
import com.example.app_assala.models.Order;

import java.util.ArrayList;
import java.util.List;

public class ArtisanOrderAdapter extends RecyclerView.Adapter<ArtisanOrderAdapter.OrderViewHolder> {

    private final Context context;
    private List<Order> orders = new ArrayList<>();
    private final OnStatusUpdateClickListener statusListener;

    public interface OnStatusUpdateClickListener {
        void onStatusUpdateClick(Order order);
    }

    public ArtisanOrderAdapter(Context context, OnStatusUpdateClickListener statusListener) {
        this.context = context;
        this.statusListener = statusListener;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders != null ? orders : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemArtisanOrderBinding binding = ItemArtisanOrderBinding.inflate(LayoutInflater.from(context), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {

        private final ItemArtisanOrderBinding binding;

        public OrderViewHolder(@NonNull ItemArtisanOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Order order) {
            binding.tvOrderId.setText(order.getId());
            binding.tvOrderStatus.setText(order.getStatus());
            binding.tvTotalAmount.setText(String.format("Total : %.2f TND", order.getTotalAmount()));

            String clientInfo = "Client : " + (order.getClientName() != null ? order.getClientName() : "Inconnu") +
                    " (" + (order.getClientPhone() != null ? order.getClientPhone() : "N/A") + ")\n" +
                    "Adresse : " + (order.getShippingAddress() != null ? order.getShippingAddress() : "N/A");
            binding.tvClientDetails.setText(clientInfo);

            binding.btnUpdateStatus.setOnClickListener(v -> {
                if (statusListener != null) {
                    statusListener.onStatusUpdateClick(order);
                }
            });
        }
    }
}
