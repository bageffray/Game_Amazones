package project;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.internal.collections.Pair;

import project.board_management.Board;

/**
 * The {@code Save} class provides saving utility
 * that allows to save and load games from txt files.
 */
public final class SaveGame {
  /** Logger instance for logging game state-related information. */
  private static final Logger LOGGER = ConfigureLogger.getLogger();

  private SaveGame() {}

  /**
   * Translate a Bitboard into character
   * @param width width of the bitboard case.
   * @param height height of the bitboard case.
   * @param gameState The current state of the game to save.
   * @return the char at width, height.
   */
  public static char translateBitboardToChar(final int height, final int width,
                                             final GameState gameState) {
    if (gameState.getBoard().getAllBitboard().isSquareOne(width, height)) {
      if (gameState.getBoard().getBlackBitboard().isSquareOne(width, height)) {
        return GlobalData.getBlack();
      } else if (gameState.getBoard().getWhiteBitboard().isSquareOne(width,
              height)) {
        return GlobalData.getWhite();
      } else {
        return GlobalData.getArrow();
      }
    } else {
      return '_';
    }
  }

  /**
   * Saves the current game state to a file.
   *
   * @param file The file to save the game state to.
   * @param gameState The current state of the game to save.
   */
  public static void saveGame(final File file, final GameState gameState,
                              final SaveMetadata metadata) {
    final int size = gameState.getBoard().getSize();
    try (BufferedWriter writer =
                 Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
      if (metadata != null) {
        writer.write("#META " + metadata.getWhitePlayerName() + ";" +
                metadata.getBlackPlayerName() + "\n");
      }
      writer.write(gameState.getPlayer() + "\n");
      for (int height = 0; height < size; height++) {
        for (int width = 0; width < size; width++) {
          final char character =
                  translateBitboardToChar(width, height, gameState);
          writer.write(character);
        }
        writer.write("\n");
      }
      final History history = gameState.getHist();
      Pair<Move, Move> pair;
      Move firtsMove;
      Move secondMove;
      for (int index = 1; index <= ((history.size() / 2) + history.size() % 2);
           index++) { // write the
        // historic in
        // the save
        // file (for
        // all the
        // pairs + one
        // alone if
        // there is one
        // alone )
        pair = history.getTurn(index);
        firtsMove = history.getFirstMove(pair);
        secondMove = history.getSecondMove(pair);
        writer.write(index +
                ". "); // write the index of the historic
        writer.write(
                gameState.getHist().moveToString(firtsMove)); // write W move
        writer.write("  ");
        writer.write(
                gameState.getHist().moveToString(secondMove)); // write B move
        writer.write("\n");
      }
    } catch (IOException e) {
      if (LOGGER.isLoggable(Level.SEVERE)) {
        LOGGER.severe("Error while saving the game: " + e.getMessage());
      }
    }
  }

