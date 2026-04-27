package com.finexcore.fcls.usc.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

public class StringListDeserializer extends JsonDeserializer<List<String>> {
	@Override
	public List<String> deserialize(JsonParser p, DeserializationContext ctxt)
			throws IOException, JsonProcessingException {
		String text = p.getText();
		List<String> result = new ArrayList<>();

		if(text.isBlank()) {
			return result;
		}

		// Split the text into different account types based on the new delimiter
		String[] faxNumbers = text.split(",");
		//List<String> result = new ArrayList<>();

		for (String faxNumber : faxNumbers) {
			if (!faxNumber.isBlank())
				result.add(faxNumber);
		}

		return result;
	}

}
