package org.example;


import com.mongodb.client.*;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class MongoDBConnector {
    private static final MongoClient mongoClient;
    private static final MongoCollection<Document> collection;

    static {
        mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase database = mongoClient.getDatabase("messageBroker");
        collection = database.getCollection("messages");
    }

    public Message saveMessage(String queueName, String payload) {
        Document document = new Document("queueName", queueName)
                .append("payload", payload)
                .append("timestamp", new java.util.Date())
                .append("status", "queued");
        collection.insertOne(document);
        return Message.fromDocument(document);
    }

    public List<Message> retrieveMessages(String queueName) {
        FindIterable<Document> iterable = collection
                .find(new Document("queueName", queueName))
                .sort(Sorts.ascending("timestamp"));

        List<Message> messages = new ArrayList<>();
        for (Document doc : iterable) {
            messages.add(Message.fromDocument(doc));
        }

        return messages;
    }

    public void deleteMessages(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }
}
