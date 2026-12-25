package de.vonrauchhaupt.javatts.model;

import de.vonrauchhaupt.javatts.AbstractJUnitTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GenderGuesserTest extends AbstractJUnitTest {
    private static final Logger LOGGER = LogManager.getLogger(GenderGuesserTest.class);

    private static final List<String> names = List.of("Aditya"
            , "Aino"
            , "Aldo"
            , "Alfie"
            , "Ammar"
            , "Annemiek"
            , "Arnaud"
            , "Asma"
            , "Augustin"
            , "Azgorath"
            , "Azucena"
            , "Bilal"
            , "Borja"
            , "Bryony"
            , "Captain"
            , "Clarice"
            , "Coralie"
            , "Corrado"
            , "Danae"
            , "Davi"
            , "Delia"
            , "Débora"
            , "Eirik"
            , "Elodie-Rose"
            , "Emmi"
            , "Eva"
            , "Everly"
            , "Fairy"
            , "Fennick"
            , "Flávia"
            , "Francesca"
            , "Fredrik"
            , "Giulia"
            , "Grub"
            , "Guillermo"
            , "Gustav"
            , "Hadley"
            , "Hanne"
            , "Harper"
            , "Haruka"
            , "Haruto"
            , "Henrik"
            , "Hyesun"
            , "Hyunwoo"
            , "Hélène"
            , "Igor"
            , "Iker"
            , "Imogen"
            , "Ingrid"
            , "Isadora"
            , "Izan"
            , "Jimena"
            , "Jinwoo"
            , "Juha"
            , "Jules"
            , "Juniper"
            , "Karolina"
            , "Kauã"
            , "Kenji"
            , "Kjetil"
            , "Kyungmin"
            , "Lalo"
            , "Leon"
            , "Leonel"
            , "Lilou"
            , "Lottie"
            , "Lovisa"
            , "Luca"
            , "Lucien"
            , "Lucía-Sol"
            , "Maarten"
            , "Maja"
            , "Manuela-Lu"
            , "Marcelo"
            , "Marius"
            , "Marlowe"
            , "Marta"
            , "Marte"
            , "Martina"
            , "Master"
            , "Mats"
            , "Matteo"
            , "Mattias"
            , "Maëlys"
            , "Michał"
            , "Mijin"
            , "Mika"
            , "Morten"
            , "Morwenna"
            , "Natalia"
            , "Neha"
            , "Nerea"
            , "Nico"
            , "Ninon"
            , "Noémie"
            , "Nuno"
            , "Old"
            , "Orianne"
            , "Otávio"
            , "Paweł"
            , "Petri"
            , "Preston"
            , "Priya"
            , "Rafaela"
            , "Rahul"
            , "Reuben"
            , "Rina"
            , "Russell"
            , "Rutger"
            , "Saga"
            , "Sami"
            , "Shreya"
            , "Siddharth"
            , "Sir"
            , "Solène"
            , "Sterling"
            , "Suhaib"
            , "Svea"
            , "Takumi"
            , "Tala"
            , "The"
            , "The"
            , "Thijs"
            , "Tilly"
            , "Tiphaine"
            , "Toby"
            , "Vitor"
            , "Vyrmathrax"
            , "Ximena"
            , "Yael"
            , "Yerin"
            , "Yui"
            , "Zainab"
            , "Zoey"
            , "Łukasz"
    );

    @Test
    public void testGuesses() throws IOException, InterruptedException {
        List<String> maleNames = new ArrayList<>();
        List<String> femaleNames = new ArrayList<>();
        List<String> unknownNames = new ArrayList<>();
        for (String name : names) {
            SpeakerGender guess = GenderGuesser.guess(name);
            if (guess == SpeakerGender.MALE) maleNames.add(name);
            else if (guess == SpeakerGender.FEMALE) femaleNames.add(name);
            else {
                System.err.println("Unknown gender for " + GenderGuesser.normalize(name));
                unknownNames.add(name);
            }
        }
        LOGGER.info("public static List<String> MALE_NAMES = List.of (" +
                maleNames.stream().map(x -> "\"" + GenderGuesser.normalize(x) + "\"")
                        .collect(java.util.stream.Collectors.joining(", ")) + ");");
        LOGGER.info("public static List<String> FEMALE_NAMES = List.of (" +
                maleNames.stream().map(x -> "\"" + GenderGuesser.normalize(x) + "\"")
                        .collect(java.util.stream.Collectors.joining(", ")) + ");");

        Assertions.assertFalse(names.isEmpty());
    }
}
