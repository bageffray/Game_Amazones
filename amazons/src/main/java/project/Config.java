package project;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
/**
 * This class handles loading and accessing configuration settings from a file.
 * It reads key-value pairs from a properties file and provides methods to
 * retrieve and display configuration values.
 */
public class Config {

    /** Stores configuration properties loaded from a file. */
    private final Properties properties;

    /**
     * Stores the path to the configuration file.
     * The configuration file is supposed to be
     * located in the project's ressources
     * directory.
     */
    private final String configFilePath;

    /** Logger used for recording configuration-related events and errors. */
    private static final Logger LOG = ConfigureLogger.getLogger();

    /**
     * Constructs a Config instance and initializes the configuration file path.
     * @param filePath The path to the configuration file.
     */
    public Config(final String  filePath) {
        this.configFilePath =  System.getProperty("user.dir")+ "/src/main/resources/" + filePath;
        this.properties = new Properties();
    }

    /**
     * Loads configuration settings from the specified file.
     * - Checks if the file exists before attempting to read.
     * - Reads key-value pairs into a Properties object.
     * - Logs a success or error message based on the outcome.
     */
    public void loadConfigFile() {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(configFilePath))) {
            properties.load(reader);
            if(LOG.isLoggable(Level.INFO)) {
                LOG.info("Config file loaded with success!.");
            }
        } catch (IOException e) {
            if(LOG.isLoggable(Level.INFO)) {
                LOG.info("Error while reading config file : " + e.getMessage());
            }

        }
    }

    /**
     * Retrieves a configuration value for a given key.
     * @param key The configuration key to look up.
     * @param defaultValue The default value to return
     *                     if the key is not found.
     * @return The configuration value associated with the key,
     * or the default value if the key is missing.
     */
    public String get(final String key,final String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Prints all loaded configuration settings to the log.
     * Displays key-value pairs in a readable format for debugging purposes.
     */
    public void printConfig() {
        if(LOG.isLoggable(Level.INFO)) {
            LOG.info("\nConfiguration actuelle :");
            properties.forEach((key, value) ->  LOG.info(key + " = " + value));
        }

    }
}