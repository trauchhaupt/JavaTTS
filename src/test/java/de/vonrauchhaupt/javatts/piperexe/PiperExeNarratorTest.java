package de.vonrauchhaupt.javatts.piperexe;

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

public class PiperExeNarratorTest  extends AbstractJUnitTest {
    private static final Logger LOGGER = LogManager.getLogger(PiperExeNarratorTest.class);

    private PiperExeNarrator newPiperNarrator() {
        PiperExeNarrator returnValue = new PiperExeNarrator();
        returnValue.setup(TestProperties.get());
        return returnValue;
    }

    @Test
    public void testModels() {
        PiperExeNarrator piperTextNarrator = newPiperNarrator();
        Set<NarratorModelRecord> models = piperTextNarrator.getModels();
        Assertions.assertFalse(models.isEmpty());
        for (NarratorModelRecord narratorModelRecord : models.stream().sorted(Comparator.comparing(NarratorModelRecord::name)).toList()) {
            LOGGER.info("Testing model " + narratorModelRecord);
            piperTextNarrator.setModel(narratorModelRecord);
            Set<SpeakerVoiceRecord> voices = piperTextNarrator.getVoices();
            LOGGER.info("Voices: " + voices.size());
            Assertions.assertFalse(voices.isEmpty());
        }
    }

    @Test
    public void testModelDe() {
        PiperExeNarrator piperTextNarrator = newPiperNarrator();
        NarratorModelRecord modelByLanguage = piperTextNarrator.findModelByLanguage(Locale.GERMAN);
        Assertions.assertNotNull(modelByLanguage);
        LOGGER.info("Model: " + modelByLanguage);
        piperTextNarrator.setModel(modelByLanguage);
        Set<SpeakerVoiceRecord> voices = piperTextNarrator.getVoices();
        LOGGER.info("Voices: " + voices.size());
        Assertions.assertFalse(voices.isEmpty());
        SpeakerVoiceRecord properVoice = piperTextNarrator.findProperVoice(SpeakerGender.FEMALE, Locale.GERMAN);
        Assertions.assertNotNull(properVoice);
        LOGGER.info("Proper voice: " + properVoice);
        piperTextNarrator.setVoice(properVoice);
        piperTextNarrator.narrateTextDirectly("Dies ist ein Beispieltext. Es hat lange gedauert, aber es ist ein guter Test.");
    }

    @Test
    public void testSetup() {
        PiperExeNarrator piperTextNarrator = newPiperNarrator();
        Set<SpeakerVoiceRecord> voices = piperTextNarrator.getVoices();
        Assertions.assertFalse(voices.isEmpty());
    }


    @Test
    public void testNarration() {
        PiperExeNarrator piperTextNarrator = newPiperNarrator();
        NarratorModelRecord englishModel = piperTextNarrator.findModelByLanguage(Locale.ENGLISH);
        piperTextNarrator.setModel(englishModel);
        SpeakerVoiceRecord properVoice = piperTextNarrator.findProperVoice(SpeakerGender.FEMALE, Locale.ENGLISH);
        Assertions.assertNotNull(properVoice);
        piperTextNarrator.setVoice(properVoice);
        piperTextNarrator.narrateTextDirectly("This is a test. It should be spoken.");
    }

    @Test
    public void testNarrationOnGermanVoices() {
        PiperExeNarrator piperTextNarrator = newPiperNarrator();
        NarratorModelRecord deModel = piperTextNarrator.findModelByLanguage(Locale.GERMAN);
        piperTextNarrator.setModel(deModel);
        Set<SpeakerVoiceRecord> voices = piperTextNarrator.getVoices();
        for (SpeakerVoiceRecord voice : voices) {
            if (!voice.language().equals(Locale.GERMAN))
                continue;
            piperTextNarrator.setVoice(voice);
            piperTextNarrator.narrateTextDirectly("Hallo Welt! Es ist ein Test, der alles überprüft.");
        }
    }
}
