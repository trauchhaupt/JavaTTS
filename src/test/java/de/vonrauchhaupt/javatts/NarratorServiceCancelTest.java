package de.vonrauchhaupt.javatts;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

public class NarratorServiceCancelTest extends AbstractJUnitTest {
    private static final String TEST_TEXT = "This is a test. This is only a test. Believe me, this is a test.\n" +
            "In between the words, there is a pause." +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "In between the words, there is a pause." +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "In between the words, there is a pause." +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "In between the words, there is a pause." +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "This is a test. This is only a test. Believe me, this is a test.\n" +
            "In between the words, there is a pause." +
            "This is a test. This is only a test. Believe me, this is a test.";


    @Test
    void testCancel() {
        AtomicBoolean finished = new AtomicBoolean(false);
        NarratorService.initialize(TestProperties.get());
        TtsProductEnum firstSupportedProduct = NarratorService.getSupportedProducts().stream()
                .findFirst()
                .orElse(null);
        Assertions.assertNotNull(firstSupportedProduct, "there should be at least one supported product");
        NarratorService instance = NarratorService.getInstance(firstSupportedProduct);
        instance.narrate(instance.getNarrator().getDefaultModel(),
                instance.getNarrator().getDefaultVoice(),
                TEST_TEXT,
                () -> setFinished(finished));
        Assertions.assertTrue(NarratorService.isNarrating());
        try {
            Thread.sleep(3400);
        } catch (InterruptedException e) {
            System.err.println("Could not wait a second");
            Thread.currentThread().interrupt();
        }
        Assertions.assertTrue(NarratorService.isNarrating());
        Assertions.assertFalse(finished.get(), "The narration should not be finished");
        NarratorService.cancelAllNarrations();
        Assertions.assertFalse(finished.get(), "The narration should not be finished after cancelAllNarrations()");
        Assertions.assertFalse(NarratorService.isNarrating());

        // check if we can restart the narration
        instance.narrate(instance.getNarrator().getDefaultModel(),
                instance.getNarrator().getDefaultVoice(),
                TEST_TEXT,
                () -> setFinished(finished));
        Assertions.assertTrue(NarratorService.isNarrating());
        try {
            Thread.sleep(3400);
        } catch (InterruptedException e) {
            System.err.println("Could not wait a second");
            Thread.currentThread().interrupt();
        }
        Assertions.assertTrue(NarratorService.isNarrating());
        Assertions.assertFalse(finished.get(), "The narration should not be finished");
        Assertions.assertTrue(NarratorService.isNarrating());
        Assertions.assertFalse(finished.get(), "The narration should not be finished");
        NarratorService.cancelAllNarrations();
        Assertions.assertFalse(finished.get(), "The narration should not be finished after cancelAllNarrations()");
        Assertions.assertFalse(NarratorService.isNarrating());
    }

    private void setFinished(AtomicBoolean finished) {
        finished.set(true);
    }
}
