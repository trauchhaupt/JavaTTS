package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public record NarratorModelRecord(@NotNull String name,
                                  Path path,
                                  List<Locale> languages,
                                  int samplingRate) {

    @Override
    public String toString() {
        return name + (path!= null ? " (" + path + ")" : "") ;
    }
}
