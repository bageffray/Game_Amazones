package project.board_management;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Random;

import static org.testng.Assert.*;

public class BitboardTest {

    @DataProvider(name = "bitboardSizes")
    public Object[][] bitboardSizes() {
        return new Object[][]{{0}, {new Random().nextInt(50)}, {new Random().nextInt(50)}, {new Random().nextInt(50)}};
    }

    @Test(dataProvider = "bitboardSizes")
    public void testSetAndGetSquare(int size) {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        for (int x = 0; x < board.getSize(); x++) {
            for (int y = 0; y < board.getSize(); y++) {
                board.toggleSquare(x, y);
                assertEquals(board.getSquare(x, y), 1);

                board.toggleSquare(x, y);
                assertEquals(board.getSquare(x, y), 0);
            }
        }
    }

    @Test(dataProvider = "bitboardSizes")
    public void testClearSquare(int size) {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        for (int x = 0; x < board.getSize(); x++) {
            for (int y = 0; y < board.getSize(); y++) {
                board.toggleSquare(x, y);
                assertEquals(board.getSquare(x, y), 1);

                board.clearSquare(x, y);
                assertEquals(board.getSquare(x, y), 0);
            }
        }
    }

    @Test(dataProvider = "bitboardSizes")
    public void testOutOfBounds(int size) {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        assertThrows(IllegalArgumentException.class, () -> board.toggleSquare(size, size));
        assertThrows(IllegalArgumentException.class, () -> board.toggleSquare(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.toggleSquare(0, size));
        assertThrows(IllegalArgumentException.class, () -> board.getSquare(size, size));
        assertThrows(IllegalArgumentException.class, () -> board.getSquare(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.getSquare(0, size));
        assertThrows(IllegalArgumentException.class, () -> board.clearSquare(size, size));
        assertThrows(IllegalArgumentException.class, () -> board.clearSquare(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.clearSquare(0, size));
        assertThrows(IllegalArgumentException.class, () -> board.isSquareEmpty(size, size));
        assertThrows(IllegalArgumentException.class, () -> board.isSquareEmpty(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.isSquareEmpty(0, size));
    }

    @Test(dataProvider = "bitboardSizes")
    public void testIsSquareEmpty(int size) {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        for (int x = 0; x < board.getSize(); x++) {
            for (int y = 0; y < board.getSize(); y++) {
                assertTrue(board.isSquareEmpty(x, y));
            }
        }
        board.toggleSquare(0, 0);
        assertFalse(board.isSquareEmpty(0, 0));
    }

    @Test(dataProvider = "bitboardSizes")
    public void testGetSize(int size) {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        assertEquals(board.getSize(), size);
    }

    @Test(dataProvider = "bitboardSizes")
    public void testEquals(int size) throws CloneNotSupportedException {
        if (size == 0){
            assertThrows(IllegalArgumentException.class, () -> new Bitboard(size));
            return;
        }
        Bitboard board = new Bitboard(size);
        Bitboard anotherBoard =  board.clone();
        assertEquals(board, anotherBoard);

        board.toggleSquare(0,0);
        assertNotEquals(board, anotherBoard);

        board.toggleSquare(0,0);
        assertEquals(board, anotherBoard);
    }

    @Test
    public void testBitboardHashCode() {
        Bitboard bitboard1 = new Bitboard(5);
        Bitboard bitboard2 = new Bitboard(5);
        Bitboard bitboard3 = new Bitboard(6);

        assertEquals(bitboard1.hashCode(), bitboard2.hashCode(), "Deux bitboards identiques doivent avoir le même hashCode");
        assertNotEquals(bitboard1.hashCode(), bitboard3.hashCode(), "Des bitboards de tailles différentes doivent avoir un hashCode différent");

        bitboard1.toggleSquare(2, 2);
        assertNotEquals(bitboard1.hashCode(), bitboard2.hashCode(), "Un bitboard modifié doit avoir un hashCode différent");
    }
}