package project;

import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.testng.internal.collections.Pair;

/**
 * Manages the history of moves in a game, allowing undo and redo functionality.
 */
public class History {
    /** Stack storing the history of moves. */
    private final Deque<Move> histo;

    /** Stack storing moves that can be redone after an undo operation. */
    private final Deque<Move> redoStack;

    /** Logger instance for logging game state-related information. */
    private final Logger logger = ConfigureLogger.getLogger();

    /**Stack storring the history in string (GUI) */
    private final Deque<String> stringHisto;

    /**
     * Constructs an empty move history with undo/redo functionality.
     */
    public History() {
        this.histo = new LinkedList<>();
        this.redoStack = new LinkedList<>();
        this.stringHisto = new LinkedList<>();
    }

    /**
     * Adds a move to the history and clears the redo stack.
     *
     * @param move The move to be added to the history.
     */
    public void addMove(final Move move) {
        histo.add(move);
        stringHisto.add(moveToString(move));
        redoStack.clear(); // Clears redo history since a new move invalidates redo actions.
    }

    /**
     * Undoes the last move, moving it to the redo stack.
     *
     * @return The last move undone, or null if no moves are available to undo.
     */
    public Move undo() {
        Move lastMove = null;
        if (!histo.isEmpty()) {
            lastMove = histo.removeLast();
            stringHisto.removeLast();
            redoStack.add(lastMove);
        }
        return lastMove;
    }

    /**
     * Redoes the last undone move, moving it back to the history stack.
     *
     * @return The move that was redone, or null if no moves are available to redo.
     */
    public Move redo() {
        Move redoMove = null;
        if (!redoStack.isEmpty()) {
            redoMove = redoStack.removeLast();
            histo.add(redoMove);
            stringHisto.add(moveToString(redoMove));
        }
        return redoMove;
    }

    /**
     * Checks if an undo operation can be performed.
     *
     * @return {@code true} if there is at least one move in history,
     * otherwise {@code false}.
     */
    public boolean canUndo() { return !histo.isEmpty(); }

    /**
     * Checks if a redo operation can be performed.
     *
     * @return {@code true} if there is at least one move in the redo stack,
     * otherwise {@code false}.
     */
    public boolean canRedo() { return !redoStack.isEmpty(); }

    /**
     * @param pair a move
     * @return pair.first();
     */
    public Move getFirstMove(final Pair<Move, Move> pair) { return pair.first(); }

    /**
     * @param pair a move
     * @return pair.second();
     */
    public Move getSecondMove(final Pair<Move, Move> pair) {
        return pair.second();
    }

    /**
     * Turn a move to a string
     *
     * @param move the move you want to turn into a string
     * @return a string that corresponds to a move
     */
    public static String moveToString(final Move move) {
        final String string;
        if (move == null) {
            string = "";
            return string;
        }
        final Pair<Character, Integer> from = move.getBegin();
        final Pair<Character, Integer> to = move.getDestination();
        final Pair<Character, Integer> arrow = move.getArrow();
        string = move.getPlayer() + " " + from.first() + from.second() + '-' +
                to.first() + to.second() + " " + arrow.first() + arrow.second();
        return string;
    }

    /** Show the history in command line */
    public void printHist() {
        Pair<Move, Move> pair;
        Move firtsMove;
        Move secondMove;
        // write the historic in the save file
        // (for all the pairs + one alone if there is one alone)
        for (int index = 1;
             index <= ((this.histo.size() / 2) + this.histo.size() % 2); index++) {
            pair = getTurn(index);
            firtsMove = getFirstMove(pair);
            secondMove = getSecondMove(pair);
            if (logger.isLoggable(Level.INFO)) {
                logger.info(index + ". " + moveToString(firtsMove) + "  " +
                        moveToString(secondMove));
            }
        }
    }

    /**
     * Retrieves the history of moves.
     *
     * @return A deque containing all past moves.
     */
    public Deque<Move> getHistory() {
        return histo;
    }

    /**
     * Retrieves the history of moves in string.
     *
     * @return A deque containing all past moves in string.
     */
    public Deque<String> getStringHisto(){
        return stringHisto;
    }

    /**
     * Retrieves the redo stack of moves.
     *
     * @return A deque containing moves available for redo.
     */
    public Deque<Move> getRedoStack() { return redoStack; }

    /**
     * Retrieves a pair of moves corresponding to a specific turn.
     * Each turn consists of two moves (one for each player).
     * @param index The turn number (starting from 1).
     * @return A {@code Pair} containing two moves for the specified turn.
     *         The second move may be {@code null} if only one move exists in the
     * turn.
     * @throws IndexOutOfBoundsException If the given index is out of range.
     */
    public Pair<Move, Move> getTurn(final int index) {
        final int indexMove = (index - 1) * 2;
        final List<Move> historyList = List.copyOf(histo);
        if (indexMove < 0 || indexMove >= historyList.size()) {
            throw new IndexOutOfBoundsException("Invalid turn index: " + index);
        }
        final Move move1 = historyList.get(indexMove);
        final Move move2 = (indexMove + 1 < historyList.size())
                ? historyList.get(indexMove + 1)
                : null;

        return new Pair<>(move1, move2);
    }

    /**
     * Retrieves the total number of moves stored in the history.
     *
     * @return The number of moves in the history.
     */
    public int size() { return histo.size(); }

    /**
     * Clears all the move history data structures.
     * This includes the main history list, the string representation of the history,
     * and the redo stack. This method is typically used to reset the game state.
     */
    public void clear() {
        histo.clear();
        stringHisto.clear();
        redoStack.clear();
    }
}
