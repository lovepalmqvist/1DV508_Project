package cookbook;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The class that allows you to click on a tag to pull up the 
 * recipies with that/those tag/s.
 */

public class SearchViaTag extends Application {

  private HBox recipeBox = new HBox(); // Box for where the recipes will go

  // Code to display recipes for the selected tag
  private void displayRecipesForTags(List<String> tags) {
    recipeBox.getChildren().clear(); // clear any existing recipes
    var count = tags.size();
    
    try {
      // establish a connection to the database
      final Connection conn = DriverManager.getConnection(
          // Remember to write in password
          "jdbc:mysql://localhost:3306/cookbook?user=root&password=&useSSL=false");
        
      // construct a SQL query based on the tags
      StringBuilder queryBuilder = new StringBuilder(
          "SELECT DISTINCT r.* FROM Recipies r INNER JOIN Tags t ON r.RecID = t.RecID \n" 
          +
          "WHERE t.Tag IN (");
      for (int i = 0; i < tags.size(); i++) {
        if (i > 0) {
          queryBuilder.append(", ");
        }
        queryBuilder.append("'" + tags.get(i) + "'");
      }
      queryBuilder.append(") GROUP BY r.RecID HAVING COUNT(DISTINCT t.Tag) = " + count);
            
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
      conn.close();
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

    // Retrieving tags
    try {
      Connection conn = DriverManager.getConnection(
          // Remember to write in password
          "jdbc:mysql://localhost:3306/cookbook?user=root&password=&useSSL=false");
      PreparedStatement stmt = conn.prepareStatement("SELECT DISTINCT Tag FROM Tags");
      ResultSet rs = stmt.executeQuery();
  
      while (rs.next()) {
        String tagg = rs.getString("Tag");
        tagList.add(tagg);
      }
  
      conn.close();
    } catch (SQLException e) {
      e.printStackTrace();
    }

    // Code that goes through the taken tags, turn them into ToggleButtons.
    // When the buttons then are selected, 
    HBox tagBox = new HBox();
    List<String> selectedTags = new ArrayList<>();
    for (String tagFromData : tagList) {
      ToggleButton tagTogglingButton = new ToggleButton(tagFromData);
      tagTogglingButton.setOnAction(e -> {
        if (tagTogglingButton.isSelected()) {
          String chosenTag = tagTogglingButton.getText();
          selectedTags.add(chosenTag);
          displayRecipesForTags(selectedTags);
        } else {
          String selectedTag = tagTogglingButton.getText();
          selectedTags.remove(selectedTag);
          if (selectedTags.size() > 0) {
            displayRecipesForTags(selectedTags);
          } else {
            recipeBox.getChildren().clear();
          }
        }
      });
      tagBox.getChildren().add(tagTogglingButton);
    }

    Label title = new Label("Tag-searcher");
    root.getChildren().addAll(title, tagBox, recipeBox);

    primaryStage.setScene(new Scene(root, 400, 200));
    primaryStage.setTitle("Search Via Tag");
    primaryStage.show();
  
  }  
}

