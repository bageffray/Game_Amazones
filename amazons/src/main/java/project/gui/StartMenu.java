package project.gui;

import java.io.File;
import java.util.Optional;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;
import org.testng.internal.collections.Pair;
import project.GameState;
import project.SaveGame;
import project.SaveMetadata;

/**
 * Represents the start menu of the Amazons application.
 * This class is the main entry point of the program and displays
 * the initial window with options to start a new game or load a saved one.
 */
public class StartMenu extends Application {

  /**
   * Called automatically when the JavaFX application is launched.
   * Loads the start menu GUI from the associated FXML file.
   *
   * @param primaryStage The main window of the application.
   * @throws Exception If an error occurs while loading the FXML file.
   */
  @Override
  public void start(final Stage primaryStage) throws Exception {
    final FXMLLoader loader =
        new FXMLLoader(getClass().getResource("/gui/StartMenu.fxml"));

    final Scene scene = new Scene(loader.load());
    primaryStage.setTitle("Amazons - Start Menu");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  /**
   * Triggered when the user clicks the "New Game" button.
   * Initializes and shows the configuration menu for a new game.
   *
   * @param event The action event triggered by the button click.
   */
  @FXML
  private void handleNewGame(final ActionEvent event) {
    final ConfigMenu configMenu = new ConfigMenu(this, event);
    configMenu.setSceneAndShow();
  }

  /**
   * Triggered when the user clicks the "Load Game" button.
   * (To be implemented later: loads a previously saved game.)
   *
   * @param event The action event triggered by the button click.
   */
  @FXML
  private void handleLoadGame(final ActionEvent event) {

    final Stage stage =
        (Stage)((Node)event.getSource()).getScene().getWindow(); // ✅ Solution 1
    final File saveDir = new File("src/main/java/com/save/");
    final File[] files =
        saveDir.listFiles((dir, name) -> name.endsWith(".txt"));

    if (files == null || files.length == 0) {
      final Alert noSaves = new Alert(Alert.AlertType.INFORMATION);
      noSaves.initOwner(stage);
      noSaves.setTitle("No saves found");
      noSaves.setHeaderText(null);
      noSaves.setContentText(
          "No saved games were found in the save directory.");
      noSaves.showAndWait();
      return;
    }

    final ChoiceDialog<String> dialog = new ChoiceDialog<>();
    dialog.initOwner(stage);
    dialog.setTitle("Load a game");
    dialog.setHeaderText("Select a saved game to load:");
    for (final File file : files) {
      dialog.getItems().add(file.getName().replace(".txt", ""));
    }
    dialog.setSelectedItem(dialog.getItems().get(0));

    final Optional<String> result = dialog.showAndWait();
    result.ifPresent(name -> {
      try {
        final String fileName = "src/main/java/com/save/" + name + ".txt";
        final File file = new File(fileName);
        if (!file.exists()) {
          final Alert alert = new Alert(Alert.AlertType.ERROR);
          alert.initOwner(stage);
          alert.setTitle("Error");
          alert.setHeaderText("File not found");
          alert.setContentText("The file \"" + name + ".txt\" does not exist.");
          alert.showAndWait();
          return;
        }

        final Pair<GameState, SaveMetadata> loaded = SaveGame.loadGame(file);
        final GameState loadedState = loaded.first();
        final SaveMetadata metadata = loaded.second();

        FXMLLoader loader =
            new FXMLLoader(getClass().getResource("/gui/GameView.fxml"));
        final Parent root = loader.load();

        final GameViewController controller = loader.getController();
        controller.loadGame(loadedState, metadata);

        final Scene gameScene = new Scene(root);
        gameScene.getStylesheets().add(
            getClass().getResource("/gui/styles/style.css").toExternalForm());
        final Stage gameStage = new Stage();
        gameStage.setTitle("Game in progress");
        gameStage.setScene(gameScene);
        gameStage.show();

        stage.close(); // close start menu

      } catch (Exception e) {
        e.printStackTrace();
      }
    });
  }

  /**
   * The main method that launches the JavaFX application.
   */
  public static void main() { launch(); }
}