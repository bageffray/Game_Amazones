package project;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;
import org.testng.internal.collections.Pair;

import project.board_management.Board;

public class SaveGameTest {
        private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

        @Test
        public void TestTranslateBitboardToCharBasic() {

                Board board = new Board(6);
                GameState gs = new GameState(board);

                assertEquals('_', SaveGame.translateBitboardToChar(0, 0, gs)); // Empty square
                assertEquals('W', SaveGame.translateBitboardToChar(0, 1, gs)); // white queen
                assertEquals('B', SaveGame.translateBitboardToChar(4, 5, gs)); // Black queen


                gs.applyMove(new Move(GlobalData.getWhite(), new Pair<>('b', 0), new Pair<>('c', 0),
                                new Pair<>('a', 0)));

                assertEquals('x', SaveGame.translateBitboardToChar(0, 0, gs)); // Arrow
        }

        @Test
        public void TestSaveBasic() {
                Board board = new Board(6);
                GameState gameState = new GameState(board);

                gameState.applyMove(new Move(GlobalData.getWhite(), new Pair<>('b', 0),
                                new Pair<>('c', 0), new Pair<>('d', 0)));
                gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair<>('b', 0),
                                new Pair<>('c', 0), new Pair<>('d', 0)));
                gameState.applyMove(new Move(GlobalData.getBlack(), new Pair<>('b', 5),
                                new Pair<>('c', 5), new Pair<>('d', 5)));
                gameState.getHist().addMove(new Move(GlobalData.getBlack(), new Pair<>('b', 5),
                                new Pair<>('c', 5), new Pair<>('d', 5)));

                gameState.applyMove(new Move(GlobalData.getWhite(), new Pair<>('f', 1),
                                new Pair<>('f', 2), new Pair<>('f', 3)));
                gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair<>('f', 1),
                                new Pair<>('f', 2), new Pair<>('f', 3)));
                gameState.applyMove(new Move(GlobalData.getBlack(), new Pair<>('e', 5),
                                new Pair<>('e', 4), new Pair<>('d', 4)));
                gameState.getHist().addMove(new Move(GlobalData.getBlack(), new Pair<>('e', 5),
                                new Pair<>('e', 4), new Pair<>('d', 4)));

                File saveFile = new File("src/main/java/com/save/" + "TestSaveBasic" + ".txt");
                SaveGame.saveGame(saveFile, gameState, null);

                BufferedReader reader;
                try {
                        reader = new BufferedReader(new FileReader(saveFile));
                        try {
                                assertEquals("W", reader.readLine());
                                assertEquals("__WxW_", reader.readLine());
                                assertEquals("W_____", reader.readLine());
                                assertEquals("_____W", reader.readLine());
                                assertEquals("_____x", reader.readLine());
                                assertEquals("B__xBB", reader.readLine());
                                assertEquals("__Bx__", reader.readLine());
                                assertEquals("1. W b0-c0 d0  B b5-c5 d5", reader.readLine());
                                assertEquals("2. W f1-f2 f3  B e5-e4 d4", reader.readLine());

                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                } catch (FileNotFoundException e) {
                        e.printStackTrace();
                }
        }

        @Test
        public void TestLoadBasic() {
                Board board = new Board(6);
                GameState gameState = new GameState(board);

                gameState.applyMove(new Move(GlobalData.getWhite(), new Pair<>('b', 0),
                                new Pair<>('c', 0), new Pair<>('d', 0)));
                gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair<>('b', 0),
                                new Pair<>('c', 0), new Pair<>('d', 0)));
                gameState.applyMove(new Move(GlobalData.getBlack(), new Pair<>('b', 5),
                                new Pair<>('c', 5), new Pair<>('d', 5)));
                gameState.getHist().addMove(new Move(GlobalData.getBlack(), new Pair<>('b', 5),
                                new Pair<>('c', 5), new Pair<>('d', 5)));

                gameState.applyMove(new Move(GlobalData.getWhite(), new Pair<>('f', 1),
                                new Pair<>('f', 2), new Pair<>('f', 3)));
                gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair<>('f', 1),
                                new Pair<>('f', 2), new Pair<>('f', 3)));
                gameState.applyMove(new Move(GlobalData.getBlack(), new Pair<>('e', 5),
                                new Pair<>('e', 4), new Pair<>('d', 4)));
                gameState.getHist().addMove(new Move(GlobalData.getBlack(), new Pair<>('e', 5),
                                new Pair<>('e', 4), new Pair<>('d', 4)));

                File saveFile = new File("src/main/java/com/save/" + "TestSaveBasic" + ".txt");
                SaveGame.saveGame(saveFile, gameState, null);



                GameState gs = SaveGame.loadGame(saveFile).first();
                gs.printBoard();
                gameState.printBoard();
                assertTrue(gameState.getBoard().equals(gs.getBoard()));
                assertEquals(gameState.getPlayer(),  gs.getPlayer());

                for (int index = 1; index < gs.getHist().size()/2 + gs.getHist().size()%2; index++) {
                        Pair <Move, Move> pairGs = gs.getHist().getTurn(index);
                        Pair <Move, Move> pairGameState = gameState.getHist().getTurn(index);

                        assertEquals(gs.getHist().moveToString(pairGs.first()),
                                        gameState.getHist().moveToString(pairGameState.first()));

                        assertEquals(gs.getHist().moveToString(pairGs.second()),
                                        gameState.getHist().moveToString(pairGameState.second()));
                }
        }

        @Test
        public void TestLoadWrongHist() {
                File saveFile = new File("src/main/java/com/save/" + "TestLoadWrongHist" + ".txt");
                Board compareBoard = new Board(10);
                setupLogger();

                GameState gs = SaveGame.loadGame(saveFile).first();

                assertTrue(outputStreamCaptor.toString().contains(
                                "There is an error with the save file, the historic does not match with the board, we will load a basic game\n"));

                assertTrue(gs.getBoard().equals(compareBoard));
                assertEquals('W', gs.getPlayer());
        }

        @Test
        public void TestLoadWrongBoard() {
                File saveFile = new File("src/main/java/com/save/" + "TestLoadWrongBoard" + ".txt");
                Board compareBoard = new Board(10);
                setupLogger();

                GameState gs = SaveGame.loadGame(saveFile).first();

                assertTrue(outputStreamCaptor.toString().contains(
                                "There is an error with the save file, the historic does not match with the board, we will load a basic game\n"));

                assertTrue(gs.getBoard().equals(compareBoard));
                assertEquals('W', gs.getPlayer());
        }

        @Test
        public void TestLoadBadMove() {
                File saveFile = new File("src/main/java/com/save/" + "TestLoadBadMove" + ".txt");
                Board compareBoard = new Board(10);
                setupLogger();

                GameState gs = SaveGame.loadGame(saveFile).first();

                assertTrue(outputStreamCaptor.toString().contains("There is an error with the save file at line 12, with the move B a6-z7 a8, we will load a basic game\n"));

                assertTrue(gs.getBoard().equals(compareBoard));
                assertEquals('W', gs.getPlayer());
        }

        @Test
        public void TestLoadMoveCantCatch() {
                File saveFile = new File("src/main/java/com/save/" + "TestLoadMoveCantCatch" + ".txt");
                Board compareBoard = new Board(10);
                setupLogger();

                GameState gs = SaveGame.loadGame(saveFile).first();

                assertTrue(outputStreamCaptor.toString().contains(
                                "There is an error with the save file at line 13, we will load a basic game"));

                assertTrue(gs.getBoard().equals(compareBoard));
                assertEquals('W', gs.getPlayer());
        }

        private void setupLogger() {
                System.setOut(new PrintStream(outputStreamCaptor));
                Logger logger = ConfigureLogger.getLogger();
                logger.setUseParentHandlers(false);

                Handler testHandler = new ConfigureLogger.CustomConsoleHandler();
                testHandler.setFormatter(new SimpleFormatter() {
                        @Override
                        public String format(LogRecord record) {
                                return record.getMessage() + "\n";
                        }
                });
                ((ConfigureLogger.CustomConsoleHandler) testHandler).init(outputStreamCaptor);
                logger.addHandler(testHandler);
                logger.setLevel(Level.ALL);
        }
}
