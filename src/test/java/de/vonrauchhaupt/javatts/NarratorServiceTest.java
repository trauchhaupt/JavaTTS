package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.model.NarratorModelRecord;
import de.vonrauchhaupt.javatts.model.SpeakerGender;
import de.vonrauchhaupt.javatts.model.SpeakerVoiceRecord;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Locale;

public class NarratorServiceTest extends AbstractJUnitTest {

    @Test
    public void testPhonon() {
        NarratorService.initialize(TestProperties.get());
        NarratorService.setTempo(1.1f);
        NarratorService instance = NarratorService.getInstance(TtsProductEnum.PHONON);
        NarratorModelRecord modelByLanguage = instance.getNarrator().findModelByLanguage(Locale.GERMAN);
        instance.getNarrator().setModel(modelByLanguage);
        SpeakerVoiceRecord properVoice = instance.getNarrator().findVoice(SpeakerGender.FEMALE, Locale.GERMAN);
        instance.getNarrator().setVoice(properVoice);
        Assertions.assertNotNull(instance);
        instance.narrate(modelByLanguage, properVoice, "Am Wochenende bin ich mit dem Fahrrad durch den Knoblauchsland-Bereich Richtung Nürnberg gefahren. \n" +
                "Auf den Feldwegen war es angenehm ruhig, nur ein paar Spaziergänger und Jogger waren unterwegs. " +
                "In einem kleinen Hofladen habe ich frische Äpfel und Brötchen geholt, bevor es wieder nach Hause ging – " +
                "genau die richtige Pause nach einer langen Woche.", null);

        NarratorService.awaitIdle();
    }

    @Test
    public void testPiper() {
        NarratorService.initialize(TestProperties.get());
        NarratorService.setTempo(1.1f);
        NarratorService instance = NarratorService.getInstance(TtsProductEnum.PIPER_EXE);
        NarratorModelRecord modelByLanguage = instance.getNarrator().findModelByLanguage(Locale.GERMAN);
        instance.getNarrator().setModel(modelByLanguage);
        SpeakerVoiceRecord properVoice = instance.getNarrator().findVoice(SpeakerGender.FEMALE, Locale.GERMAN);
        instance.getNarrator().setVoice(properVoice);
        Assertions.assertNotNull(instance);
        instance.narrate(modelByLanguage, properVoice, "Am Wochenende bin ich mit dem Fahrrad durch den Knoblauchsland-Bereich Richtung Nürnberg gefahren. \n" +
                "Auf den Feldwegen war es angenehm ruhig, nur ein paar Spaziergänger und Jogger waren unterwegs. " +
                "In einem kleinen Hofladen habe ich frische Äpfel und Brötchen geholt, bevor es wieder nach Hause ging – " +
                "genau die richtige Pause nach einer langen Woche.", null);

        NarratorService.awaitIdle();
    }


    @Test
    public void testKokoro() {
        NarratorService.initialize(TestProperties.get());
        NarratorService.setTempo(1.1f);
        NarratorService instance = NarratorService.getInstance(TtsProductEnum.KOKORO_FAST_API);
        NarratorModelRecord modelByLanguage = instance.getNarrator().getDefaultModel();
        instance.getNarrator().setModel(modelByLanguage);
        SpeakerVoiceRecord properVoice = instance.getNarrator().getDefaultVoice();
        instance.getNarrator().setVoice(properVoice);
        Assertions.assertNotNull(instance);
        instance.narrate(modelByLanguage, properVoice, "Over the weekend, I rode my bike through the Knoblauchsland area toward Nuremberg.\n" +
                "Along the dirt paths it was pleasantly quiet, with only a few walkers and joggers out and about. " +
                "I picked up fresh apples and bread rolls at a small farm shop before heading back home—just the right break after a long week.", null);

        NarratorService.awaitIdle();
    }
}
