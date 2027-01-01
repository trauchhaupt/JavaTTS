package de.vonrauchhaupt.javatts.phonon;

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
import java.util.Locale;
import java.util.Set;

public class PhononTextNarratorTest extends AbstractJUnitTest {

    private static final Logger LOGGER = LogManager.getLogger(PhononTextNarratorTest.class);

    private PhononTextNarrator newPhononNarrator() {
        PhononTextNarrator returnValue = new PhononTextNarrator();
        returnValue.setup(TestProperties.get());
        return returnValue;
    }

    @Test
    public void testModels() {
        PhononTextNarrator phononTextNarrator = newPhononNarrator();
        Set<NarratorModelRecord> models = phononTextNarrator.getModels();
        Assertions.assertFalse(models.isEmpty());
        for (NarratorModelRecord narratorModelRecord : models.stream().sorted(Comparator.comparing(NarratorModelRecord::name)).toList()) {
            LOGGER.info("Testing model {}", narratorModelRecord);
            phononTextNarrator.setModel(narratorModelRecord);
            Set<SpeakerVoiceRecord> voices = phononTextNarrator.getVoices();
            LOGGER.info("Voices: {}", voices.size());
            Assertions.assertFalse(voices.isEmpty());
        }
    }

    @Test
    public void testModelDe() {
        PhononTextNarrator phononTextNarrator = newPhononNarrator();
        NarratorModelRecord modelByLanguage = phononTextNarrator.findModelByLanguage(Locale.GERMAN);
        Assertions.assertNotNull(modelByLanguage);
        LOGGER.info("Model: {}", modelByLanguage);
        phononTextNarrator.setModel(modelByLanguage);
        Set<SpeakerVoiceRecord> voices = phononTextNarrator.getVoices();
        LOGGER.info("Voices: {}", voices.size());
        Assertions.assertFalse(voices.isEmpty());
        SpeakerVoiceRecord properVoice = phononTextNarrator.findVoice(SpeakerGender.FEMALE, Locale.GERMAN);
        Assertions.assertNotNull(properVoice);
        LOGGER.info("Proper voice: {}", properVoice);
        phononTextNarrator.setVoice(properVoice);
        phononTextNarrator.narrateTextDirectly("\"Dies ist ein Beispieltext.\n\n Es hat lange gedauert, aber es ist ein guter Test.");
    }

    @Test
    public void testSetup() {
        PhononTextNarrator phononTextNarrator = newPhononNarrator();
        Set<SpeakerVoiceRecord> voices = phononTextNarrator.getVoices();
        Assertions.assertFalse(voices.isEmpty());
    }


    @Test
    public void testNarration() {
        PhononTextNarrator phononTextNarrator = newPhononNarrator();
        SpeakerVoiceRecord properVoice = phononTextNarrator.findVoice(SpeakerGender.FEMALE, phononTextNarrator.getModel().languages().getFirst());
        Assertions.assertNotNull(properVoice);
        phononTextNarrator.setVoice(properVoice);
        phononTextNarrator.narrateTextDirectly("This is a test. It should be spoken.");
    }

    @Test
    public void testNarrationOnGermanVoices() {
        PhononTextNarrator phononTextNarrator = newPhononNarrator();
        NarratorModelRecord deModel = phononTextNarrator.findModelByLanguage(Locale.GERMAN);
        phononTextNarrator.setModel(deModel);
        Set<SpeakerVoiceRecord> voices = phononTextNarrator.getVoices();
        for (SpeakerVoiceRecord voice : voices) {
            if (!voice.language().equals(Locale.GERMAN))
                continue;
            phononTextNarrator.setVoice(voice);
            phononTextNarrator.narrateTextDirectly("Hallo Welt! Es ist ein Test, der alles überprüft.");
        }
    }
}
