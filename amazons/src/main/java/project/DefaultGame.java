package project;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.internal.collections.Pair;

/**
 * Handles the default (manual) version of the Amazons game
 * where two human players input moves via command line.
 * Supports commands such as saving, undoing, redoing,
 * viewing history, debug display, and quitting.
 */
public final class DefaultGame {

  /** Logger instance for game-related logs. */
  private static final Logger LOGGER = ConfigureLogger.getLogger();

  /** Private constructor to prevent instantiation of this utility class. */
  private DefaultGame() {}

  /**
   * Runs the main game loop for a human vs. human game of Amazons.
   * @param gameState     the current game state
   * @param debugMode     true if debug information should be printed each turn
   * @param verboseMode   true if detailed logs should be printed
   * @param blitzMode     true if time constraints are enabled
   * @param duration      duration in seconds for blitz mode
   */
  public static void game(final GameState gameState, final boolean debugMode,
                          final boolean verboseMode, final Contest contestMode,
                          final boolean blitzMode, final int duration) {
    final Debug debugMenu = new Debug(gameState.getBoard(), LOGGER);
    final VerboseLogging verboseMenu = new VerboseLogging(LOGGER);

    setupGame(gameState, verboseMenu, verboseMode, contestMode, blitzMode,
            duration);

    try (BufferedReader reader =
                 new BufferedReader(new InputStreamReader(System.in))) {
      String input;

      while (true) {
        if (blitzMode) {
          gameState.displayTime();
        }

        if (gameState.isGameOver() || gameState.gameEnded) {
          if (!gameState.gameEnded) {
            verboseMenu.log(verboseMode, "DEBUG: Game is over, player " +
                    gameState.getPlayer() +
                    " can play but not his opponent.");
          }
          if (LOGGER.isLoggable(Level.INFO)) {
            LOGGER.info("Game Over!\nPlayer " + gameState.getPlayer() + " won");
          }
          return;
        }

        if (debugMode) {
          debugMenu.printDebug();
        }

        if (LOGGER.isLoggable(Level.INFO)) {
          LOGGER.info("Enter a command (" + gameState.getPlayer() + "): ");
        }
        input = reader.readLine();
        verboseMenu.log(verboseMode, "DEBUG: User command: " + input);

        if (!handlePlayerCommand(gameState, input, reader, verboseMenu,
                verboseMode, debugMenu, contestMode)) {
          break;
        }

        gameState.printBoard();
        verboseMenu.log(verboseMode, "DEBUG: Board printed");
      }
    } catch (IOException e) {
      if (LOGGER.isLoggable(Level.SEVERE)) {
        LOGGER.severe("An error occurred while reading input: " +
                e.getMessage());
      }
    }
  }

  /**
   * Initializes the game display and start the timer if blitz mode is enabled.
   * @param gameState    the current game state
   * @param verboseMenu  instance for verbose logging
   * @param verboseMode  true if verbose logging is enabled
   * @param blitzMode    true if time constraints should be enforced
   * @param duration     duration of blitz mode in seconds
   */
  private static void setupGame(final GameState gameState,
                                final VerboseLogging verboseMenu,
                                final boolean verboseMode,
                                final Contest contestMode,
                                final boolean blitzMode, final int duration) {
    LOGGER.info("Amazon's game");
    verboseMenu.log(verboseMode, "DEBUG: Game started with verbose mode");
    gameState.printBoard();
    verboseMenu.log(verboseMode, "DEBUG: Board printed");
    if (contestMode != null) {
      if (LOGGER.isLoggable(Level.INFO)) {
        LOGGER.info("Constest Mode Activated ");
      }
    }
    if (blitzMode) {
      if (duration > 0) {
        verboseMenu.log(verboseMode,
                "DEBUG: Blitz mode activated, time left: " + duration +
                        " seconds");
        gameState.startTimer(duration);
      } else {
        LOGGER.info("Blitz mode activated with default time of 30 minutes");
        gameState.startTimer(GlobalData.getDefaultTime());
      }
    }

    LOGGER.info("Enter the command 'help' to display the controls");
  }