  /**
   * load a game from a file
   *
   * @param file of the game
   * @return if possible return the game state of the file othewise a basic game
   */
  public static Pair<GameState, SaveMetadata> loadGame(final File file) {
    int nbline = 1;
    final Board baseBoard = new Board(10);
    final Board compareBoard;
    final GameState baseGs = new GameState(baseBoard);
    SaveMetadata metadata =
            new SaveMetadata("Player 1", "Player 2"); // valeurs par défaut
    try (BufferedReader reader =
                 Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {

      final String firstLine = reader.readLine();
      final char currentPlayer;

      if (firstLine.startsWith("#META")) {
        // Format GUI : lire les noms des joueurs
        final String[] names = firstLine.substring(6).split(";");
        metadata = new SaveMetadata(names[0], names[1]);

        // ligne suivante = joueur courant
        final String playerLine = reader.readLine();
        nbline++;
        currentPlayer = playerLine.charAt(0);

      } else {
        // Format console
        metadata = new SaveMetadata("Player 1", "Player 2"); // fallback
        currentPlayer = firstLine.charAt(0);
      }

      final String firstLineBoard = reader.readLine();
      final int size = firstLineBoard.length();
      final Board board = new Board(size);
      board.clearBoard();
      for (int height = 0; height < size; height++) {
        nbline += 1;
        final String line = (height == 0) ? firstLineBoard : reader.readLine();
        for (int width = 0; width < size; width++) {
          final char character = line.charAt(width);
          switch (character) {
            case 'W':
              board.getWhiteBitboard().toggleSquare(height, width);
              board.getAllBitboard().toggleSquare(height, width);
              break;
            case 'B':
              board.getBlackBitboard().toggleSquare(height, width);
              board.getAllBitboard().toggleSquare(height, width);
              break;
            case 'x':
              board.getArrowBitboard().toggleSquare(height, width);
              board.getAllBitboard().toggleSquare(height, width);
              break;
            case '_':
              break; // Case vide, ne rien faire
            default:
              throw new IOException("Invalid character in save file: " +
                      character);
          }
        }
      }
      compareBoard = new Board(size);
      final GameState comparGameState = new GameState(compareBoard);
      final GameState gameState = new GameState(board);
      String line;
      final String regex =
              "^(?:[0-9]|[1-9][0-9])\\. ([A-Z] [a-z](?:10|[0-9])-[a-z](?:10|[0-9]) [a-z](?:10|[0-9]))  ((?:[A-Z] [a-z](?:10|[0-9])-[a-z](?:10|[0-9]) [a-z](?:10|[0-9]))|)$";
      final String sRegex =
              "^(?:([A-Z]) ([a-z])(10|[0-9])-([a-z])(10|[0-9]) ([a-z])(10|[0-9]))$";
      final Pattern pattern = Pattern.compile(regex);
      final Pattern sPattern = Pattern.compile(sRegex);
      Matcher matcher;
      while ((line = reader.readLine()) != null) {
        nbline += 1;
        matcher = pattern.matcher(line);
        if (matcher.matches()) {
          final String moveWhite = matcher.group(1);
          final String moveBlack = matcher.group(2);
          final Matcher sWhite = sPattern.matcher(moveWhite);
          if (sWhite.matches()) {
            final Pair<Character, Integer> from = new Pair<>(
                    sWhite.group(2).charAt(0), Integer.parseInt(sWhite.group(3)));
            final Pair<Character, Integer> to = new Pair<>(
                    sWhite.group(4).charAt(0), Integer.parseInt(sWhite.group(5)));
            final Pair<Character, Integer> arrow = new Pair<>(
                    sWhite.group(6).charAt(0), Integer.parseInt(sWhite.group(7)));
            final Move move =
                    new Move(sWhite.group(1).charAt(0), from, to, arrow);
            gameState.getHist().addMove(move);
            try {
              comparGameState.applyMove(move);
            } catch (Exception e) {
              if (LOGGER.isLoggable(Level.WARNING)) {
                LOGGER.warning("There is an error with the save file at line " +
                        nbline + ", with the move " + moveWhite +
                        ", we will load a basic game");
              }
              return new Pair<>(baseGs, metadata);
            }
          }
          if (moveBlack != null) {
            final Matcher sBlack = sPattern.matcher(moveBlack);
            if (sBlack.matches()) {
              final Pair<Character, Integer> from = new Pair<>(
                      sBlack.group(2).charAt(0), Integer.parseInt(sBlack.group(3)));
              final Pair<Character, Integer> to = new Pair<>(
                      sBlack.group(4).charAt(0), Integer.parseInt(sBlack.group(5)));
              final Pair<Character, Integer> arrow = new Pair<>(
                      sBlack.group(6).charAt(0), Integer.parseInt(sBlack.group(7)));
              final Move move =
                      new Move(sBlack.group(1).charAt(0), from, to, arrow);
              gameState.getHist().addMove(move);
              try {
                comparGameState.applyMove(move);
              } catch (Exception e) {
                if (LOGGER.isLoggable(Level.WARNING)) {
                  LOGGER.warning(
                          "There is an error with the save file at line " + nbline +
                                  ", with the move " + moveBlack +
                                  ", we will load a basic game");
                }
                return new Pair<>(baseGs, metadata);
              }
            }
          }
        } else {
          if (LOGGER.isLoggable(Level.WARNING)) {
            LOGGER.warning("There is an error with the save file at line " +
                    nbline + ", we will load a basic game");
          }
          return new Pair<>(baseGs, metadata);
        }
      }

      if (!board.equals(compareBoard)) {
        if (LOGGER.isLoggable(Level.WARNING)) {
          LOGGER.warning(
                  "There is an error with the save file, the historic does not match with the board, we will load a basic game");
        }

        return new Pair<>(baseGs, metadata);
      }
      if (currentPlayer != comparGameState.getPlayer()) {
        if (LOGGER.isLoggable(Level.WARNING)) {
          LOGGER.warning(
                  "There is an error with the save file, the player does not match, we will load a basic game");
        }

        return new Pair<>(baseGs, metadata);
      }
      gameState.setPlayer(currentPlayer);
      return new Pair<>(gameState, metadata);
    } catch (

            IOException e) {
      if (LOGGER.isLoggable(Level.WARNING)) {
        LOGGER.warning("There is an error with the save file at line " +
                nbline + ", we will load a basic game");
      }
      return new Pair<>(baseGs, metadata);
    }
  }
}
