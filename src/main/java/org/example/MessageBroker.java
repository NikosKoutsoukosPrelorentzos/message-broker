package org.example;

import org.bson.Document;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class MessageBroker {
    private static final ConcurrentHashMap<String, Socket> queueClientSocketMap = new ConcurrentHashMap<>();

    public static void publish(String queueName, String message) throws IOException {
        Document document = MongoDBConnector.saveMessage(queueName, message);
        if (queueClientSocketMap.containsKey(queueName)) {
            Socket clientSocket = queueClientSocketMap.get(queueName);
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
            byte[] messageBytes =
                    Objects.requireNonNull(DocumentUtils.serializeToJson(org.example.Document.fromDocument(document)))
                            .getBytes(StandardCharsets.UTF_8);
            out.writeInt(messageBytes.length); // 4 bytes length
            out.write(messageBytes);           // message bytes
            out.flush();
            out.flush();
        }
    }

    public static void consume(String queueName, Socket clientSocket) throws IOException {
        queueClientSocketMap.computeIfAbsent(queueName, k -> clientSocket);
        DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
        MongoDBConnector.retrieveMessages(queueName).forEach(document -> {
            try {
                byte[] messageBytes =
                        DocumentUtils.serializeToJson(org.example.Document.fromDocument(
                                document)).getBytes(StandardCharsets.UTF_8);
                out.writeInt(messageBytes.length); // 4 bytes length
                out.write(messageBytes);           // message bytes
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        out.flush();
    }

    public static void acknowledge(String id) throws IOException {
        MongoDBConnector.deleteMessages(id);
    }
}