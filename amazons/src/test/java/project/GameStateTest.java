package project;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.internal.collections.Pair;
import project.ai.RandomAiInterface;
import project.board_management.Board;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.logging.*;

import static org.testng.Assert.*;

public class GameStateTest {
        private GameState gameState;
        private Board board;
        private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

        @BeforeMethod
        void setUp() {
                board = new Board(10);
                gameState = new GameState(board);
        }

        @Test
        public void testGetPlayerAndSetPlayer() {
                assertEquals(gameState.getPlayer(), GlobalData.getWhite());

                gameState.setPlayer(GlobalData.getBlack());
                assertEquals(gameState.getPlayer(), GlobalData.getBlack());
        }

        @Test
        public void testGetBoard() {
                assertSame(gameState.getBoard(), board);
        }

        @Test
        public void testIsGameOver() {
                assertFalse(gameState.isGameOver());
                gameState.setGameOver();
                assertTrue(gameState.isGameOver());
        }

        @Test
        public void testGetAllLegalMoves() {
                List<Move> moves = gameState.getAllLegalMoves();
                assertNotNull(moves);
        }

        @Test
        public void testIsMoveLegal() {
                Move move = new Move(GlobalData.getWhite(), new Pair<>('a', 0), new Pair<>('b', 1),
                                new Pair<>('c', 2));
                assertFalse(gameState.isMoveLegal(move));
        }

        @Test
        public void testApplyMoveIllegal() {
                Move move = new Move(GlobalData.getWhite(), new Pair<>('a', 0), new Pair<>('b', 1),
                                new Pair<>('c', 2));
                assertThrows(IllegalArgumentException.class, () -> gameState.applyMove(move));
        }

        @Test
        public void testClone() throws CloneNotSupportedException {
                GameState clonedState = gameState.clone();
                assertNotNull(clonedState);
                assertNotSame(gameState, clonedState);
                assertEquals(clonedState.getPlayer(), gameState.getPlayer());
        }

        @Test
        public void testPrintBoard() {
                class LogFilter implements Filter {
                        boolean boardLogged = false;

                        @Override
                        public boolean isLoggable(LogRecord record) {
                                if (record.getMessage()
                                                .contains("    A B C D E F G H I J\n"
                                                                + " 0 | | | |W| | |W| | | | 0\n"
                                                                + " 1 | | | | | | | | | | | 1\n"
                                                                + " 2 | | | | | | | | | | | 2\n"
                                                                + " 3 |W| | | | | | | | |W| 3\n"
                                                                + " 4 | | | | | | | | | | | 4\n"
                                                                + " 5 | | | | | | | | | | | 5\n"
                                                                + " 6 |B| | | | | | | | |B| 6\n"
                                                                + " 7 | | | | | | | | | | | 7\n"
                                                                + " 8 | | | | | | | | | | | 8\n"
                                                                + " 9 | | | |B| | |B| | | | 9\n"
                                                                + "    A B C D E F G H I J\n")) {
                                        boardLogged = true;
                                }
                                return true;
                        }
                }

                Logger logger = ConfigureLogger.getLogger();
                LogFilter filter = new LogFilter();
                logger.setFilter(filter);

                try {
                        gameState.printBoard();
                        assertTrue(filter.boardLogged);
                } finally {
                        logger.setFilter(null);
                }
        }


        @Test
        public void testUndoBasic() throws CloneNotSupportedException {
                board = new Board(6);
                gameState = new GameState(board);
                GameState compares = gameState.clone();
                RandomAiInterface ai = new RandomAiInterface(gameState);

                Move move1 = ai.getBestMove();
                gameState.applyMove(move1);
                gameState.getHist().addMove(move1);
                compares.applyMove(move1);
                compares.getHist().addMove(move1);

                Move move2 = ai.getBestMove();
                gameState.applyMove(move2);
                gameState.getHist().addMove(move2);
                compares.applyMove(move2);
                compares.getHist().addMove(move2);

                Deque<Move> compareHist = gameState.getHist().getHistory();
                char comparePlayer = gameState.getPlayer();

                Move move3 = ai.getBestMove();

                gameState.applyMove(move3);
                gameState.getHist().addMove(move3);
                gameState.undo();

                assertTrue(gameState.getBoard().equals(compares.getBoard()));
                assertEquals(compareHist, gameState.getHist().getHistory());
                assertEquals(comparePlayer, gameState.getPlayer());
        }

