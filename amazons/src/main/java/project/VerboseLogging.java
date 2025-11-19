package project;

import java.util.logging.Logger;

/**
 * The {@code Verbose} class provides a simple logging utility
 * that allows conditional logging based on an activation flag.
 */
public class VerboseLogging {

    /** Logger instance used to log messages. */
    private final Logger logger;

    /**
     * Constructs a {@code Verbose} instance with the specified logger.
     *
     * @param logger the {@code Logger} instance used for logging messages.
     */
    public VerboseLogging(final Logger logger) {
        this.logger = logger;
    }

    /**
     * Logs a message if logging is activated.
     *
     * @param activated a boolean flag indicating whether logging is enabled.
     * @param msg       the message to be logged if {@code activated} is
     *                  {@code true}.
     */
    public void log(final boolean activated, final String msg) {
        if (activated) {
            logger.info(msg);
        }
    }
}
