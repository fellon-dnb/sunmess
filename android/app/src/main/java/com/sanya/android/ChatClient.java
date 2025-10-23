package com.sanya.android;

import com.sanya.Message;
import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class ChatClient {
    private final String host;
    private final int port;
    private final String username;
    private final Consumer<Message> onMessage;
    private final Consumer<String> onError;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread reader;

    public ChatClient(String host, int port, String username,
                      Consumer<Message> onMessage, Consumer<String> onError) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.onMessage = onMessage;
        this.onError = onError;
    }

    public void connect() {
        reader = new Thread(() -> {
            try {
                socket = new Socket(host, port);
                out = new ObjectOutputStream(socket.getOutputStream());
                out.flush();
                in  = new ObjectInputStream(socket.getInputStream());

                send(new Message(username, "<<<HELLO>>>"));
                System.out.println("Connected to server " + host + ":" + port);

                // держим поток живым
                while (true) {
                    try {
                        Object obj = in.readObject();
                        if (obj instanceof Message msg) {
                            onMessage.accept(msg);
                        }
                    } catch (EOFException eof) {
                        System.out.println("Server closed connection");
                        break;
                    } catch (Exception e) {
                        System.out.println("Read error: " + e.getMessage());
                        break;
                    }
                }

            } catch (Exception e) {
                onError.accept("Connect failed: " + e.getMessage());
            } finally {
                // Не закрываем соединение автоматически
                System.out.println("Connection ended.");
            }
        }, "ChatClient-Reader");
        reader.start();
    }



    public void send(Message msg) {
        new Thread(() -> {
            try {
                if (socket != null && socket.isConnected() && out != null) {
                    synchronized (out) {
                        out.writeObject(msg);
                        out.flush();
                    }
                    System.out.println(">>> Отправлено на сервер: " + msg.getText());
                } else {
                    System.out.println(">>> Ошибка: сокет не подключён");
                    if (onError != null) onError.accept("Socket not connected");
                }
            } catch (Exception e) {
                System.out.println(">>> Ошибка отправки: " + e.getMessage());
                if (onError != null) onError.accept("Send failed: " + e.getMessage());
            }
        }).start();
    }




    public void close() {
        try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        try { if (out != null) out.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        if (reader != null) reader.interrupt();
    }

}
