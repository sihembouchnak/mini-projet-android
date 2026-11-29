package com.example.app_assala;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app_assala.databinding.ActivityChatBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.java.ChatFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.RequestOptions;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "AsalaChat";
    private static final String MODEL_NAME = "gemini-2.5-flash";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Executor mainExecutor = command -> mainHandler.post(command);
    private ActivityChatBinding binding;
    private ChatAdapter adapter;
    private ChatFutures chat;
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
        binding.etMessage.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        adapter.addMessage(new ChatMessage(
                "أهلاً بك في أصالة 👋 اكتب بالعربية أو الدارجة التونسية، بالعربية، بالفرنسية أو بالإنجليزية.",
                false));

        initializeChatSystem();
    }

    private void sendSuggestedMessage(String message) {
        binding.etMessage.setText(message);
        sendMessage();
    }

    private void initializeChatSystem() {
        binding.tvChatStatus.setText("Assistant IA Asala • Prêt à vous répondre");
        binding.btnSend.setEnabled(true);

        try {
            Content instructions = new Content.Builder()
                    .addText("Tu es Asala, l’assistant d’aide de la boutique culturelle Asala du Sud Tunisien (Tataouine, Tozeur, Gabès, Douz).")
                    .addText("Aide le client à découvrir les produits (Margoum, Dattes, Poterie, Burnous, Bijoux), passer commande avec paiement à la livraison.")
                    .addText("Réponds toujours dans la même langue que la question : arabe littéraire, darja tunisienne, français ou anglais.")
                    .addText("Pour une demande en darja tunisienne, emploie un arabe tunisien naturel et accessible.")
                    .addText("Garde des réponses courtes, utiles, chaleureuses et sans inventer des prix ou stocks inconnus.")
                    .build();

            GenerativeModel model = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                    .generativeModel(MODEL_NAME, null, null, null, null, instructions, new RequestOptions());
            chat = GenerativeModelFutures.from(model).startChat();
        } catch (Exception e) {
            Log.w(TAG, "Firebase AI non disponible, mode Assistant Asala activé", e);
        }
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

        if (chat != null) {
            try {
                Content prompt = new Content.Builder().setRole("user").addText(message).build();
                ListenableFuture<GenerateContentResponse> response = chat.sendMessage(prompt);
                Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
                    @Override
                    public void onSuccess(GenerateContentResponse result) {
                        if (isFinishing() || isDestroyed()) return;
                        String answer = result.getText();
                        if (answer == null || answer.trim().isEmpty()) {
                            answer = generateSmartAsalaReply(message);
                        }
                        adapter.addMessage(new ChatMessage(answer, false));
                        finishSending();
                    }

                    @Override
                    public void onFailure(Throwable error) {
                        Log.w(TAG, "Firebase AI call failed, using Asala local AI", error);
                        if (isFinishing() || isDestroyed()) return;
                        adapter.addMessage(new ChatMessage(generateSmartAsalaReply(message), false));
                        finishSending();
                    }
                }, mainExecutor);
                return;
            } catch (Exception e) {
                Log.w(TAG, "Chat error, using fallback", e);
            }
        }

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            adapter.addMessage(new ChatMessage(generateSmartAsalaReply(message), false));
            finishSending();
        }, 600);
    }

    private String generateSmartAsalaReply(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        boolean usesArabic = containsArabic(input)
                || lower.matches(".*\\b(ch|chk|chnou|chnow|ahla|ahla|barsha|nheb|besh|taw|marhba|bricha|salam|slama|hamdullah|ch7al|barcha|win)\\b.*");
        boolean usesFrench = lower.matches(".*\\b(bonjour|salut|merci|commande|livraison|prix|produit|artisan|catalogue|bonjour|comment|quel|quelle|où|suis)\\b.*");
        boolean usesEnglish = lower.matches(".*\\b(hello|hi|thanks|thank|order|delivery|price|product|artisan|catalog|where|how|what|which|help)\\b.*");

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
        List<Product> products = FirebaseManager.getInstance().getProducts();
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
}
