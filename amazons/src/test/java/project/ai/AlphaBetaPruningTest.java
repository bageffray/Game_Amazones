package project.ai;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import project.GameState;
import project.Move;
import project.board_management.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AlphaBetaPruningTest {
    private AlphaBetaPruning alphaBetaPruning;
    private GameState gameState;
    private Board board;

    @BeforeMethod
    void setUp() {
        // Initialisation d'un état de jeu factice
        board = new Board(4);
        gameState = new GameState(board);
        alphaBetaPruning = new AlphaBetaPruning(gameState, 3, "territory");
    }

    @Test
    void testGetBestMove_WithLegalMoves() {
        List<Move> legalMoves = gameState.getAllLegalMoves();
        if (!legalMoves.isEmpty()) {
            Move bestMove = alphaBetaPruning.getBestMove();
            assertNotNull(bestMove, "Best move should not be null when moves are available.");
            assertTrue(legalMoves.contains(bestMove), "Best move should be in the list of legal moves.");
        } else {
            System.out.println("Skipping testGetBestMove_WithLegalMoves as no legal moves exist in initial GameState.");
        }
    }

    @Test
    void testGetBestMove_NoLegalMoves() {
        // Simuler un état où aucun coup n'est possible
        gameState.setGameOver();
        assertNull(alphaBetaPruning.getBestMove(), "Best move should be null when no moves are available.");
    }

    @Test
    void testAlphaBetaPruning_TerminalState() {
        // Simuler un état de jeu terminé
        gameState.setGameOver();
        int score = alphaBetaPruning.getBestMove() == null ? 0 : 1;
        assertEquals(0, score, "AlphaBetaPruning should return 0 when game is over.");
    }

    @Test
    void testAlphaBetaPruning_LimitedDepth() {
        // Test avec une profondeur limitée pour s'assurer que l'algorithme ne dépasse pas la limite
        AlphaBetaPruning shallowSearch = new AlphaBetaPruning(gameState, 1,"territory");
        Move bestMove = shallowSearch.getBestMove();
        assertNotNull(bestMove, "Best move should not be null even with depth 1.");
    }

    @Test
    void testAlphaBetaPruning_DifferentMaxDepths() {
        // Vérifie que l'algorithme fonctionne avec différentes profondeurs
        for (int depth = 1; depth <= 5; depth++) {
            AlphaBetaPruning ai = new AlphaBetaPruning(gameState, depth,"territory");
            assertDoesNotThrow(() -> ai.getBestMove(), "AlphaBetaPruning should not throw an exception at depth " + depth);
        }
    }
}
