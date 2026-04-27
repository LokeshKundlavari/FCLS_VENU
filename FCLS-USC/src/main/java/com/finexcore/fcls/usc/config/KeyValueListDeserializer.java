package com.finexcore.fcls.usc.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KeyValueListDeserializer extends JsonDeserializer<List<Map<String, String>>> {

    @Override
    public List<Map<String, String>> deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        String text = p.getText();
        List<Map<String, String>> list = new ArrayList<>();

        // Split the text into different account types based on the new delimiter
        String[] accountTypes = text.split("\\|");

        for (String accountType : accountTypes) {
            Map<String, String> map = new HashMap<>();

            // Remove any leading or trailing parentheses and trim the string
            accountType = accountType.trim().replaceAll("^\\(|\\)$", "");

            // Split into rows based on ';' delimiter
            String[] rows = accountType.split(";", 2);

            // Determine if the first row (0th index) contains a key-value pair
            if (rows.length > 0 && rows[0].contains(":")) {
                // No "type" is present; set it to an empty string
                map.put("type", "");
            } else {
                // The first row is considered the "type"
                map.put("type", rows[0].trim());
                accountType = rows.length > 1 ? rows[1].trim() : "";
            }

            // Split the remaining string into key-value pairs
            String[] pairs = accountType.split(";");
            for (String pair : pairs) {
                int colonIndex = pair.indexOf(':');
                if (colonIndex != -1) {
                    String key = pair.substring(0, colonIndex).trim();
                    String value = pair.substring(colonIndex + 1).trim();
                    if(map.containsKey(key)) {
                    	String data = map.get(key);
                        map.put(key, data + "," + value);
                    }else {
                        map.put(key, value);
                    }
                }
            }

            list.add(map);
        }

        return list;
    }
}
