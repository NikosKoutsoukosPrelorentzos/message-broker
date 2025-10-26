package org.example;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.util.StdDateFormat;

public class MessageUtils {
    public static Message deserializeFromString(String jsonString) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setDateFormat(new StdDateFormat());
            return mapper.readValue(jsonString, Message.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String serializeToJson(Message message) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(message);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

