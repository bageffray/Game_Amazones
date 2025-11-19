package project.gui;

import java.io.File;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.StageStyle;

/**
 * A reusable save dialog that prompts the user to choose a filename for saving.
 * If a file already exists, the user is asked whether to overwrite it or
 * cancel.
 */
public class SaveDialog {

  private static final String SAVE_FOLDER = "src/main/java/save/";

  /**
   * Shows a save dialog prompting the user to enter a file name. If the file
   * already exists, asks for confirmation to overwrite.
   *
   * @return The chosen filename (with .txt extension), or null if cancelled.
   */
  public static String showSaveDialog() {
    TextInputDialog dialog = new TextInputDialog();
    dialog.initStyle(StageStyle.UTILITY);
    dialog.setTitle("Save Game");
    dialog.setHeaderText("Enter a name for your save file:");
    dialog.setContentText("Filename:");

    // Show input dialog and wait for result
    dialog.showAndWait();

    String fileName = dialog.getEditor().getText().trim();

    if (fileName.isEmpty()) {
      return null;
    }

    if (!fileName.endsWith(".txt")) {
      fileName += ".txt";
    }

    File file = new File(SAVE_FOLDER + fileName);
    if (file.exists()) {
      Alert overwriteAlert = new Alert(Alert.AlertType.CONFIRMATION);
      overwriteAlert.setTitle("File already exists");
      overwriteAlert.setHeaderText(
          "A save file with this name already exists.");
      overwriteAlert.setContentText("Do you want to overwrite it?");

      ButtonType overwrite = new ButtonType("Overwrite");
      ButtonType cancel =
          new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

      overwriteAlert.getButtonTypes().setAll(overwrite, cancel);

      overwriteAlert.showAndWait();

      if (overwriteAlert.getResult() == cancel) {
        return null;
      }
    }

    return fileName;
  }
}
