package project;

import org.testng.annotations.Test;
import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.testng.Assert.assertTrue;

public class HelpLoggingTest {

    @Test
    public void testPrintHelp() {
        class LogFilter implements Filter {
            boolean seenMoveHelp = false;
            boolean seenSaveHelp = false;
            boolean seenQuitHelp = false;
            boolean seenRestartHelp = false;
            boolean seenSurrendHelp = false;
            boolean seenUndoHelp = false;
            boolean seenRedoHelp = false;
            boolean seenDebugHelp = false;

            @Override
            public boolean isLoggable(LogRecord record) {
                String msg = record.getMessage();
                if (msg.contains("To do a move")) {
                    seenMoveHelp = true;
                }
                if (msg.contains("save - save the current game")) {
                    seenSaveHelp = true;
                }
                if (msg.contains("q - quit the game")) {
                    seenQuitHelp = true;
                }
                if (msg.contains("r - restart the game")) {
                    seenRestartHelp = true;
                }
                if (msg.contains("s - Surrend the game")) {
                    seenSurrendHelp = true;
                }
                if (msg.contains("undo - Undo the last move")) {
                    seenUndoHelp = true;
                }
                if (msg.contains("redo - Redo the last move")) {
                    seenRedoHelp = true;
                }
                if (msg.contains("debug - Print the debug")) {
                    seenDebugHelp = true;
                }
                return true;
            }
        }

        Logger logger = ConfigureLogger.getLogger();
        LogFilter filter = new LogFilter();
        logger.setFilter(filter);

        try {
            HelpLogging.printHelp();
            assertTrue(filter.seenMoveHelp, "Move help message should be logged.");
            assertTrue(filter.seenSaveHelp, "Save help message should be logged.");
            assertTrue(filter.seenQuitHelp, "Quit help message should be logged.");
            assertTrue(filter.seenRestartHelp, "Restart help message should be logged.");
            assertTrue(filter.seenSurrendHelp, "Surrend help message should be logged.");
            assertTrue(filter.seenUndoHelp, "Undo help message should be logged.");
            assertTrue(filter.seenRedoHelp, "Redo help message should be logged.");
            assertTrue(filter.seenDebugHelp, "Debug help message should be logged.");
        } finally {
            logger.setFilter(null);
        }
    }
}
