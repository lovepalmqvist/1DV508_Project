package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Calendar;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * Shoppinglistwindows ui.
 */
public class ShoppingListWindowUi extends OuterBoardUi {


  ShoppingListWindowUi(OuterBoarder outer) {
    super(outer);
  }


  /**
   * Displays the state of the shoppinglist.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {
    //shoppingList(shoppingList, startDate, endDate, UserID);
    if (logicMenu instanceof ShoppingListWindow) {
      ShoppingListWindow window = (ShoppingListWindow) this.logicMenu;
      if (window.getShoppingList() == null) {
        System.out.println("Error...");
        return;
      }
  
      VBox weekNumber = new VBox();
  
      // Creating the week label.
      Calendar cal = Calendar.getInstance();
      int week = cal.get(Calendar.WEEK_OF_YEAR);
      Label weekLabel = new Label("Week " + week);
      weekLabel.setStyle("-fx-font-size: 2em; -fx-font-weight: bold;");
      weekNumber.getChildren().add(weekLabel);
      weekNumber.setSpacing(10);
      weekNumber.setPadding(new Insets(10, 10, 10, 10));
  
      // Create a new VBox that contains both the weekNumber and the ingredientBox
      VBox root = new VBox(weekNumber, window.getIngredientBox());
      root.setSpacing(10);
      root.setPadding(new Insets(10, 10, 10, 10));
      ScrollPane scroller = new ScrollPane(root);
      outerPane.setCenter(scroller);
      scene.setRoot(outerPane);
      stage.setScene(scene);
      stage.show();
      
    }
  }
}