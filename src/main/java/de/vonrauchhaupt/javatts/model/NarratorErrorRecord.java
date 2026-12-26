package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public record NarratorErrorRecord(@NotNull NarratorErrorTypeEnum errorType,
                                  @NotNull String errorText,
                                  Exception cause) {

    public NarratorErrorRecord {
        Objects.requireNonNull(errorType);
        Objects.requireNonNull(errorText);
    }

}
