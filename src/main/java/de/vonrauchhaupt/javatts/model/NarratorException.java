package de.vonrauchhaupt.javatts.model;

import java.util.Set;

public class NarratorException extends RuntimeException {
    private final Set<NarratorErrorRecord> errors;

    public NarratorException(NarratorErrorTypeEnum type, String errorText, Exception cause) {
        super(errorText, cause);
        this.errors = Set.of(new NarratorErrorRecord(type, errorText, cause));
    }

    public NarratorException(NarratorErrorTypeEnum type, String errorText) {
        this(type, errorText, null);
    }

    public Set<NarratorErrorRecord> getErrors() {
        return errors;
    }
}
