package de.vonrauchhaupt.javatts.helper;

import de.vonrauchhaupt.javatts.model.NarratorErrorTypeEnum;
import de.vonrauchhaupt.javatts.model.NarratorException;
import jakarta.validation.constraints.NotNull;

import javax.sound.sampled.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

public class WavHelper {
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

            SourceDataLine line = AudioSystem.getSourceDataLine(faster);
            line.open(faster);
            line.start();

            byte[] buffer = new byte[4096];
            int read;
            while ((read = audioStream.read(buffer)) != -1) {
                line.write(buffer, 0, read);
            }
            line.drain();
            line.close();
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.COULD_NOT_PLAY_SOUNDS, "Failed to play audio file " + wavFile, e);
        }
        try {
            Files.delete(wavFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
