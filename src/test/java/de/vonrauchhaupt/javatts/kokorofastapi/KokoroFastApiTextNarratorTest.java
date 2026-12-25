package de.vonrauchhaupt.javatts.kokorofastapi;

import de.vonrauchhaupt.javatts.AbstractJUnitTest;
import de.vonrauchhaupt.javatts.TestProperties;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerGender;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class KokoroFastApiTextNarratorTest extends AbstractJUnitTest {
    private static final Logger LOGGER = LogManager.getLogger(KokoroFastApiTextNarratorTest.class);

    private KokoroFastApiTextNarrator newKokoroNarrator() {
        KokoroFastApiTextNarrator returnValue = new KokoroFastApiTextNarrator();
        returnValue.setup(TestProperties.get());
        return returnValue;
    }

    @Test
    public void testModels() {
        KokoroFastApiTextNarrator kokoroNarrator = newKokoroNarrator();
        Set<NarratorModelRecord> models = kokoroNarrator.getModels();
        Assertions.assertFalse(models.isEmpty());
        List<NarratorModelRecord> modelsSorted = models.stream()
                .sorted(Comparator.comparing(NarratorModelRecord::name))
                .toList();
        for (NarratorModelRecord narratorModelRecord : modelsSorted) {
            LOGGER.info("Retrieving voices of model  \"" + narratorModelRecord + "\"");
            kokoroNarrator.setModel(narratorModelRecord);
            Set<SpeakerVoiceRecord> voices = kokoroNarrator.getVoices();
            LOGGER.info("Voices: " + voices.stream().map(SpeakerVoiceRecord::id).collect(java.util.stream.Collectors.joining(", ")));
            Assertions.assertFalse(voices.isEmpty());
        }
    }

    @Test
    public void testModelEn() {
        KokoroFastApiTextNarrator kokoroNarrator = newKokoroNarrator();
        NarratorModelRecord modelByLanguage = kokoroNarrator.getDefaultModel();
        Assertions.assertNotNull(modelByLanguage);
        LOGGER.info("Model: " + modelByLanguage);
        kokoroNarrator.setModel(modelByLanguage);
        Set<SpeakerVoiceRecord> voices = kokoroNarrator.findVoices(SpeakerGender.FEMALE, Locale.ENGLISH);
        Assertions.assertFalse(voices.isEmpty());
        List<SpeakerVoiceRecord> voicesSorted = voices.stream()
                .sorted(Comparator.comparing(SpeakerVoiceRecord::name))
                .toList();
        LOGGER.info("Narrate with " + voices.size() + " voices.");
        int i = 1;
        for (SpeakerVoiceRecord voice : voicesSorted) {
            LOGGER.info("Narriting with voice \"" + voice.name() + "\" (" + (i++) + "/" + voicesSorted.size() + ")");
            kokoroNarrator.setVoice(voice);
            kokoroNarrator.narrateTextDirectly("This is a test. It should be spoken.\n" +
                    "It is narrated by Kokoro. Kokoro is a text to speech software. " +
                    "And my name is " + voice.name() + ".");
        }
    }
}
