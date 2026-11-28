package com.example.app_assala;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityCultureBinding;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class CultureActivity extends AppCompatActivity {

    private ActivityCultureBinding binding;
    private CultureAdapter adapter;
    private ListenerRegistration contentListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCultureBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        adapter = new CultureAdapter(this);
        binding.rvCulture.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCulture.setAdapter(adapter);
        binding.btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        contentListener = FirebaseFirestore.getInstance().collection("CultureContent")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Impossible de charger le patrimoine : "
                                + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    adapter.setDocuments(snapshot == null ? null : snapshot.getDocuments());
                    boolean empty = snapshot == null || snapshot.isEmpty();
                    binding.tvCultureEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                    binding.rvCulture.setVisibility(empty ? View.GONE : View.VISIBLE);
                });
    }

    @Override
    protected void onStop() {
        if (contentListener != null) {
            contentListener.remove();
            contentListener = null;
        }
        super.onStop();
    }
}
