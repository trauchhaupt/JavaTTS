package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.model.*;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public interface ITextNarrator {

    boolean checkIfPresent();

    /**
     * Initializes the narrator.
     */
    void setup(@NotNull Properties properties);

    Set<NarratorModelRecord> getModels();

    String getDefaultModelName();

    @NotNull
    default NarratorModelRecord getDefaultModel() {
        Set<NarratorModelRecord> models = getModels();
        if (models.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.");
        return models.stream()
                .filter(x -> x.name().equals(getDefaultModelName()))
                .findFirst()
                .orElse(models.stream().findFirst().orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.")));
    }

    @NotNull
    default Set<NarratorModelRecord> findModelsByLanguage(@NotNull Locale language) {
        Objects.requireNonNull(language);
        Set<NarratorModelRecord> models = getModels();
        if (models.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.");
        Set<NarratorModelRecord> model = models.stream()
                .filter(x -> x.languages().contains(language))
                .collect(Collectors.toSet());
        if (!model.isEmpty())
            return model;
        return Set.of(getDefaultModel());
    }

    @NotNull
    default NarratorModelRecord findModelByLanguage(@NotNull Locale language) {
        Objects.requireNonNull(language);
        return findModelsByLanguage(language)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available."));
    }

    @NotNull
    default NarratorModelRecord findModelByName(@NotNull String name) {
        Objects.requireNonNull(name);
        Set<NarratorModelRecord> models = getModels();
        if (models.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available.");
        NarratorModelRecord model = models.stream()
                .filter(x -> x.name().equals(name))
                .findFirst()
                .orElse(null);
        if (model != null)
            return model;
        return getDefaultModel();
    }

    @NotNull
    NarratorModelRecord getModel();

    ITextNarrator setModel(@NotNull NarratorModelRecord model);

    @NotNull
    Set<SpeakerVoiceRecord> getVoices();

    String getDefaultVoiceName();

    @NotNull
    default SpeakerVoiceRecord getDefaultVoice() {
        Set<SpeakerVoiceRecord> voices = getVoices();
        if (voices.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available.");
        return voices.stream()
                .filter(x -> x.name().equals(getDefaultVoiceName()) || x.id().equals(getDefaultVoiceName()))
                .findFirst()
                .orElse(voices.stream().findFirst().orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available.")));
    }

    @NotNull
    default Set<SpeakerVoiceRecord> findVoices(@NotNull SpeakerGender gender, @NotNull Locale language) {
        Objects.requireNonNull(gender);
        Objects.requireNonNull(language);
        Set<SpeakerVoiceRecord> voices = getVoices();
        if (voices.isEmpty())
            throw new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available.");
        Set<SpeakerVoiceRecord> returnValue = voices.stream().filter(x -> x.gender().equals(gender) &&
                        x.language().equals(language))
                .collect(Collectors.toSet());
        if (!returnValue.isEmpty())
            return returnValue;

        returnValue = voices.stream().filter(x -> x.language().equals(language))
                .collect(Collectors.toSet());
        if (!returnValue.isEmpty())
            return returnValue;

        returnValue = voices.stream().filter(x -> x.gender().equals(gender))
                .collect(Collectors.toSet());
        if (!returnValue.isEmpty())
            return returnValue;

        return Set.of(getDefaultVoice());
    }

    @NotNull
    default SpeakerVoiceRecord findVoice(SpeakerGender gender, Locale language) {
        return findVoices(gender, language).stream().findFirst()
                .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available."));
    }

    @NotNull
    default SpeakerVoiceRecord findVoiceByName(String name) {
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

        return getDefaultVoice();
    }

    @NotNull
    SpeakerVoiceRecord getVoice();

    ITextNarrator setVoice(@NotNull SpeakerVoiceRecord voice);

    Object prepareNarration(String text);

    void narrate(Object preparedText, float tempo);

    default void narrateTextDirectly(String text) {
        narrateTextDirectly(text, 1.0f);
    }

    default void narrateTextDirectly(String text, float tempo) {
        Object preparation = prepareNarration(text);
        narrate(preparation, tempo);
    }
}
