package project;

/**
 * Represents metadata information related to a saved game. Stores the names of the white and black
 * players.
 */
public class SaveMetadata {

    /** The name of the white player. */
    private final String whitePlayerName;

    /** The name of the black player. */
    private final String blackPlayerName;

    /**
     * Constructs a new SaveMetadata object with the specified player names.
     *
     * @param whitePlayerName the name of the white player
     * @param blackPlayerName the name of the black player
     */
    public SaveMetadata(final String whitePlayerName,final String blackPlayerName) {
        this.whitePlayerName = whitePlayerName;
        this.blackPlayerName = blackPlayerName;
    }

    /**
     * Returns the name of the white player.
     *
     * @return the white player's name
     */
    public String getWhitePlayerName() {
        return whitePlayerName;
    }

    /**
     * Returns the name of the black player.
     *
     * @return the black player's name
     */
    public String getBlackPlayerName() {
        return blackPlayerName;
    }
}
