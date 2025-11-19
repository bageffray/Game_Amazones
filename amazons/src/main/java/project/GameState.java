package project;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.testng.internal.collections.Pair;

import project.board_management.Board;
import project.board_management.LegalMoveGenerator;
import project.board_management.MoveHandler;

/**
 * Represents the current state of the game,
 * including the board and the active player.
 * This class provides functionalities to manipulate and display the game board.
 */
public class GameState implements Cloneable {

  /** Logger instance for logging game state-related information. */
  private final Logger logger = ConfigureLogger.getLogger();

  /** The game board associated with this game state. */
  private Board board;

  /** The game historic associated with this game state. */
  private final History history;

  /** The move handler associated with the board. */
  private MoveHandler moveHandler;

  /** The legal move generator associated with the board. */
  private LegalMoveGenerator moveGenerator;

  /** The current player's turn ('W' for White, 'B' for Black). */
  public Character player;

  /** Minutes left for white player */
  private int whiteMinutes;
  /** Minutes left for black player */
  private int blackMinutes;
  /** Seconds left for white player */
  private int whiteSeconds;
  /** Seconds left for black player */
  private int blackSeconds;
  /** Timer to manage the countdown */
  private Timer timer;
  /** Flag to indicate if the game has ended */
  public boolean gameEnded;

  /**
   * Constructs a new GameState with the specified board.
   * The default starting player is White.
   *
   * @param board The board that represents the current game state.
   */
  public GameState(final Board board) {
    this.board = board;
    this.moveHandler = new MoveHandler(board);
    this.moveGenerator = new LegalMoveGenerator(board);
    this.history = new History();
    this.player = GlobalData.getWhite();
    this.gameEnded = false;
  }

  // Add getter methods in GameState.java
  public int getWhiteMinutes() { return whiteMinutes; }

  public int getBlackMinutes() { return blackMinutes; }

  public int getWhiteSeconds() { return whiteSeconds; }

  public int getBlackSeconds() { return blackSeconds; }

  /**
   * Starts a countdown timer for the game.
   * The timer alternates between the two players,
   * decrementing their respective time each second.
   * If a player's time reaches zero, the game
   * ends, and the other player is declared the winner.
   */
  public void startTimer(final int time) {
    this.blackMinutes = time;
    this.whiteMinutes = time;
    this.blackSeconds = 0;
    this.whiteSeconds = 0;
    this.timer = new Timer();

    timer.scheduleAtFixedRate(new TimerTask() {
      @Override
      public void run() {
        if (gameEnded) {
          timer.cancel();
          return;
        }
        if (getPlayer() == GlobalData.getWhite()) {
          if (whiteSeconds == 0) {
            if (whiteMinutes == 0) {
              endGame("Player Black wins! Time's up for Player White.");
              timer.cancel();
              return;
            }
            whiteMinutes--;
            whiteSeconds = 59;
          } else {
            whiteSeconds--;
          }
        } else {
          if (blackSeconds == 0) {
            if (blackMinutes == 0) {
              endGame("Player White wins! Time's up for Player Black.");
              timer.cancel();
              return;
            }
            blackMinutes--;
            blackSeconds = 59;
          } else {
            blackSeconds--;
          }
        }
      }
    }, 0, 1000);
  }

  /**
   * Ends the game and cancels the timer.
   *
   * @param message The message to display when the game ends.
   */
  public void endGame(final String message) {
    logger.info(message);
    gameEnded = true; // Set the flag to true when the game ends
  }

  /**
   * Displays the remaining time for both players in the format MM:SS.
   */
  public void displayTime() {
    if (logger.isLoggable(Level.INFO)) {
      logger.info("Player White Time: " +
              String.format("%02d:%02d", whiteMinutes, whiteSeconds));
      logger.info("Player Black Time: " +
              String.format("%02d:%02d", blackMinutes, blackSeconds));
    }
  }

  /**
   * Retrieves the current player's turn.
   *
   * @return The character representing the current player ('W' or 'B').
   */
  public char getPlayer() { return player; }

  /**
   * Updates the current player to a new player.
   *
   * @param newPlayer The new player character ('W' or 'B').
   */
  public void setPlayer(final char newPlayer) { this.player = newPlayer; }

