package project.ai;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.internal.collections.Pair;

import project.ConfigureLogger;
import project.Contest;
import project.Debug;
import project.GameState;
import project.GlobalData;
import project.HelpLogging;
import project.Move;
import project.SaveGame;

/**
 * Main class to run the game with an AI opponent.
 */
public final class AiGame {

    /** Logger instance for logging game state-related information. */
    private static final Logger LOGGER = ConfigureLogger.getLogger();

    private AiGame() {}

    /**
     * Main method to run the game against the AI.
     */
    public static void game(final GameState gameState, final boolean debugMode,
                            final boolean verboseMode, final char aiColor,
                            final String aiModeName, final int aiDepth,
                            final String aiHeuristic, final double aiTime,
                            final boolean aiShallowm, final Contest contestMode,
                            final boolean blitzMode, final int duration) {

        final Debug debugMenu = new Debug(gameState.getBoard(), LOGGER);
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(System.in))) {
            boolean firstTurn = true;

            LOGGER.info("Amazon's game vs AI");
            if(contestMode!=null){
                if(LOGGER.isLoggable(Level.INFO)){
                    LOGGER.info("Contest mode activated");
                }
            }
            gameState.printBoard();
            LOGGER.info("Enter the command 'help' to display the controls");
            if (blitzMode) {
                if (duration > 0) {
                    if (LOGGER.isLoggable(Level.INFO)) {
                        LOGGER.info("Blitz mode activated with " + duration + " minutes");
                    }
                    gameState.startTimer(duration);
                } else {
                    LOGGER.info("Blitz mode activated with default time of 30 minutes");
                    gameState.startTimer(GlobalData.getDefaultTime());
                }
            }
            while (true) {
                if (blitzMode) {
                    gameState.displayTime();
                }
                if (gameState.isGameOver() || gameState.gameEnded) {
                    if (LOGGER.isLoggable(Level.INFO)) {
                        LOGGER.info("Game Over!\nPlayer " + gameState.getPlayer() +
                                " won.");
                    }
                    return;
                }

                if (debugMode) {
                    debugMenu.printDebug();
                }

                if (aiColor == GlobalData.getAuto()) {
                    if(contestMode!=null){
                        handleAutoAITurnContest(gameState, aiModeName, aiDepth, reader, contestMode,aiHeuristic);
                        if(LOGGER.isLoggable(Level.FINE)){
                            LOGGER.log(Level.FINE, "End of turn check your file");
                        }
                        break;
                    }
                    handleAutoAITurn(gameState, aiModeName, aiDepth, reader, aiHeuristic);
                } else if (firstTurn) {
                    handlePlayerTurn(gameState, aiColor, aiModeName, aiDepth, reader,
                            firstTurn, aiHeuristic);
                    firstTurn = false;
                } else {
                    handlePlayerTurn(gameState, aiColor, aiModeName, aiDepth, reader,
                            firstTurn, aiHeuristic);
                }
            }
        } catch (IOException e) {
            if (LOGGER.isLoggable(Level.SEVERE)) {
                LOGGER.severe("An error occurred while reading input: " +
                        e.getMessage());
            }
        }
    }

    /**
     * Gets the best move for the AI based on the selected mode.
     *
     * @param gameState         The current game state.
     * @param aiModeName The AI mode (random, minimax, etc.).
     * @param aiDepth    The AI depth (used for minimax).
     * @return The AI's chosen move.
     */
    private static Move getAiMove(final GameState gameState,
                                  final String aiModeName, final int aiDepth, final String aiHeuristic) {
        final RandomAiInterface randomAi = new RandomAiInterface(gameState);
        final MiniMax minimaxAi = new MiniMax(gameState, aiDepth, aiHeuristic);
        final AlphaBetaPruning abAi = new AlphaBetaPruning(gameState, aiDepth, aiHeuristic);
        return switch (aiModeName) {
            case "minimax" -> minimaxAi.getBestMove();
            case "ab" -> abAi.getBestMove();
            case "random", "mcts" -> randomAi.getRandomMove();
            default -> throw new IllegalArgumentException("Invalid AI mode: " + aiModeName);
        };
    }

    /**
     * Logs a move in a formatted way.
     *
     * @param move The move to log.
     */
    private static void logMove(final Move move) {
        if (move != null) {
            final Optional<Pair<Character, Integer>> beginOpt = Optional.ofNullable(move.getBegin());
            final Optional<Pair<Character, Integer>> destinationOpt = Optional.ofNullable(move.getDestination());
            final Optional<Pair<Character, Integer>> arrowOpt = Optional.ofNullable(move.getArrow());

            if (beginOpt.isPresent() && destinationOpt.isPresent() && arrowOpt.isPresent()) {
                final Pair<Character, Integer> begin = beginOpt.get();
                final Pair<Character, Integer> destination = destinationOpt.get();
                final Pair<Character, Integer> arrow = arrowOpt.get();

                if (LOGGER.isLoggable(Level.INFO)) {
                    LOGGER.info(String.valueOf(begin.first()) + begin.second() + "-" +
                            destination.first() + destination.second() + " " +
                            arrow.first() + arrow.second());                }
            } else {
                LOGGER.warning("Invalid move: Move components are null.");
            }
        } else {
            LOGGER.warning("Move is null. No move to log.");
        }
    }

    /**
     * Save the current game in .txt file.
     *
     * @param gameState The current game state.
     * @param name The file name.
     */
    private static void saveGame(final String name, final GameState gameState) {
        final File saveFile = new File("amazons/src/main/java/com/save/" + name + ".txt");
        SaveGame.saveGame(saveFile, gameState,null);
    }

    private static void handleAutoAITurn(final GameState gameState, final String aiModeName, final int aiDepth, final BufferedReader reader, final String aiHeuristic) throws IOException {
        LOGGER.info("Press Enter for next turn!");
        final String input = reader.readLine();

        if (GlobalData.getSaveCommand().equals(input)) {
            LOGGER.info("Save name:");
            final String name = new BufferedReader(new InputStreamReader(System.in)).readLine();
            saveGame(name, gameState);
            return;
        }

        if (GlobalData.getHelpCommand().equals(input)) {
            HelpLogging.printHelp();
            return;
        }
        if (GlobalData.getQuitCommand().equals(input)){
            System.exit(0);
        }
        if (LOGGER.isLoggable(Level.INFO)) {
            LOGGER.info("AI turn (" + gameState.getPlayer() + ") player");
        }

        final Move aiMove = getAiMove(gameState, aiModeName, aiDepth, aiHeuristic);
        if (aiMove == null) {
            LOGGER.info("Game Over!");
            return;
        }

        logMove(aiMove);
        gameState.applyMove(aiMove);
        gameState.printBoard();
    }

    private static void handleAutoAITurnContest(final GameState gameState, final String aiModeName, final int aiDepth, final BufferedReader reader,final  Contest contestMode, final String aiHeuristic) throws IOException {
        LOGGER.info("Press Enter for next turn!");
        final String input = reader.readLine();

        if (GlobalData.getHelpCommand().equals(input)) {
            HelpLogging.printHelp();
            return;
        }
        if (GlobalData.getQuitCommand().equals(input)){
            System.exit(0);
        }
        if (LOGGER.isLoggable(Level.INFO)) {
            LOGGER.info("AI turn (" + gameState.getPlayer() + ") player");
        }

        final Move aiMove = getAiMove(gameState, aiModeName, aiDepth, aiHeuristic);
        if (aiMove == null) {
            LOGGER.info("Game Over!");
            return;
        }

        logMove(aiMove);
        gameState.applyMove(aiMove);
        gameState.getHist().addMove(aiMove);
        if(contestMode!=null){

            final String fileName = contestMode.getFileName();
            saveGame(fileName, gameState);
            if(LOGGER.isLoggable(Level.INFO)){
                LOGGER.info("Game saved as file: " + fileName + ".txt");
            }
        }
        gameState.printBoard();

    }


    private static void handlePlayerTurn(final GameState gameState, final char aiColor, final String aiModeName, final int aiDepth, final BufferedReader reader, final boolean firstTurn, final String aiHeuristic) throws IOException {
        if (aiColor == GlobalData.getWhite() && firstTurn) {
            executeAITurn(gameState, aiModeName, aiColor, aiDepth, aiHeuristic);
            return;
        }

        if (LOGGER.isLoggable(Level.INFO)) {
            LOGGER.info("Enter a command (" + gameState.getPlayer() + "):");
        }
        final String input = reader.readLine();
        handlePlayerCommand(gameState, input, aiModeName, aiDepth, aiHeuristic);
    }

    private static void executeAITurn(final GameState gameState, final String aiModeName, final char aiColor, final int aiDepth,  final String aiHeuristic) {
        if (LOGGER.isLoggable(Level.INFO)) {
            LOGGER.info("AI turn (" + aiColor + ")");
        }
        final Move aiMove = getAiMove(gameState, aiModeName, aiDepth, aiHeuristic);
        logMove(aiMove);
        gameState.applyMove(aiMove);
        gameState.printBoard();
    }

    private static void handlePlayerCommand(final GameState gameState, final String input, final String aiModeName, final int aiDepth, final String aiHeuristic) throws IOException {
        if (GlobalData.getSaveCommand().equals(input)) {
            LOGGER.info("Save name:");
            final String name = new BufferedReader(new InputStreamReader(System.in)).readLine();
            saveGame(name, gameState);
            return;
        }

        if (GlobalData.getHelpCommand().equals(input)) {
            HelpLogging.printHelp();
            return;
        }

        if (!GlobalData.getQuitCommand().equals(input)) {
            if (!interpretMove(gameState, input, aiModeName, aiDepth, aiHeuristic)) {
                LOGGER.warning("Invalid input!");
            }
            gameState.printBoard();
        }

        if (GlobalData.getQuitCommand().equals(input)){
            LOGGER.info("Game Over!");
            System.exit(0);
        }
    }

    /**
     * Interprets a move command and executes the move if valid.
     *
     * @param gameState         The current game state.
     * @param cmd        The input command containing the move.
     * @param aiModeName The AI mode (e.g., random, mcts, minimax).
     * @param aiDepth    The AI depth for minimax.
     * @return true if the move was successfully executed, false otherwise.
     */
    private static Boolean interpretMove(final GameState gameState, final String cmd, final String aiModeName, final int aiDepth, final String aiHeuristic) {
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
                coordinates.add(sMatcher.group(1)); // Add the letter
                coordinates.add(sMatcher.group(2)); // Add the number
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
                gameState.printBoard();
                LOGGER.info("AI turn");
                final Move aiMove = getAiMove(gameState, aiModeName, aiDepth, aiHeuristic);
                logMove(aiMove);
                gameState.applyMove(aiMove);
                return true;
            }
            return false;

        } catch (IllegalArgumentException e) {
            if (LOGGER.isLoggable(Level.SEVERE)) {
                LOGGER.severe("Error interpreting move: " + e.getMessage());
            }
            return false;
        }
    }
}