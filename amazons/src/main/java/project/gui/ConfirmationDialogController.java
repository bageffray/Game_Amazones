package project.gui;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Controller for the custom confirmation dialog.
 * This dialog allows the user to choose between three actions:
 * Cancel, Save, or Continue.
 * A callback function is used to handle the selected action.
 */
public class ConfirmationDialogController {

  /** Label used to display the confirmation message. */
  @FXML private Label messageLabel;

  /** Button that cancels the current operation. */
  @FXML private Button cancelButton;

  /** Button that saves before continuing the operation. */
  @FXML private Button saveButton;

  /** Button that continues the operation without saving. */
  @FXML private Button continueButton;

  /**
   * Function that handles the selected action from the dialog.
   * It receives an {@link Action} enum value when the user clicks a button.
   */
  private Consumer<Action> callback;

  /**
   * Represents the possible user actions in a confirmation dialog.
   * - CANCEL: Cancel the current operation.
   * - SAVE: Save the current state before proceeding.
   * - CONTINUE: Continue without saving.
   */
  public enum Action { CANCEL, SAVE, CONTINUE }

  /**
   * Sets the confirmation message to be displayed in the dialog.
   *
   * @param message The message text to show to the user.
   */
  public void setMessage(final String message) {
    messageLabel.setText(message);
  }

  /**
   * Sets the callback function that will be executed when an action is
   * selected. The callback receives an {@link Action} value indicating which
   * button was clicked.
   *
   * @param callback The function to call with the selected action.
   */
  public void setCallback(final Consumer<Action> callback) {
    this.callback = callback;
  }

  @FXML
  private void onCancel() {
    callback.accept(Action.CANCEL);
    close();
  }

  @FXML
  private void onSave() {
    callback.accept(Action.SAVE);
    close();
  }

  @FXML
  private void onContinue() {
    callback.accept(Action.CONTINUE);
    close();
  }

  private void close() {
    final Stage stage = (Stage)messageLabel.getScene().getWindow();
    stage.close();
  }
}
