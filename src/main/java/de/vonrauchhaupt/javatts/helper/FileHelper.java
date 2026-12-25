package de.vonrauchhaupt.javatts.helper;

import jakarta.validation.constraints.NotNull;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FileHelper {

    @NotNull
    public static List<Path> find(@NotNull Path startPath, @NotNull String extension) {
        Objects.requireNonNull(startPath);
        Objects.requireNonNull(extension);
        List<Path> matches = new ArrayList<>();

        try {
            Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                    if (new MatchExtensionPredicate(extension).test(file)) {
                        matches.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Could not search for all files ending with " + extension + ", starting from " + startPath.toAbsolutePath(), e);
        }
        return matches;
    }
}
