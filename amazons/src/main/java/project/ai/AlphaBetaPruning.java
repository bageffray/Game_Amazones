package project.ai;

import project.ConfigureLogger;
import project.GameState;
import project.Move;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The AlphaBetaPruning class implements the MiniMax algorithm
 * with Alpha-Beta pruning to determine the best possible move for the AI player.
 * This algorithm optimizes the Minimax search by eliminating unnecessary branches.
 */
public class AlphaBetaPruning implements AiInterface {

    /** Logger instance for logging game state-related information. */
    private final Logger logger = ConfigureLogger.getLogger();
    /** The current state of the game. */
    private final GameState gameState;
    /** Maximum search depth. */
    private final int maxDepth;
    /** Choice of heuristic */
    private final String heuristicName;

    /**
     * Constructor to set the maximum depth for the Alpha-Beta pruning algorithm.
     * @param gameState The current state of the game.
     * @param maxDepth The depth limit for the search.
     */
    public AlphaBetaPruning(final GameState gameState, final int maxDepth, final String heuristicName) {
        this.gameState = gameState;
        this.maxDepth = maxDepth;
        this.heuristicName = heuristicName;
    }

    /**
     * Finds the best move for the AI using Alpha-Beta Pruning.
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
        int alpha = Integer.MIN_VALUE;
        final int beta = Integer.MAX_VALUE;

        for (final Move move : legalMoves) {
            try {
                final GameState newState = gameState.clone();
                newState.applyMove(move); // Apply the move
                final int moveValue = alphaBeta(newState, maxDepth - 1, alpha, beta, false);

                if (moveValue > bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                }

                // Mise à jour de alpha
                alpha = Math.max(alpha, moveValue);

            } catch (CloneNotSupportedException e) {
                if (logger.isLoggable(Level.SEVERE)) {
                    logger.severe("Error getting move: " + e.getMessage());
                }
            }
        }

        return bestMove;
    }

    /**
     * Alpha-Beta pruning algorithm implementation.
     * @param state The game state.
     * @param depth The current depth in the search tree.
     * @param alpha The best already explored option.
     * @param beta The best already explored option.
     * @param maximizingPlayer True if maximizing AI's score,
     *                        false for minimizing opponent.
     * @return The evaluation score of the best possible move.
     */
    private int alphaBeta(final GameState state, final int depth, int alpha, int beta, final boolean maximizingPlayer) {
        if (depth == 0 || state.isGameOver()) {
            return evaluate();
        }

        final List<Move> legalMoves = state.getAllLegalMoves();
        int bestValue = maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (final Move move : legalMoves) {
            final int moveValue = simulateMove(state, move, depth, alpha, beta, !maximizingPlayer);
            if (maximizingPlayer) {
                bestValue = Math.max(bestValue, moveValue);
                alpha = Math.max(alpha, bestValue);
            } else {
                bestValue = Math.min(bestValue, moveValue);
                beta = Math.min(beta, bestValue);
            }

            // Coupure Alpha-Beta
            if (beta <= alpha) {
                break;
            }
        }

        return bestValue;
    }

    /**
     * Simulates a move, applies Alpha-Beta pruning recursively,
     * and returns the evaluated score.
     */
    private int simulateMove(final GameState state, final Move move, final int depth, final int alpha, final int beta, final boolean maximizingPlayer) {
        try {
            final GameState newState = state.clone();
            newState.applyMove(move);
            return alphaBeta(newState, depth - 1, alpha, beta, maximizingPlayer);
        } catch (CloneNotSupportedException e) {
            if (logger.isLoggable(Level.SEVERE)) {
                logger.severe("Error simulating move: " + e.getMessage());
            }
            return maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        }
    }

    /**
     * Evaluates the game state and returns a heuristic score.
     * @return The evaluation score.
     */
    private int evaluate() {
        return Heuristic.evaluate(gameState, heuristicName);
    }
}
