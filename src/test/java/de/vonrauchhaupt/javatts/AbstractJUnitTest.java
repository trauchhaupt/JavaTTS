package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.helper.Log4JHelper;
import org.junit.jupiter.api.BeforeAll;

public class AbstractJUnitTest {
    @BeforeAll
    public static void init() {
        Log4JHelper.initDefault();
    }
}
