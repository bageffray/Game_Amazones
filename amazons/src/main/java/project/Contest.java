package project;


/**
 * Represents a contest mode in the game,
 * typically used for automated matches between AIs.
 * Holds the game state and a filename used
 * for loading or saving the contest state.
 */
public class Contest {

    /** The current game state. */
    private final GameState gameState;

    /** The name of the file used for contest configuration or output. */
    private final String fileName;

    /** Indicates whether the contest mode is active. */
    private final static boolean ContestMode = true;

    /**
     * Constructs a Contest instance with the given game state and file name.
     *
     * @param gameState the current game state
     * @param fileName the name of the file associated with the contest
     */
    public Contest(final GameState gameState, final String fileName) {
        this.gameState = gameState;
        this.fileName = fileName;
    }

    /**
     * Returns whether the game is running in contest mode.
     *
     * @return true if in contest mode; false otherwise
     */
    public boolean isContestMode() {
        return ContestMode;
    }

    /**
     * Returns the file name associated with this contest.
     *
     * @return the file name
     */
    public String getFileName() {
        return fileName;
    }
}