package com.sit305.a81c;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private ChatDatabaseHelper databaseHelper;
    private ChatbotResponder chatbotResponder;
    private String currentUsername;

    private LinearLayout messagesContainer;
    private ScrollView messageScrollView;
    private EditText messageEditText;

    private final SimpleDateFormat timeFormat = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        databaseHelper = new ChatDatabaseHelper(this);
        chatbotResponder = new ChatbotResponder();
        showLoginScreen();
    }

    private void showLoginScreen() {
        setContentView(R.layout.activity_login);
        applySystemBarPadding(R.id.loginRoot);

        EditText usernameEditText = findViewById(R.id.usernameEditText);
        Button goButton = findViewById(R.id.goButton);
        goButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();
            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show();
                return;
            }
            currentUsername = username;
            showChatScreen();
        });
    }

    private void showChatScreen() {
        setContentView(R.layout.activity_chat);
        applySystemBarPadding(R.id.chatRoot);

        messagesContainer = findViewById(R.id.messagesContainer);
        messageScrollView = findViewById(R.id.messageScrollView);
        messageEditText = findViewById(R.id.messageEditText);
        Button sendButton = findViewById(R.id.sendButton);

        TextView chatSubtitle = findViewById(R.id.chatSubtitle);
        chatSubtitle.setText("Chatting as " + currentUsername);

        loadChatHistory();
        sendButton.setOnClickListener(v -> sendMessage());
        messageEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void loadChatHistory() {
        List<ChatMessage> messages = databaseHelper.getMessagesForUser(currentUsername);
        if (messages.isEmpty()) {
            ChatMessage greeting = databaseHelper.insertMessage(
                    currentUsername,
                    "Welcome " + currentUsername + "! Ask me anything to start the chat.",
                    ChatMessage.SENDER_BOT,
                    System.currentTimeMillis()
            );
            addMessageBubble(greeting);
            return;
        }

        for (ChatMessage message : messages) {
            addMessageBubble(message);
        }
        scrollToBottom();
    }

    private void sendMessage() {
        String text = messageEditText.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        ChatMessage userMessage = databaseHelper.insertMessage(
                currentUsername,
                text,
                ChatMessage.SENDER_USER,
                now
        );
        addMessageBubble(userMessage);
        messageEditText.setText("");

        new Thread(() -> {
            String reply = chatbotResponder.getReply(currentUsername, text);
            ChatMessage botMessage = databaseHelper.insertMessage(
                    currentUsername,
                    reply,
                    ChatMessage.SENDER_BOT,
                    System.currentTimeMillis()
            );
            runOnUiThread(() -> addMessageBubble(botMessage));
        }).start();
    }

    private void addMessageBubble(ChatMessage message) {
        boolean isUser = message.isUserMessage();
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        row.setGravity(isUser ? Gravity.END : Gravity.START);
        row.setPadding(0, 6, 0, 6);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(18, 12, 18, 12);
        bubble.setBackground(createBubbleBackground(isUser));

        LinearLayout.LayoutParams bubbleParams = new LinearLayout.LayoutParams(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.76f),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bubble.setLayoutParams(bubbleParams);

        TextView messageText = new TextView(this);
        messageText.setText(message.getText());
        messageText.setTextColor(isUser ? Color.WHITE : getColor(R.color.blue_900));
        messageText.setTextSize(16);

        TextView timestampText = new TextView(this);
        timestampText.setText(timeFormat.format(new Date(message.getTimestamp())));
        timestampText.setTextColor(isUser ? getColor(R.color.blue_100) : getColor(R.color.muted_text));
        timestampText.setTextSize(12);
        timestampText.setTypeface(Typeface.DEFAULT_BOLD);
        timestampText.setGravity(isUser ? Gravity.END : Gravity.START);
        timestampText.setPadding(0, 6, 0, 0);

        bubble.addView(messageText);
        bubble.addView(timestampText);
        row.addView(bubble);
        messagesContainer.addView(row);
        scrollToBottom();
    }

    private GradientDrawable createBubbleBackground(boolean isUser) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(getColor(isUser ? R.color.user_bubble : R.color.bot_bubble));
        drawable.setCornerRadius(28);
        return drawable;
    }

    private void scrollToBottom() {
        messageScrollView.post(() -> messageScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void applySystemBarPadding(int rootId) {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(rootId), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
