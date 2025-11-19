package project.board_management;

import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

import static org.testng.Assert.*;

public class BoardTest {

    @Test
    void testBoardInitializationWrongSize() {
        assertThrows(IllegalArgumentException.class, () -> new Board(3));
        assertThrows(IllegalArgumentException.class, () -> new Board(12));
    }

    @DataProvider(name = "boardSizes")
    public Object[][] boardSizes() {
        return new Object[][]{{4}, {5}, {6}, {7}, {8}, {9}, {10}, {11}};
    }

    @Test(dataProvider = "boardSizes")
    void testBoardInitialization(int size) {
        Board board = new Board(size);

        assertEquals(size, board.getSize(), "Board size should match the given size");
        assertNotNull(board.getArrowBitboard(), "Arrow bitboard should not be null");
        assertNotNull(board.getWhiteBitboard(), "White bitboard should not be null");
        assertNotNull(board.getBlackBitboard(), "Black bitboard should not be null");
        assertNotNull(board.getAllBitboard(), "All bitboard should not be null");
    }



    @Test(dataProvider = "boardSizes")
    void testInitialPiecePlacement(int size) {
        Board board = new Board(size);
        int[][] expectedPositions = getExpectedInitialPositions(size);

        for (int i = 0; i < expectedPositions.length; i++) {
            int x = expectedPositions[i][0];
            int y = expectedPositions[i][1];

            if (i < expectedPositions.length / 2) {
                assertEquals(board.getWhiteBitboard().getSquare(x, y), 1,
                        "White queen should be at (" + x + ", " + y + ")");
            } else {
                assertEquals(board.getBlackBitboard().getSquare(x, y), 1,
                        "Black queen should be at (" + x + ", " + y + ")");
            }

            assertEquals(board.getAllBitboard().getSquare(x, y), 1,
                    "Position (" + x + ", " + y + ") should be occupied in bitboardAll");
        }
    }

    private int[][] getExpectedInitialPositions(int size) {
        return switch (size) {
            case 4 -> new int[][]{{0, 0}, {0, 3}, {3, 0}, {3, 3}};
            case 5 -> new int[][]{{0, 1}, {0, 3}, {1, 0}, {1, 4}, {4, 1}, {4, 3}, {3, 0}, {3, 4}};
            case 6 -> new int[][]{{0, 1}, {0, 4}, {1, 0}, {1, 5}, {5, 1}, {5, 4}, {4, 0}, {4, 5}};
            case 7 -> new int[][]{{0, 2}, {0, 4}, {2, 0}, {2, 6}, {6, 2}, {6, 4}, {4, 0}, {4, 6}};
            case 8 -> new int[][]{{0, 2}, {0, 5}, {2, 0}, {2, 7}, {7, 2}, {7, 5}, {5, 0}, {5, 7}};
            case 9 -> new int[][]{{0, 3}, {0, 5}, {3, 0}, {3, 8}, {8, 3}, {8, 5}, {5, 0}, {5, 8}};
            case 10 -> new int[][]{{0, 3}, {0, 6}, {3, 0}, {3, 9}, {9, 3}, {9, 6}, {6, 0}, {6, 9}};
            case 11 -> new int[][]{{0, 4}, {0, 6}, {4, 0}, {4, 10}, {10, 4}, {10, 6}, {6, 0}, {6, 10}};
            default -> throw new IllegalArgumentException("Unsupported board size.");
        };
    }

    @Test(dataProvider = "boardSizes")
    void testIsInBoard(int size) {
        Board board = new Board(size);
        assertTrue(board.isInBoard(size - 1, size - 1), "Last position should be inside the board");
        assertFalse(board.isInBoard(size, size), "Position equal to size should be out of bounds");
        assertFalse(board.isInBoard(-1, 0), "Negative coordinates should be out of bounds");
    }

    @Test(dataProvider = "boardSizes")
    void testIsEmpty(int size) {
        Board board = new Board(size);
        assertTrue(board.isEmpty(size / 2, size / 2), "A central position should be empty initially");

        board.getWhiteBitboard().toggleSquare(size / 2, size / 2);
        assertFalse(board.isEmpty(size / 2, size / 2), "Position should not be empty after placing a queen");
    }

