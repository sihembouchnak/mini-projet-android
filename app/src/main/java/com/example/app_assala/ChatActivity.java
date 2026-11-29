package com.example.app_assala;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityChatBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;
import com.example.app_assala.firebase.FirebaseDataMapper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ActivityChatBinding binding;
    private ChatAdapter adapter;
    private final List<Product> asalaProducts = new ArrayList<>();
    private ListenerRegistration productsListener;
    private boolean sending;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new ChatAdapter(this);
        binding.rvChat.setLayoutManager(new LinearLayoutManager(this));
        binding.rvChat.setAdapter(adapter);
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.chipProducts.setOnClickListener(v -> sendSuggestedMessage(
                "Quels produits sont disponibles ?"));
        binding.chipOrder.setOnClickListener(v -> sendSuggestedMessage(
                "Comment suivre ma commande ?"));
        binding.chipEnglish.setOnClickListener(v -> sendSuggestedMessage(
                "How can I place an order in English?"));
        binding.chipProducts.setText("Produits Asala");
        binding.chipOrder.setText("Panier & commande");
        binding.etMessage.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        adapter.addMessage(new ChatMessage(
                "أهلاً بك في أصالة 👋 نقدر نجاوبك بالعربية، الدارجة التونسية، الفرنسية أو الإنجليزية.",
                false));

        initializeChatSystem();
        loadAsalaProducts();
    }

    private void sendSuggestedMessage(String message) {
        binding.etMessage.setText(message);
        sendMessage();
    }

    private void initializeChatSystem() {
        binding.tvChatStatus.setText("Assistant Asala • Réponses locales disponibles");
        binding.btnSend.setEnabled(true);
    }

    private void loadAsalaProducts() {
        if (productsListener != null) productsListener.remove();
        productsListener = FirebaseFirestore.getInstance().collection("Products")
                .addSnapshotListener((snapshot, error) -> {
                    asalaProducts.clear();
                    if (snapshot != null) {
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            asalaProducts.add(FirebaseDataMapper.toProduct(document));
                        }
                    }
                    if (asalaProducts.isEmpty()) {
                        asalaProducts.addAll(FirebaseManager.getInstance().getProducts());
                    }
                });
    }

    private void sendMessage() {
        if (sending) return;
        String message = binding.etMessage.getText() == null
                ? "" : binding.etMessage.getText().toString().trim();
        if (message.isEmpty()) return;

        binding.etMessage.setText("");
        adapter.addMessage(new ChatMessage(message, true));
        scrollToLatest();
        sending = true;
        binding.btnSend.setEnabled(false);
        binding.progressChat.setVisibility(View.VISIBLE);

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            adapter.addMessage(new ChatMessage(generateSmartAsalaReply(message), false));
            finishSending();
        }, 600);
    }

    private String generateSmartAsalaReply(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        boolean usesArabic = containsArabic(input)
                || lower.contains("nheb") || lower.contains("chnowa") || lower.contains("chnou")
                || lower.contains("besh") || lower.contains("barsha") || lower.contains("win")
                || lower.contains("ahla") || lower.contains("marhba") || lower.contains("3and")
                || lower.contains("taw") || lower.contains("panier") || lower.contains("sami");
        boolean usesFrench = lower.matches(".*\\b(bonjour|salut|merci|commande|livraison|prix|produit|artisan|catalogue|comment|quel|quelle|où|suis|panier|paiement|livrer)\\b.*");
        boolean usesEnglish = lower.matches(".*\\b(hello|hi|thanks|thank|order|delivery|price|product|artisan|catalog|where|how|what|which|help|cart|payment)\\b.*");

        if (lower.contains("panier") || lower.contains("cart") || lower.contains("سلة")) {
            if (usesEnglish) return "Open a product and tap “Ajouter au panier”. Review quantities and the total in the cart, then confirm your checkout.";
            if (usesFrench) return "Touchez un produit puis « Ajouter au panier ». Vous pouvez ensuite consulter les quantités, le total et confirmer la commande.";
            return "إضغط على أي منتج ثم « Ajouter au panier ». بعد تدخل للسلة تشوف الكمية والمبلغ الكل وتأكد الطلب.";
        }

        if (lower.contains("paiement") || lower.contains("payement") || lower.contains("payment") || lower.contains("دفع")) {
            if (usesEnglish) return "Asala currently accepts cash on delivery. Enter your address and Tunisian phone number during checkout.";
            if (usesFrench) return "Le paiement disponible sur Asala est actuellement le paiement à la livraison. Renseignez votre adresse et votre numéro tunisien au checkout.";
            return "الدفع متاح حاليا عند الاستلام. املي عنوانك ورقم التلفون التونسي كي تعمل تأكيد الطلب.";
        }

        if (lower.contains("produit") || lower.contains("voir") || lower.contains("connai") || lower.contains("catalog") || lower.contains("منتج") || lower.contains("سلع")) {
            if (usesEnglish) {
                StringBuilder reply = new StringBuilder("Welcome! You can discover our Tunisian craft collection in the main catalog:\n\n");
                appendProductSuggestions(reply);
                reply.append("\nOpen a product to see its story, details and add it to your cart.");
                return reply.toString();
            }
            if (usesFrench) {
                StringBuilder reply = new StringBuilder("Bienvenue ! Découvrez notre collection artisanale dans le catalogue principal :\n\n");
                appendProductSuggestions(reply);
                reply.append("\nTouchez un produit pour consulter sa description et l’ajouter au panier.");
                return reply.toString();
            }
            StringBuilder reply = new StringBuilder();
            reply.append("مرحباً بك! يمكنك التعرف على جميع منتجاتنا التقليدية في المعرض الرئيسي (Catalogue):\n\n");
            appendProductSuggestions(reply);
            reply.append("\nاضغط على أي منتج لتشوف التفاصيل والحكاية وزيدها للسلة.");
            return reply.toString();
        }

        if (lower.contains("commande") || lower.contains("suivi") || lower.contains("livraison") || lower.contains("طلب") || lower.contains("توصيل")) {
            if (usesEnglish) return "You can track your orders from the “Suivi” section in the bottom navigation.";
            if (usesFrench) return "Vous pouvez suivre vos commandes depuis la rubrique « Suivi » dans la barre de navigation.";
            return "تقدر تتابع طلباتك من قسم « Suivi » اللي في الأسفل.";
        }

        if (lower.contains("prix") || lower.contains("soum") || lower.contains("tarif") || lower.contains("سعر") || lower.contains("سوم")) {
            if (usesEnglish) return "Prices are shown in Tunisian dinars (TND) below each product.";
            if (usesFrench) return "Les prix sont affichés en dinars tunisiens (TND) sous chaque produit.";
            return "الأسعار باينة بالدينار التونسي (TND) تحت كل منتج.";
        }

        if (lower.contains("artisan") || lower.contains("حرفي") || lower.contains("تطاوين") || lower.contains("توزر") || lower.contains("قبلي") || lower.contains("قابس")) {
            if (usesEnglish) return "Our pieces are handmade by artisans from Tataouine, Tozeur, Gabès and Douz.";
            if (usesFrench) return "Nos créations sont réalisées à la main par des artisans de Tataouine, Tozeur, Gabès et Douz.";
            return "منتجاتنا معمولة يدوياً من طرف حرفيين في تطاوين، توزر، قابس ودوز.";
        }

        if (lower.contains("bonjour") || lower.contains("salut") || lower.contains("مرحبا") || lower.contains("السلام") || lower.contains("أهلا")) {
            if (usesEnglish) return "Hello! I’m the Asala assistant. How can I help you discover the crafts of southern Tunisia?";
            if (usesFrench) return "Bonjour ! Je suis l’assistant Asala. Comment puis-je vous aider à découvrir l’artisanat du Sud tunisien ?";
            return "أهلاً وسهلاً! أنا مساعد أصالة. نجم نعاونك في شنية نحب تشوف اليوم؟";
        }

        if (usesEnglish) return "Hello! You can browse the catalog, open a product, add it to your cart or ask me about delivery and orders.";
        if (usesFrench) return "Bonjour ! Parcourez le catalogue, consultez un produit, ajoutez-le au panier ou demandez-moi les informations sur la livraison.";
        return "أهلاً بك! يمكنك تصفح المنتجات في الصفحة الرئيسية، إضافتها إلى السلة، أو الاستفسار عن التوصيل والطلبات. كيف يمكنني مساعدتك؟ 🌴✨";
    }

    private boolean containsArabic(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0600' && c <= '\u06FF') return true;
        }
        return false;
    }

    private void appendProductSuggestions(StringBuilder reply) {
        List<Product> products = asalaProducts.isEmpty()
                ? FirebaseManager.getInstance().getProducts() : asalaProducts;
        int count = 0;
        for (Product product : products) {
            if (count >= 4) break;
            reply.append("• ").append(product.getName())
                    .append(" — ")
                    .append(String.format(Locale.ROOT, "%.2f TND", product.getPrice()))
                    .append("\n");
            count++;
        }
    }

    private void finishSending() {
        sending = false;
        binding.btnSend.setEnabled(true);
        binding.progressChat.setVisibility(View.GONE);
        scrollToLatest();
    }

    private void scrollToLatest() {
        if (adapter.getItemCount() > 0) {
            binding.rvChat.post(() -> binding.rvChat.scrollToPosition(adapter.getItemCount() - 1));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadAsalaProducts();
    }

    @Override
    protected void onStop() {
        if (productsListener != null) {
            productsListener.remove();
            productsListener = null;
        }
        super.onStop();
    }
}
