package project.board_management;

import static org.testng.Assert.*;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.internal.collections.Pair;
import project.GlobalData;
import project.Move;

import java.util.List;

public class LegalMoveGeneratorTest {

    private Board board;
    private LegalMoveGenerator moveGenerator;

    @BeforeMethod
    void setUp() {
        board = new Board(6);
        moveGenerator = new LegalMoveGenerator(board);
    }

    @DataProvider(name = "boardSizes")
    public Object[][] boardSizes() {
        return new Object[][]{{4}, {5}, {6}, {7}, {8}, {9}, {10}, {11}};
    }

    @Test(dataProvider = "boardSizes")
    void testGenerateLegalMoves(int size) {
        board = new Board(size);
        moveGenerator = new LegalMoveGenerator(board);

        List<Move> whiteMoves = moveGenerator.generateLegalMoves(GlobalData.getWhite());
        assertNotNull(whiteMoves, "List of whites moves should not be null.");
        assertFalse(whiteMoves.isEmpty(), "List of whites moves should not be empty.");

        List<Move> blackMoves = moveGenerator.generateLegalMoves(GlobalData.getBlack());
        assertNotNull(blackMoves, "List of blacks moves should not be null.");
        assertFalse(blackMoves.isEmpty(), "List of blacks moves should not be empty.");
    }

    @Test
    void testLegalMovesPositionsAreValid() {
        List<Move> moves = moveGenerator.generateLegalMoves(GlobalData.getWhite());

        for (Move move : moves) {
            Pair<Character, Integer> start = move.getBegin();
            Pair<Character, Integer> dest = move.getDestination();
            Pair<Character, Integer> arrow = move.getArrow();

            assertTrue(board.isInBoard(start.second(), start.first() - 'a'), "The starting position must be in the board.");
            assertTrue(board.isInBoard(dest.second(), dest.first() - 'a'), "The queen destination position must be in the board.");
            assertTrue(board.isInBoard(arrow.second(), arrow.first() - 'a'), "The arrow position must be in the board.");
        }
    }

    @Test
    void testNoLegalMovesWhenBoardIsFull() {
        board = new Board(6);
        moveGenerator = new LegalMoveGenerator(board);

        for (int x = 0; x < board.getSize(); x++) {
            for (int y = 0; y < board.getSize(); y++) {
                board.getArrowBitboard().toggleSquare(x, y);
            }
        }

        List<Move> whiteMoves = moveGenerator.generateLegalMoves(GlobalData.getWhite());
        List<Move> blackMoves = moveGenerator.generateLegalMoves(GlobalData.getBlack());

        assertTrue(whiteMoves.isEmpty(), "White should have no possible moves on a full board.");
        assertTrue(blackMoves.isEmpty(), "Black should have no possible moves on a full board.");
    }

    @Test
    void testMoveCountIncreasesWithBoardSize() {
        board = new Board(6);
        moveGenerator = new LegalMoveGenerator(board);
        int movesSize6 = moveGenerator.generateLegalMoves(GlobalData.getWhite()).size();

        board = new Board(8);
        moveGenerator = new LegalMoveGenerator(board);
        int movesSize8 = moveGenerator.generateLegalMoves(GlobalData.getWhite()).size();

        board = new Board(10);
        moveGenerator = new LegalMoveGenerator(board);
        int movesSize10 = moveGenerator.generateLegalMoves(GlobalData.getWhite()).size();

        assertTrue(movesSize6 < movesSize8, "A larger base board should generate more moves.");
        assertTrue(movesSize8 < movesSize10, "A more larger base board should generate even more moves.");
    }
}