  /**
   * Retrieves the game board associated with this game state.
   *
   * @return The current game board.
   */
  public Board getBoard() { return board; }

  /**
   * Retrieves the game historic associated with this game state.
   *
   * @return The current game historic.
   */
  public History getHist() { return history; }

  /**
   * Determines if a game is over.
   *
   * @return True if the game is over, otherwise false.
   */
  public boolean isGameOver() {
    return !board.canPlayerMove(GlobalData.getWhite()) ||
            !board.canPlayerMove(GlobalData.getBlack());
  }

  /**
   * Retrieves all legal moves for the current player.
   *
   * @return A list of legal moves.
   */
  public List<Move> getAllLegalMoves() {
    return moveGenerator.generateLegalMoves(this.player);
  }

  /**
   * Determines if a given move is legal for the current player.
   *
   * @param move The move to validate.
   * @return True if the move is legal, otherwise false.
   */
  public boolean isMoveLegal(final Move move) {
    return getAllLegalMoves().contains(move);
  }

  /**
   * Applies a move to the board and switches to the next player.
   *
   * @param move The move to apply.
   */
  public void applyMove(final Move move) {
    if (isMoveLegal(move)) {
      moveHandler.executeMove(move);
      switchPlayer();
    } else {
      throw new IllegalArgumentException("Illegal move " +
              move.getBeginToString() + " " +
              move.getDestinationToString());
    }
  }

  /**
   * Switches the active player after a move.
   */
  public void switchPlayer() {
    this.player = (this.player == GlobalData.getWhite())
            ? GlobalData.getBlack()
            : GlobalData.getWhite();
  }

  /**
   * Clones the current game state to create a deep copy.
   *
   * @return A new GameState object with copied board and player data.
   * @throws CloneNotSupportedException if cloning is not supported.
   */
  @Override
  public GameState clone() throws CloneNotSupportedException {
    final GameState clonedState = (GameState)super.clone();
    clonedState.player = this.player;
    clonedState.board = this.board.clone();
    clonedState.moveGenerator = new LegalMoveGenerator(clonedState.board);
    clonedState.moveHandler = new MoveHandler(clonedState.board);
    return clonedState;
  }

  /**
   * Fills all empty squares on the board with arrows,
   * thus forcing the end of the game.
   */
  public void setGameOver() {
    final int size = board.getSize();
    for (int row = 0; row < size; row++) {
      for (int col = 0; col < size; col++) {
        if (translate(col, row) == GlobalData.getEmpty()) {
          board.getArrowBitboard().toggleSquare(row, col);
        }
      }
    }
  }

  /**
   * Translates board coordinates into the corresponding character
   * representation.
   *
   * @param width The column index of the board.
   * @param height The row index of the board.
   * @return The character representing the content of the square.
   */
  public char translate(final int width, final int height) {
    char result = GlobalData.getEmpty(); // Default empty value

    if (board.getBlackBitboard().isSquareOne(height, width)) {
      result = GlobalData.getBlack();
    } else if (board.getArrowBitboard().isSquareOne(height, width)) {
      result = GlobalData.getArrow();
    } else if (board.getWhiteBitboard().isSquareOne(height, width)) {
      result = GlobalData.getWhite();
    }

    return result;
  }

  /**
   * Prints the current board state to the terminal.
   * This method generates a formatted string
   * representation of the board and logs it using the configured logger.
   */
  public void printBoard() {
    final int size = board.getSize();
    final StringBuilder boardRep = new StringBuilder(24);

    boardRep.append("\n   ");
    for (int c = 65; c < 65 + size; c++) {
      boardRep.append(String.format(" %c", (char)c));
    }

    for (int height = 0; height < size; height++) {
      boardRep.append(String.valueOf('\n'))
              .append(height > 9 ? height + " |" : " " + height + " |");
      for (int width = 0; width < size; width++) {
        final char character = translate(width, height);
        boardRep.append(String.valueOf(character)).append(String.valueOf('|'));
      }
      boardRep.append(String.valueOf(' ')).append(height);
    }

    boardRep.append("\n   ");
    for (int c = 65; c < 65 + size; c++) {
      boardRep.append(String.format(" %c", (char)c));
    }
    boardRep.append(String.valueOf('\n'));

    if (logger.isLoggable(Level.INFO)) {
      logger.info(boardRep.toString());
    }
  }

