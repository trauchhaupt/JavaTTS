package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.Objects;

public record SpeakerVoiceRecord(@NotNull String name,
                                 @NotNull Locale language,
                                 String id,
                                 SpeakerGender gender,
                                 String description) {
    public SpeakerVoiceRecord {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        Objects.requireNonNull(language);
        if (gender == null) {
            gender = GenderGuesser.guess(name);
        }
    }

    @Override
    public String toString() {
        return "Speaker '" + name + " (" + language + "/" + gender.name() + ")'";
    }
}
