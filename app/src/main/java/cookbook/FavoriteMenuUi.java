package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * The corresponding ui to the favorite menu.
 */
public class FavoriteMenuUi extends OuterBoardUi {

  FavoriteMenuUi(OuterBoarder outer) {
    super(outer);
  }

  private ArrayList<Recipe> recs;

  /**
   * Displays the current state.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane) 
      throws HeadlessException, SQLException, IOException {


    VBox recipeContainer = new VBox();
    ArrayList<GridPane> allReci = new ArrayList<>();
    for (Integer i = 0; i < recs.size(); i++) {
      allReci.add(recs.get(i).createRecipeGrid());
    }
    recipeContainer.getChildren().addAll(allReci);
    StackPane stacky = new StackPane();
    stacky.getChildren().add(recipeContainer);
    StackPane.setAlignment(recipeContainer, Pos.CENTER);

    // Create a BorderPane to hold everything

    outerPane.setCenter(stacky);


    // create a StackPane and add the GridPane to it
    scene.setRoot(outerPane);
    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
    stage.show();
  } 


  public void setRecs(ArrayList<Recipe> recipies) {
    this.recs = recipies;
  }

  
}
