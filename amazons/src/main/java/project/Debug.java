package project;

import project.board_management.Bitboard;
import project.board_management.Board;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The Debug class is responsible for handling debugging-related print.
 * It maintains a reference to a Board object
 * and a Logger instance to log debug information.
 */
public class Debug {

  /** The game board associated with this debug instance. */
  private final Board board;

  /** Logger instance for logging debugging information. */
  private final Logger logger;

  /**
   * Constructs a Debug instance with a given Board and Logger.
   *
   * @param board  The board to be monitored or debugged.
   * @param logger The logger used to log debug messages.
   */
  public Debug(final Board board, final Logger logger) {
    this.board = board;
    this.logger = logger;
  }

  /**
   * This function is used as an auxiliary function to print_bitboard
   * @param width    the width of the demanded square
   * @param height   the height of the demanded square
   * @param bitboard the bitboard of the square you want to know
   * @return return a char of 1 if there is something on the square and ' ' if
   *         there isn't
   */
  private char translateBitboard(final int width, final int height, final Bitboard bitboard) {
    return bitboard.isSquareEmpty(width, height) ? ' ' : '1';
  }

  /**
   * Print the demanded bitboard
   *
   * @param bitboard the bitboard you want to print
   */
  private void printBitboard(final Bitboard bitboard) {
    final int size = board.getSize();
    final StringBuilder boardRep = new StringBuilder(24);

    // Top column labels
    boardRep.append("\n   ");
    for (int c = 65; c < 65 + size; c++) {
      boardRep.append(String.format(" %c", (char) c));
    }

    // Board rows with row labels
    for (int height = 0; height < size; height++) {
      boardRep.append(String.valueOf('\n')).append(height > 9 ? height + " |" : " " + height + " |");
      for (int width = 0; width < size; width++) {
        final char character = translateBitboard(width, height, bitboard);
        boardRep.append(String.valueOf(character)).append(String.valueOf('|'));
      }
      boardRep.append(String.valueOf(' ')).append(height);
    }

    // Bottom column labels
    boardRep.append("\n   ");
    for (int c = 65; c < 65 + size; c++) {
      boardRep.append(String.format(" %c", (char) c));
    }
    boardRep.append(String.valueOf('\n'));

    // Log the final board representation
    if (logger.isLoggable(Level.INFO)) {
      logger.info(boardRep.toString());
    }
  }

  /**
   * Will print in command line the bitboards for debug
   */
  public void printDebug() {
    logger.info("\nBitboard of the arrow : ");
    printBitboard(board.getArrowBitboard());
    logger.info("\nBitboard of the white queens: ");
    printBitboard(board.getWhiteBitboard());
    logger.info("\nBitboard of the black queens: ");
    printBitboard(board.getBlackBitboard());
    logger.info("\nBitboard of ever piece: ");
    printBitboard(board.getAllBitboard());
  }
}
