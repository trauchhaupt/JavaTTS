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
        SpeakerVoiceRecord properVoice = instance.getNarrator().findProperVoice(SpeakerGender.FEMALE, Locale.GERMAN);
        instance.getNarrator().setVoice(properVoice);
        Assertions.assertNotNull(instance);
        instance.narrate("Am Wochenende bin ich mit dem Fahrrad durch den Knoblauchsland-Bereich Richtung Nürnberg gefahren. \n" +
                "Auf den Feldwegen war es angenehm ruhig, nur ein paar Spaziergänger und Jogger waren unterwegs. " +
                "In einem kleinen Hofladen habe ich frische Äpfel und Brötchen geholt, bevor es wieder nach Hause ging – " +
                "genau die richtige Pause nach einer langen Woche.");

        NarratorService.awaitIdle();
    }
}
