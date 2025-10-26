package org.example;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class MessageBroker {
    private static final ConcurrentHashMap<String, Client> queueClientSocketMap = new ConcurrentHashMap<>();
    private final MongoDBConnector mongoDBConnector;

    public MessageBroker(MongoDBConnector mongoDBConnector) {
        this.mongoDBConnector = mongoDBConnector;
    }

    public void publish(String queueName, String message) throws IOException {
        Message savedMessage = mongoDBConnector.saveMessage(queueName, message);
        if (queueClientSocketMap.containsKey(queueName)) {
            Client client = queueClientSocketMap.get(queueName);
            client.sendMessageToClient(savedMessage);
        }
    }

    public void consumeQueuedMessages(String queueName, Client client) throws IOException {
        queueClientSocketMap.computeIfAbsent(queueName, k -> client);
        mongoDBConnector.retrieveMessages(queueName).forEach(client::sendMessageToClient);
    }

    public void removeConsumerFromQueue(String queueName) {
        queueClientSocketMap.remove(queueName);
    }

    public void acknowledgeMessage(String id) throws IOException {
        mongoDBConnector.deleteMessages(id);
    }
}