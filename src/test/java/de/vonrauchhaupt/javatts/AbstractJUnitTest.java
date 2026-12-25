package de.vonrauchhaupt.javatts;

import de.vonrauchhaupt.javatts.helper.Log4JHelper;
import org.apache.logging.log4j.core.LoggerContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Execution(ExecutionMode.SAME_THREAD)
public class AbstractJUnitTest {
    private static LoggerContext loggerContext;

    @BeforeAll
    public static void init() {
        loggerContext = Log4JHelper.initDefault();
    }

    @SuppressWarnings("CallToPrintStackTrace")
    @AfterAll
    public static void shutdown() {
        try {
            if (loggerContext != null) {
                loggerContext.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