  /**
   * Undo the last move
   */
  public void undo() {
    final Move move = history.undo();
    if (move == null) {
      logger.info("There is nothing in the historic");
      return;
    }
    this.player = moveHandler.cancelMove(move);
  }

  /**
   * Redo a move
   */
  public void redo() {
    final Move move = history.redo();
    if (move == null) {
      logger.info("There is nothing to redo");
      return;
    }
    moveHandler.executeMove(move);
    this.player = (move.getPlayer() == GlobalData.getWhite())
            ? GlobalData.getBlack()
            : GlobalData.getWhite();
  }

  /**
   * Simulates the movement of a queen (Amazon) on the board for the current player.
   * It clears the queen's current position and sets the new position on the bitboard.
   *
   * @param from the starting coordinates of the queen
   * @param to the target coordinates of the queen
   */
  public void simulateQueenMove(final Pair<Integer, Integer> from,
                                final Pair<Integer, Integer> to) {
    if (player == GlobalData.getWhite()) {
      board.getWhiteBitboard().clearSquare(from.first(), from.first());
      board.getWhiteBitboard().toggleSquare(to.first(), to.second());
    } else if (player == GlobalData.getBlack()) {
      board.getBlackBitboard().clearSquare(from.first(), from.second());
      board.getBlackBitboard().toggleSquare(to.first(), to.second());
    }
  }

  /**
   * Retrieves the list of all Amazon positions for a given player on the board.
   * Each position is represented as a pair of column (character) and row (integer).
   *
   * @param player the character representing the player (e.g., 'W' or 'B')
   * @return a list of pairs representing the Amazon positions
   */
  public List<Pair<Character, Integer>> getAmazonPositions(final char player) {
    final List<Pair<Character, Integer>> positions = new ArrayList<>();
    final int size = board.getSize();

    for (int row = 0; row < size; row++) {
      for (int col = 0; col < size; col++) {
        if (translate(col, row) == player) {
          positions.add(new Pair<>((char) col, row));
        }
      }
    }
    return positions;
  }

  /**
   * Gets all reachable squares from a given amazon position using queen-like
   * moves.
   *
   * @param from The starting position (column as char, row as int).
   * @return A set of reachable positions.
   */
  public Set<Pair<Character, Integer>>
  getReachableSquares(final Pair<Character, Integer> from) {
    final Set<Pair<Character, Integer>> reachable = new HashSet<>();

    final int[][] directions = {
            {-1, 0},  {1, 0},  {0, -1}, {0, 1}, // N, S, W, E
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}  // diagonals
    };

    final int startCol = from.first();
    final int startRow = from.second();

    for (final int[] dir : directions) {
      int col = startCol + dir[1];
      int row = startRow + dir[0];

      while (board.isInBoard(row, col) &&
              translate(col, row) == GlobalData.getEmpty()) {
        reachable.add(new Pair<>((char)col, row));
        col += dir[1];
        row += dir[0];
      }
    }

    return reachable;
  }

  /**
   * Resets the game state to a new initial state with the same board size.
   * Useful for restarting the game without creating a new GameState instance.
   */
  public void reset() {
    // Recréer un plateau de la même taille
    final int size = this.board.getSize();
    this.board = new Board(size);

    // Réinitialiser les composants dépendants du board
    this.moveHandler = new MoveHandler(this.board);
    this.moveGenerator = new LegalMoveGenerator(this.board);

    // Réinitialiser le joueur et l'historique
    this.player = GlobalData.getWhite();
    this.history.clear();

    // Réinitialiser le timer
    if (this.timer != null) {
      this.timer.cancel();
      this.timer = null;
    }

    this.whiteMinutes = 0;
    this.whiteSeconds = 0;
    this.blackMinutes = 0;
    this.blackSeconds = 0;

    // Marquer le jeu comme non terminé
    this.gameEnded = false;
  }
}

