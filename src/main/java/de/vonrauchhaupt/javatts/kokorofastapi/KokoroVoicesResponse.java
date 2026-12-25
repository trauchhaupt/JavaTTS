package de.vonrauchhaupt.javatts.kokorofastapi;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class KokoroVoicesResponse {
    private final List<KokoroVoice> voices;

    @JsonCreator
    public KokoroVoicesResponse(@JsonProperty("voices") List<KokoroVoice> voices) {
        this.voices = voices == null ? Collections.emptyList() : voices;
    }

    @NotNull
    public List<KokoroVoice> getVoices() {
        return voices;
    }
}
