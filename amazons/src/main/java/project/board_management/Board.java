package project.board_management;

import project.GlobalData;

/**
 * Represents a game board for a strategy game.
 * The board tracks the positions of white and black queens, arrows,
 * and all occupied squares.
 */
public class Board implements Cloneable {
    /** Size of the Board from 4 to 11 */
    private int size;

    /** Tracks arrow positions */
    private Bitboard bitboardArrow;
    /** Tracks black queens */
    private Bitboard bitboardBlack;
    /** Tracks white queens */
    private Bitboard bitboardWhite;
    /** Tracks all occupied squares */
    private Bitboard bitboardAll;

    /**
     * Constructor to initialize the board with the given size.
     * It sets up the initial queen positions based on the board size.
     *
     * @param size The size of the board.
     */
    public Board(final int size) {
        if (size < GlobalData.getMinBoardSize() ||
                size > GlobalData.getMaxBoardSize()) {
            throw new IllegalArgumentException(
                    "Invalid board size. Width and height must be between 4 and 11.");
        }
        this.size = size;
        this.bitboardArrow = new Bitboard(size);
        this.bitboardWhite = new Bitboard(size);
        this.bitboardBlack = new Bitboard(size);
        this.bitboardAll = new Bitboard(size);

        // Retrieve initial queen positions based on board size
        final int[][] positions = getInitialPositions(size);

        // Placing queens on the board
        for (int i = 0; i < positions.length; i++) {
            final int xCoordinate = positions[i][0];
            final int yCoordinate = positions[i][1];

            if (i < positions.length / 2) {
                bitboardWhite.toggleSquare(xCoordinate, yCoordinate);
                bitboardAll.toggleSquare(xCoordinate, yCoordinate);
            } else {
                bitboardBlack.toggleSquare(xCoordinate, yCoordinate);
                bitboardAll.toggleSquare(xCoordinate, yCoordinate);
            }
        }
    }

    /**
     * Returns the initial queen positions based on the board size.
     *
     * @param size The board size.
     * @return A 2D array representing the initial positions of queens.
     */
    private int[][] getInitialPositions(final int size) {
        return switch (size) {
            case 4 -> new int[][]{{0, 0}, {0, 3}, {3, 0}, {3, 3}};
            case 5 -> new int[][]{{0, 1}, {0, 3}, {1, 0}, {1, 4}, {4, 1}, {4, 3}, {3, 0}, {3, 4}};
            case 6 -> new int[][]{{0, 1}, {0, 4}, {1, 0}, {1, 5}, {5, 1}, {5, 4}, {4, 0}, {4, 5}};
            case 7 -> new int[][]{{0, 2}, {0, 4}, {2, 0}, {2, 6}, {6, 2}, {6, 4}, {4, 0}, {4, 6}};
            case 8 -> new int[][]{{0, 2}, {0, 5}, {2, 0}, {2, 7}, {7, 2}, {7, 5}, {5, 0}, {5, 7}};
            case 9 -> new int[][]{{0, 3}, {0, 5}, {3, 0}, {3, 8}, {8, 3}, {8, 5}, {5, 0}, {5, 8}};
            case 10 -> new int[][]{{0, 3}, {0, 6}, {3, 0}, {3, 9}, {9, 3}, {9, 6}, {6, 0}, {6, 9}};
            case 11 -> new int[][]{{0, 4}, {0, 6}, {4, 0}, {4, 10}, {10, 4}, {10, 6}, {6, 0}, {6, 10}};
            default -> getInitialPositions(10);
        };
    }

    /**
     * Gets the size of the board.
     *
     * @return The board size.
     */
    public int getSize() {
        return this.size;
    }

    /**
     * Gets the bitboard tracking arrow positions.
     *
     * @return The arrow bitboard.
     */
    public Bitboard getArrowBitboard() {
        return this.bitboardArrow;
    }

    /**
     * Gets the bitboard tracking white queens.
     *
     * @return The white queens bitboard.
     */
    public Bitboard getWhiteBitboard() {
        return this.bitboardWhite;
    }

    /**
     * Gets the bitboard tracking black queens.
     *
     * @return The black queens bitboard.
     */
    public Bitboard getBlackBitboard() {
        return this.bitboardBlack;
    }

    /**
     * Gets the bitboard tracking all occupied squares.
     *
     * @return The occupied squares bitboard.
     */
    public Bitboard getAllBitboard() {
        return this.bitboardAll;
    }

