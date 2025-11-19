package project.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.testng.internal.collections.Pair;
import project.GameState;
import project.GlobalData;
import project.Move;
import project.SaveMetadata;
import project.board_management.Board;
import project.board_management.LegalMoveGenerator;
/**
 * Controller for the main game view of Amazons.
 * Handles the display of the board, player information,
 * toolbar buttons, and game interactions (moving queens, shooting arrows).
 */
public class GameViewController {

  /** GridPane that represents the game board. */
  @FXML private GridPane boardGrid;
  /** Right-side panel containing game info. */
  @FXML private VBox infoPanel;
  /** Label displaying player 1's name. */
  @FXML private Label player1Label;
  /** Label displaying player 2's name. */
  @FXML private Label player2Label;
  /** Label displaying which player's turn it is. */
  @FXML private Label roundLabel;

  /** Intro message VBox overlay displayed for 3 seconds at game start. */
  @FXML private VBox introMessage;
  /** Label containing the intro message text. */
  @FXML private Label messageLabel;

  /** Sidebar button to undo a move. */
  @FXML
  private Button btnUndo;
  /** Sidebar button to redo a move. */
  @FXML
  private Button btnRedo;

  /** List of moves to display in the interface */
  @FXML
  private ListView<String> listView;
  private ObservableList<String> observableList;


  /** Name of the player assigned to the white pieces. */
  private String whitePlayer;
  /** Name of the player assigned to the black pieces. */
  private String blackPlayer;
  /** The current game state, including the board and the active player. */
  private GameState gameState;
  private LegalMoveGenerator moveGenerator;

  private Board tempoBoard;
  private LegalMoveGenerator tempoGenerator;

  /**
   * Coordinates of the queen currently selected by the player, or null if none
   * is selected.
   */
  private Pair<Integer, Integer> selectedQueen = null;
  /**
   * List of legal moves for the currently selected queen. Used for
   * highlighting.
   */
  private List<Pair<Integer, Integer>> highlightedMoves = new ArrayList<>();
  /**
   * Flag indicating whether the game is waiting for the player to shoot an
   * arrow.
   */
  private boolean awaitingArrow = false;
  /**
   * Destination where the selected queen was moved to (before arrow
   * selection).
   */
  private Pair<Integer, Integer> queenDestination = null;

  private Pair<Integer, Integer> fromCoord = null;
  private Pair<Integer, Integer> toCoord = null;

  @FXML private HBox toolbarContainer;

  @FXML private GridPane boardContainer;

  // private boolean isDarkTheme = false;

