package com.finexcore.fcls.usc.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
 
import java.io.IOException;
import java.util.*;
 
public class KeyValueDeserializer extends JsonDeserializer<Map<String, List<String>>> {
 
    @Override
    public Map<String, List<String>> deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        String text = p.getText();
        Map<String, List<String>> map = new HashMap<>();
        String[] pairs = text.split(",");
 
        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim();
                // Add value to the map
                map.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        }
 
        return map;
    }
}