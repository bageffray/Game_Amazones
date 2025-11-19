package project;

import org.testng.annotations.Test;
import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.testng.Assert.assertTrue;
import static org.testng.Assert.assertFalse;

public class VerboseLoggingTest {

    @Test
    public void testLogActivated() {
        String testMessage = "Logging is active";
        class TerribleFilter implements Filter {
            boolean seen;
            @Override
            public boolean isLoggable(LogRecord record) {
                if ("Logging is active".equals(record.getMessage())) {
                    seen = true;
                }
                return true;
            }
        }
        Logger logger = ConfigureLogger.getLogger();
        VerboseLogging verbose = new VerboseLogging(logger);
        TerribleFilter tf = new TerribleFilter();
        logger.setFilter(tf);
        try {
            verbose.log(true, testMessage);
            assertTrue(tf.seen);
        } finally {
            logger.setFilter(null);
        }
    }



    @Test
    public void testLogDeactivated() {
        String testMessage = "This should not be logged";
        class TerribleFilter implements Filter {
            boolean seen;
            @Override
            public boolean isLoggable(LogRecord record) {
                if ("This should not be logged".equals(record.getMessage())) {
                    seen = true;
                }
                return true;
            }
        }
        Logger logger = ConfigureLogger.getLogger();
        VerboseLogging verbose = new VerboseLogging(logger);
        TerribleFilter tf = new TerribleFilter();
        logger.setFilter(tf);
        try {
            verbose.log(false, testMessage);
            assertFalse(tf.seen);
        } finally {
            logger.setFilter(null);
        }
    }
}
