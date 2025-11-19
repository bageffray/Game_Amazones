package project;

/**
 * Utility class Data to store global variables
 */
public final class GlobalData {

    private GlobalData() {
    }

    /**
     * Gets the minimum board size.
     *
     * @return The minimum allowed board size.
     */
    public static int getMinBoardSize() {
        return 4;
    }

    /**
     * Gets the default time.
     *
     * @return The default time in seconds.
     */
    public static int getDefaultTime() {
        return 30;
    }

    /**
     * Gets the default duration.
     *
     * @return The default duration.
     */
    public static int getDefaultDuration() {
        return 30;
    }

    /**
     * Gets the maximum board size.
     *
     * @return The maximum allowed board size.
     */
    public static int getMaxBoardSize() {
        return 11;
    }

    /**
     * Gets the character representing the black player.
     *
     * @return The black player character.
     */
    public static char getBlack() {
        return 'B';
    }

    /**
     * Gets the character representing the white player.
     *
     * @return The white player character.
     */
    public static char getWhite() {
        return 'W';
    }

    /**
     * Gets the character representing an arrow.
     *
     * @return The arrow character.
     */
    public static char getArrow() {
        return 'x';
    }

    /**
     * Gets the character representing an empty square.
     *
     * @return The empty square character.
     */
    public static char getEmpty() {
        return ' ';
    }

    /**
     * Gets the character representing an automatic move.
     *
     * @return The auto character.
     */
    public static char getAuto() {
        return 'A';
    }

    /**
     * Gets the save user command.
     *
     * @return The String "save".
     */
    public static String getSaveCommand() {
        return "save";
    }

    /**
     * Gets the help user command.
     *
     * @return The String "help".
     */
    public static String getHelpCommand() {
        return "help";
    }

    /**
     * Gets the quit user command.
     * @return The String "q".
     */
    public static String getQuitCommand(){
        return "q";
    }

}
