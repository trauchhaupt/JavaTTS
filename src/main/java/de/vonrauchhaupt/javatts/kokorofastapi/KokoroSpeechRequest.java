package de.vonrauchhaupt.javatts.kokorofastapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;

@JsonIgnoreProperties(ignoreUnknown = true)
public class KokoroSpeechRequest {
    private final String model;
    private final String input;
    private final String voice;
    private final String response_format = "wav";
    private final double speed = 1.0;

    public KokoroSpeechRequest(NarratorModelRecord model,
                               SpeakerVoiceRecord speaker,
                               String input) {
        this.model = model.name();
        this.voice = speaker.id();
        this.input = input;

    }

    public String getModel() {
        return model;
    }

    public String getInput() {
        return input;
    }

    public String getVoice() {
        return voice;
    }

    public String getResponse_format() {
        return response_format;
    }

    public double getSpeed() {
        return speed;
    }
}
