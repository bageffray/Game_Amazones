package project.gui;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.testng.internal.collections.Pair;
import project.GameState;
import project.SaveGame;
import project.SaveMetadata;

public class ToolbarController {

  private GameViewController controller;

  /** Toolbar button to start a new game. */
  @FXML private Button btnNewGame;
  /** Toolbar button to reset the current game. */
  @FXML private Button btnReset;
  /** Toolbar button to save the game. */
  @FXML private Button btnSave;
  /** Toolbar button to load a saved game. */
  @FXML private Button btnLoad;
  /** Toolbar button to change appearance/theme. */
  @FXML private Button btnAppareance;
  /** Toolbar button to open help. */
  @FXML private Button btnHelp;
  /** Toolbar button to show about info. */
  @FXML private Button btnAbout;
  /** Toolbar button to quit the game. */
  @FXML private Button btnQuit;

  private boolean isDarkTheme = false;
  private boolean isDyslexicFont = false;

  public void setGameViewController(GameViewController controller) {
    this.controller = controller;
  }

  public void initialize() {
    stylizeToolbarButton(btnNewGame, "new.png");
    stylizeToolbarButton(btnReset, "reset.png");
    stylizeToolbarButton(btnSave, "save.png");
    stylizeToolbarButton(btnLoad, "load.png");
    stylizeToolbarButton(btnAppareance, "appearance.png");
    stylizeToolbarButton(btnHelp, "help.png");
    stylizeToolbarButton(btnAbout, "about.png");
    stylizeToolbarButton(btnQuit, "quit.png");

    btnNewGame.setOnAction(e -> {
      Stage mainStage = (Stage)btnNewGame.getScene().getWindow();
      showConfirmationDialog(
          "Are you sure you want to start a new game?", mainStage, action -> {
            switch (action) {
            case CANCEL:
              break;
            case SAVE:
              showSaveFileDialog(mainStage, fileName -> {
                final File saveFile = new File(fileName);
                SaveMetadata meta =
                    new SaveMetadata(controller.getWhitePlayerName(),
                                     controller.getBlackPlayerName());
                SaveGame.saveGame(saveFile, controller.getGameState(), meta);
                openConfigMenu(mainStage);
              });
              break;
            case CONTINUE:
              System.out.println("Open ConfigMenu without saving");
              openConfigMenu(mainStage);
              break;
            }
          });
    });
    btnReset.setOnAction(e -> {
      Stage mainStage = (Stage)btnNewGame.getScene().getWindow();
      showConfirmationDialog(
          "Do you really want to restart the game?", mainStage, action -> {
            switch (action) {
            case CANCEL:
              break;
            case SAVE:
              showSaveFileDialog(mainStage, fileName -> {
                File saveFile = new File("amazons/src/main/java/com/save/" +
                                         fileName + ".txt");
                final SaveMetadata meta =
                    new SaveMetadata(controller.getWhitePlayerName(),
                                     controller.getBlackPlayerName());
                SaveGame.saveGame(saveFile, controller.getGameState(), meta);
              });
              controller.restartGame();
              break;

            case CONTINUE:
              controller.restartGame();
              break;
            }
          });
    });
    btnQuit.setOnAction(e -> {
      final Stage mainStage = (Stage)btnQuit.getScene().getWindow();
      showConfirmationDialog(
          "Are you sure you want to quit?", mainStage, action -> {
            switch (action) {
            case CANCEL:
              break;
            case SAVE:
              showSaveFileDialog(mainStage, fileName -> {
                final File saveFile = new File(fileName);
                final SaveMetadata meta =
                    new SaveMetadata(controller.getWhitePlayerName(),
                                     controller.getBlackPlayerName());
                SaveGame.saveGame(saveFile, controller.getGameState(), meta);
                returnToMainMenu(mainStage);
              });
              break;
            case CONTINUE:
              returnToMainMenu(mainStage);
              break;
            }
          });
    });
    btnSave.setOnAction(e -> {
      final Stage mainStage = (Stage)btnQuit.getScene().getWindow();
      showSaveFileDialog(mainStage, fileName -> {
        final File saveFile = new File(fileName);
        final SaveMetadata meta = new SaveMetadata(
            controller.getWhitePlayerName(), controller.getBlackPlayerName());
        SaveGame.saveGame(saveFile, controller.getGameState(), meta);
      });
    });
    btnLoad.setOnAction(e -> {
      final Stage stage = (Stage)btnLoad.getScene().getWindow();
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
        controller.loadGame(loadedState, metadata);
      });
    });

    btnHelp.setOnAction(e -> showHelpWindow());
    btnAbout.setOnAction(e -> showAboutWindow());
  }

  /**
   * Styles a toolbar button with an icon and transparent background.
   *
   * @param button   The button to style.
   * @param iconName The filename of the icon image.
   */
  private void stylizeToolbarButton(final Button button,
                                    final String iconName) {
    final Image icon =
        new Image(getClass().getResourceAsStream("/gui/icons/" + iconName));
    final ImageView iconView = new ImageView(icon);
    iconView.setFitWidth(24);
    iconView.setFitHeight(24);

    button.setGraphic(iconView);
    button.setContentDisplay(ContentDisplay.TOP);
    button.getStyleClass().add("toolbar-button");
  }

  public void showConfirmationDialog(
      String message, Stage ownerStage,
      Consumer<ConfirmationDialogController.Action> callback) {
    try {
      FXMLLoader loader = new FXMLLoader(
          getClass().getResource("/gui/ConfirmationDialog.fxml"));
      Parent root = loader.load();
      ConfirmationDialogController controller = loader.getController();
      controller.setMessage(message);
      controller.setCallback(callback);

      Stage dialogStage = new Stage();
      dialogStage.initModality(Modality.APPLICATION_MODAL);
      dialogStage.initOwner(ownerStage);
      dialogStage.setTitle("Confirmation");
      dialogStage.setScene(new Scene(root));
      dialogStage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  private void showSaveFileDialog(final Stage stage,
                                  final Consumer<String> onFileChosen) {
    final TextInputDialog dialog = new TextInputDialog();
    dialog.initOwner(stage);
    dialog.setTitle("Save the game");
    dialog.setHeaderText("Enter the name of the backup file :");
    dialog.setContentText("File name :");

    final Optional<String> result = dialog.showAndWait();
    result.ifPresent(name -> {
      final String fileName = "src/main/java/com/save/" + name + ".txt";
      final File file = new File(fileName);
      if (file.exists()) {
        final Alert overwriteAlert = new Alert(Alert.AlertType.CONFIRMATION);
        overwriteAlert.initOwner(stage);
        overwriteAlert.setTitle("Already existing file");
        overwriteAlert.setHeaderText("The file already exists.");
        overwriteAlert.setContentText("Do you want to crush it?");

        final ButtonType yesButton =
            new ButtonType("Yes", ButtonBar.ButtonData.YES);
        final ButtonType noButton =
            new ButtonType("No", ButtonBar.ButtonData.NO);

        overwriteAlert.getButtonTypes().setAll(yesButton, noButton);

        final Optional<ButtonType> choice = overwriteAlert.showAndWait();
        if (choice.isPresent() && choice.get() == yesButton) {
          onFileChosen.accept(fileName);
        }
      } else {
        onFileChosen.accept(fileName);
      }
    });
  }

  public void returnToMainMenu(Stage stage) {
    try {
      FXMLLoader loader =
          new FXMLLoader(getClass().getResource("/gui/StartMenu.fxml"));
      Parent root = loader.load();
      stage.setScene(new Scene(root));
      stage.setTitle("Amazons - Start Menu");
      stage.show();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  private void openConfigMenu(Stage stage) {
    try {
      FXMLLoader loader =
          new FXMLLoader(getClass().getResource("/gui/ConfigMenu.fxml"));
      Parent root = loader.load();
      stage.setScene(new Scene(root));
      stage.setTitle("Game Setup");
      stage.show();
    } catch (IOException ex) {
      ex.printStackTrace();
    }
  }

  private void showHelpWindow() {
    Stage helpStage = new Stage();
    helpStage.setTitle("Help");

    Label title = new Label("How to Play and Window Features");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    String helpText = """
        Objective of the Game: Each player controls 4 queens. On each turn, a
        player:

          1. Moves one of their queens like a chess queen (vertically,
          horizontally, or diagonally).
          2. Shoots an arrow from this new position, which blocks a square.

        Arrows block squares and prevent movement through them.
        The game ends when a player can no longer move.

        Available Features:
          - New: Start a new game
          - Reset: Restart the current game
          - Save / Load: Save or load a game
          - Appearance: Change the visual theme
          - Help: Display this help
          - About: Game information
          - Quit: Return to the main menu
        """;

          Label content = new Label(helpText);
    content.setWrapText(true);

    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setPrefSize(500, 400);

    Button okButton = new Button("OK");
    okButton.setOnAction(e -> helpStage.close());

    VBox layout = new VBox(15, title, scrollPane, okButton);
    layout.setPadding(new Insets(15));
    layout.setAlignment(Pos.CENTER);

    Scene scene = new Scene(layout);
    helpStage.setScene(scene);
    helpStage.initModality(Modality.APPLICATION_MODAL);
    helpStage.showAndWait();
  }

  private void showAboutWindow() {
    Stage aboutStage = new Stage();
    aboutStage.setTitle("About");

    Label title = new Label("About the Amazons Game");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    String aboutText = """
      Amazons Game
      Version: 1.0.0
      Developed as part of a JavaFX project.

      Authors:
        - Julien ASTRUC
        - Calliste BOUDOUX D'HAUTEFEUILLE
        - Teo DE MENDONCA
        - Emeline DUFOUR-VITY
        - Baptiste GEFFRAY

      Features:
        - GUI with piece movement and arrows
        - Save/Load games
        - Customizable appearance
        - Play against another player

      Technologies:
        - Java 17
        - JavaFX
      """;

                                      Label content = new Label(aboutText);
    content.setWrapText(true);

    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setPrefSize(500, 300);

    Button okButton = new Button("OK");
    okButton.setOnAction(e -> aboutStage.close());

    VBox layout = new VBox(15, title, scrollPane, okButton);
    layout.setPadding(new Insets(15));
    layout.setAlignment(Pos.CENTER);

    Scene scene = new Scene(layout);
    aboutStage.setScene(scene);
    aboutStage.initModality(Modality.APPLICATION_MODAL);
    aboutStage.showAndWait();
  }
}
