package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.Objects;

public record SpeakerVoiceRecord(@NotNull String name,
                                 @NotNull Locale language,
                                 String id,
                                 SpeakerGender gender,
                                 String description) implements Comparable<SpeakerVoiceRecord> {
    public SpeakerVoiceRecord {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        Objects.requireNonNull(language);
        if (gender == null) {
            gender = GenderGuesser.guess(name);
        }
    }

    @NotNull
    @Override
    public String toString() {
        return "Speaker '" + name + " (" + language + "/" + gender.name() + ")'";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SpeakerVoiceRecord that = (SpeakerVoiceRecord) o;
        return Objects.equals(id == null ? name : id, that.id == null ? that.name : that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id == null ? name : id);
    }

    @Override
    public int compareTo(@NotNull SpeakerVoiceRecord o) {
        if (this.equals(o))
            return 0;
        return Objects.compare(this.name, o.name, String.CASE_INSENSITIVE_ORDER);
    }
}
