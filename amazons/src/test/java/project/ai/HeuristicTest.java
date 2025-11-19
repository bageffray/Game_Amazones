package project.ai;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import project.GameState;
import project.board_management.Board;

import static org.testng.Assert.assertTrue;

/**
 * Unit tests for the Heuristic class.
 */
public class HeuristicTest {

    private GameState gameState;

    @BeforeMethod
    public void setup() {
        // Default board (10x10) with standard initial positions
        Board board = new Board(10);
        gameState = new GameState(board);
    }

    @Test
    public void testEvaluateMobility() {
        int score = Heuristic.evaluate(gameState, "mobility");
        // Since the board is initialized, there should be some legal moves
        assertTrue(score <= 100 && score >= -100, "Mobility score should be in a reasonable range");
    }

    @Test
    public void testEvaluateTerritory() {
        int score = Heuristic.evaluate(gameState, "territory");
        assertTrue(score <= 100 && score >= -100, "Territory score should be in a reasonable range");
    }

    @Test
    public void testEvaluateMixed() {
        int score = Heuristic.evaluate(gameState, "mixed");
        assertTrue(score <= 200 && score >= -200, "Mixed score should be in a reasonable range");
    }

    @Test
    public void testEvaluateWithDefaultHeuristic() {
        int score = Heuristic.evaluate(gameState, "unknown");
        int expected = 2 * Heuristic.evaluate(gameState, "territory") + Heuristic.evaluate(gameState, "mobility");
        assertTrue(score == expected, "Unknown heuristic name should fall back to mixed");
    }
}
