package cookbook;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * The user interface class for the class UserManager.
 */
public class UserManagerUi extends OuterBoardUi {

  private UserManager userManager;
  
  UserManagerUi(UserManager user) {
    super(user);
    userManager = user;
  }

  /**
   * .
   */


  public void displayState(Stage stage, Scene sceneToUse, BorderPane pane) {
    GridPane umPane = new GridPane();
    umPane.setAlignment(Pos.CENTER);
    umPane.setHgap(10);
    umPane.setVgap(10);
    umPane.setPadding(new Insets(10));
    pane.setCenter(umPane);
    userManager.listUsers(umPane);

    // create scene and set it on the stage
    stage.setTitle("Manage users");
    stage.setScene(sceneToUse);
    stage.setFullScreen(true);
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
    stage.show();
  }
}
