package project.board_management;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import project.GameState;
import project.GlobalData;
import project.Move;
import org.testng.internal.collections.Pair;

import static org.testng.Assert.*;

public class MoveHandlerTest {
    private MoveHandler moveHandler;

    @DataProvider(name = "boardSizes")
    public Object[][] boardSizes() {
        return new Object[][]{{4}, {5}, {6}, {7}, {8}, {9}, {10}, {11}};
    }

    @Test(dataProvider = "boardSizes")
    void testExecuteMove(int size) {
        Board board = new Board(size);
        moveHandler = new MoveHandler(board);

        int[][] initialPositions = getExpectedInitialPositions(size);

        // *** TESTS VALIDE POUR REINE BLANCHE ***
        char startXWhite = (char) (initialPositions[0][0] + 'a');
        int startYWhite = initialPositions[0][1];
        char destXWhite = (char) (startXWhite + 1);
        int destYWhite = startYWhite;
        char arrowXWhite = (char) (destXWhite + 1);
        int arrowYWhite = destYWhite;

        Move validMoveWhite = new Move(GlobalData.getWhite(),
                new Pair<>(startXWhite, startYWhite),
                new Pair<>(destXWhite, destYWhite),
                new Pair<>(arrowXWhite, arrowYWhite));
        moveHandler.executeMove(validMoveWhite);

        assertTrue(board.getWhiteBitboard().isSquareEmpty(startYWhite, initialPositions[0][0]));
        assertTrue(board.getWhiteBitboard().isSquareOne(destYWhite, initialPositions[0][0] + 1));
        assertTrue(board.getArrowBitboard().isSquareOne(arrowYWhite, initialPositions[0][0] + 2));

        // *** TESTS VALIDE POUR REINE NOIRE ***
        char startXBlack = (char) (initialPositions[1][0] + 'a');
        int startYBlack = initialPositions[1][1];
        char destXBlack = (char) (startXBlack);
        int destYBlack = startYBlack - 1;
        char arrowXBlack = (char) (destXBlack );
        int arrowYBlack = destYBlack - 1;

        Move validMoveBlack = new Move(GlobalData.getBlack(),
                new Pair<>(startXBlack, startYBlack),
                new Pair<>(destXBlack, destYBlack),
                new Pair<>(arrowXBlack, arrowYBlack));
        moveHandler.executeMove(validMoveBlack);
        final Pair<Integer, Integer> begin = validMoveBlack.translate(validMoveBlack.getBegin());
        final Pair<Integer, Integer> destination = validMoveBlack.translate(validMoveBlack.getDestination());
        final Pair<Integer, Integer> arrow = validMoveBlack.translate(validMoveBlack.getArrow());

        assertTrue(board.getBlackBitboard().isSquareEmpty(begin.first(), begin.second()));
        assertTrue(board.getBlackBitboard().isSquareOne(destination.first(), destination.second()));
        assertTrue(board.getArrowBitboard().isSquareOne(arrow.first(), arrow.second()));

        // *** TESTS INVALIDES (Destination en dehors du board) ***
        char invalidDestX = (char) (startXWhite + size);
        int invalidDestY = startYWhite;
        Move invalidMove = new Move(GlobalData.getWhite(),
                new Pair<>(startXWhite, startYWhite),
                new Pair<>(invalidDestX, invalidDestY),
                new Pair<>(arrowXWhite, arrowYWhite));

        assertThrows(IllegalArgumentException.class, () -> moveHandler.executeMove(invalidMove));

        char invalidArrowX = (char) (arrowXWhite + size);
        int invalidArrowY = arrowYWhite;
        Move invalidArrowMove = new Move(GlobalData.getWhite(),
                new Pair<>(startXWhite, startYWhite),
                new Pair<>(destXWhite, destYWhite),
                new Pair<>(invalidArrowX, invalidArrowY));

        assertThrows(IllegalArgumentException.class, () -> moveHandler.executeMove(invalidArrowMove));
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
    public void testCancelMove(int size) throws CloneNotSupportedException {
        // Initialisation du plateau
        Board board = new Board(size);
        MoveHandler moveHandler = new MoveHandler(board);

        int[][] initialPositions = getExpectedInitialPositions(size);

        char startX = (char) (initialPositions[0][0] + 'a');
        int startY = initialPositions[0][1];
        char destX = (char) (startX + 1);
        int destY = startY;
        char arrowX = (char) (destX + 1);
        int arrowY = destY;

        Move move = new Move(GlobalData.getWhite(),
                new Pair<>(startX, startY),
                new Pair<>(destX, destY),
                new Pair<>(arrowX, arrowY));

        Board initialBoard = board.clone();

        moveHandler.executeMove(move);

        char returnedPlayer = moveHandler.cancelMove(move);

        assertEquals(returnedPlayer, GlobalData.getWhite(), "Le joueur retourné doit être le même que celui du mouvement.");

        GameState gs1 = new GameState(initialBoard);
        gs1.printBoard();
        GameState gs2 = new GameState(board);
        gs2.printBoard();
        assertTrue(board.equals(initialBoard));
    }


}
