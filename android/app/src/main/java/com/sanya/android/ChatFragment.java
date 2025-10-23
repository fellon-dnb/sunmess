package com.sanya.android;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sanya.Message;

public class ChatFragment extends Fragment {

    private TextView chatView;
    private EditText input;
    private ChatClient client;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_chat, container, false);

        chatView = v.findViewById(R.id.chatView);
        input = v.findViewById(R.id.input);
        Button sendBtn = v.findViewById(R.id.sendBtn);
        ImageButton attachBtn = v.findViewById(R.id.attachBtn);
        ScrollView scrollView = v.findViewById(R.id.scrollView);

        // получаем ссылку на клиент из MainActivity
        client = MainActivity.getClient();
        if (client == null) {
            Toast.makeText(getContext(), "Клиент не подключен", Toast.LENGTH_SHORT).show();
        }

        // кнопка отправки
        sendBtn.setOnClickListener(view -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;

            if (client != null) {
                client.send(new Message("AndroidUser", text));
                chatView.append("You: " + text + "\n");
                input.setText("");

                // автоматическая прокрутка вниз
                scrollView.post(() ->
                        scrollView.fullScroll(View.FOCUS_DOWN)
                );
            } else {
                Toast.makeText(getContext(), "Ошибка: клиент не инициализирован", Toast.LENGTH_SHORT).show();
            }
        });

        // кнопка скрепки
        attachBtn.setOnClickListener(btn ->
                Toast.makeText(getContext(), "Файлы — скоро!", Toast.LENGTH_SHORT).show()
        );

        return v;
    }

    // метод для вывода входящих сообщений из MainActivity
    public void appendMessage(String msg) {
        if (chatView != null) {
            chatView.append(msg + "\n");
        }
    }
}
