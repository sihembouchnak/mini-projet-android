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
    private static final String MODEL_NAME = "gemini-4-hydrogen";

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
        binding.etMessage.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        adapter.addMessage(new ChatMessage(
                "أهلا وسهلا بك في أصالة! كيف يمكنني مساعدتك اليوم في اختيار المنتجات والطلبات؟\nBienvenue chez Asala ! Comment puis-je vous aider dans vos achats ?",
                false));

        initializeChatSystem();
    }

    private void initializeChatSystem() {
        binding.tvChatStatus.setText("Assistant IA Asala • Prêt à vous répondre");
        binding.btnSend.setEnabled(true);

        try {
            Content instructions = new Content.Builder()
                    .addText("Tu es Asala, l’assistant d’aide de la boutique culturelle Asala du Sud Tunisien (Tataouine, Tozeur, Gabès, Douz).")
                    .addText("Aide le client à découvrir les produits (Margoum, Dattes, Poterie, Burnous, Bijoux), passer commande avec paiement à la livraison.")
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

        if (lower.contains("produit") || lower.contains("voir") || lower.contains("connai") || lower.contains("catalog") || lower.contains("منتج") || lower.contains("سلع")) {
            StringBuilder reply = new StringBuilder();
            reply.append("مرحباً بك! يمكنك التعرف على جميع منتجاتنا التقليدية في المعرض الرئيسي (Catalogue):\n\n");
            List<Product> products = FirebaseManager.getInstance().getProducts();
            int count = 0;
            for (Product p : products) {
                if (count >= 4) break;
                reply.append("• ").append(p.getName()).append(" - ").append(String.format(Locale.ROOT, "%.2f TND", p.getPrice())).append("\n");
                count++;
            }
            reply.append("\nاضغط على أي منتج لرؤية تفاصيله، قصته وإضافته إلى السلة ! 🌴✨");
            return reply.toString();
        }

        if (lower.contains("commande") || lower.contains("suivi") || lower.contains("livraison") || lower.contains("طلب") || lower.contains("توصيل")) {
            return "يمكنك متابعة حالة طلباتك مباشرة عبر قسم 'Commandes' في أسفل الشاشة. التوصيل إلى باب المنزل في كامل أنحاء تونس مع الدفع عند الاستلام ! 🚚📦";
        }

        if (lower.contains("prix") || lower.contains("soum") || lower.contains("tarif") || lower.contains("سعر") || lower.contains("سوم")) {
            return "الأسعار معروضة بالدينار التونسي (TND) أسفل كل منتج. نحن نضمن أسعاراً عادلة ومباشرة من حرفيي الجنوب التونسي ! 🏷️";
        }

        if (lower.contains("artisan") || lower.contains("حرفي") || lower.contains("تطاوين") || lower.contains("توزر") || lower.contains("قبلي") || lower.contains("قابس")) {
            return "منتجاتنا مصنوعة يدوياً بأصالة عالية من قبل أجدد وأفضل حرفيي الجنوب التونسي (تطاوين، توزر، قابس، دوز). 🏺🧵";
        }

        if (lower.contains("bonjour") || lower.contains("salut") || lower.contains("مرحبا") || lower.contains("السلام") || lower.contains("أهلا")) {
            return "أهلاً وسهلاً بك في تطبيق أصالة! أنا مساعدك الذكي للتسوق واكتشاف صناعات الجنوب التونسي. كيف أستطيع مساعدتك اليوم؟ 😊";
        }

        return "أهلاً بك! يمكنك تصفح المنتجات في الصفحة الرئيسية، إضافتها إلى السلة، أو الاستفسار عن التوصيل والطلبات. كيف يمكنني مساعدتك؟ 🌴✨";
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
