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
    String cssFile = getClass().getResource("style.css").toExternalForm();
    outerPane.getStylesheets().add(cssFile);

    Label searchLabel = new Label("What do you want to eat?:");
    TextField searchField = new TextField();
    searchField.getStyleClass().add("custom-search-bar");
    CheckBox filter1 = new CheckBox("Vegetarian");
    CheckBox filter2 = new CheckBox("Vegan");
    CheckBox filter3 = new CheckBox("Lactose free");
    CheckBox filter4 = new CheckBox("Gluten free");
    CheckBox filter5 = new CheckBox("Starter");
    CheckBox filter6 = new CheckBox("Main course");
    CheckBox filter7 = new CheckBox("Dessert");
    CheckBox filter8 = new CheckBox("Sweets");
    filter1.getStyleClass().add("check-box");
    filter2.getStyleClass().add("check-box");
    filter3.getStyleClass().add("check-box");
    filter4.getStyleClass().add("check-box");
    filter5.getStyleClass().add("check-box");
    filter6.getStyleClass().add("check-box");
    filter7.getStyleClass().add("check-box");
    filter8.getStyleClass().add("check-box");


    HBox searchBox = new HBox(10, searchLabel, searchField);
    searchBox.setPadding(new Insets(10));
    
    HBox filterBox = new HBox(10, filter1, filter2, filter3,
        filter4, filter5, filter6, filter7, filter8);
    filterBox.setPadding(new Insets(10));
    
    Button searchButton = new Button("Search");
    searchButton.getStyleClass().add("button-search");
    
    
    searchButton.setOnAction(e -> {

      String query = searchField.getText();
      try {
        Integer userid = logicMenu.getUser();
        Stage currentStage = logicMenu.getStage();
        Scene currentScene = logicMenu.getScene();
        Boolean adminStatus = logicMenu.getAdminStatus();
        SearchByRecipe searchByRecipe = new SearchByRecipe(userid, currentStage, currentScene, adminStatus);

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

        List<Recipe> searchResults = searchByRecipe.search(query, selectedFilters);

        SearchResultsUi ui = new SearchResultsUi(logicMenu, searchResults);
        ui.start(stage, scene);

      } catch (Exception ex) {
        ex.printStackTrace();
      }
    });


    HBox buttonBox = new HBox(10, searchButton);
    buttonBox.setPadding(new Insets(10));


    
    VBox searchAndFilterBox = new VBox(10, searchBox, filterBox, buttonBox);
    searchAndFilterBox.setPadding(new Insets(10));

    BorderPane.setAlignment(searchAndFilterBox, Pos.CENTER);

    // Creating a new VBox to hold the searchAndFilterBox and center it
    VBox centerBox = new VBox(searchAndFilterBox);
    centerBox.setAlignment(Pos.CENTER);

    // Setting the center of the outerPane to the centerBox
    outerPane.setCenter(centerBox);

    scene.setRoot(outerPane);

    // Setting the scene and displaying the stage
    stage.setScene(scene);
    stage.show();

        
  }
}
