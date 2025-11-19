package project;

import org.testng.internal.collections.Pair;

import java.util.Objects;

/**
 * Represents a move in the game, including the player, starting position,
 * destination, and the arrow shot.
 */
public class Move {

    /** The player making the move ('B' for Black, 'W' for White) */
    private final char player;
    /** Starting position of the move */
    private final Pair<Character, Integer> from;
    /** Destination position of the move */
    private final Pair<Character, Integer> to;
    /** Position where the arrow is shot */
    private final Pair<Character, Integer> arrow;

    /**
     * Constructs a Move object with the given player, starting position,
     * destination, and arrow shot position.
     *
     * @param player The character representing the player ('B' or 'W').
     * @param from   The starting position of the move.
     * @param to     The destination position of the move.
     * @param arrow  The position where the arrow is shot.
     */
    public Move(final char player, final Pair<Character, Integer> from, final Pair<Character, Integer> to,
                final Pair<Character, Integer> arrow) {
        this.player = player;
        this.from = from;
        this.to = to;
        this.arrow = arrow;
    }

    /**
     * Gets the player who made the move.
     *
     * @return The character representing the player ('B' or 'W').
     */
    public char getPlayer() {
        return this.player;
    }

    /**
     * Gets the destination position.
     *
     * @return destination Pair (column letter, row number).
     */
    public Pair<Character, Integer> getDestination() {
        return this.to;
    }

    /**
     * Gets the starting position of the move.
     *
     * @return starting Pair (column letter, row number).
     */
    public Pair<Character, Integer> getBegin() {
        return this.from;
    }

    /**
     * Gets the arrow shot position.
     *
     * @return arrow Pair (column letter, row number).
     */
    public Pair<Character, Integer> getArrow() {
        return this.arrow;
    }

    /**
     * Translates a move from character-based coordinates
     * to integer-based coordinates.
     *
     * @param move A Pair representing the position (column letter, row number).
     * @return A Pair where the first value is the row number and the second value
     *         is
     *         the translated column index (0-based).
     */
    public Pair<Integer, Integer> translate(final Pair<Character, Integer> move) {
        final int trans = move.first() - 'a';
        return new Pair<>(move.second(), trans);
    }

    /**
     * Gets the starting position as a formatted string.
     *
     * @return A string representation of the starting position (column, row).
     */
    public String getBeginToString() {
        return "(" + this.from.first() + "," + this.from.second() + ")";
    }

    /**
     * Gets the destination position as a formatted string.
     *
     * @return A string representation of the destination position (column, row).
     */
    public String getDestinationToString() {
        return "(" + this.to.first() + "," + this.to.second() + ")";
    }

    /**
     * Gets the arrow shot position as a formatted string.
     *
     * @return A string representation of the arrow shot position (column, row).
     */
    public String getArrowToString() {
        return "(" + this.arrow.first() + "," + this.arrow.second() + ")";
    }

    /**
     * Redefinition of the equals method for Move
     *
     * @return A boolean;
     *         true if this is equal to obj, false otherwise.
     */
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final Move move = (Move) obj;
        return this.from.equals(move.from) &&
                this.to.equals(move.to) &&
                this.arrow.equals(move.arrow);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, arrow);
    }
}
