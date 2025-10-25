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

    public static Document saveMessage(String queueName, String payload) {
        Document message = new Document("queueName", queueName)
                .append("payload", payload)
                .append("timestamp", new java.util.Date())
                .append("status", "queued");
        collection.insertOne(message);
        return message;
    }

    public static List<Document> retrieveMessages(String queueName) {
        FindIterable<Document> iterable = collection
                .find(new Document("queueName", queueName))
                .sort(Sorts.ascending("timestamp"));

        List<Document> messages = new ArrayList<>();
        for (Document doc : iterable) {
            messages.add(doc);
        }

        return messages;
    }

    public static void deleteMessages(String id) {
        collection.deleteOne(new Document("_id", new ObjectId(id)));
    }
}
