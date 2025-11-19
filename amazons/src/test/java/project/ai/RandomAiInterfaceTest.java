package project.ai;

import static org.testng.Assert.*;

import java.util.List;
import org.testng.annotations.Test;
import project.GameState;
import project.Move;
import project.board_management.Board;

public class RandomAiInterfaceTest {

  @Test
  public void testGetRandomMoveWithMoves() {
    Board board = new Board(10);
    GameState gameState = new GameState(board);
    RandomAiInterface randomAi = new RandomAiInterface(gameState);

    List<Move> possibleMoves = gameState.getAllLegalMoves();
    if (possibleMoves.isEmpty()) {
      assertNull(randomAi.getRandomMove());
    } else {
      assertNotNull(randomAi.getRandomMove());
    }
  }

  @Test
  public void testGetBestMove() {
    Board board = new Board(10);
    GameState gameState = new GameState(board);
    RandomAiInterface randomAi = new RandomAiInterface(gameState);

    List<Move> possibleMoves = gameState.getAllLegalMoves();
    if (possibleMoves.isEmpty()) {
      assertNull(randomAi.getBestMove());
    } else {
      assertNotNull(randomAi.getBestMove());
    }
  }

  @Test
  public void testConstructor() {
    Board board = new Board(10);
    GameState gameState = new GameState(board);
    RandomAiInterface randomAi = new RandomAiInterface(gameState);

    assertNotNull(randomAi);
  }
}
