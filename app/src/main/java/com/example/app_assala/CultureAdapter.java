package com.example.app_assala;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_assala.databinding.ItemCultureContentBinding;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CultureAdapter extends RecyclerView.Adapter<CultureAdapter.ContentViewHolder> {

    private final android.content.Context context;
    private List<DocumentSnapshot> documents = new ArrayList<>();

    public CultureAdapter(android.content.Context context) {
        this.context = context;
    }

    public void setDocuments(List<DocumentSnapshot> documents) {
        this.documents = documents == null ? new ArrayList<>() : documents;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCultureContentBinding binding = ItemCultureContentBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new ContentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ContentViewHolder holder, int position) {
        holder.bind(documents.get(position));
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    class ContentViewHolder extends RecyclerView.ViewHolder {
        private final ItemCultureContentBinding binding;

        ContentViewHolder(ItemCultureContentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DocumentSnapshot document) {
            String title = document.getString("titre");
            String imageUrl = document.getString("imageUrl");
            binding.tvCultureTitle.setText(title == null ? "" : title);
            binding.tvCultureCategory.setText(document.getString("categorie"));
            binding.tvCultureDescription.setText(document.getString("description"));
            ProductImages.load(context, binding.ivCultureImage, imageUrl, 0,
                    title, document.getString("categorie"));
        }
    }
}
