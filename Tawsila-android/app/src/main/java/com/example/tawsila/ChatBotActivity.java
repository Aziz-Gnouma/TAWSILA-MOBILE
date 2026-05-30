package com.example.tawsila;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatBotActivity extends AppCompatActivity {

    // Replace with your Google AI Studio API key: https://aistudio.google.com/app/apikey
    private static final String GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY;
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent";

    private static final String SYSTEM_PROMPT =
            "Tu es un assistant virtuel pour l'application Tawsila, une application de covoiturage en Tunisie. " +
            "Tu aides les utilisateurs (conducteurs et passagers) avec : " +
            "- Trouver et réserver des trajets de covoiturage " +
            "- Créer et publier des trajets pour les conducteurs " +
            "- Gérer les réservations et les participations " +
            "- Comprendre les fonctionnalités de l'application " +
            "- Questions générales sur le covoiturage " +
            "- Les villes disponibles en Tunisie (Tunis, Sousse, Sfax, Bizerte, Nabeul, Kairouan, Monastir, Gabès, etc.) " +
            "Réponds dans la même langue que l'utilisateur (français, arabe ou anglais). " +
            "Sois concis, amical et utile. Si tu ne sais pas quelque chose, dis-le honnêtement.";

    private final List<ChatMessage> messages = new ArrayList<>();
    private final List<JSONObject> conversationHistory = new ArrayList<>();
    private ChatAdapter adapter;
    private RecyclerView rvMessages;
    private TextView tvTyping;
    private EditText etMessage;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_bot);

        rvMessages = findViewById(R.id.rvMessages);
        tvTyping = findViewById(R.id.tvTyping);
        etMessage = findViewById(R.id.etMessage);
        ImageView btnSend = findViewById(R.id.btnSend);
        ImageView btnBack = findViewById(R.id.btnBack);

        adapter = new ChatAdapter(messages);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(adapter);

        long userId = getIntent().getLongExtra("USER_ID", -1);
        String role = getIntent().getStringExtra("role");

        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> sendMessage(userId, role));

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage(userId, role);
                return true;
            }
            return false;
        });

        // Welcome message
        addBotMessage("Bonjour ! Je suis l'assistant Tawsila. Comment puis-je vous aider aujourd'hui ? " +
                "Vous pouvez me poser des questions sur les trajets, les réservations ou l'application.");
    }

    private void sendMessage(long userId, String role) {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        etMessage.setText("");
        addUserMessage(text);
        showTyping(true);

        callGeminiApi(text);
    }

    private void callGeminiApi(String userText) {
        try {
            // Add user turn to history
            JSONObject userTurn = new JSONObject();
            userTurn.put("role", "user");
            JSONArray userParts = new JSONArray();
            JSONObject userPart = new JSONObject();
            userPart.put("text", userText);
            userParts.put(userPart);
            userTurn.put("parts", userParts);
            conversationHistory.add(userTurn);

            // Build request body
            JSONObject requestBody = new JSONObject();

            // System instruction
            JSONObject systemInstruction = new JSONObject();
            JSONArray systemParts = new JSONArray();
            systemParts.put(new JSONObject().put("text", SYSTEM_PROMPT));
            systemInstruction.put("parts", systemParts);
            requestBody.put("system_instruction", systemInstruction);

            // Contents (conversation history)
            JSONArray contents = new JSONArray();
            for (JSONObject turn : conversationHistory) {
                contents.put(turn);
            }
            requestBody.put("contents", contents);

            // Generation config
            JSONObject generationConfig = new JSONObject();
            generationConfig.put("maxOutputTokens", 512);
            generationConfig.put("temperature", 0.7);
            requestBody.put("generationConfig", generationConfig);

            RequestBody body = RequestBody.create(
                    requestBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(GEMINI_URL)
                    .header("X-goog-api-key", GEMINI_API_KEY)
                    .header("Content-Type", "application/json")
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        showTyping(false);
                        addBotMessage("Désolé, une erreur réseau s'est produite. Veuillez vérifier votre connexion.");
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        showTyping(false);
                        try {
                            JSONObject json = new JSONObject(responseBody);
                            if (json.has("error")) {
                                String errorMsg = json.getJSONObject("error").optString("message", "Erreur inconnue");
                                addBotMessage("Erreur API: " + errorMsg);
                                return;
                            }
                            JSONArray candidates = json.getJSONArray("candidates");
                            String replyText = candidates
                                    .getJSONObject(0)
                                    .getJSONObject("content")
                                    .getJSONArray("parts")
                                    .getJSONObject(0)
                                    .getString("text");

                            // Add model turn to history for context
                            JSONObject modelTurn = new JSONObject();
                            modelTurn.put("role", "model");
                            JSONArray modelParts = new JSONArray();
                            JSONObject modelPart = new JSONObject();
                            modelPart.put("text", replyText);
                            modelParts.put(modelPart);
                            modelTurn.put("parts", modelParts);
                            conversationHistory.add(modelTurn);

                            addBotMessage(replyText.trim());
                        } catch (Exception e) {
                            addBotMessage("Désolé, je n'ai pas pu traiter la réponse. Réessayez.");
                        }
                    });
                }
            });
        } catch (Exception e) {
            showTyping(false);
            addBotMessage("Une erreur inattendue s'est produite.");
        }
    }

    private void addUserMessage(String text) {
        messages.add(new ChatMessage(text, ChatMessage.TYPE_USER));
        adapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }

    private void addBotMessage(String text) {
        messages.add(new ChatMessage(text, ChatMessage.TYPE_BOT));
        adapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }

    private void showTyping(boolean show) {
        tvTyping.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void scrollToBottom() {
        rvMessages.post(() -> rvMessages.scrollToPosition(messages.size() - 1));
    }
}
