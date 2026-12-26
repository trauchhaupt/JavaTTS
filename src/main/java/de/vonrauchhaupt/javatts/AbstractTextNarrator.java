package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.Logger;

import java.util.Objects;

public abstract class AbstractTextNarrator implements ITextNarrator {
    protected NarratorModelRecord model;
    protected SpeakerVoiceRecord voice;

    @Override
    public final NarratorModelRecord getModel() {
        if (this.model == null) {
            NarratorModelRecord narratorModelRecord = getModels().stream().findFirst()
                    .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_MODEL_FOUND, "There are no models available."));
            logger().warn("No model set, using default model " + narratorModelRecord);
            setModel(narratorModelRecord);
        }

        return this.model;
    }

    @Override
    public void setModel(@NotNull NarratorModelRecord model) {
        Objects.requireNonNull(model);
        if (this.model != null && this.model.equals(model))
            return;
        logger().info("Setting model " + model);
        this.model = model;
    }

    public void assertOnline() {
        if (!checkIfPresent())
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED, "Narrator '" + this.getClass().getName() + "' is not online");
    }

    @NotNull
    public final SpeakerVoiceRecord getVoice() {
        if (voice == null) {
            SpeakerVoiceRecord speakerVoiceRecord = getVoices().stream()
                    .findFirst()
                    .orElseThrow(() -> new NarratorException(NarratorErrorTypeEnum.NO_VOICES_PRESENT, "There are no voices available."));
            logger().warn("No voice set, using default voice: " + speakerVoiceRecord);
            setVoice(speakerVoiceRecord);
            return speakerVoiceRecord;
        }
        return voice;
    }

    @Override
    public final void setVoice(@NotNull SpeakerVoiceRecord voice) {
        Objects.requireNonNull(voice);
        if (this.voice != null && this.voice.equals(voice))
            return;

        logger().info("Setting voice to: " + voice);
        this.voice = voice;
    }

    protected abstract Logger logger();
}
