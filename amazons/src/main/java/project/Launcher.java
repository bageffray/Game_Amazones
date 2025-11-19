package project;

import java.io.File;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import project.ai.AiGame;
import project.board_management.Board;
import project.gui.StartMenu;

/**
 * The Launcher class is responsible for initializing the application, parsing command-line
 * arguments, and launching the appropriate game mode.
 */
public final class Launcher {

  /** Logger for logging messages */
  private static final Logger LOGGER = ConfigureLogger.getLogger();

  /** Game state instance */
  private static GameState gameState;

  /** Board settings */
  private static int boardSize = 10;

  /** GUI flag */
  private static Boolean guiMode = false;
  /** Debug flag */
  private static Boolean debugMode = false;
  /** Verbosity flag */
  private static Boolean verboseMode = false;
  /** Blitz flag */
  private static Boolean blitzmode = false;
  /** Contest flag */
  private static Contest contestMode = null;
  /** Time duration */
  private static int duration = 0;
  /** AI flag */
  private static Boolean aiMode = false;
  /** AI color flag */
  private static char aiColor = GlobalData.getWhite();
  /** AI mode name flag */
  private static String aiModeName = "random";
  /** AI shallow flag */
  private static Boolean aiShallow = false;
  /** AI depth flag */
  private static int aiDepth = 2;
  /** AI heuristic flag */
  private static String aiHeuristic;
  /** AI time flag */
  private static double aiTime = 5;

  /**
   * Private constructor to prevent instantiation.
   */
  private Launcher() {}

  /**
   * Parses command-line arguments and sets the corresponding flags or values.
   *
   * @param args Command-line arguments.
   */
  public static void flagList(final String... args) {
    for (int i = 0; i < args.length; i++) {
      final String arg = args[i];

      switch (arg) {
        case "-g" -> guiMode = true;
        case "-h" -> {
          HelpLogging.printHelp();
          System.exit(0);
        }
        case "-V", "--version" -> LOGGER.info("Version: 1.0.0");
        case "-v", "--verbose" -> verboseMode = true;
        case "-d", "--debug" -> debugMode = true;
        case "-b", "--blitz" -> blitzmode = true;
        case "-t", "--time" -> duration = Integer.parseInt(getNextArg(i++, args));
        case "-c", "--contest" -> loadGame(getNextArg(i++, args));
        case "-n", "--size" -> setBoardSize(getNextArg(i++, args));
        case "-a", "--ai" -> setAiMode(getNextArg(i++, args));
        case "--ai-mode" -> aiModeName = getNextArg(i++, args);
        case "--ai-shallow" -> aiShallow = true;
        case "--ai-depth" -> setAiDepth(getNextArg(i++, args));
        case "--ai-heuristic" -> aiHeuristic = getNextArg(i++, args);
        case "--ai-time" -> setAiTime(getNextArg(i++, args));
        default -> LOGGER.info("Unknown argument: " + arg);
      }
    }
  }

