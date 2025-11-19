package project.board_management;

import project.GlobalData;
import project.Move;
import org.testng.internal.collections.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates all possible legal moves for a given player in the game.
 * It calculates queen movements and valid arrow placements.
 */
public class LegalMoveGenerator {

    /** The game board associated with this game state. */
    private final Board board;

    /**
     * Constructor for LegalMoveGenerator.
     *
     * @param board The game board on which moves will be generated.
     */
    public LegalMoveGenerator(final Board board) {
        this.board = board;
    }

    /**
     * Generates all legal moves for the given player.
     *
     * @param player The player whose moves need to be generated.
     * @return A list of all legal moves available for the player.
     */
    public List<Move> generateLegalMoves(final char player) {
        final List<Move> legalMoves = new ArrayList<>();
        final Bitboard playerBitboard = (player == GlobalData.getWhite()) ? board.getWhiteBitboard()
                : board.getBlackBitboard();

        // Iterate through all board positions to find the player's queens
        for (int x = 0; x < board.getSize(); x++) {
            for (int y = 0; y < board.getSize(); y++) {
                if (playerBitboard.isSquareOne(x, y)) {
                    addQueenMoves(legalMoves, playerBitboard, player, x, y);
                }
            }
        }
        return legalMoves;
    }

    /**
     * Finds all possible queen moves and adds them to the list of legal moves.
     * @param legalMoves     The list where legal moves are stored.
     * @param playerBitboard The bitboard representing the player's pieces.
     * @param player         The current player ('W' for White, 'B' for Black).
     * @param coordinateX    The x-coordinate of the queen.
     * @param coordinateY    The y-coordinate of the queen.
     */
    private void addQueenMoves(final List<Move> legalMoves, final Bitboard playerBitboard, final char player,
                               final int coordinateX, final int coordinateY) {
        final List<Pair<Integer, Integer>> queenMoves = getValidMoves(coordinateX, coordinateY);

        // Iterate through each possible new position for the queen
        for (final Pair<Integer, Integer> newQueenPos : queenMoves) {
            // Temporarily move the queen to the new position
            playerBitboard.clearSquare(coordinateX, coordinateY);
            playerBitboard.toggleSquare(newQueenPos.first(), newQueenPos.second());

            // Generate all possible arrow placements from the new queen position
            addArrowMoves(legalMoves, player, coordinateX, coordinateY, newQueenPos);

            // Undo the temporary move
            playerBitboard.toggleSquare(coordinateX, coordinateY);
            playerBitboard.clearSquare(newQueenPos.first(), newQueenPos.second());
        }
    }

    /**
     * Finds all valid arrow placements and adds them to the list of legal moves.
     * @param legalMoves  The list where legal moves are stored.
     * @param player      The player making the move ('W' or 'B').
     * @param oldX        The original x-coordinate of the queen.
     * @param oldY        The original y-coordinate of the queen.
     * @param newQueenPos The new position of the queen after moving.
     */
    private void addArrowMoves(final List<Move> legalMoves, final char player, final int oldX, final int oldY,
                               final Pair<Integer, Integer> newQueenPos) {
        final List<Pair<Integer, Integer>> arrowMoves = getValidMoves(newQueenPos.first(), newQueenPos.second());

        final Pair<Character, Integer> oldPos = new Pair<>((char) ('a' + oldY), oldX);
        final Pair<Character, Integer> newPos = new Pair<>((char) ('a' + newQueenPos.second()), newQueenPos.first());

        // Iterate through each valid arrow placement
        for (final Pair<Integer, Integer> arrowPos : arrowMoves) {
            final Move move = buildMove(player, oldPos, newPos, arrowPos);
            legalMoves.add(move);
        }
    }

    /**
     * Computes all valid moves from a given position
     * by checking all 8 possible movement directions.
     *
     * @param xCoordinate The x-coordinate of the current position.
     * @param yCoordinate The y-coordinate of the current position.
     * @return A list of all valid moves (coordinates) from the given position.
     */
    public List<Pair<Integer, Integer>> getValidMoves(final int xCoordinate, final int yCoordinate) {
        final List<Pair<Integer, Integer>> moves = new ArrayList<>();
        final int[] directions = { -1, 0, 1 }; // Movement directions (-1, 0, 1) for both x and y

        // Check all 8 possible movement directions
        for (final int directionX : directions) {
            for (final int directionY : directions) {
                if (directionX == 0 && directionY == 0) {
                    continue;
                } // Skip the case where there is no movement

                int newX = xCoordinate + directionX;
                int newY = yCoordinate + directionY;

                // Continue moving in this direction until we hit a boundary or an occupied
                // square
                while (board.isInBoard(newX, newY) && board.isEmpty(newX, newY)) {
                    moves.add(new Pair<>(newX, newY));
                    newX += directionX;
                    newY += directionY;
                }
            }
        }
        return moves;
    }

    /**
     * Build a move.
     *
     * @param player   The player making the move ('W' or 'B').
     * @param oldPos   The original position of the queen.
     * @param newPos   The new position of the queen after moving.
     * @param arrowPos The arrow position.
     */
    private Move buildMove(final char player, final Pair<Character, Integer> oldPos,
                           final Pair<Character, Integer> newPos, final Pair<Integer, Integer> arrowPos) {
        return new Move(player, oldPos, newPos, new Pair<>((char) ('a' + arrowPos.second()), arrowPos.first()));
    }
}