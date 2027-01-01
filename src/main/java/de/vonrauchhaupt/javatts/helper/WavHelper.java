package de.vonrauchhaupt.javatts.helper;

import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;
import jakarta.validation.constraints.NotNull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class WavHelper {
    private static final Logger LOGGER = LogManager.getLogger(WavHelper.class);

    public static void playWavAndDelete(@NotNull Path wavFile, float speed) {
        Objects.requireNonNull(wavFile);

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(wavFile.toFile())) {
            AudioFormat base = audioStream.getFormat();
            AudioFormat faster = new AudioFormat(
                    base.getEncoding(),
                    base.getSampleRate() * speed,
                    base.getSampleSizeInBits(),
                    base.getChannels(),
                    base.getFrameSize(),
                    base.getFrameRate() * speed,
                    base.isBigEndian()
            );

            SourceDataLine line = null;
            boolean interrupted = false;
            try {
                line = AudioSystem.getSourceDataLine(faster);
                line.open(faster);
                line.start();

                byte[] buffer = new byte[4096];
                int read;
                while ((read = audioStream.read(buffer)) != -1) {
                    if (!Thread.currentThread().isInterrupted())
                        line.write(buffer, 0, read);
                }
                interrupted = Thread.currentThread().isInterrupted();
                if (!interrupted) {
                    line.drain();
                    LOGGER.info("Finished playing " + wavFile);
                }
            } finally {
                if (line != null && line.isOpen())
                    try {
                        if (interrupted || Thread.currentThread().isInterrupted()) {
                            LOGGER.info("Playing " + wavFile + " was cancelled by interrupting the thread");
                            line.stop();
                            line.flush();
                        }
                    } catch (Exception e) {
                        LOGGER.error("Could not stop/flush line of " + wavFile, e);
                    }
                try {
                    line.close();
                } catch (Exception e) {
                    LOGGER.error("Could not close line of " + wavFile, e);
                }
            }
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.COULD_NOT_PLAY_SOUNDS, "Failed to play audio file " + wavFile, e);
        } finally {
            try {
                Files.delete(wavFile);
            } catch (IOException e) {
                LOGGER.error("Could not delete wav file '" + wavFile + "'", e);
            }
        }
    }
}
