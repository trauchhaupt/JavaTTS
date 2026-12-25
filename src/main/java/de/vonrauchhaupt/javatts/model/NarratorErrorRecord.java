package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

public record NarratorErrorRecord(@NotNull NarratorErrorTypeEnum errorType,
                                  @NotNull String errorText,
                                  Exception cause) {

}
