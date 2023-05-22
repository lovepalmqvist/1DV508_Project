package cookbook;

import java.awt.HeadlessException;
import javafx.scene.control.ScrollPane;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * The class for notification ui. 
 */
public class NotificationsUi extends OuterBoardUi {

  NotificationsUi(OuterBoarder outer) {
    super(outer);
  }

  /**
   * Displays the current notifications.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane) 
      throws HeadlessException, SQLException, IOException {
    if (logicMenu instanceof Notifications) {
      Notifications notifications = (Notifications) this.logicMenu;
      VBox recipeContainer = new VBox();
      ArrayList<GridPane> recipeGrids = notifications.getNotificationNodes();
      recipeContainer.getChildren().addAll(recipeGrids);
      ScrollPane scrolly = new ScrollPane(recipeContainer);
      StackPane.setAlignment(recipeContainer, Pos.CENTER);
  
      // Create a BorderPane to hold everything
  
      outerPane.setCenter(scrolly);
  
  
      // create a StackPane and add the GridPane to it
      scene.setRoot(outerPane);
      stage.setScene(scene);
      stage.setFullScreen(true);
      stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
      stage.show();
    }
  }
  
}
