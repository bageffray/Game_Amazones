package project;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import project.board_management.Board;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.testng.Assert.assertTrue;

public class DefaultGameTest {

    private GameState gameState;
    private Logger logger;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

    @BeforeMethod
    void setUp() {
        // Create a fresh GameState before each test
        Board board = new Board(4);
        gameState = new GameState(board);
        logger = ConfigureLogger.getLogger();
    }

    /**
     * Simulates game input using a provided string and runs DefaultGame.game
     */
    private void simulateGameInput(String input, boolean debug, boolean verbose, boolean blitz, int duration) {
        InputStream testInput = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        System.setIn(testInput);
        DefaultGame.game(gameState, debug, verbose, null, blitz, duration);
    }

    @Test
    void testQuitImmediately() {
        simulateGameInput("q\n", false, false, false, 0);
        assertFalse(gameState.gameEnded); // The game just exits
    }

    @Test
    void testInvalidMoveInput() {
        simulateGameInput("z9-x9 z9\nq\n", false, false, false, 0);
        // No exception should occur, and board should stay unchanged
        assertFalse(gameState.getHist().size() > 0); // Invalid move doesn't add to history
    }

    @Test
    void testValidMove() {
        // Assume that the initial position has a legal move from d1-d3 c3 (adjust if
        // not legal)
        simulateGameInput("d0-d2 c3\nq\n", false, false, false, 0);
        assertTrue(gameState.getHist().size() != 0); // Valid move adds to history
    }

    @Test
    void testUndoAndRedo() {
        simulateGameInput("d0-d2 c3\nundo\nredo\nq\n", false, false, false, 0);
        // Should end up with the move restored
        assertEquals(1, gameState.getHist().size());
    }

    @Test
    void testRestart() {
        simulateGameInput("d0-d2 c3\nr\nq\n", false, false, false, 0);
        assertEquals(0, gameState.getHist().size());
    }

    @Test
    void testHistoryPrintCommand() {
        setupLogger();
        simulateGameInput("d0-d2 c3\nhist\nq\n", false, false, false, 0);
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("1. W d0-d2 c3"));
        assertTrue(gameState.getHist().size() > 0);
    }

    @Test
    void testHelpCommand() {
        setupLogger();
        simulateGameInput("help\nq\n", false, false, false, 0);
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("To do a move"));
        assertFalse(gameState.gameEnded);
    }

    @Test
    void testDebugCommand() {
        setupLogger();
        simulateGameInput("debug\nq\n", true, false, false, 0);
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Bitboard of the arrow"));
        assertFalse(gameState.gameEnded);
    }

    @Test
    void testSaveCommand() {
        setupLogger();
        simulateGameInput("save\ntestSaveFile\nq\n", false, false, false, 0);
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Save name:"));
        assertFalse(gameState.gameEnded);
    }

    @Test
    void testBlitzTimerDefaultTime() {
        simulateGameInput("q\n", false, false, true, 0);
        assertFalse(gameState.gameEnded);
    }

    @Test
    void testBlitzTimerCustomTime() {
        simulateGameInput("q\n", false, false, true, 15);
        assertFalse(gameState.gameEnded);
    }

    @Test
    void testSurrenderAndRestart() {
        setupLogger();

        simulateGameInput("s\ny\nq\n", false, false, false, 0);
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Player W forfeited the game."));
        assertTrue(output.contains("Do you want restart the game? (y/n)"));
        assertFalse(gameState.gameEnded);

        outputStreamCaptor.reset();
        setUp();

        simulateGameInput("s\nn\n", false, false, false, 0);
        output = outputStreamCaptor.toString();
        assertTrue(output.contains("Player W forfeited the game."));
        assertTrue(output.contains("Do you want restart the game? (y/n)"));
        assertTrue(output.contains("Game Over!"));

        outputStreamCaptor.reset();
        setUp();

        simulateGameInput("s\ninvalid\nn\n", false, false, false, 0);
        output = outputStreamCaptor.toString();
        assertTrue(output.contains("Player W forfeited the game."));
        assertTrue(output.contains("Do you want restart the game? (y/n)"));
        assertTrue(output.contains("Invalid input! Please enter 'y' or 'n'."));
        assertTrue(output.contains("Game Over!"));
    }

    private void setupLogger() {
        System.setOut(new PrintStream(outputStreamCaptor));
        Logger logger = ConfigureLogger.getLogger();
        logger.setUseParentHandlers(false);

        Handler testHandler = new ConfigureLogger.CustomConsoleHandler();
        testHandler.setFormatter(new SimpleFormatter() {
            @Override
            public String format(LogRecord record) {
                return record.getMessage() + "\n";
            }
        });
        ((ConfigureLogger.CustomConsoleHandler) testHandler).init(outputStreamCaptor);
        logger.addHandler(testHandler);
        logger.setLevel(Level.ALL);
    }
}
