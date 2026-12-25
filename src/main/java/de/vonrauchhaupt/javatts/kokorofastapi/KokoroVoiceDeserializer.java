package de.vonrauchhaupt.javatts.kokorofastapi;


import de.vonrauchhaupt.javatts.helper.JsonHelper;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;


public class KokoroVoiceDeserializer extends ValueDeserializer<KokoroVoice> {
    @Override
    public KokoroVoice deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        JsonNode node = context.readTree(parser);

        if (node.isString()) {
            String value = node.stringValue();
            return new KokoroVoice(value, value, null);
        }

        if (node.isObject()) {
            String id = JsonHelper.textOrNull(node, "id");
            String name = JsonHelper.textOrNull(node, "name");
            String language = JsonHelper.textOrNull(node, "language");
            String resolvedId = id != null ? id : name;
            String resolvedName = name != null ? name : id;
            return new KokoroVoice(resolvedId, resolvedName, language);
        }

        return (KokoroVoice) context.handleUnexpectedToken(KokoroVoice.class, parser);
    }
}
