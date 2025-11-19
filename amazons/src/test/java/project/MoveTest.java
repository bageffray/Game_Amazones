package project;

import org.testng.annotations.Test;
import org.testng.internal.collections.Pair;

import static org.testng.Assert.*;

public class MoveTest {
    @Test
    public void testGetPlayer() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getPlayer(), 'W');
        Move move2 = new Move('B', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move2.getPlayer(), 'B');
    }

    @Test
    public void testGetDestinationToString() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getDestinationToString(), "(c,4)");
    }

    @Test
    public void testGetDestination() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getDestination(), new Pair<>('c', 4));
    }

    @Test
    public void testGetBeginToString() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getBeginToString(), "(b,3)");
    }

    @Test
    public void testGetBegin() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getBegin(), new Pair<>('b', 3));
    }

    @Test
    public void testGetArrowToString() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getArrowToString(), "(d,5)");
    }

    @Test
    public void testGetArrow() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(move.getArrow(), new Pair<>('d', 5));
    }

    @Test
    public void testTranslate() {
        Move move = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        Pair<Integer, Integer> translated = move.translate(move.getBegin());
        assertEquals(translated, new Pair<>(3, 1));
        Pair<Integer, Integer> translated2 = move.translate(move.getDestination());
        assertEquals(translated2, new Pair<>(4, 2));
        Pair<Integer, Integer> translated3 = move.translate(move.getArrow());
        assertEquals(translated3, new Pair<>(5, 3));
    }

    @Test
    public void testEquals() {
        Move moveA = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        Move moveB = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(moveB.equals(moveA), moveA.equals(moveB));
        Move moveC = null;
        assertFalse(moveA.equals(moveC));
    }

    @Test
    public void testHashCode() {
        Move moveA = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        Move moveB = new Move('W', new Pair<>('b', 3), new Pair<>('c', 4), new Pair<>('d', 5));
        assertEquals(moveB.hashCode(), moveA.hashCode());
    }
}
