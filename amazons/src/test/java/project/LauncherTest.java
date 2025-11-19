package project;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import java.util.logging.Logger;
import static org.testng.Assert.*;

public class LauncherTest {

    private static final Logger LOGGER = Logger.getLogger(LauncherTest.class.getName());

    @BeforeMethod
    public void setUp() {
        resetLauncherState();
    }

    @AfterMethod
    public void tearDown() {
        resetLauncherState();
    }

    private void resetLauncherState() {
        try {
            java.lang.reflect.Field boardSizeField = Launcher.class.getDeclaredField("boardSize");
            boardSizeField.setAccessible(true);
            boardSizeField.set(null, 10);

            java.lang.reflect.Field gameStateField = Launcher.class.getDeclaredField("gameState");
            gameStateField.setAccessible(true);
            gameStateField.set(null, null);

            java.lang.reflect.Field aiModeField = Launcher.class.getDeclaredField("aiMode");
            aiModeField.setAccessible(true);
            aiModeField.set(null, false);
        } catch (Exception e) {
            LOGGER.severe("Error resetting Launcher state: " + e.getMessage());
        }
    }

    @Test
    public void testFlagList_VerboseMode() {
        Launcher.flagList("-v");
        assertTrue(getBooleanField("verboseMode"), "Verbose mode should be enabled");
    }

    @Test
    public void testFlagList_DebugMode() {
        Launcher.flagList("-d");
        assertTrue(getBooleanField("debugMode"), "Debug mode should be enabled");
    }

    @Test
    public void testFlagList_SetBoardSizeValid() {
        Launcher.flagList("-n", "7");
        assertEquals(getIntField("boardSize"), 7, "Board size should be set to 7");
    }

    @Test
    public void testFlagList_SetBoardSizeInvalid() {
        Launcher.flagList("-n", "20");
        assertEquals(getIntField("boardSize"), 10, "Invalid board size should default to 10");
    }

    @Test
    public void testFlagList_EnableAiMode() {
        Launcher.flagList("-a", "B");
        assertTrue(getBooleanField("aiMode"), "AI mode should be enabled");
        assertEquals(getCharField("aiColor"), 'B', "AI color should be set to 'B'");
    }

    @Test
    public void testFlagList_SetAiDepthValid() {
        Launcher.flagList("--ai-depth", "4");
        assertEquals(getIntField("aiDepth"), 4, "AI depth should be set to 4");
    }

    @Test
    public void testFlagList_SetAiDepthInvalid() {
        Launcher.flagList("--ai-depth", "abc");
        assertEquals(getIntField("aiDepth"), 2, "Invalid AI depth should default to 2");
    }

    @Test
    public void testFlagList_SetAiTimeValid() {
        Launcher.flagList("--ai-time", "3.5");
        assertEquals(getDoubleField("aiTime"), 3.5, "AI time should be set to 3.5");
    }

    @Test
    public void testFlagList_SetAiTimeInvalid() {
        Launcher.flagList("--ai-time", "xyz");
        assertEquals(getDoubleField("aiTime"), 5.0, "Invalid AI time should default to 5.0");
    }

    @Test
    public void testFlagList_UnknownArgument() {
        Launcher.flagList("--unknown");
        // Juste vérifier que le programme ne plante pas
    }

    @Test
    public void testMain_NoArgs_DefaultGame() {
        Launcher.main(new String[]{"-test"});
        assertNotNull(getObjectField("gameState"), "Game state should be initialized");
    }

    @Test
    public void testMain_AiMode_Enabled() {
        Launcher.main(new String[]{"-a", "W", "-test"});
        assertTrue(getBooleanField("aiMode"), "AI mode should be enabled");
    }

    @Test
    public void testMain_LoadGame() {
        Launcher.main(new String[]{"-c", "testSaveFile", "-test"});
        assertNotNull(getObjectField("gameState"), "Game state should be loaded or initialized");
    }

    private boolean getBooleanField(String fieldName) {
        try {
            java.lang.reflect.Field field = Launcher.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (Boolean) field.get(null);
        } catch (Exception e) {
            fail("Error accessing boolean field: " + fieldName);
            return false;
        }
    }

    private int getIntField(String fieldName) {
        try {
            java.lang.reflect.Field field = Launcher.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getInt(null);
        } catch (Exception e) {
            fail("Error accessing int field: " + fieldName);
            return -1;
        }
    }

    private double getDoubleField(String fieldName) {
        try {
            java.lang.reflect.Field field = Launcher.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getDouble(null);
        } catch (Exception e) {
            fail("Error accessing double field: " + fieldName);
            return -1;
        }
    }

    private char getCharField(String fieldName) {
        try {
            java.lang.reflect.Field field = Launcher.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getChar(null);
        } catch (Exception e) {
            fail("Error accessing char field: " + fieldName);
            return '\0';
        }
    }

    private Object getObjectField(String fieldName) {
        try {
            java.lang.reflect.Field field = Launcher.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(null);
        } catch (Exception e) {
            fail("Error accessing object field: " + fieldName);
            return null;
        }
    }
}
