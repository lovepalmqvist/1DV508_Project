package cookbook;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * Class that searches the ingredients (after tags?).
 */
public class SearchIngredients extends Application {

  private HBox recipeBox = new HBox(); // Box for where the recipes will go
  private TextField searchField;

  // Code to display recipes for the selected tag
  private void displayRecipesForTags(List<String> tags) {
    recipeBox.getChildren().clear(); // clear any existing recipes

    String searchTerms = searchField.getText().toLowerCase(); // get the search terms entered
    List<String> ingredientList = Arrays.asList(searchTerms.split(
        "\\s*,\\s*")); // split the search terms by comma

    try {
      // establish a connection to the database
      final Connection conn = DriverManager.getConnection(
            // Remember to write in password
            "jdbc:mysql://localhost:3306/cookbook?user=root&password=hej123456"
              + "&useSSL=false&allowPublicKeyRetrieval=true");

      // construct a SQL query based on the search terms
      StringBuilder queryBuilder = new StringBuilder(
            "SELECT DISTINCT r.* FROM Recipies r INNER JOIN RecipeMeasures" 
            + "rm ON r.RecID = rm.RecID INNER "
            + "JOIN Ingredients i ON rm.IngID = i.IngID\n"
                    +
                    "WHERE LOWER(i.name) IN (");
      for (int i = 0; i < ingredientList.size(); i++) {
        if (i > 0) {
          queryBuilder.append(", ");
        }
        queryBuilder.append("'" + ingredientList.get(i) + "'");
      }
      queryBuilder.append(") GROUP BY r.RecID HAVING COUNT(DISTINCT i.name) = " 
          + ingredientList.size());

      // execute the query and get the results
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery(queryBuilder.toString());

      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String recipeName = rs.getString("name");
        String recipeInstructions = rs.getString("description");

        Label nameLabel = new Label(recipeName);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16pt");

        TextArea instructionsTextArea = new TextArea(recipeInstructions);
        instructionsTextArea.setEditable(false);
        instructionsTextArea.setWrapText(true);
        instructionsTextArea.setMaxWidth(600);
        instructionsTextArea.setMaxHeight(200);

        VBox recipeVbox = new VBox();
        recipeVbox.getChildren().addAll(nameLabel, instructionsTextArea);

        recipeBox.getChildren().add(recipeVbox);
      }

      // close the connection to the database
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  @Override
    public void start(Stage primaryStage) throws Exception {
    VBox root = new VBox(10);
    root.setPadding(new Insets(5));
    recipeBox.setSpacing(20);
    recipeBox.setSpacing(10);
    ArrayList<String> tagList = new ArrayList<>();

    // Add search bar
    searchField = new TextField();
    searchField.setPromptText("Enter search terms...");
    searchField.setOnAction(event -> {
      // When the user enters new search terms and presses enter, update the displayed recipes
      List<String> ingredientList = Arrays.asList(
                searchField.getText().toLowerCase().split("\\s*,\\s*"));
      displayRecipesForTags(tagList);
    });

    // Retrieving tags
    try {
      Connection conn = DriverManager.getConnection(
            // Remember to write in password
            "jdbc:mysql://localhost:3306/cookbook?user=root&password=hej123456"
            + "&useSSL=false&allowPublicKeyRetrieval=true");
      PreparedStatement stmt = conn.prepareStatement("SELECT DISTINCT Tag FROM Tags");
      ResultSet rs = stmt.executeQuery();

    } catch (SQLException e) {
      e.printStackTrace();
    }

    // Code that goes through the taken tags, turn them into ToggleButtons.
    // When the buttons then are selected,

    // Add search bar to layout
    root.getChildren().addAll(searchField, recipeBox);

    primaryStage.setScene(new Scene(root, 400, 200));
    primaryStage.setTitle("JavaFX");
    primaryStage.show();
  }
}
