package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Pair;


/**
 * The class that displays dinner lists.
 */
public class DinnerListUi extends OuterBoardUi {

  /**
 * Simple "makes this field into this." method.
 */

  public void setRecipe(Recipe chosenRec) {
    this.chosenRec = chosenRec;
  }

  private Recipe chosenRec;

  

  DinnerListUi(DinnerList logic, Integer weekExtend, Pair<VBox, GridPane> pair, HBox buttonBox) {
    super(logic);
    this.pair = pair;
    this.buttonBox = buttonBox;
  }

  DinnerListUi(DinnerList logic, Integer weekExtend, HBox buttonBox) {
    super(logic);
    this.pair = null;
    this.buttonBox = buttonBox;
  }


  private HBox buttonBox;

  private Pair<VBox, GridPane> pair;

  private Label nameWithHyper;




  /**
   * The function that'll add the UI for the dinner list.
   * Uses the VBox and GridPane from the settingTheScene function.
   */

  public void displayState(Stage primaryStage, Scene scene, BorderPane borderpane) {

    if (chosenRec == null) {
      buttonBox.setAlignment(Pos.BOTTOM_LEFT); // Set the alignment to bottom left
      VBox coolbox = pair.getKey();
      coolbox.getChildren().add(buttonBox);
      ScrollPane scrollWeek = new ScrollPane();
      scrollWeek.setContent(coolbox);
      
      // Create a SplitPane to hold the week VBox and the recipe grid
      SplitPane splitPane = new SplitPane();
      splitPane.setOrientation(Orientation.HORIZONTAL);
      GridPane recipeGrid = new GridPane();
      recipeGrid.getChildren().add(pair.getValue());
      if (nameWithHyper != null) {
        recipeGrid.getChildren().add(nameWithHyper);
      }
      splitPane.getItems().addAll(scrollWeek, recipeGrid);
      StackPane stacky = new StackPane();
      stacky.getChildren().addAll(splitPane);
      borderpane.setCenter(stacky);

      primaryStage.setScene(scene);
      primaryStage.setFullScreen(true);
      primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
      primaryStage.setTitle("Dinner List");
      primaryStage.show();
    } else {
      RecipeUi recUi = new RecipeUi(chosenRec);
      try {
        recUi.displayState(primaryStage, scene, borderpane);
      } catch (HeadlessException | SQLException | IOException e) {
        System.out.println("DisplayState in DinnerListUi has failed.");
        e.printStackTrace();
      }
    }
  }
}
