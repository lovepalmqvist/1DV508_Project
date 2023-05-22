package cookbook;

import javafx.animation.TranslateTransition;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Handles the user interface for creation of new profile.
 */
public class CreateNewUserUi extends OuterBoardUi {

  CreateNewUserUi(OuterBoarder outer) {
    super(outer);
  }

  private TextField nameField;
  private TextField usernameField;
  private PasswordField passwordField;
  private CheckBox adminCheckBox;
  public GridPane loginPane;
  public CreateNewUser newUser;
  private Label errorMessage;

  /**
   * Displays the ui for createNewUser .
   */
  public void displayState(Stage stage, Scene sceneToUse, BorderPane paneToUse) {
    // create username and password fields
    nameField = new TextField();
    nameField.setPromptText("Name");
    usernameField = new TextField();
    usernameField.setPromptText("Username");
    passwordField = new PasswordField();
    passwordField.setPromptText("Password");
    CheckBox checkBox = new CheckBox();
    adminCheckBox = checkBox;
    GridPane loginPane = new GridPane();
    this.loginPane = loginPane;
    loginPane.setAlignment(Pos.CENTER);
    loginPane.setHgap(10);
    loginPane.setVgap(10);
    loginPane.setPadding(new Insets(10));
    loginPane.addRow(0, new Label("Name:"), nameField);
    loginPane.addRow(1, new Label("Username:"), usernameField);
    loginPane.addRow(2, new Label("Password:"), passwordField);
    loginPane.addRow(3, new Label("Admin"), checkBox);
    loginPane.add(this.newUser.createNewUserButton(), 1, 4);
    errorMessage = new Label("Username already exists");
    GridPane.setValignment(errorMessage, VPos.TOP);
    GridPane.setHalignment(errorMessage, HPos.CENTER);
    loginPane.add(errorMessage, 1, 5);
    errorMessage.setTextFill(Color.RED);
    errorMessage.setVisible(false);

    // create a StackPane and add the GridPane to it
    StackPane stackPane = new StackPane();
    stackPane.getChildren().add(loginPane);

    paneToUse.setCenter(loginPane);

    // create scene and set it on the stage
    stage.setTitle("Login");

    stage.setScene(sceneToUse);
    stage.setFullScreen(true);
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
    stage.show();
  }

  public void setNewUserLogicReference(CreateNewUser newUser) {
    this.newUser = newUser;
  }

  public String inputName() {
    return nameField.getText();
  }

  public String inputUserName() {
    return usernameField.getText();
  }

  public String inputPassword() {
    return passwordField.getText();
  }

  /**
   * Displays if the username already exists.
   */
  public void wrongInput() {
    errorMessage.setVisible(true);
    // create a TranslateTransition to shake the label
    TranslateTransition errorMovement = new TranslateTransition(Duration.millis(50), errorMessage);
    errorMovement.setFromX(-10);
    errorMovement.setToX(10);
    errorMovement.setCycleCount(4);
    errorMovement.setAutoReverse(true);

    // play the animation
    errorMovement.play();
  }

  /**
   * Returns true if the new user is selected to be an admin.
   */
  public boolean isAdmin() {
    if (this.adminCheckBox.isSelected()) {
      return true;
    }
    return false;
  }
}


