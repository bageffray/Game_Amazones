package project.ai;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import project.GameState;
import project.Move;
import project.board_management.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MiniMaxTest {
    private MiniMax miniMax;
    private GameState gameState;
    private Board board;

    @BeforeMethod
    void setUp() {
        // Initialisation d'un état de jeu factice
        board = new Board(4);
        gameState = new GameState(board);
        miniMax = new MiniMax(gameState, 3,"territory");
    }

    @Test
    void testGetBestMove_WithLegalMoves() {
        List<Move> legalMoves = gameState.getAllLegalMoves();
        if (!legalMoves.isEmpty()) {
            Move bestMove = miniMax.getBestMove();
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
        assertNull(miniMax.getBestMove(), "Best move should be null when no moves are available.");
    }

    @Test
    void testMiniMax_TerminalState() {
        // Simuler un état de jeu terminé
        gameState.setGameOver();
        int score = miniMax.getBestMove() == null ? 0 : 1; // On suppose qu'il retourne null si la partie est terminée
        assertEquals(0, score, "MiniMax should return 0 when game is over.");
    }
}
