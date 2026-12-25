package de.vonrauchhaupt.javatts.kokorofastapi;

import de.vonrauchhaupt.javatts.AbstractJUnitTest;
import de.vonrauchhaupt.javatts.TestProperties;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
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
            LOGGER.info("Testing model " + narratorModelRecord);
            kokoroNarrator.setModel(narratorModelRecord);
            Set<SpeakerVoiceRecord> voices = kokoroNarrator.getVoices();
            LOGGER.info("Voices: " + voices.size());
            Assertions.assertFalse(voices.isEmpty());
        }
    }

    @Test
    public void testModelEn() {
        KokoroFastApiTextNarrator kokoroNarrator = newKokoroNarrator();
        NarratorModelRecord modelByLanguage = kokoroNarrator.findModelByName("kokoro");
        Assertions.assertNotNull(modelByLanguage);
        LOGGER.info("Model: " + modelByLanguage);
        kokoroNarrator.setModel(modelByLanguage);
        Set<SpeakerVoiceRecord> voices = kokoroNarrator.getVoices();
        LOGGER.info("Voices: " + voices.size());
        Assertions.assertFalse(voices.isEmpty());
        SpeakerVoiceRecord properVoice = kokoroNarrator.findProperVoice("lily");
        Assertions.assertNotNull(properVoice);
        LOGGER.info("Proper voice: " + properVoice);
        kokoroNarrator.setVoice(properVoice);
        kokoroNarrator.narrateTextDirectly("This is a test. It should be spoken. It is narrated by Kokoro. Kokoro is a text to speech software. And my name is " + properVoice.name() + ".");
    }
}
