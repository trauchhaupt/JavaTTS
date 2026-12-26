package de.vonrauchhaupt.javatts.model;

import de.vonrauchhaupt.javatts.TtsProductEnum;
import jakarta.validation.constraints.NotNull;

import java.util.*;

@SuppressWarnings("unused")
public class ModelVoicesOfProduct {
    private final TtsProductEnum product;
    protected Map<NarratorModelRecord, Set<SpeakerVoiceRecord>> supportedVoices = new HashMap<>();

    public ModelVoicesOfProduct(@NotNull TtsProductEnum product) {
        Objects.requireNonNull(product);
        this.product = product;
    }

    public void addSupportedProduct(@NotNull NarratorModelRecord model, @NotNull SpeakerVoiceRecord voice) {
        Objects.requireNonNull(model);
        Objects.requireNonNull(voice);
        supportedVoices.computeIfAbsent(model, m -> new HashSet<>()).add(voice);
    }

    @NotNull
    public TtsProductEnum getProduct() {
        return product;
    }

    @NotNull

    public List<NarratorModelRecord> getSupportedModels() {
        return supportedVoices.entrySet()
                .stream()
                .filter(x -> !x.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    @NotNull
    public List<SpeakerVoiceRecord> getSupportedVoicesOfModel(NarratorModelRecord model) {
        Set<SpeakerVoiceRecord> speakerVoiceRecords = supportedVoices.get(model);
        if (speakerVoiceRecords == null || speakerVoiceRecords.isEmpty())
            return Collections.emptyList();
        return speakerVoiceRecords.stream()
                .sorted()
                .toList();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ModelVoicesOfProduct that = (ModelVoicesOfProduct) o;
        return product == that.product;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(product);
    }
}
