package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.helper.Log4JHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Execution(ExecutionMode.SAME_THREAD)
public class AbstractJUnitTest {
    @BeforeAll
    public static void init() {
        Log4JHelper.initDefault();
    }
}
