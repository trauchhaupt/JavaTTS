package de.vonrauchhaupt.javatts.model;

import de.vonrauchhaupt.javatts.TtsProductEnum;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public record ProductModelVoiceRecord(@NotNull TtsProductEnum productEnum,
                                      @NotNull NarratorModelRecord model,
                                      @NotNull SpeakerVoiceRecord voice) {

    public ProductModelVoiceRecord {
        Objects.requireNonNull(productEnum);
        Objects.requireNonNull(model);
        Objects.requireNonNull(voice);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProductModelVoiceRecord that = (ProductModelVoiceRecord) o;
        return Objects.equals(voice, that.voice) && Objects.equals(model, that.model) && productEnum == that.productEnum;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productEnum, model, voice);
    }
}
