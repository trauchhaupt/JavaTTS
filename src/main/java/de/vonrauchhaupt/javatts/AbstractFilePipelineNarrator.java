package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.helper.ProcessHelper;
import de.vonrauchhaupt.javatts.helper.StreamHelper;
import de.vonrauchhaupt.javatts.helper.WavHelper;
import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractFilePipelineNarrator extends AbstractTextNarrator {
    public static int CURRENT_SENTENCE_ID = 10000;

    protected Path newOutputWavPath(Path directory) {
        Path outputFile = directory.resolve("sentence_" + (CURRENT_SENTENCE_ID++) + ".wav");
        if (Files.exists(outputFile)) {
            try {
                Files.delete(outputFile);
            } catch (IOException e) {
                throw new NarratorException(NarratorErrorTypeEnum.NARRATION_FAILED, "Failed to delete intermediate wav file " + outputFile, e);
            }
        }
        return outputFile;
    }

    protected void leechFileFromProcessBuilder(ProcessBuilder pb,
                                               String inputOverOutputStream,
                                               Path outputFile) {
        String errorOutput = "";
        Process wavFileCreationProcess = null;
        try {
            logger().debug("Executing command " + ProcessHelper.toCommandLine(pb) + " to create .wav file");
            final Process tmpWavFileCreationProcess = pb.start();
            wavFileCreationProcess = tmpWavFileCreationProcess;
            CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(() ->
                    StreamHelper.readAll(tmpWavFileCreationProcess.getErrorStream()));

            if (inputOverOutputStream != null && !inputOverOutputStream.isBlank()) {
                try (OutputStream outputStream = tmpWavFileCreationProcess.getOutputStream()) {
                    outputStream.write(inputOverOutputStream.getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                }
            }

            int exitCode = tmpWavFileCreationProcess.waitFor();
            errorOutput = stderrFuture.join();
            if (exitCode != 0)
                throw new NarratorException(NarratorErrorTypeEnum.NARRATION_FAILED,
                        "Command  " + pb.command() + " failed with error code " + exitCode + " and error output " + errorOutput);
            if (!Files.exists(outputFile)) {
                throw new IOException("Failed to read intermediate wav file " + outputFile);
            }
        } catch (Exception e) {
            if (wavFileCreationProcess != null) {
                try {
                    wavFileCreationProcess.destroy();
                } catch (Exception ignore) {
                }
            }
            try {
                Files.deleteIfExists(outputFile);
            } catch (IOException ignore) {
            }
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            } else {
                throw new NarratorException(NarratorErrorTypeEnum.NARRATION_FAILED,
                        "Command  " + pb.command() + " failed with error " + errorOutput, e);
            }
        }

    }

    @Override
    public void narrate(Object preparedText, float tempo) {
        if (preparedText == null)
            return;
        if (!(preparedText instanceof Path))
            throw new IllegalArgumentException("Prepared text must be a Path, but was " + preparedText + " of type " + preparedText.getClass() + "");
        logger().info("Playing prepared text " + preparedText);
        WavHelper.playWavAndDelete((Path) preparedText, tempo);
    }
}
