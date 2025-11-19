package project.ai;

import project.GameState;
import project.Move;
import java.util.List;
import java.util.Random;

/**
 * The RandomAi class implements an AI that selects moves randomly.
 * This AI does not use any strategy or evaluation and is mainly
 * used for testing purposes or as a simple opponent.
 */
public class RandomAiInterface implements AiInterface {

    /** The current state of the game, */
    private final GameState gameState;

    /**
     * Constructor that initializes the AI.
     */
    public RandomAiInterface(final GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Selects a random legal move for the AI.
     * @return A random legal move, or null if no move is available.
     */
    public Move getRandomMove() {
        final List<Move> possibleMoves = gameState.getAllLegalMoves();

        if (possibleMoves.isEmpty()) {
            return null;
        }

        return possibleMoves.get(new Random().nextInt(possibleMoves.size()));
    }

    /**
     * Returns the best move for the AI. Since this is a random AI,
     * it simply returns a random move.
     * @return The selected move.
     */
    @Override
    public Move getBestMove() {
        return this.getRandomMove();
    }
}
