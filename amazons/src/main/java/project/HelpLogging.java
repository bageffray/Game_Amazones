package project;

import java.util.logging.Logger;

/**
 * The Help class provides information about game commands via the logger.
 * It cannot be instantiated because its constructor is private.
 */
public final class HelpLogging {

  /** Logger used to display help messages in the console */
  private static final Logger LOGGER = ConfigureLogger.getLogger();

  /**
   * Private constructor to prevent instantiation of this utility class.
   */
  private HelpLogging() {
  }

  /**
   * Displays game instructions and available commands in the logger.
   * This method is static because it does not require a specific object state.
   */
  public static void printHelp() {
    LOGGER.info(
        "To do a move, you need to choose your amazon (W for white player and B for black player), and input a move ex. a1-a2 a3.");
    LOGGER.info("move format : [from]-[to] [arrowPosition]");
    LOGGER.info(
        "save - save the current game into a file located in the save folder");
    LOGGER.info("q - quit the game");
    LOGGER.info("r - restart the game");
    LOGGER.info("s - Surrend the game");
    LOGGER.info("undo - Undo the last move");
    LOGGER.info("redo - Redo the last move");
    LOGGER.info("debug - Print the debug");
  }
}
