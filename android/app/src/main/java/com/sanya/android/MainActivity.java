package com.sanya.android;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.sanya.Message;

public class MainActivity extends AppCompatActivity {
    private ChatClient client;
    private TextView chatView;
    private EditText input;

    private static final String HOST = "10.0.2.2";  // ПК для эмулятора
    private static final int PORT = 12345;
    private static final String USERNAME = "AndroidUser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chatView = findViewById(R.id.chatView);
        input = findViewById(R.id.input);
        Button sendBtn = findViewById(R.id.sendBtn);

        client = new ChatClient(HOST, PORT, USERNAME, this::onMessage, this::onError);
        client.connect();

        sendBtn.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                client.send(new Message(USERNAME, text));
                input.setText("");
            }
        });
    }

    private void onMessage(Message msg) {
        runOnUiThread(() -> chatView.append(msg.toString() + "\n"));
    }

    private void onError(String err) {
        runOnUiThread(() -> chatView.append("[ERROR] " + err + "\n"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (client != null) client.close();
    }
}
