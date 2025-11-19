package project;

import org.testng.annotations.Test;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.testng.Assert.assertTrue;

public class ConfigureLoggerTest {

    @Test
    public void testLoggerConfiguration() {
        Logger logger = ConfigureLogger.getLogger();

        // Vérifier que le logger est bien configuré
        assertTrue(logger.getHandlers().length > 0, "Logger should have at least one handler.");
        assertTrue(!logger.getUseParentHandlers(), "Parent handlers should be disabled.");
        assertTrue(logger.getLevel() == Level.ALL, "Logger should allow all levels.");
    }
}
