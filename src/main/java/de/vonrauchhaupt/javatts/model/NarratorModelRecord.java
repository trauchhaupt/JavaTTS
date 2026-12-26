package de.vonrauchhaupt.javatts.model;

import jakarta.validation.constraints.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public record NarratorModelRecord(@NotNull String name,
                                  Path path,
                                  List<Locale> languages,
                                  int samplingRate) implements Comparable<NarratorModelRecord> {

    public NarratorModelRecord {
        Objects.requireNonNull(name);
    }

    @Override
    @NotNull
    public String toString() {
        return name + (path != null ? " (" + path + ")" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NarratorModelRecord that = (NarratorModelRecord) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    @Override
    public int compareTo(NarratorModelRecord o) {
        return Objects.compare(name, o.name, String.CASE_INSENSITIVE_ORDER);
    }
}
