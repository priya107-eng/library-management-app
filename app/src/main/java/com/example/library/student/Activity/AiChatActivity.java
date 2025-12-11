package com.example.library.student.Activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.ChatAdapter;
import com.example.library.student.adapters.Message;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class AiChatActivity extends AppCompatActivity {

    private EditText inputMessage;
    private ImageButton sendButton;
    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private List<Message> messageList;

    private final String OPENROUTER_API_KEY = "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";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        inputMessage = findViewById(R.id.inputMessage);
        sendButton = findViewById(R.id.sendButton);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);

        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        chatRecyclerView.setAdapter(chatAdapter);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        sendButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                addMessage(message, true); // user message
                inputMessage.setText("");
                sendButton.setEnabled(false);
                getOpenRouterResponse(message);
            }
        });
    }

    private void addMessage(String content, boolean isUser) {
        runOnUiThread(() -> {
            messageList.add(new Message(content, isUser));
            chatAdapter.notifyItemInserted(messageList.size() - 1);
            chatRecyclerView.scrollToPosition(messageList.size() - 1);
        });
    }

    private void getOpenRouterResponse(String userMessage) {
        String apiUrl = "https://openrouter.ai/api/v1/chat/completions";
        try {
            JSONObject userMessageObj = new JSONObject();
            userMessageObj.put("role", "user");
            userMessageObj.put("content", userMessage);

            JSONArray messagesArr = new JSONArray();
            messagesArr.put(userMessageObj);

            JSONObject bodyObj = new JSONObject();
            bodyObj.put("model", "meta-llama/llama-3-8b-instruct");
            bodyObj.put("messages", messagesArr);

            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(bodyObj.toString(), JSON);

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + OPENROUTER_API_KEY)
                    .addHeader("HTTP-Referer", "http://localhost")
                    .addHeader("X-Title", "Library AI Chat")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    runOnUiThread(() -> sendButton.setEnabled(true));

                    String responseBody;
                    try (ResponseBody respBody = response.body()) {
                        if (respBody == null) {
                            addMessage("[empty response]", false);
                            return;
                        }
                        responseBody = respBody.string();
                    }

                    try {
                        Log.d("OpenRouterAPI", responseBody);
                        JSONObject json = new JSONObject(responseBody);

                        if (json.has("error")) {
                            String errorMsg = json.getJSONObject("error").optString("message", "unknown");
                            addMessage("[API error: " + errorMsg + "]", false);
                            return;
                        }

                        JSONArray choices = json.optJSONArray("choices");
                        if (choices != null && choices.length() > 0) {
                            JSONObject messageObj = choices.getJSONObject(0).optJSONObject("message");
                            if (messageObj != null) {
                                String aiResponse = messageObj.optString("content", "").trim();
                                if (!aiResponse.isEmpty()) {
                                    addMessage(aiResponse, false);
                                    return;
                                }
                            }
                        }
                        addMessage("[unexpected API response]", false);
                    } catch (Exception e) {
                        Log.e("OpenRouterAPI", "JSON parse error", e);
                        addMessage("[parse error: " + e.getMessage() + "]", false);
                    }
                }

                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e("OpenRouterAPI", "network error", e);
                    runOnUiThread(() -> {
                        sendButton.setEnabled(true);
                        addMessage("[network error: " + e.getMessage() + "]", false);
                    });
                }
            });
        } catch (Exception e) {
            Log.e("OpenRouterAPI", "JSON build error", e);
            addMessage("[JSON error: " + e.getMessage() + "]", false);
            sendButton.setEnabled(true);
        }
    }
}