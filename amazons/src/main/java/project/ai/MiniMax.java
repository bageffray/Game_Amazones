package project.ai;

import project.ConfigureLogger;
import project.GameState;
import project.Move;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The MiniMax class implements the MiniMax algorithm with optional
 * optimizations to determine the best possible move for the AI player.
 * This algorithm evaluates possible moves and their consequences, up to a
 * specified depth to make strategic decisions.
 */
public class MiniMax implements AiInterface {

    /** Logger instance for logging game state-related information. */
    private final Logger logger = ConfigureLogger.getLogger();
    /** The current state of the game, */
    private final GameState gameState;
    /** Maximum search depth */
    private final int maxDepth;
    /** Choice of heuristic */
    private final String heuristicName;

    /**
     * Constructor to set the maximum depth for the MiniMax algorithm.
     *
     * @param maxDepth The depth limit for the search.
     */
    public MiniMax(final GameState gameState, final int maxDepth, final String heuristicName) {
        this.maxDepth = maxDepth;
        this.gameState = gameState;
        this.heuristicName = heuristicName;
    }

    /**
     * Finds the best move for the AI using the MiniMax algorithm.
     *
     * @return The best move found.
     */
    @Override
    public Move getBestMove() {
        final List<Move> legalMoves = gameState.getAllLegalMoves();

        if (legalMoves.isEmpty()) {
            return null; // No legal moves available
        }

        Move bestMove = null;
        int bestValue = Integer.MIN_VALUE;

        for (final Move move : legalMoves) {
            try{
                final GameState newState = gameState.clone();
                newState.applyMove(move); // Apply the move
                final int moveValue = minimax(newState, maxDepth - 1, false);

                if (moveValue > bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                }
            } catch (CloneNotSupportedException e) {
                if (logger.isLoggable(Level.SEVERE)) {
                    logger.severe("Error getting move: " + e.getMessage());
                }
            }
        }

        return bestMove;
    }

    /**
     * MiniMax algorithm implementation.
     * @param state            The game state.
     * @param depth            The current depth in the search tree.
     * @param maximizingPlayer True if maximizing AI's score,
     *                         false for minimizing opponent.
     * @return The evaluation score of the best possible move.
     */
    private int minimax(final GameState state, final int depth, final boolean maximizingPlayer) {
        if (depth == 0 || state.isGameOver()) {
            return evaluate();
        }

        final List<Move> legalMoves = state.getAllLegalMoves();
        int bestValue = maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (final Move move : legalMoves) {
            final int moveValue = simulateMove(state, move, depth, !maximizingPlayer);
            bestValue = maximizingPlayer ? Math.max(bestValue, moveValue) : Math.min(bestValue, moveValue);
        }

        return bestValue;
    }

    /**
     * Simulates a move, applies minimax recursively, and returns the evaluated
     * score.
     */
    private int simulateMove(final GameState state, final Move move, final int depth, final boolean maximizingPlayer) {
        try{
            final GameState newState = state.clone();
            newState.applyMove(move);
            return minimax(newState, depth - 1, maximizingPlayer);
        } catch (CloneNotSupportedException e) {
            if (logger.isLoggable(Level.SEVERE)) {
                logger.severe("Error simulating move: " + e.getMessage());
            }
            return Integer.MAX_VALUE;
        }
    }

    /**
     * Evaluates the game state and returns a heuristic score.
     *
     * @return The evaluation score.
     */
    private int evaluate() {
        return Heuristic.evaluate(gameState, heuristicName);
    }
}
