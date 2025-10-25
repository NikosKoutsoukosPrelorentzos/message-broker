package org.example;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Document {
    private String _id;
    private String queueName;
    private String payload;
    private Date timestamp;
    private String status;

    public static Document fromDocument(org.bson.Document document) {
        return Document.builder()
                ._id(document.get("_id").toString())
                .queueName(document.getString("queueName"))
                .payload(document.getString("payload"))
                .timestamp(document.getDate("timestamp"))
                .build();
    }
}
