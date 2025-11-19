package project.gui;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Controller for the game configuration menu.
 * Allows the user to choose between 1v1 and 1vIA mode,
 * set player names, and select the board size.
 */
public class ConfigMenuController implements Initializable {

  /** Dropdown for selecting game mode (1v1 or 1vIA). */
  @FXML private ChoiceBox<String> modeChoice;

  /** Text field for Player 1's name. */
  @FXML private TextField player1Field;

  /** Text field for Player 2's name (hidden in 1vIA mode). */
  @FXML private TextField player2Field;

  /** Container holding Player 2 input (hidden in 1vIA mode). */
  @FXML private HBox player2Box;

  /** Dropdown for selecting the board size. */
  @FXML private ChoiceBox<Integer> boardSizeChoice;

  /**
   * Initializes the configuration menu with default values
   * and sets up the event listener for mode switching.
   *
   * @param location  The location used to resolve relative paths for the root
   *     object.
   * @param resources The resources used to localize the root object.
   */
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    modeChoice.getItems().addAll("1 vs 1", "1 vs IA");
    modeChoice.setValue("1 vs 1");

    boardSizeChoice.getItems().addAll(4, 5, 6, 7, 8, 9, 10, 11);
    boardSizeChoice.setValue(10);

    modeChoice.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
              final boolean isVsAI = "1 vs IA".equals(newVal);
              player2Box.setVisible(!isVsAI);
              player2Box.setManaged(!isVsAI);
            });
  }

  /**
   * Called when the user clicks the "Start Game" button.
   * It loads the game view, passes the configuration to the controller,
   * and randomly assigns colors to the players.
   *
   * @param event The action event triggered by the button.
   */
  @FXML
  private void handleStartGame(final ActionEvent event) {
    try {
      final FXMLLoader loader =
              new FXMLLoader(getClass().getResource("/gui/GameView.fxml"));
      final Parent root = loader.load();

      final String player1 = player1Field.getText();
      final String player2 =
              player2Box.isVisible() ? player2Field.getText() : "IA";
      final int boardSize = boardSizeChoice.getValue();

      final boolean player1IsWhite = Math.random() < 0.5;
      final String white = player1IsWhite ? player1 : player2;
      final String black = player1IsWhite ? player2 : player1;

      final GameViewController controller = loader.getController();
      controller.initPlayers(white, black, boardSize);

      final Scene scene = new Scene(root);
      scene.getStylesheets().add(
              getClass().getResource("/gui/styles/style.css").toExternalForm());
      final Stage stage =
              (Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.setTitle("Game in progress");
      stage.show();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Called when the user clicks the "Cancel" button.
   * It returns the user to the start menu.
   *
   * @param event The action event triggered by the button.
   */
  @FXML
  private void handleCancel(final ActionEvent event) {
    try {
      final FXMLLoader loader =
              new FXMLLoader(getClass().getResource("/gui/StartMenu.fxml"));
      final Parent root = loader.load();
      final Scene scene = new Scene(root);
      final Stage stage =
              (Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.setTitle("Amazons - Start Menu");
      stage.show();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