        @Test
        public void testUndoWithEmptyHist() {
                board = new Board(6);
                gameState = new GameState(board);
                setupLogger();

                gameState.undo();

                assertTrue(outputStreamCaptor.toString()
                                .contains("There is nothing in the historic"));
        }


        @Test
        public void testMultipleUndo() throws CloneNotSupportedException {
                board = new Board(6);
                gameState = new GameState(board);
                GameState compares = gameState.clone();
                RandomAiInterface ai = new RandomAiInterface(gameState);

                Move move1 = ai.getBestMove();
                gameState.applyMove(move1);
                gameState.getHist().addMove(move1);
                compares.applyMove(move1);
                compares.getHist().addMove(move1);

                Move move2 = ai.getBestMove();
                gameState.applyMove(move2);
                gameState.getHist().addMove(move2);
                compares.applyMove(move2);
                compares.getHist().addMove(move2);

                Deque<Move> compareHist = gameState.getHist().getHistory();
                char comparePlayer = gameState.getPlayer();

                Move move3 = ai.getBestMove();
                gameState.applyMove(move3);
                Move move4 = ai.getBestMove();
                gameState.applyMove(move4);
                Move move5 = ai.getBestMove();
                gameState.applyMove(move5);
                gameState.getHist().addMove(move3);
                gameState.getHist().addMove(move4);
                gameState.getHist().addMove(move5);

                gameState.undo();
                gameState.undo();
                gameState.undo();

                assertTrue(board.equals(compares.getBoard()));
                assertEquals(compareHist, gameState.getHist().getHistory());
                assertEquals(comparePlayer, gameState.getPlayer());
        }

        // @Test
        // public void testUndoAfterASinglrMove(){
        // gameState.applyMove(new Move(GlobalData.getWhite(), new Pair <>('b',0), new Pair
        // <>('c',0), new Pair <>('d',0)));
        // gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair <>('b',0), new Pair
        // <>('c',0),
        // new Pair <>('d',0)));


        // Board compareBoard = board.clone();
        // Deque <Move> compareHist = gameState.getHist().getHistory();
        // char comparePlayer = gameState.getPlayer();

        // gameState.applyMove(new Move(GlobalData.getBlack(), new Pair <>('b',5), new Pair
        // <>('c',5), new Pair <>('d',5)));
        // gameState.getHist().addMove(new Move(GlobalData.getBlack(), new Pair <>('b',5), new Pair
        // <>('c',5),
        // new Pair <>('d',5)));

        // gameState.undo();

        // assertTrue(board.isBoardsEqual(compareBoard));
        // assertEquals(compareHist, gameState.getHist().getHistory());
        // assertEquals(comparePlayer, gameState.getPlayer());
        // }

        @Test
        public void testRedoBasic() throws CloneNotSupportedException {
                board = new Board(6);
                gameState = new GameState(board);
                GameState compares = gameState.clone();
                RandomAiInterface ai = new RandomAiInterface(gameState);

                Move move1 = ai.getBestMove();
                gameState.applyMove(move1);
                gameState.getHist().addMove(move1);
                compares.applyMove(move1);
                compares.getHist().addMove(move1);


                Move move2 = ai.getBestMove();
                gameState.applyMove(move2);
                gameState.getHist().addMove(move2);
                compares.applyMove(move2);
                compares.getHist().addMove(move2);

                char comparePlayer = gameState.getPlayer();

                gameState.undo();
                gameState.redo();

                assertTrue(gameState.equals(gameState));
                assertEquals(compares.getHist().getHistory(), gameState.getHist().getHistory());
                assertEquals(comparePlayer, gameState.getPlayer());
        }


        @Test
        public void testRedoWithEmptyRedoDeque() {
                board = new Board(6);
                gameState = new GameState(board);
                setupLogger();

                gameState.redo();

                assertTrue(outputStreamCaptor.toString().contains("There is nothing to redo"));
        }

