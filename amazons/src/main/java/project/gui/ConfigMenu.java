package project.gui;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Class responsible for loading and displaying the configuration menu
 * where the user can set up a new game (player names, board size, etc.).
 */
public class ConfigMenu {

  /**
   * Reference to the StartMenu that launched this configuration menu.
   */
  private final StartMenu startMenu;

  /**
   * The ActionEvent that triggered this configuration menu (used to retrieve
   * the current stage).
   */
  private final ActionEvent event;

  /**
   * Constructs a ConfigMenu instance tied to the StartMenu and a given event
   * source.
   * @param startMenu The reference to the StartMenu from which this
   *     configuration was launched.
   * @param event The ActionEvent that triggered the opening of this
   *     configuration menu.
   */
  public ConfigMenu(final StartMenu startMenu, final ActionEvent event) {
    this.startMenu = startMenu;
    this.event = event;
  }

  /**
   * Loads the ConfigMenu FXML file, builds the scene, and displays it
   * in the same stage that triggered the initial event.
   */
  public void setSceneAndShow() {
    try {
      final FXMLLoader loader =
              new FXMLLoader(getClass().getResource("/gui/ConfigMenu.fxml"));
      final Parent root = loader.load();

      final Scene scene = new Scene(root);
      final Stage stage =
              (Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.setTitle("Configure New Game");
      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}