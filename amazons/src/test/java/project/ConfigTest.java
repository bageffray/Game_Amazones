package project;



import org.junit.jupiter.api.*;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.logging.*;
import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;


public class ConfigTest {

    private static final String TEST_FILE = "test_config.ini";
    private static Path testFilePath;
    private Config config;
    private PrintStream originalOut;
    private ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

    @BeforeClass
    static void setupFile() throws IOException {
        String fullPath = System.getProperty("user.dir") + "/src/main/resources/" + TEST_FILE;
        testFilePath = Paths.get(fullPath);
        Files.createDirectories(testFilePath.getParent());

        try (FileWriter writer = new FileWriter(fullPath)) {
            writer.write("language=fr\n");
            writer.write("theme=dark\n");
        }
    }

    @AfterClass
    static void cleanupFile() throws IOException {
        Files.deleteIfExists(testFilePath);
    }

    @BeforeMethod
    void setUp() {

        config = new Config(TEST_FILE);
        originalOut = System.out;
        System.setOut(new PrintStream(outputStreamCaptor));

    }
    @AfterMethod
    void tearDown(){
        System.setOut(originalOut);
    }

    @Test
    void testLoadConfigFileSuccess() {
        assertDoesNotThrow(() -> config.loadConfigFile());
    }

    @Test
    void testGetExistingKey() {
        config.loadConfigFile();
        assertEquals("fr", config.get("language", "en"));
        assertEquals("dark", config.get("theme", "light"));
    }

    @Test
    void testGetMissingKeyReturnsDefault() {
        config.loadConfigFile();
        assertEquals("default_value", config.get("nonexistent", "default_value"));
    }

    @Test
    void testLoadConfigFileFailure() {
        Config badConfig = new Config("missing_file.properties");
        assertDoesNotThrow(() -> badConfig.loadConfigFile()); // ne doit pas planter
        assertEquals("default", badConfig.get("any", "default"));
    }

//    @Test
//    void testPrintConfig() {
//        // Appel de la méthode printConfig
//        config.loadConfigFile();
//        config.printConfig();
//
//        // Vérification que les valeurs attendues ont été correctement loguées
//        String output = outputStreamCaptor.toString();
//        assertTrue(output.contains("Configuration actuelle :"));
//        assertTrue(output.contains("language = fr"));
//        assertTrue(output.contains("theme = dark"));
//    }


}