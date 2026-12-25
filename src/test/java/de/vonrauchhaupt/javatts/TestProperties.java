package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.phonon.PhononTextNarrator;
import de.vonrauchhaupt.javatts.piperexe.PiperExeNarrator;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class TestProperties extends AbstractJUnitTest {
    private static Properties testProperties;

    @NotNull
    public static Properties get() {
        if (testProperties == null) {
            Path PhononPath = Paths.get("." + File.separatorChar + "ptts");
            Assertions.assertTrue(Files.exists(PhononPath),
                    PhononPath.toAbsolutePath() + " does not exist.");
            Path piperExePath = Paths.get("." + File.separatorChar + "piper_exe");
            Assertions.assertTrue(Files.exists(piperExePath),
                    piperExePath.toAbsolutePath() + " does not exist.");
            testProperties = new Properties();
            testProperties.setProperty(PhononTextNarrator.KEY_Phonon_HOME, PhononPath.toAbsolutePath().toString());
            testProperties.setProperty(PiperExeNarrator.KEY_PIPER_EXE_HOME, piperExePath.toAbsolutePath().toString());
        }
        return testProperties;
    }
}
