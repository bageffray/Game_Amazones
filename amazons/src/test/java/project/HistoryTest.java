package project;

import static org.testng.Assert.*;

import java.util.Deque;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.internal.collections.Pair;

public class HistoryTest {

  @BeforeMethod
  void setUp() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));
  }

  @Test
  void testAddMove() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);

    assertFalse(history.getHistory().isEmpty());
    assertEquals(2, history.getHistory().size());
    assertEquals(move2, history.getHistory().getLast());
  }

  @Test
  void testUndoRedoBasic() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);

    Move undone = history.undo();
    assertTrue(move2 == undone);
    assertEquals(1, history.getHistory().size());
    assertTrue(history.canRedo());

    Move redone = history.redo();
    assertTrue(move2 == redone);
    assertEquals(2, history.getHistory().size());
    assertTrue(history.getRedoStack().isEmpty());
  }

  @Test
  void testUndoUntilEmpty() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);

    history.undo();
    history.undo();
    history.undo();

    assertTrue(history.getHistory().isEmpty());
    assertFalse(history.canUndo());
    assertEquals(3, history.getRedoStack().size());
  }

  @Test
  void testRedoUntilEnd() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);

    history.undo();
    history.undo();
    history.undo();

    assertTrue(history.canRedo());

    history.redo();
    history.redo();
    history.redo();

    assertFalse(history.canRedo());
    assertEquals(3, history.getHistory().size());
  }

  @Test
  void testUndoAndAddNewMoveClearsRedoStack() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);

    history.undo();
    history.undo();

    assertTrue(history.canRedo());

    history.addMove(move4); // Nouveau coup joué

    assertFalse(history.canRedo()); // redoStack doit être vidé
  }

  @Test
  void testUndoWithoutMoves() {
    History history = new History();
    assertNull(history.undo()); // Aucun mouvement à annuler
    assertFalse(history.canUndo());
  }

  @Test
  void testRedoWithoutMoves() {
    History history = new History();
    assertNull(history.redo()); // Aucun mouvement à refaire
    assertFalse(history.canRedo());
  }

  @Test
  void testAlternatingUndoRedo() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);
    history.addMove(move4);

    history.undo();
    history.undo();
    history.undo();
    history.undo();

    assertTrue(move1 == history.redo());
    assertTrue(move2 == history.redo());
    assertTrue(move3 == history.redo());
    assertTrue(move4 == history.redo());
  }

  @Test
  void testRedoAfterMultipleUndo() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);
    history.addMove(move4);

    history.undo();
    history.undo();
    history.undo();

    assertEquals(move2, history.redo());
    assertEquals(move3, history.redo());
    assertEquals(move4, history.redo());
    assertFalse(history.canRedo());
  }

  @Test
  void testHistoryIntegrity() {
    History history = new History();
    Move move1 = new Move('W', new Pair<>('d', 1), new Pair<>('d', 4),
                          new Pair<>('d', 5));
    Move move2 = new Move('B', new Pair<>('e', 7), new Pair<>('e', 5),
                          new Pair<>('f', 5));
    Move move3 = new Move('W', new Pair<>('g', 1), new Pair<>('g', 3),
                          new Pair<>('g', 5));
    Move move4 = new Move('B', new Pair<>('c', 6), new Pair<>('c', 4),
                          new Pair<>('b', 5));

    history.addMove(move1);
    history.addMove(move2);
    history.addMove(move3);

    history.undo();
    history.undo();

    Deque<Move> historyCopy = history.getHistory();
    assertEquals(1, historyCopy.size());
    assertEquals(move1, historyCopy.peek());

    history.redo();
    assertEquals(2, history.getHistory().size());
  }
}
