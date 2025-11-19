package project;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class GlobalDataTest {

    @Test
    public void getBoardSizeTest() {
        assertEquals(GlobalData.getMaxBoardSize(), 11);
        assertEquals(GlobalData.getMinBoardSize(), 4);
    }

    @Test
    public void getCharacterTest() {
        assertEquals(GlobalData.getBlack(), 'B');
        assertEquals(GlobalData.getWhite(), 'W');
        assertEquals(GlobalData.getArrow(), 'x');
        assertEquals(GlobalData.getEmpty(), ' ');
        assertEquals(GlobalData.getAuto(), 'A');
    }

    @Test
    public void getCommandTest() {
        assertEquals(GlobalData.getHelpCommand(), "help");
        assertEquals(GlobalData.getSaveCommand(), "save");
        assertEquals(GlobalData.getQuitCommand(), "q");
    }
}
