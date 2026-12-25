package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.model.*;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.Properties;
import java.util.Set;

public interface ITextNarrator {

    /**
     * Initializes the narrator.
     */
    void setup(@NotNull Properties properties);

    Set<NarratorModelRecord> getModels();

    @NotNull
    default NarratorModelRecord findModelByLanguage(Locale language) {
        Set<NarratorModelRecord> models = getModels();
        if (models.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.");
        NarratorModelRecord model = models.stream()
                .filter(x -> x.languages().contains(language))
                .findFirst()
                .orElse(null);
        if (model != null)
            return model;
        return models.stream()
                .findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available."));
    }

    @NotNull
    default NarratorModelRecord findModelByName(String name) {
        Set<NarratorModelRecord> models = getModels();
        if (models.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.");
        NarratorModelRecord model = models.stream()
                .filter(x -> x.name().equals(name))
                .findFirst()
                .orElse(null);
        if (model != null)
            return model;
        return models.stream()
                .findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available."));
    }

    @NotNull
    NarratorModelRecord getModel();

    void setModel(@NotNull NarratorModelRecord model);

    @NotNull
    Set<SpeakerVoiceRecord> getVoices();

    @NotNull
    default SpeakerVoiceRecord findProperVoice(SpeakerGender gender,
                                               Locale language) {
        Set<SpeakerVoiceRecord> voices = getVoices();
        if (voices.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available.");
        SpeakerVoiceRecord returnValue = voices.stream().filter(x -> x.gender().equals(gender) &&
                        x.language().equals(language))
                .findFirst()
                .orElse(null);
        if (returnValue != null)
            return returnValue;

        returnValue = voices.stream().filter(x -> x.language().equals(language))
                .findFirst()
                .orElse(null);
        if (returnValue != null)
            return returnValue;

        returnValue = voices.stream().filter(x -> x.gender().equals(gender))
                .findFirst()
                .orElse(null);

        if (returnValue != null)
            return returnValue;
        return voices.stream().findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available."));
    }

    @NotNull
    default SpeakerVoiceRecord findProperVoice(String name) {
        Set<SpeakerVoiceRecord> voices = getVoices();
        if (voices.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available.");

        String normalizedName = GenderGuesser.normalize(name);

        SpeakerVoiceRecord returnValue = voices.stream()
                .filter(x -> GenderGuesser.normalize(x.name()).equals(normalizedName))
                .findFirst()
                .orElse(null);
        if (returnValue != null)
            return returnValue;
        return voices.stream().findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available."));
    }

    @NotNull
    SpeakerVoiceRecord getVoice();

    void setVoice(@NotNull SpeakerVoiceRecord voice);


    Object prepareNarration(String text);

    void narrate(Object preparedText, float tempo);

    default void narrateTextDirectly(String text) {
        Object preparation = prepareNarration(text);
        narrate(preparation, 1.0f);
    }
}
