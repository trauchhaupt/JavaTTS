package de.vonrauchhaupt.javatts.helper;

import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.JsonNode;

public class JsonHelper {
    public static String textOrNull(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull() || !field.isString()) {
            return null;
        }
        return field.stringValue();
    }

    @NotNull
    public static String textAnyways(JsonNode node) {
        if (node == null || node.isNull() || !node.isString()) {
            return "";
        }
        String returnValue = node.stringValue();
        if (returnValue == null)
            return "";
        return returnValue;
    }
}
