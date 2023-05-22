package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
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


    ArrayList<Recipe> allReci = new ArrayList<>();
    for (Integer i = 0; i < recs.size(); i++) {
      allReci.add(recs.get(i));
    }
    VBox recipeContainer = new VBox();
    recipeContainer.setSpacing(10);
    recipeContainer.setPadding(new Insets(10));
  
    for (Recipe recipe : allReci) {
      Label nameLabel = recipe.getNameLabelWithHyperlink();
      Label descriptionLabel = new Label(recipe.getShortDescription());      
      Button button = new Button("X");
      button.setOnAction(e -> {
        try {
          recipe.unstar();
          logicMenu.goToFavorite();
        } catch (SQLException | HeadlessException | IOException e1) {
          // TODO Auto-generated catch block
          e1.printStackTrace();
        }
      });
      button.setTranslateY(-5);
      button.getStyleClass().add("button-search");
      VBox recipeNode = new VBox(nameLabel, descriptionLabel);
      HBox allTogether = new HBox(recipeNode, button);
      recipeContainer.getChildren().add(allTogether);

    }

    ScrollPane scrollPane = new ScrollPane(recipeContainer);
    scrollPane.setFitToWidth(true);

    BorderPane mainPane = new BorderPane(scrollPane);
    outerPane.setCenter(mainPane);
    scene.setRoot(outerPane);
    stage.setScene(scene);
    stage.show();
  } 


  public void setRecs(ArrayList<Recipe> recipies) {
    this.recs = recipies;
  }

  
}

