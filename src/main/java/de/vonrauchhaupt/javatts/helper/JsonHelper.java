package de.vonrauchhaupt.javatts.helper;

import tools.jackson.databind.JsonNode;

public class JsonHelper {
    public static String textOrNull(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull() || !field.isTextual()) {
            return null;
        }
        return field.asText();
    }
}
