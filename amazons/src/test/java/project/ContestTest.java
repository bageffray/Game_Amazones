package project;

import project.board_management.Board;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static org.junit.jupiter.api.Assertions.*;


public class ContestTest {

    private Contest contest;
    private GameState dummyGameState;

    @BeforeMethod
    void setUp() {
        dummyGameState = new GameState(new Board(10));
        contest = new Contest(dummyGameState, "test_file.txt");
    }

    @Test
    void testIsContestMode_ReturnsTrue() {
        assertTrue(contest.isContestMode(), "Contest mode should be true by default.");
    }

    @Test
    void testGetFileName_ReturnsCorrectFileName() {
        assertEquals("test_file.txt", contest.getFileName(), "File name should match the one provided.");
    }
}