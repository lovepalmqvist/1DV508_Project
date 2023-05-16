package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * The ui for the main menu.
 */
public class SearchUi extends OuterBoardUi {

  SearchUi(Search menu) {
    super(menu);
  }

  /**
   * Displays main menu.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {
    Label searchLabel = new Label("Search:");
    TextField searchField = new TextField();
    CheckBox filter1 = new CheckBox("Vegetarian");
    CheckBox filter2 = new CheckBox("Vegan");
    CheckBox filter3 = new CheckBox("Lactose free");
    CheckBox filter4 = new CheckBox("Gluten free");
    CheckBox filter5 = new CheckBox("Starter");
    CheckBox filter6 = new CheckBox("Main course");
    CheckBox filter7 = new CheckBox("Dessert");
    CheckBox filter8 = new CheckBox("Sweets");

    
    HBox searchBox = new HBox(10, searchLabel, searchField);
    searchBox.setPadding(new Insets(10));
    searchBox.setAlignment(Pos.CENTER_LEFT);
    
    HBox filterBox = new HBox(10, filter1, filter2, filter3, filter4, filter5, filter6, filter7, filter8);
    filterBox.setPadding(new Insets(10));
    filterBox.setAlignment(Pos.CENTER_LEFT);

    Button searchButton = new Button("Sök");
    searchButton.setOnAction(e -> {
      String query = searchField.getText();
      try {
        SearchByRecipe searchByRecipe = new SearchByRecipe();
        List<Recipeforsearch> searchResults = searchByRecipe.search(query);
        System.out.println("Resultat");
        System.out.println(searchResults);
        SearchResultsUi ui = new SearchResultsUi(logicMenu, searchResults);
        ui.start(stage, scene);

      } catch (Exception ex) {
        ex.printStackTrace();
      }
    });


    HBox buttonBox = new HBox(10, searchButton);
    buttonBox.setPadding(new Insets(10));
    buttonBox.setAlignment(Pos.CENTER_LEFT);

    Label title = new Label("Available Recipes:");
    title.setFont(Font.font("Arial", FontPosture.ITALIC, 15));

    
    VBox searchAndFilterBox = new VBox(10, searchBox, filterBox, buttonBox, title);
    searchAndFilterBox.setPadding(new Insets(10));
    searchAndFilterBox.setAlignment(Pos.CENTER);
    searchAndFilterBox.setPadding(new Insets(50, 10, 350, 300)); // Add top padding to move it

    ScrollPane scrollPane = new ScrollPane(searchAndFilterBox);
    scrollPane.setFitToWidth(false);
    scrollPane.setFitToHeight(false);
    outerPane.setCenter(scrollPane);

    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();

    Button refreshButton = new Button("Apply filter(s)");
    filterBox.getChildren().add(refreshButton);
    refreshButton.setOnAction(e -> {
      try {
        List<String> selectedFilters = new ArrayList<>();
        if (filter1.isSelected()) {
          selectedFilters.add("Vegetarian");
        }
        if (filter2.isSelected()) {
          selectedFilters.add("Vegan");
        }
        if (filter3.isSelected()) {
          selectedFilters.add("Lactose free");
        }
        if (filter4.isSelected()) {
          selectedFilters.add("Gluten free");
        }
        if (filter5.isSelected()) {
          selectedFilters.add("Starter");
        }
        if (filter6.isSelected()) {
          selectedFilters.add("Main course");
        }
        if (filter7.isSelected()) {
          selectedFilters.add("Dessert");
        }
        if (filter8.isSelected()) {
          selectedFilters.add("Sweets");
        }
        String whereClause = "";
        if (!selectedFilters.isEmpty()) {
          whereClause = "WHERE Tags.TagName IN ('" + String.join("', '", selectedFilters) + "')";
        }

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(
              "SELECT DISTINCT Recipies.RecID, Recipies.name, Recipies.description FROM Recipies "
              + "JOIN RecipeTags ON Recipies.RecID = RecipeTags.RecID "
              + "JOIN Tags ON RecipeTags.TagID = Tags.TagID "
              + whereClause + "GROUP BY Recipies.RecID "
              + "HAVING COUNT(DISTINCT Tags.TagName) = " + selectedFilters.size());

        if (selectedFilters.isEmpty()) {
          rs = stmt.executeQuery("SELECT * FROM Recipies");
        }

        List<Node> children = searchAndFilterBox.getChildren();
        List<Node> toRemove = new ArrayList<>();
        for (Node child : children) {
          if (child instanceof Label
              && ((Label) child).getText().equals("Available Recipes:")) {
            continue;
          }
          if (child instanceof Label) {
            toRemove.add(child);
          }
        }
        children.removeAll(toRemove);

        while (rs.next()) {
          String name = rs.getString("name");
          Label recipeLabel = new Label(name);
          recipeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
          searchAndFilterBox.getChildren().add(recipeLabel);
        }

      } catch (SQLException ex) {
        Label error = new Label("An error has occurred: " + ex.getMessage());
        searchAndFilterBox.getChildren().add(error);
      }
    });

    Statement stmt = conn.createStatement();
    ResultSet rs = stmt.executeQuery("SELECT * FROM Recipies");
    while (rs.next()) {
      String name = rs.getString("name");
      Label recipeLabel = new Label(name);
      recipeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
      searchAndFilterBox.getChildren().add(recipeLabel);
    }

    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.show();
        
  }
}
