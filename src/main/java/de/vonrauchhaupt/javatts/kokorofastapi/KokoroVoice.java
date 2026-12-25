package de.vonrauchhaupt.javatts.kokorofastapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.annotation.JsonDeserialize;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = KokoroVoiceDeserializer.class)
public class KokoroVoice {
    private final String id;
    private final String name;
    private final String language;

    public KokoroVoice(String id, String name, String language) {
        this.id = id;
        this.name = name;
        this.language = language;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLanguage() {
        return language;
    }
}