  /**
   * Handles user input during the game loop
   * and applies corresponding actions or game commands.
   *
   * @param gameState    the current game state
   * @param input        the user input string
   * @param reader       input reader from System.in
   * @param verboseMenu  instance of the verbose logging utility
   * @param verboseMode  true if verbose logging is enabled
   * @param debugMenu    instance for debug-related printing
   * @return false if the game should end (e.g., after save or quit),
   * true otherwise
   * @throws IOException if user input cannot be read
   */
  private static boolean
  handlePlayerCommand(final GameState gameState, final String input,
                      final BufferedReader reader,
                      final VerboseLogging verboseMenu,
                      final boolean verboseMode, final Debug debugMenu,
                      final Contest contestMode) throws IOException {

    switch (input) {
      case "r" -> {
        gameState.reset();
        gameState.printBoard();
        return true;
      }
      case "save" -> {
        LOGGER.info("Save name: ");
        final String name = reader.readLine();
        saveGame(name, gameState);
        verboseMenu.log(verboseMode, "DEBUG: Game saved at: amazons/src/main/java/com/save/" + name + ".txt");
        return true;
      }
      case "hist" -> {
        gameState.getHist().printHist();
        return true;
      }
      case "undo" -> {
        gameState.undo();
        gameState.printBoard();
        return true;
      }
      case "redo" -> {
        gameState.redo();
        gameState.printBoard();
        return true;
      }
      case "debug" -> {
        debugMenu.printDebug();
        gameState.printBoard();
        return true;
      }
      case "help" -> {
        HelpLogging.printHelp();
        return true;
      }
      case "s" -> {
        if(LOGGER.isLoggable(Level.INFO)){
          LOGGER.info("Player " + gameState.getPlayer() +
                  " forfeited the game.");
        }
        if(LOGGER.isLoggable(Level.INFO)){
          LOGGER.info("Do you want restart the game? (y/n)");
        }
        while (true) {
          final String restart = reader.readLine();
          if ("y".equals(restart)) {
            gameState.reset();
            gameState.printBoard();
            return true;
          } else if ("n".equals(restart)) {
            if(LOGGER.isLoggable(Level.INFO)){
              LOGGER.info("Game Over!");
            }
            return false;
          } else {
            if(LOGGER.isLoggable(Level.INFO)){
              LOGGER.info("Invalid input! Please enter 'y' or 'n'.");
            }
          }
        }
      }
      case "q" -> {
        LOGGER.info("Game Over!");
        return false;
      }
      default -> {
        if (interpretMove(gameState, input)) {
          if(contestMode!=null){
            if(LOGGER.isLoggable(Level.INFO)){
              LOGGER.info("Your Move is : " + input);
            }
            final String fileName = contestMode.getFileName();
            saveGame(fileName,gameState);
            if(LOGGER.isLoggable(Level.INFO)){
              LOGGER.info("Game saved as : " + fileName + ".txt");
            }
          }
          verboseMenu.log(verboseMode, "DEBUG: Move played");
        } else {
          LOGGER.info("Invalid input!");
          verboseMenu.log(verboseMode, "DEBUG: Invalid input: " + input);        }
        return true;
      }
    }
  }

  /**
   * Parses and validates a user-input move string
   * and applies it to the game state if legal.
   *
   * @param gameState the current game state
   * @param cmd       the user command string representing a move
   * @return true if the move was successfully parsed and applied, false otherwise
   */
  private static boolean interpretMove(final GameState gameState, final String cmd) {
    final String regex = "^[a-z](?:10|[0-9])-[a-z](?:10|[0-9]) [a-z](?:10|[0-9])$";
    final Pattern pattern = Pattern.compile(regex);
    final Matcher matcher = pattern.matcher(cmd);

    if (!matcher.matches()) {
      return false;
    }

    try {
      final String sRegex = "([a-z])(10|[0-9])";
      final Pattern sPattern = Pattern.compile(sRegex);
      final Matcher sMatcher = sPattern.matcher(cmd);
      final List<String> coordinates = new ArrayList<>();

      while (sMatcher.find()) {
        coordinates.add(sMatcher.group(1)); // letter
        coordinates.add(sMatcher.group(2)); // number
      }

      final int maxCoordinateSize = 6;
      if (coordinates.size() != maxCoordinateSize) {
        return false;
      }

      final Pair<Character, Integer> from = new Pair<>(coordinates.get(0).charAt(0), Integer.parseInt(coordinates.get(1)));
      final Pair<Character, Integer> to = new Pair<>(coordinates.get(2).charAt(0), Integer.parseInt(coordinates.get(3)));
      final Pair<Character, Integer> arrow = new Pair<>(coordinates.get(4).charAt(0), Integer.parseInt(coordinates.get(5)));

      final Move move = new Move(gameState.getPlayer(), from, to, arrow);
      if (gameState.isMoveLegal(move)) {
        gameState.applyMove(move);
        gameState.getHist().addMove(move);
        return true;
      }

    } catch (IllegalArgumentException e) {
      if (LOGGER.isLoggable(Level.WARNING)) {
        LOGGER.warning("Error interpreting move: " + e.getMessage());
      }
    }

    return false;
  }

  /**
   * Saves the current game state to the specified file.
   *
   * @param name       the name of the save file (without extension)
   * @param gameState  the current game state to be saved
   */
  private static void saveGame(final String name, final GameState gameState) {
    final File saveFile = new File("src/main/java/com/save/" + name + ".txt");
    SaveGame.saveGame(saveFile, gameState,null);
  }
}
