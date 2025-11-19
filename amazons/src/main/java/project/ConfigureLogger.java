package project;

import java.io.OutputStream;
import java.util.logging.*;

/**
 * This class configures a logger to replace System.out.println() calls
 * in other classes. The logger outputs clean messages without timestamps
 * or extra metadata.
 */
public final class ConfigureLogger {
    /** Logger instance for the application */
    private static final Logger LOGGER = Logger.getLogger("project");

    private ConfigureLogger() {
    }

    static {
        configure();
    }

    /**
     * Configures the logger to remove default formatting and display only messages.
     * - Disables parent handlers to prevent duplicate logging.
     * - Adds a custom ConsoleHandler with a SimpleFormatter that only prints
     * messages.
     */
    private static void configure() {
        LOGGER.setUseParentHandlers(false); // Prevents duplicate logs from default handlers
        // Create a console handler to log messages to the console
        final CustomConsoleHandler consoleHandler = new CustomConsoleHandler();
        consoleHandler.init(System.out);
        consoleHandler.setLevel(Level.ALL); // Allows all levels of logging (INFO, WARNING, etc.)

        // Custom formatter to display only the log message without timestamp or
        // metadata
        consoleHandler.setFormatter(new SimpleFormatter() {
            @Override
            public String format(final LogRecord record) {
                return record.getMessage() + "\n"; // Outputs only the message
            }
        });

        LOGGER.addHandler(consoleHandler); // Attach the custom console handler to the logger
        LOGGER.setLevel(Level.ALL); // Set logging level to allow all messages
    }

    /**
     * Provides access to the configured logger.
     * 
     * @return The application-wide logger instance.
     */
    public static Logger getLogger() {
        return LOGGER;
    }

    /**
     * Custom ConsoleHandler that outputs logs to 'System.out' instead of
     * 'System.err'.
     */
    public static class CustomConsoleHandler extends ConsoleHandler {
        /** init CustomConsoleHandler with 'System.out' stream */
        public void init(final OutputStream stream) {
            setOutputStream(stream);
        }
    }
}