  /**
   * Retrieves the next argument from the command-line input.
   *
   * @param index Current argument index.
   * @param args Command-line arguments.
   * @return The next argument as a string, or null if unavailable.
   */
  private static String getNextArg(final int index, final String... args) {
    final int nextIndex = index + 1;
    if (nextIndex < args.length && !args[nextIndex].startsWith("-")) {
      return args[nextIndex];
    }
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info("Error: Missing value after " + args[index]);
    }
    return null;
  }

  /**
   * Loads a game state from a specified file.
   *
   * @param fileName Name of the file to load.
   */
  private static void loadGame(final String fileName) {
    if (fileName == null) {
      return;
    }
    final File saveFile = new File("amazons/src/main/java/com/save/" + fileName + ".txt");
    final GameState loadedGame = SaveGame.loadGame(saveFile).first();
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info((loadedGame != null) ? "Game successfully loaded!" : "Error loading the game.");
    }
    if (loadedGame != null) {
      gameState = loadedGame;
      contestMode = new Contest(gameState, fileName);
    }
  }

  /**
   * Sets the board size based on user input.
   *
   * @param sizeArg The board size as a string.
   */
  private static void setBoardSize(final String sizeArg) {
    if (sizeArg == null) {
      return;
    }
    try {
      final int size = Integer.parseInt(sizeArg);
      if (size < 4 || size > 11) {
        LOGGER.info("Error: Size should be between 4 and 11. Defaulting to 10.");
      } else {
        boardSize = size;
        if (LOGGER.isLoggable(Level.INFO)) {
          LOGGER.info("Board size set to: " + size);
        }
      }
    } catch (NumberFormatException e) {
      LOGGER.info("Error: Size must be a number.");
    }
  }

  /**
   * Enables AI mode and sets the AI's color.
   *
   * @param aiArg The AI color as a string ('W', 'B', or 'A').
   */
  private static void setAiMode(final String aiArg) {
    aiMode = true;
    if (aiArg == null) {
      return;
    }
    final char color = Character.toUpperCase(aiArg.charAt(0));
    if (color == GlobalData.getWhite() || color == GlobalData.getBlack()
            || color == GlobalData.getAuto()) {
      aiColor = color;
    } else {
      LOGGER.info("Error: Invalid AI color. Defaulting to 'W'.");
    }
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info("AI Mode activated with color: " + aiColor);
    }
  }

  /**
   * Sets the AI search depth.
   *
   * @param depthArg The depth as a string.
   */
  private static void setAiDepth(final String depthArg) {
    if (depthArg == null) {
      return;
    }
    try {
      aiDepth = Integer.parseInt(depthArg);
      if (LOGGER.isLoggable(Level.INFO)) {
        LOGGER.info("AI Depth set to: " + aiDepth);
      }
    } catch (NumberFormatException e) {
      LOGGER.info("Error: AI depth must be a number.");
    }
  }

  /**
   * Sets the AI time limit.
   *
   * @param timeArg The time limit as a string.
   */
  private static void setAiTime(final String timeArg) {
    if (timeArg == null) {
      return;
    }
    try {
      aiTime = Double.parseDouble(timeArg);
      if (LOGGER.isLoggable(Level.INFO)) {
        LOGGER.info("AI Time limit set to: " + aiTime + " seconds.");
      }
    } catch (NumberFormatException e) {
      LOGGER.info("Error: AI time must be a number.");
    }
  }

  /**
   * The main entry point of the application. It processes command-line arguments and starts the
   * game.
   *
   * @param args Command-line arguments.
   */
  public static void main(final String[] args) {
    final Config config = new Config("config.ini");
    config.loadConfigFile();
    boardSize = Integer.parseInt(config.get("board_size", "10"));
    debugMode = Boolean.parseBoolean(config.get("debug_mode", "false"));
    verboseMode = Boolean.parseBoolean(config.get("verbose_mode", "false"));
    aiMode = Boolean.parseBoolean(config.get("ai_mode", "false"));
    aiColor = config.get("ai_color", "W").charAt(0);
    aiModeName = config.get("ai_mode_name", "random");
    aiShallow = Boolean.parseBoolean(config.get("ai_shallow", "false"));
    aiDepth = Integer.parseInt(config.get("ai_depth", "2"));
    aiHeuristic = config.get("ai_heuristic", "default");
    aiTime = Double.parseDouble(config.get("ai_time", "5"));
    flagList(args);
    if (gameState == null) {
      gameState = new GameState(new Board(boardSize));
    }
    // Used to test Launcher class
    if (Arrays.asList(args).contains("-test")) {
      return;
    }
    if (guiMode) {
      StartMenu.main();
    } else if (aiMode) {
      AiGame.game(gameState, debugMode, verboseMode, aiColor, aiModeName, aiDepth, aiHeuristic,
              aiTime, aiShallow, contestMode, blitzmode, duration);
    } else {
      DefaultGame.game(gameState, debugMode, verboseMode, contestMode, blitzmode, duration);
    }
  }
}
