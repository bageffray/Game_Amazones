package project.board_management;

import project.GlobalData;
import project.Move;
import org.testng.internal.collections.Pair;

/**
 * The MoveHandler class is responsible for executing moves in the game,
 * including moving the queen and shooting an arrow.
 */
public class MoveHandler {

    /** The board instance that represents the game state. */
    private final Board board;

    /**
     * Constructor for MoveHandler.
     *
     * @param board The game board where moves will be executed.
     */
    public MoveHandler(final Board board) {
        this.board = board;
    }

    /**
     * Executes a move by performing the queen's movement, shooting an arrow,
     * and updating all bitboards.
     *
     * @param move The move to be executed.
     */
    public void executeMove(final Move move) {
        moveQueen(move); // Move the queen to the new position.
        shootArrow(move); // Shoot an arrow after the move.
        board.updateBitboardAll(); // Update all bitboards after the move.
    }

    /**
     * Moves the queen to the specified destination if the starting position
     * contains the player's queen.
     *
     * @param move The move containing the queen's start and destination positions.
     */
    private void moveQueen(final Move move) {
        final char player = move.getPlayer();
        final Pair<Integer, Integer> destination = move.translate(move.getDestination());
        if (!board.isInBoard(destination.first(), destination.second())) {
            throw new IllegalArgumentException("Illegal destination " + move.getDestinationToString());
        }
        final Pair<Integer, Integer> begin = move.translate(move.getBegin());

        final Bitboard playerBitboard = (player == GlobalData.getWhite()) ? board.getWhiteBitboard()
                : board.getBlackBitboard();

        if (playerBitboard.isSquareOne(begin.first(), begin.second())) {
            playerBitboard.toggleSquare(begin.first(), begin.second());
            playerBitboard.toggleSquare(destination.first(), destination.second());
        }
    }

    /**
     * Shoots an arrow to the specified location.
     *
     * @param move The move containing the arrow's target position.
     */
    private void shootArrow(final Move move) {
        final Pair<Integer, Integer> arrow = move.translate(move.getArrow());
        if (!board.isInBoard(arrow.first(), arrow.second())) {
            throw new IllegalArgumentException("Illegal arrow " + move.getArrowToString());
        }
        board.getArrowBitboard().toggleSquare(arrow.first(), arrow.second());
    }

    /**
     * cancel a move
     *
     * @param move the move to be canceled
     * @return the player of the move we just cancel
     */
    public char cancelMove(final Move move) {
        if (move == null) {
            throw new IllegalArgumentException("Cannot cancel the move because it's null\n ");
        }
        final char player = move.getPlayer();
        final Pair<Integer, Integer> destination = move.translate(move.getDestination());
        final Pair<Integer, Integer> begin = move.translate(move.getBegin());
        final Pair<Integer, Integer> arrow = move.translate(move.getArrow());

        final Bitboard playerBitboard = (player == GlobalData.getWhite()) ? board.getWhiteBitboard() : board.getBlackBitboard();

        board.getArrowBitboard().toggleSquare(arrow.first(), arrow.second());
        playerBitboard.toggleSquare(begin.first(), begin.second());
        playerBitboard.toggleSquare(destination.first(), destination.second());
        board.updateBitboardAll();
        return player;
    }
}
