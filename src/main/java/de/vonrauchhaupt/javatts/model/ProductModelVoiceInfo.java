package de.vonrauchhaupt.javatts.model;

import de.vonrauchhaupt.javatts.TtsProductEnum;
import jakarta.validation.constraints.NotNull;

import java.util.*;

@SuppressWarnings("unused")
public class ProductModelVoiceInfo {
    private final EnumMap<TtsProductEnum, ModelVoicesOfProduct> supportedProducts = new EnumMap<>(TtsProductEnum.class);

    public void addSupportedProduct(@NotNull TtsProductEnum product,
                                    @NotNull NarratorModelRecord model,
                                    @NotNull SpeakerVoiceRecord voice) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(model);
        Objects.requireNonNull(voice);
        ModelVoicesOfProduct modelVoiceInfos = supportedProducts.computeIfAbsent(product, ModelVoicesOfProduct::new);
        modelVoiceInfos.addSupportedProduct(model, voice);
    }

    public boolean isProductSupported(@NotNull TtsProductEnum product) {
        Objects.requireNonNull(product);
        return supportedProducts.containsKey(product) &&
                !supportedProducts.get(product).getSupportedModels().isEmpty();
    }

    public List<NarratorModelRecord> modelsOfProduct(@NotNull TtsProductEnum product) {
        Objects.requireNonNull(product);
        ModelVoicesOfProduct modelVoicesOfProduct = supportedProducts.get(product);
        if (modelVoicesOfProduct == null)
            return Collections.emptyList();
        return modelVoicesOfProduct.getSupportedModels();
    }

    public List<SpeakerVoiceRecord> voicesOfProductAndModel(@NotNull TtsProductEnum productEnum,
                                                            @NotNull NarratorModelRecord modelRecord) {
        Objects.requireNonNull(productEnum);
        Objects.requireNonNull(modelRecord);
        ModelVoicesOfProduct modelVoicesOfProduct = supportedProducts.get(productEnum);
        if (modelVoicesOfProduct == null)
            return Collections.emptyList();

        return modelVoicesOfProduct.getSupportedVoicesOfModel(modelRecord);
    }

    public List<ProductModelVoiceRecord> queryAll() {
        List<ProductModelVoiceRecord> returnValue = new ArrayList<>();
        for (Map.Entry<TtsProductEnum, ModelVoicesOfProduct> productInfo : supportedProducts.entrySet()) {
            for (Map.Entry<NarratorModelRecord, Set<SpeakerVoiceRecord>> voicesInfo : productInfo.getValue().supportedVoices.entrySet()) {
                for (SpeakerVoiceRecord speakerVoiceRecord : voicesInfo.getValue()) {
                    returnValue.add(new ProductModelVoiceRecord(productInfo.getKey(),
                            voicesInfo.getKey(),
                            speakerVoiceRecord));
                }
            }
        }
        return returnValue.stream()
                .sorted()
                .toList();
    }
}
