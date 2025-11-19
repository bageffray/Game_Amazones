package project.ai;

import mockit.Mock;
import mockit.MockUp;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import project.*;
import project.board_management.Board;

import java.io.*;
import java.util.logging.*;

import static org.testng.Assert.*;

public class AiInterfaceGameTest {

    private GameState gameState;
    private Logger logger;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

    @BeforeMethod
    public void setUp() {
        Board board = new Board(4);
        gameState = new GameState(board);
        logger = ConfigureLogger.getLogger();
        System.setOut(new PrintStream(outputStreamCaptor)); // Capture System.out
    }

    @DataProvider(name = "aiMode")
    public Object[][] aiMode() {
        return new Object[][]{{"random"}, {"ab"}};
    }

    @Test(dataProvider = "aiMode")
    public void testGamePlayerQuits(String mode) throws Exception {
        new MockUp<System>() {
            @Mock
            public void exit(int value) {
                throw new RuntimeException(String.valueOf(value));
            }
        };
        // Simule un joueur qui entre "q" pour quitter
        String simulatedInput = "q\n";
        InputStream stdin = System.in;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        // Vérifie que le jeu s'est bien terminé
        assertThrows(RuntimeException.class, () ->
                AiGame.game(gameState, false, false, GlobalData.getBlack(), mode, 3, "basic", 5.0, false, null, false,0));
        // Réinitialise System.in
        System.setIn(stdin);
    }

    @Test(dataProvider = "aiMode")
    public void testGameAutoAITurn(String mode) throws Exception {
        new MockUp<System>() {
            @Mock
            public void exit(int value) {
                throw new RuntimeException(String.valueOf(value));
            }
        };

        setupInput("\nq\n"); // Entrée pour l'IA, puis "q" pour quitter
        setupLogger();

        assertThrows(RuntimeException.class, () ->
                AiGame.game(gameState, false, false, GlobalData.getAuto(), mode, 3, "basic", 5.0, false, null, false, 0));
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("AI turn"), "L'IA doit avoir joué son tour.");
    }


    @Test(dataProvider = "aiMode")
    public void testGamePlayerMove(String mode) throws Exception {
        new MockUp<System>() {
            @Mock
            public void exit(int value) {
                throw new RuntimeException(String.valueOf(value));
            }
        };

        setupInput("a3-a2 b3\nq\n");
        setupLogger();

        assertThrows(RuntimeException.class, () ->
                AiGame.game(gameState, false, false, GlobalData.getWhite(), mode, 3, "basic", 5.0, false, null, false, 0));
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Enter a command"), "Le jeu doit demander une entrée au joueur.");
        assertTrue(output.contains("AI turn"), "Après le coup du joueur, l'IA doit jouer son tour.");
    }

    @Test(dataProvider = "aiMode")
    public void testGamePlayerCommand(String mode) throws Exception {
        new MockUp<System>() {
            @Mock
            public void exit(int value) {
                throw new RuntimeException(String.valueOf(value));
            }
        };
        // AI VS PLAYER
        setupInput("help\nsave\nmyfile\nq\n");
        setupLogger();

        assertThrows(RuntimeException.class, () ->
                AiGame.game(gameState, false, false, GlobalData.getWhite(), mode, 3, "basic", 5.0, false, null, false,0));


        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Enter a command"), "Le jeu doit demander une entrée au joueur.");
        assertTrue(output.contains("To do a move"), "Après la commande help, le message d'aide doit s'afficher");
        assertTrue(output.contains("Save name:"), "Après la commande save, le nom du fichier est demandé");

        // AI VS AI
        setupInput("help\nsave\nmyfile\nq\n");
        setupLogger();

        assertThrows(RuntimeException.class, () ->
                AiGame.game(gameState, false, false, GlobalData.getAuto(), mode, 3, "basic", 5.0, false, null, false,0));
        output = outputStreamCaptor.toString();
        assertTrue(output.contains("Enter a command"), "Le jeu doit demander une entrée au joueur.");
        assertTrue(output.contains("To do a move"), "Après la commande help, le message d'aide doit s'afficher");
        assertTrue(output.contains("Save name:"), "Après la commande save, le nom du fichier est demandé");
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

    private void setupInput(String simulatedInput) {
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes())); // Simule l'entrée
    }

}