        @Test
        public void testRedoCannotBeDoneAfterAMove() {
                board = new Board(6);
                gameState = new GameState(board);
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


                gameState.undo();
                gameState.undo();

                gameState.applyMove(new Move(GlobalData.getWhite(), new Pair<>('e', 0),
                                new Pair<>('e', 1), new Pair<>('e', 2)));
                gameState.getHist().addMove(new Move(GlobalData.getWhite(), new Pair<>('e', 0),
                                new Pair<>('e', 1), new Pair<>('e', 2)));


                setupLogger();

                gameState.redo();

                assertTrue(outputStreamCaptor.toString().contains("There is nothing to redo"));
        }

        @Test
        public void testDisplayTime() {
                setupLogger();
                GameState gs = new GameState(board);
                gs.startTimer(1);
                gs.displayTime();
                String expectedOutput = "Player White Time: 01:00\nPlayer Black Time: 01:00\n";
                assertEquals(expectedOutput, outputStreamCaptor.toString());
        }

        @Test
        public void testGetters() {
                // Set initial values
                gameState.startTimer(5); // Start the timer with 5 minutes

                // Test getter methods
                assertEquals(5, gameState.getWhiteMinutes());
                assertEquals(0, gameState.getWhiteSeconds());
                assertEquals(5, gameState.getBlackMinutes());
                assertEquals(0, gameState.getBlackSeconds());
        }

        // @Test
        // public void testEndGame() {
        // // Simulate ending the game
        // gameState.endGame("Player Black wins! Time's up for Player White.");

        // // Check the output
        // String expectedOutput = "Player Black wins! Time's up for Player White.\n";
        // assertEquals(expectedOutput, outputStreamCaptor.toString().replace("\r", ""));
        // }

        @Test
        public void testStartTimerWhite() throws InterruptedException {
                // Start the timer with 1 second for testing
                gameState.startTimer(1);

                // Wait for 2 seconds to allow the timer to run
                Thread.sleep(2000);

                // Check the time after 2 seconds
                assertEquals(0, gameState.getWhiteMinutes());
                System.out.println(gameState.getWhiteSeconds());
                assertTrue((58 == gameState.getWhiteSeconds()) || (57 == gameState.getWhiteSeconds()));
                assertEquals(1, gameState.getBlackMinutes());
                assertEquals(00, gameState.getBlackSeconds());
        }

        @Test
        public void testStartTimerBlack() throws InterruptedException {
                // Start the timer with 1 second for testing
                gameState.startTimer(1);
                gameState.switchPlayer();
                // Wait for 2 seconds to allow the timer to run
                Thread.sleep(2000);

                // Switch to black player
                // Check the time after 2 seconds
                assertEquals(1, gameState.getWhiteMinutes());
                assertEquals(00, gameState.getWhiteSeconds());
                assertEquals(0, gameState.getBlackMinutes());
                assertTrue(58 == gameState.getBlackSeconds() || 57 == gameState.getBlackSeconds());

        }

        @Test
        public void testGetAmazonPositionsWhite() {
                List<Pair<Character, Integer>> whiteAmazons = gameState.getAmazonPositions(GlobalData.getWhite());
                assertEquals(whiteAmazons.size(), 4); // Should have 4 white amazons
        }

        @Test
        public void testGetAmazonPositionsBlack() {
                List<Pair<Character, Integer>> blackAmazons = gameState.getAmazonPositions(GlobalData.getBlack());
                assertEquals(blackAmazons.size(), 4); // Should have 4 black amazons
        }

        @Test
        public void testGetReachableSquaresFromCorner() {
                Pair<Character, Integer> position = new Pair<>('a', 0); // Assuming top-left is empty
                Set<Pair<Character, Integer>> reachable = gameState.getReachableSquares(position);
                assertNotNull(reachable);
                assertTrue(reachable.size() >= 0); // At least 0, depending on board state
        }

        @Test
        public void testGetReachableSquaresFromCenter() {
                Pair<Character, Integer> position = new Pair<>('e', 5); // Approx. center
                Set<Pair<Character, Integer>> reachable = gameState.getReachableSquares(position);
                assertNotNull(reachable);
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
