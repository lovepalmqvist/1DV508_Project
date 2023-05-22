package cookbook;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * The interface used for the login menu.
 */
public class LoginUi extends LoggedOutBoarderUi {

  private TextField usernameField;
  private PasswordField passwordField;
  private GridPane loginPane;
  public Login login;
  private Label errorMessage;


  /**
   * Displays the current state.
   */
  public void displayState(Stage stage, Scene sceneToUse, BorderPane pane) {
    // create username and password fields
    usernameField = new TextField();
    usernameField.setPromptText("Username");
    usernameField.getStyleClass().add("rounded-textfield");
    passwordField = new PasswordField();
    passwordField.setPromptText("Password");
    passwordField.getStyleClass().add("rounded-textfield");


    GridPane loginPane = new GridPane();
    this.loginPane = loginPane;
    loginPane.setAlignment(Pos.CENTER);
    loginPane.setHgap(10);
    loginPane.setVgap(10);
    loginPane.setPadding(new Insets(10));
    loginPane.addRow(0, new Label("Username:"), usernameField);
    loginPane.addRow(1, new Label("Password:"), passwordField);
    loginPane.add(this.login.loginButton(), 1, 2);
    errorMessage = new Label("Incorrect username or password!");
    errorMessage.setTextFill(Color.RED);
    errorMessage.setVisible(false);
    GridPane.setValignment(errorMessage, VPos.TOP);
    GridPane.setHalignment(errorMessage, HPos.CENTER);
    loginPane.add(errorMessage, 1, 4);

    Button knapp = this.login.loginButton();
    knapp.setTranslateY(-25);
    loginPane.add(knapp, 2, 1);
    
    
    pane.setCenter(loginPane);




    stage.show();
  }

  /**
   * Adds a label if the validateCredentials() for the user input is false.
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
   * Temporary method for presentation.
   */
  public void correctInput() {
    errorMessage.setVisible(false);
    // create a label with the success message
    Label successMessage = new Label("Login successful!");
    successMessage.setTextFill(Color.GREEN);

    // add the label to the GridPane at row 3, column 1
    GridPane.setValignment(successMessage, VPos.TOP);
    GridPane.setHalignment(successMessage, HPos.CENTER);
    loginPane.add(successMessage, 1, 4);

    // create a FadeTransition to fade out the label
    FadeTransition successFade = new FadeTransition(Duration.millis(2000), successMessage);
    successFade.setFromValue(1.0);
    successFade.setToValue(0.0);

    // play the animation
    successFade.play();
  }

  public String inputUserName() {
    return usernameField.getText();
  }

  public String inputPassword() {
    return passwordField.getText();
  }

  public void setLogin(Login login) {
    this.login = login;
  }
  
  public void takeInput(){
  }

  public void newUserInput(){

  }


}

