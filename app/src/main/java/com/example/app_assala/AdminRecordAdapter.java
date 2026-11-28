package com.example.app_assala;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_assala.databinding.ItemAdminRecordBinding;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminRecordAdapter extends RecyclerView.Adapter<AdminRecordAdapter.RecordViewHolder> {

    public interface Listener {
        void onPrimaryAction(DocumentSnapshot document);
        void onSecondaryAction(DocumentSnapshot document);
    }

    private final Listener listener;
    private final List<DocumentSnapshot> documents = new ArrayList<>();
    private String section = "Products";
    private String currentUserId;

    public AdminRecordAdapter(String currentUserId, Listener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setRecords(String section, List<DocumentSnapshot> records) {
        this.section = section;
        documents.clear();
        if (records != null) {
            documents.addAll(records);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminRecordBinding binding = ItemAdminRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecordViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        holder.bind(documents.get(position));
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    class RecordViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminRecordBinding binding;

        RecordViewHolder(ItemAdminRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DocumentSnapshot document) {
            String id = document.getId();
            String status = value(document, "statutCompte");
            if ("Products".equals(section)) {
                binding.tvRecordTitle.setText(value(document, "name"));
                binding.tvRecordSubtitle.setText(value(document, "category")
                        + " · " + value(document, "price") + " TND · Stock " + value(document, "stock"));
                binding.tvRecordStatus.setText("Artisan : " + value(document, "artisanName"));
                showActions(document, "Modifier", "Supprimer");
            } else if ("Users".equals(section)) {
                String role = value(document, "role");
                binding.tvRecordTitle.setText(value(document, "nom") + " · " + role);
                binding.tvRecordSubtitle.setText(value(document, "email") + "\nUID : " + id);
                binding.tvRecordStatus.setText("Compte : " + status + " · " + value(document, "region"));
                String action = "artisan".equals(role) && "En attente de validation".equals(status)
                        ? "Approuver" : (isInactive(status) ? "Réactiver" : "Bloquer");
                showActions(document, action, "Désactiver");
                boolean isSelf = id.equals(currentUserId);
                binding.btnRecordPrimary.setEnabled(!isSelf);
                binding.btnRecordSecondary.setEnabled(!isSelf);
            } else if ("Orders".equals(section)) {
                binding.tvRecordTitle.setText("Commande #" + id);
                binding.tvRecordSubtitle.setText(value(document, "clientName") + " · "
                        + value(document, "totalAmount") + " TND");
                String orderStatus = value(document, "status");
                binding.tvRecordStatus.setText("Statut : " + orderStatus);
                String nextStatus = OrderStatusFlow.nextStatus(orderStatus);
                showActions(document, nextStatus == null ? "Terminée" : nextStatus, "Supprimer");
                binding.btnRecordPrimary.setEnabled(nextStatus != null);
            } else {
                binding.tvRecordTitle.setText(value(document, "titre"));
                binding.tvRecordSubtitle.setText(value(document, "categorie"));
                binding.tvRecordStatus.setText(value(document, "description"));
                showActions(document, "Modifier", "Supprimer");
            }

            binding.btnRecordPrimary.setOnClickListener(v -> listener.onPrimaryAction(document));
            binding.btnRecordSecondary.setOnClickListener(v -> listener.onSecondaryAction(document));
        }

        private boolean isInactive(String status) {
            return "Bloqué".equals(status) || "Supprimé".equals(status);
        }

        private void showActions(DocumentSnapshot document, String primary, String secondary) {
            binding.btnRecordPrimary.setText(primary);
            binding.btnRecordSecondary.setText(secondary);
            binding.btnRecordPrimary.setEnabled(true);
            binding.btnRecordSecondary.setEnabled(true);
            if ("Users".equals(section) && document.getId().equals(currentUserId)) {
                binding.btnRecordPrimary.setEnabled(false);
                binding.btnRecordSecondary.setEnabled(false);
            }
        }

        private String value(DocumentSnapshot document, String field) {
            Object value = document.get(field);
            return value == null ? "—" : String.valueOf(value);
        }
    }
}
