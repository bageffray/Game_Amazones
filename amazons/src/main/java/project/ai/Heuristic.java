package project.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.testng.internal.collections.Pair;

import project.GameState;
import project.GlobalData;

/**
 * Provides multiple heuristic evaluations of a GameState.
 */
public final class Heuristic {

    private Heuristic() {
        // Utility class
    }

    /**
     * Evaluates the game state using the selected heuristic type.
     *
     * @param gameState The current game state.
     * @param heuristicName The name of the heuristic to use ("mobility", "territory").
     * @return An integer score representing the evaluation.
     */
    public static int evaluate(final GameState gameState,final String heuristicName) {
        return switch (heuristicName.toLowerCase()) {
            case "mobility" -> evaluateMobility(gameState);
            case "territory" -> evaluateTerritory(gameState);
            default -> evaluateMixed(gameState); // fallback / default
        };
    }

    /**
     * Heuristic based on the number of legal moves (mobility).
     */
    private static int evaluateMobility(final GameState gameState) {
        final char player = gameState.getPlayer();
        gameState.setPlayer(GlobalData.getWhite());
        final int whiteMoves = gameState.getAllLegalMoves().size();
        gameState.setPlayer(GlobalData.getBlack());
        final int blackMoves = gameState.getAllLegalMoves().size();
        gameState.setPlayer(player);
        return whiteMoves - blackMoves;
    }

    /**
     * Heuristic based on territory control (number of reachable squares).
     */
    private static int evaluateTerritory(final GameState gameState) {
        final int whiteReach = countReachableSquares(gameState, GlobalData.getWhite());
        final int blackReach = countReachableSquares(gameState, GlobalData.getBlack());
        return whiteReach - blackReach;
    }

    /**
     * Combined heuristic (default): 2x territory + 1x mobility.
     */
    private static int evaluateMixed(final GameState gameState) {
        return 2 * evaluateTerritory(gameState) + evaluateMobility(gameState);
    }

    /**
     * Count reachable squares from all Amazon positions for a player.
     */
    private static int countReachableSquares(final GameState gameState,final char player) {
        final Set<Pair<Character, Integer>> reachable = new HashSet<>();
        final List<Pair<Character, Integer>> positions = gameState.getAmazonPositions(player);
        for (final Pair<Character, Integer> pos : positions) {
            reachable.addAll(gameState.getReachableSquares(pos));
        }
        return reachable.size();
    }
}
