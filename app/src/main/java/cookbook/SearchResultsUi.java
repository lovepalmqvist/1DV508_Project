package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Search result.
 */
public class SearchResultsUi extends OuterBoardUi {
  List<Recipe> results;

  SearchResultsUi(OuterBoarder outer, List<Recipe> results) {
    super(outer);
    this.results = results;
    System.out.println(results.size());
    System.out.println("size");

  }

  /**
   * Displays the search result.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {
    if (results.isEmpty()) {
      Label stufftodo = new Label(
          "No Results Found\nYour search did not match any recipes\n"
          + "Please try a different search term");
      outerPane.setCenter(stufftodo);
      scene.setRoot(outerPane);
      stage.setScene(scene);
      stage.show();
      return;
    }

    VBox recipeList = new VBox();
    recipeList.setSpacing(10);
    recipeList.setPadding(new Insets(10));
    recipeList.setStyle("-fx-background-color: white;");
  
    for (Recipe recipe : results) {
      System.out.println(recipe.getName());
      Label nameLabel = recipe.getNameLabelWithHyperlink();
      nameLabel.setStyle("-fx-font-size: 18pt; -fx-font-weight: bold; -fx-text-fill: #222;");
      Label descriptionLabel = new Label(recipe.getShortDescription());
      descriptionLabel.setStyle("-fx-font-size: 12pt; -fx-text-fill: #555;");
          
      recipeList.getChildren().addAll(nameLabel, descriptionLabel);          
    }

    ScrollPane scrollPane = new ScrollPane(recipeList);
    scrollPane.setFitToWidth(true);

    BorderPane mainPane = new BorderPane(scrollPane);
    mainPane.setStyle("-fx-background-color: #f5f5f5;");
    outerPane.setCenter(mainPane);
    scene.setRoot(outerPane);
    stage.setScene(scene);
    stage.show();
  }
}

