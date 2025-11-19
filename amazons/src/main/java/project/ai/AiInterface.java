package project.ai;

import project.Move;

/**
 * The {@code Ai} interface represents an artificial intelligence (AI)
 * capable of selecting the best move based on the current game state.
 */
public interface AiInterface {

    /**
     * Computes and returns the best possible move for the current game state.
     *
     * @return the best move determined by the AI based on the given
     *         {@code gameState}.
     */
    Move getBestMove();
}