  /**
   * Initializes the toolbar buttons with icons and styles.
   * Called automatically after the FXML is loaded.
   */
  @FXML
  public void initialize() {   
    stylizeSidebarButton(btnRedo, "undo.png");
    stylizeSidebarButton(btnUndo, "redo.png");
    btnUndo.setOnAction(e -> {
      gameState.undo();
      updateTurnLabel();
      
      generateBoard(gameState.getBoard());

    });
    btnRedo.setOnAction(e -> {
      gameState.redo();
      updateTurnLabel();
      
      generateBoard(gameState.getBoard());

    });
    try {
      final FXMLLoader loader =
          new FXMLLoader(getClass().getResource("/gui/Toolbar.fxml"));
      final HBox toolbar = loader.load();
      final ToolbarController toolbarCtrl = loader.getController();
      toolbarCtrl.setGameViewController(this);
      HBox.setHgrow(
          toolbar, Priority.ALWAYS); // to extend the toolbar to its full length
      toolbarContainer.getChildren().add(toolbar);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

   /**
   * Styles a toolbar button with an icon and transparent background.
   *
   * @param button   The button to style.
   * @param iconName The filename of the icon image.
   */
  private void stylizeSidebarButton(final Button button,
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

  /**
   * Refresh the Hist section
   */
  public void refreshHist() {
    observableList = FXCollections.observableArrayList(gameState.getHist().getStringHisto());
    listView.setItems(observableList);
  }

  /**
   * Initializes the players and the game board.
   * Called when a new game is launched from the config menu.
   *
   * @param white Name of the player playing as white.
   * @param black  Name of the player playing as black.
   * @param boardSize Size of the game board (between 4 and 11).
   */
  public void initPlayers(final String white, final String black,
                          final int boardSize) {
    this.whitePlayer = white;
    this.blackPlayer = black;

    player1Label.setText(white);
    player2Label.setText(black);

    final Board board = new Board(boardSize);
    this.moveGenerator = new LegalMoveGenerator(board);
    this.gameState = new GameState(board);
    updateTurnLabel();
    generateBoard(gameState.getBoard());

    messageLabel.setText(white + " joue les blancs\n" + black +
                         " joue les noirs");
    introMessage.setVisible(true);
    final PauseTransition pause = new PauseTransition(Duration.seconds(3));
    pause.setOnFinished(e -> introMessage.setVisible(false));
    pause.play();
  }

  public GameState getGameState() { return gameState; }

  public GridPane getBoardGrid() { return boardGrid; }

  // public void setDarkTheme(boolean isDarkTheme) {
  //   this.isDarkTheme = isDarkTheme;
  // }

  public String getWhitePlayerName() { return whitePlayer; }

  public String getBlackPlayerName() { return blackPlayer; }

  private void updateTurnLabel() {
    if (gameState.getPlayer() == GlobalData.getWhite()) {
      roundLabel.setText(whitePlayer + " (White)");
    } else {
      roundLabel.setText(blackPlayer + " (Black)");
    }
  }

  public static char translate(final int width, final int height, Board board) {
    char result = GlobalData.getEmpty();

    if (board.getBlackBitboard().isSquareOne(height, width)) {
      result = GlobalData.getBlack();
    } else if (board.getArrowBitboard().isSquareOne(height, width)) {
      result = GlobalData.getArrow();
    } else if (board.getWhiteBitboard().isSquareOne(height, width)) {
      result = GlobalData.getWhite();
    }

    return result;
  }

  public void generateBoard(final Board board) {
    boardContainer.getChildren().clear();
    GridPane innerBoard = new GridPane();
    final int size = board.getSize();

    for (int col = 0; col < size; col++) {
      final Label colLabel = new Label(String.valueOf((char)('A' + col)));
      colLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
      colLabel.setAlignment(Pos.CENTER);
      colLabel.setPadding(new Insets(0, 0, 5, 0));
      final StackPane colWrapper = new StackPane(colLabel);
      colWrapper.setPrefSize(60, 20);
      boardContainer.add(colWrapper, col + 1, 0);
      refreshHist();
    }

    for (int row = 0; row < size; row++) {
      final Label rowLabel = new Label(String.valueOf(row));
      rowLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
      rowLabel.setAlignment(Pos.CENTER_RIGHT);
      rowLabel.setPadding(new Insets(0, 8, 0, 0));
      final StackPane rowWrapper = new StackPane(rowLabel);
      rowWrapper.setPrefSize(20, 60);
      boardContainer.add(rowWrapper, 0, row + 1);
    }

    for (int row = 0; row < size; row++) {
      for (int col = 0; col < size; col++) {
        final StackPane cell = new StackPane();
        cell.setPrefSize(60, 60);
        final String color = (row + col) % 2 == 0 ? "#eeeeee" : "#aaaaaa";
        cell.setStyle("-fx-background-color: " + color +
                      "; -fx-border-color: black;");

        final char content = translate(col, row, board);
        ImageView image = null;
        if (content == 'W')
          image = getImageView("gui/pieces/crown_white.png");
        else if (content == 'B')
          image = getImageView("gui/pieces/crown_black.png");
        else if (content == 'x')
          image = getImageView("gui/pieces/arrow.png");
        if (image != null)
          cell.getChildren().add(image);

        if (highlightedMoves.contains(new Pair<>(row, col))) {
          cell.setStyle(
              "-fx-background-color: lightgreen; -fx-border-color: black;");
        }

        final int finalRow = row;
        final int finalCol = col;
        cell.setOnMouseClicked(e -> handleBoardClick(finalRow, finalCol));

        boardContainer.add(cell, col + 1, row + 1);
      }
    }
  }

  /**
   * Loads an image and returns it as a resized ImageView.
   *
   * @param fileName Path to the image resource (relative to /resources).
   * @return ImageView with the image.
   */
  private ImageView getImageView(final String fileName) {
    final Image image =
        new Image(getClass().getResourceAsStream("/" + fileName));
    final ImageView view = new ImageView(image);
    view.setFitWidth(40);
    view.setFitHeight(40);
    return view;
  }

  /**
   * Converts (row, col) coordinates into in-game coordinate format (e.g., 'a',
   * 0).
   *
   * @param row Board row.
   * @param col Board column.
   * @return A Pair containing the column letter and row number.
   */
  private Pair<Character, Integer> toGameCoord(final int row, final int col) {
    return new Pair<>((char)('a' + col), row);
  }

  public void simulateQueenMove(final Pair<Integer, Integer> from,
                                final Pair<Integer, Integer> to,
                                final Board board, final Character player) {
    if (player == GlobalData.getWhite()) {
      board.getWhiteBitboard().clearSquare(from.first(), from.second());
      board.getWhiteBitboard().toggleSquare(to.first(), to.second());
    } else if (player == GlobalData.getBlack()) {
      board.getBlackBitboard().clearSquare(from.first(), from.second());
      board.getBlackBitboard().toggleSquare(to.first(), to.second());
    }
  }

  /**
   * Handles all click interactions on the board:
   * selecting a queen, moving it, and shooting an arrow.
   *
   * @param row The row clicked.
   * @param col The column clicked.
   */
  private void handleBoardClick(final int row, final int col) {
    final char piece = gameState.translate(col, row);
    final Pair<Integer, Integer> clicked = new Pair<>(row, col);

    if (!awaitingArrow) {
      if (selectedQueen == null) {
        if ((gameState.getPlayer() == GlobalData.getWhite() && piece == 'W') ||
            (gameState.getPlayer() == GlobalData.getBlack() && piece == 'B')) {
          selectedQueen = clicked;
          highlightLegalMoves(row, col, gameState.getBoard(), moveGenerator);
        }
      } else if (highlightedMoves.contains(clicked)) {
        tempoBoard = new Board(gameState.getBoard().getSize());
        tempoGenerator = new LegalMoveGenerator(tempoBoard);

        tempoBoard.getWhiteBitboard().copyFrom(
            gameState.getBoard().getWhiteBitboard());
        tempoBoard.getBlackBitboard().copyFrom(
            gameState.getBoard().getBlackBitboard());
        tempoBoard.getArrowBitboard().copyFrom(
            gameState.getBoard().getArrowBitboard());
        tempoBoard.updateBitboardAll();

        queenDestination = clicked;
        fromCoord = new Pair<>(selectedQueen.first(), selectedQueen.second());
        toCoord =
            new Pair<>(queenDestination.first(), queenDestination.second());
        simulateQueenMove(fromCoord, toCoord, tempoBoard,
                          gameState.getPlayer());
        selectedQueen = null;
        awaitingArrow = true;
        highlightLegalMoves(row, col, tempoBoard, tempoGenerator);
      } else {
        selectedQueen = null;
        clearHighlights();
        generateBoard(gameState.getBoard());
      }
    } else {
      if (highlightedMoves.contains(clicked)) {

        final Pair<Character, Integer> from =
            toGameCoord(fromCoord.first(), fromCoord.second());
        final Pair<Character, Integer> to =
            toGameCoord(toCoord.first(), toCoord.second());
        final Pair<Character, Integer> arrow = toGameCoord(row, col);

        final Move move = new Move(gameState.getPlayer(), from, to, arrow);

        if (gameState.isMoveLegal(move)) {
          gameState.applyMove(move);
          gameState.getHist().addMove(move);
          refreshHist();
          updateTurnLabel();
          if (gameState.isGameOver()) {
            showGameOverDialog();
            return;
          }
        }
        tempoBoard = null;
        fromCoord = null;
        toCoord = null;
        queenDestination = null;
        awaitingArrow = false;
        clearHighlights();
        generateBoard(gameState.getBoard());
      } else {
        awaitingArrow = false;
        fromCoord = null;
        toCoord = null;
        queenDestination = null;
        tempoBoard = null;
        clearHighlights();
        generateBoard(gameState.getBoard());
      }
    }
  }

  /**
   * Highlights all legal moves for a queen at the given position.
   *
   * @param row The row of the selected queen.
   * @param col The column of the selected queen.
   */

  private void highlightLegalMoves(final int row, final int col, Board board,
                                   LegalMoveGenerator moveGenerator) {
    highlightedMoves.clear();
    highlightedMoves.addAll(moveGenerator.getValidMoves(row, col));
    generateBoard(board);
  }

  /**
   * Clears all currently highlighted move positions.
   */
  private void clearHighlights() { highlightedMoves.clear(); }

  public void restartGame() {

    tempoBoard = null;
    tempoGenerator = null;
    selectedQueen = null;
    fromCoord = null;
    toCoord = null;
    toCoord = null;
    awaitingArrow = false;
    queenDestination = null;
    clearHighlights();

    final int boardSize = gameState.getBoard().getSize();
    final Board newBoard = new Board(boardSize);
    gameState = new GameState(newBoard);
    moveGenerator = new LegalMoveGenerator(newBoard);

    player1Label.setText(whitePlayer);
    player2Label.setText(blackPlayer);
    roundLabel.setText(whitePlayer);

    generateBoard(gameState.getBoard());

    messageLabel.setText("Game restarted!");
    introMessage.setVisible(true);
    final PauseTransition pause = new PauseTransition(Duration.seconds(2));
    pause.setOnFinished(e -> introMessage.setVisible(false));
    pause.play();
  }

  private void showGameOverDialog() {
    final String winner = (gameState.getPlayer() == GlobalData.getWhite())
                              ? blackPlayer
                              : whitePlayer;

    final Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("End of the game");
    alert.setHeaderText("The player " + winner + " has win !");
    alert.setContentText("What do you want to do ?");

    final ButtonType btnReplay = new ButtonType("Replay");
    final ButtonType btnMenu = new ButtonType("Main menu");
    final ButtonType btnQuit =
        new ButtonType("Quit", ButtonBar.ButtonData.CANCEL_CLOSE);

    alert.getButtonTypes().setAll(btnReplay, btnMenu, btnQuit);

    alert.showAndWait().ifPresent(response -> {
      if (response == btnReplay) {
        restartGame();
      } else if (response == btnMenu) {
        // toolbarController.returnToMainMenu();
      } else if (response == btnQuit) {
        Platform.exit();
      }
    });
  }

  public void loadGame(final GameState state, final SaveMetadata metadata) {

    tempoBoard = null;
    tempoGenerator = null;
    selectedQueen = null;
    fromCoord = null;
    toCoord = null;
    toCoord = null;
    awaitingArrow = false;
    queenDestination = null;
    clearHighlights();

    this.gameState = state;
    this.whitePlayer = metadata.getWhitePlayerName();
    this.blackPlayer = metadata.getBlackPlayerName();

    player1Label.setText(whitePlayer);
    player2Label.setText(blackPlayer);
    updateTurnLabel();

    moveGenerator = new LegalMoveGenerator(gameState.getBoard());

    generateBoard(gameState.getBoard());

    messageLabel.setText("Game loaded successfully!");
    introMessage.setVisible(true);
    final PauseTransition pause = new PauseTransition(Duration.seconds(2));
    pause.setOnFinished(e -> introMessage.setVisible(false));
    pause.play();
  }
}