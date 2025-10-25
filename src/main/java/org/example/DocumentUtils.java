package org.example;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.util.StdDateFormat;

public class DocumentUtils {
    public static Document deserializeFromString(String jsonString) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setDateFormat(new StdDateFormat());
            return mapper.readValue(jsonString, Document.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String serializeToJson(Document document) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(document);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}

