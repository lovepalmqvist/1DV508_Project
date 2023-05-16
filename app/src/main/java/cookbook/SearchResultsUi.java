package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SearchResultsUi extends OuterBoardUi{
  List<Recipeforsearch> results;

  SearchResultsUi(OuterBoarder outer, List<Recipeforsearch> results) {
    super(outer);
    this.results = results;
  }

  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {
    if (results.isEmpty()) {
      Label stufftodo = new Label("No Results Found\nYour search did not match any recipes\nPlease try a different search term");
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
  
    for (Recipeforsearch recipe : results) {
      Label nameLabel = new Label(recipe.getName());
      nameLabel.setStyle("-fx-font-size: 18pt; -fx-font-weight: bold; -fx-text-fill: #222;");
      Label descriptionLabel = new Label(recipe.getDescription());
      descriptionLabel.setStyle("-fx-font-size: 12pt; -fx-text-fill: #555;");
          
      nameLabel.setOnMouseClicked(event -> {
        Stage recipeStage = new Stage();
        recipeStage.setTitle(recipe.getName());

        VBox recipeDetails = new VBox();
        Label nameLabel2 = new Label(recipe.getName());
        nameLabel2.setStyle("-fx-font-size: 18pt; -fx-font-weight: bold; -fx-text-fill: #222;");
        Label descriptionLabel2 = new Label(recipe.getDescription());
        descriptionLabel2.setStyle("-fx-font-size: 12pt; -fx-text-fill: #555;");
        Label ingredientsLabel = new Label("Ingredients:");
        ingredientsLabel.setStyle("-fx-font-size: 12pt; -fx-font-weight: bold; -fx-text-fill: #222;");
        
        try {
          List<String> ingredientInformation = recipe.getIngridientInformation();
          VBox ingredientsList = new VBox();
          for (String ingredient : ingredientInformation) {
            Label ingredientLabel = new Label(ingredient);
            ingredientLabel.setStyle("-fx-font-size: 12pt; -fx-text-fill: #777;");
            ingredientsList.getChildren().add(ingredientLabel);
          }
          
          recipeDetails.getChildren().addAll(nameLabel2, descriptionLabel2, ingredientsLabel, ingredientsList);
          } catch (SQLException e) {
          e.printStackTrace();
        }
        
        recipeDetails.setSpacing(10);
        recipeDetails.setPadding(new Insets(10));
        
        Scene recipeScene = new Scene(recipeDetails);
        recipeStage.setScene(recipeScene);
        recipeStage.show();
      });
          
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