    /**
     * Clears the board by resetting all bitboards.
     */
    public void clearBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                bitboardWhite.clearSquare(i, j);
                bitboardBlack.clearSquare(i, j);
                bitboardArrow.clearSquare(i, j);
                bitboardAll.clearSquare(i, j);
            }
        }
    }

    /**
     * Updates the bitboard that tracks all occupied squares.
     */
    public void updateBitboardAll() {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                bitboardAll.clearSquare(x, y);
                if (bitboardBlack.getSquare(x, y) == 1 ||
                        bitboardWhite.getSquare(x, y) == 1 ||
                        bitboardArrow.getSquare(x, y) == 1) {
                    bitboardAll.toggleSquare(x, y);
                }
            }
        }
    }

    /**
     * Checks if the given coordinates are within the board limits.
     *
     * @param xCoordinate The x-coordinate.
     * @param yCoordinate The y-coordinate.
     * @return True if within the board, false otherwise.
     */
    public boolean isInBoard(final int xCoordinate, final int yCoordinate) {
        return xCoordinate >= 0 && xCoordinate < size && yCoordinate >= 0 && yCoordinate < size;
    }

    /**
     * Checks if a given square is empty.
     *
     * @param xCoordinate The x-coordinate.
     * @param yCoordinate The y-coordinate.
     * @return True if empty, false otherwise.
     */
    public boolean isEmpty(final int xCoordinate, final int yCoordinate) {
        return !isInBoard(xCoordinate, yCoordinate) || bitboardWhite.getSquare(xCoordinate, yCoordinate) == 0 &&
                bitboardBlack.getSquare(xCoordinate, yCoordinate) == 0 &&
                bitboardArrow.getSquare(xCoordinate, yCoordinate) == 0;
    }

    /**
     * Determines if the given player has any legal moves available.
     *
     * @param player The player character (black or white).
     * @return True if the player can move, false otherwise.
     */
    public boolean canPlayerMove(final char player) {
        final Bitboard bitboard = (player == GlobalData.getWhite()) ? bitboardWhite :
                bitboardBlack;

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                if (bitboard.isSquareOne(x, y) && hasValidMoves(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if a given position has any valid moves.
     *
     * @param xCoordinate The x-coordinate.
     * @param yCoordinate The y-coordinate.
     * @return True if there are valid moves, false otherwise.
     */
    private boolean hasValidMoves(final int xCoordinate,
                                  final int yCoordinate) {
        // Possible movement directions (-1, 0, 1)
        final int[] directions = {-1, 0, 1};

        for (final int directionX : directions) {
            for (final int directionY : directions) {
                // Skip the current position (not a valid move)
                if (directionX == 0 && directionY == 0) {
                    continue;
                }

                final int newX = xCoordinate + directionX;
                final int newY = yCoordinate + directionY;
                if (isInBoard(newX, newY) && isEmpty(newX, newY)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * get what is on the squares
     *
     * @param width width of the square
     * @param height height of the square
     * @return 0 is an empty square 3 is an arrow 1 is a white queen 2
     *     is a black queen
     */
    public int getPiece(final int width, final int height) {
        if (!isInBoard(width, height)) {
            throw new IllegalArgumentException(
                    "Coordinates out of board bounds.");
        }
        if (bitboardWhite.isSquareOne(width, height)) {
            return 1; // White queen
        }
        if (bitboardBlack.isSquareOne(width, height)) {
            return 2; // Black queen
        }
        if (bitboardArrow.isSquareOne(width, height)) {
            return 3; // Arrow
        }
        return 0; // Empty square
    }

    /**
     * Compare two boards
     *
     * @param obj The board you want to be compared with
     * @return true if the boards are equals, false otherwise
     */
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        final Board board = (Board)obj;

        return size == board.size &&
                bitboardArrow.equals(board.bitboardArrow) &&
                bitboardWhite.equals(board.bitboardWhite) &&
                bitboardBlack.equals(board.bitboardBlack) &&
                bitboardAll.equals(board.bitboardAll);
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(size);
        result = 31 * result + bitboardArrow.hashCode();
        result = 31 * result + bitboardBlack.hashCode();
        result = 31 * result + bitboardWhite.hashCode();
        result = 31 * result + bitboardAll.hashCode();
        return result;
    }

    /**
     * Clones the current board to create a deep copy.
     *
     * @return A new Board object with copied bitboards.
     * @throws CloneNotSupportedException if cloning is not supported.
     */
    @Override
    public Board clone() throws CloneNotSupportedException {
        final Board cloneBoard = (Board)super.clone();
        cloneBoard.size = this.getSize();
        cloneBoard.bitboardArrow = this.bitboardArrow.clone();
        cloneBoard.bitboardWhite = this.bitboardWhite.clone();
        cloneBoard.bitboardBlack = this.bitboardBlack.clone();
        cloneBoard.bitboardAll = this.bitboardAll.clone();
        return cloneBoard;
    }
}