    @Test(dataProvider = "boardSizes")
    void testClearBoard(int size) {
        Board board = new Board(size);
        board.getWhiteBitboard().toggleSquare(1, 1);
        board.getBlackBitboard().toggleSquare(2, 2);
        board.getArrowBitboard().toggleSquare(3, 3);

        board.clearBoard();

        assertTrue(board.isEmpty(1, 1), "Position (1,1) should be empty after clearing");
        assertTrue(board.isEmpty(2, 2), "Position (2,2) should be empty after clearing");
        assertTrue(board.isEmpty(3, 3), "Position (3,3) should be empty after clearing");
    }

    @Test(dataProvider = "boardSizes")
    void testUpdateBitboardAll(int size) {
        Board board = new Board(size);
        board.getWhiteBitboard().toggleSquare(1, 1);
        board.getBlackBitboard().toggleSquare(2, 2);
        board.getArrowBitboard().toggleSquare(3, 3);

        board.updateBitboardAll();

        assertFalse(board.isEmpty(1, 1), "Position (1,1) should be occupied");
        assertFalse(board.isEmpty(2, 2), "Position (2,2) should be occupied");
        assertFalse(board.isEmpty(3, 3), "Position (3,3) should be occupied");
    }

    @Test(dataProvider = "boardSizes")
    void testCanPlayerMove(int size) {
        Board board = new Board(size);
        assertTrue(board.canPlayerMove('W'), "White player should be able to move at start");
        assertTrue(board.canPlayerMove('B'), "Black player should be able to move at start");

        board.clearBoard();
        assertFalse(board.canPlayerMove('W'), "White player should have no moves on an empty board");
        assertFalse(board.canPlayerMove('B'), "Black player should have no moves on an empty board");
    }

    @Test(dataProvider = "boardSizes")
    void testHasValidMoves(int size) {
        Board board = new Board(size);
        assertTrue(board.canPlayerMove('W'), "White should have valid moves initially");

        board.clearBoard();
        assertFalse(board.canPlayerMove('W'), "White should have no valid moves after clearing the board");
    }


    @Test(dataProvider = "boardSizes")
    public void testGetPieceOutOfBoardCoordinates(int size) {
            Board board = new Board(size);

            assertThrows(IllegalArgumentException.class, () -> board.getPiece(-1, 0));
            assertThrows(IllegalArgumentException.class, () -> board.getPiece(size, 0));
            assertThrows(IllegalArgumentException.class, () -> board.getPiece(0, -1));
            assertThrows(IllegalArgumentException.class, () -> board.getPiece(0, size));
    }


    @Test(dataProvider = "boardSizes")
    public void testGetPiece(int size) {
        Board board = new Board(size);

        int[][] expectedPositions = getExpectedInitialPositions(size);

        for (int i = 0; i < expectedPositions.length; i++) {
            int x = expectedPositions[i][0];
            int y = expectedPositions[i][1];

            if (i < expectedPositions.length / 2) {
                assertEquals(board.getPiece(x, y), 1,
                        "White queen should be at (" + x + ", " + y + ")");
            } else {
                assertEquals(board.getPiece(x, y), 2,
                        "Black queen should be at (" + x + ", " + y + ")");
            }
        }
        assertEquals(board.getPiece(size/2, size/2), 0,
                "Nothing should be at (" + size/2 + ", " + size/2 + ")");
    }

    @Test(dataProvider = "boardSizes")
    public void testEquals(int size) throws CloneNotSupportedException {
        Board board = new Board(size);
        Board anotherBoard =  board.clone();
        assertEquals(board, anotherBoard);

        board.getWhiteBitboard().toggleSquare(0,0);
        assertNotEquals(board, anotherBoard);

        board.getWhiteBitboard().toggleSquare(0,0);
        assertEquals(board, anotherBoard);
    }

    @Test
    public void testBoardHashCode() {
        Board board1 = new Board(5);
        Board board2 = new Board(5);
        Board board3 = new Board(6);

        assertEquals(board1.hashCode(), board2.hashCode(), "Deux boards identiques doivent avoir le même hashCode");
        assertNotEquals(board1.hashCode(), board3.hashCode(), "Des boards de tailles différentes doivent avoir un hashCode différent");

        board1.getArrowBitboard().toggleSquare(2, 2);
        assertNotEquals(board1.hashCode(), board2.hashCode(), "Un board modifié doit avoir un hashCode différent");
    }
}
