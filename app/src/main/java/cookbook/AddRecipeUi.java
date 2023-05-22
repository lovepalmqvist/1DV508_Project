package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;


/**
 * Class for the adding of recipe.
 */
public class AddRecipeUi extends OuterBoardUi {

  AddRecipeUi(OuterBoarder outer) {
    super(outer);

  }

  @Override
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {

    VBox root = new VBox(10);
    root.setPadding(new Insets(5));
    stage.setTitle("Add Recipe");


    GridPane grid = new GridPane();
    grid.setPadding(new Insets(10, 10, 10, 10));
    grid.setVgap(5);
    grid.setHgap(5);

    // Added recipe message
    Label successLabel = new Label("");
    successLabel.setTextFill(Color.GREEN);
    grid.add(successLabel, 1, 4);

    // Recipe name
    Label nameLabel = new Label("Recipe name:");
    grid.add(nameLabel, 0, 0);
    //root.setSpacing(20);
    TextField nameField = new TextField();
    nameField.getStyleClass().add("ios-field");
    grid.add(nameField, 1, 0);
    //root.setSpacing(10);


    // Short description
    Label shortDescLabel = new Label("Short Description:");
    grid.add(shortDescLabel, 0, 1);
    TextField shortDescField = new TextField();
    shortDescField.getStyleClass().add("ios-field");
    grid.add(shortDescField, 1, 1);

    // Ingredients
    Label ingredientsLabel = new Label("Ingredients:");
    grid.add(ingredientsLabel, 0, 2);

    VBox ingredientsVbox = new VBox(5);

    List<HBox> ingredientRows = new ArrayList<>();

    Button addIngredientBtn = new Button("Add Ingredient");
    addIngredientBtn.getStyleClass().add("button-search");

    addIngredientBtn.setOnAction(e -> {
      HBox ingredientRow = new HBox(10);

    

      // Units dropdown box
      ChoiceBox<String> unitChoiceBox = new ChoiceBox<>();
      unitChoiceBox.getStyleClass().add("button-search");
      unitChoiceBox.getItems().addAll("ml", "g", "pinch/s", "piece/s");
      unitChoiceBox.setValue("unit/s");

      Button removeIngredientBtn = new Button("Remove");
      removeIngredientBtn.getStyleClass().add("button-search");

      removeIngredientBtn.setOnAction(event -> {
        ingredientsVbox.getChildren().remove(ingredientRow);
        ingredientRows.remove(ingredientRow);
      });

      TextField ingredientNameField = new TextField();
      TextField ingredientQuantityField = new TextField();
      ingredientNameField.getStyleClass().add("ios-field");
      ingredientQuantityField.getStyleClass().add("ios-field");


      ingredientRow.getChildren().addAll(removeIngredientBtn, ingredientNameField, 
          ingredientQuantityField, unitChoiceBox);

      ingredientRows.add(ingredientRow);

      ingredientsVbox.getChildren().add(ingredientRow);
    });

    ingredientsVbox.getChildren().add(addIngredientBtn);

    grid.add(ingredientsVbox, 1, 2);

    

    // Detailed description
    Label descLabel = new Label("Detailed Description:");
    descLabel.getStyleClass().add("ios-field");

    grid.add(descLabel, 0, 3);
    TextArea descArea = new TextArea();
    
    grid.add(descArea, 1, 3);
    

    CheckBox filter1 = new CheckBox("Vegetarian");
    CheckBox filter2 = new CheckBox("Vegan");
    CheckBox filter3 = new CheckBox("Lactose free");
    CheckBox filter4 = new CheckBox("Gluten free");
    CheckBox filter5 = new CheckBox("Starter");
    CheckBox filter6 = new CheckBox("Main course");
    CheckBox filter7 = new CheckBox("Dessert");
    CheckBox filter8 = new CheckBox("Sweets");

    Button addButton = new Button("Add tag(s)");
    addButton.getStyleClass().add("button-search");


    HBox filterBox = new HBox(10, filter1, filter2, filter3,
        filter4, filter5, filter6, filter7, filter8, addButton);
    filterBox.setPadding(new Insets(10));
    grid.add(filterBox, 1, 4);

    Set<String> selectedFilters = new HashSet<>();
    addButton.setOnAction(e -> {
      try {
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
      } catch (Exception ex) {
        ex.printStackTrace();
      }
    });

    // Add recipe button
    Button addRecipeBtn = new Button("Add Recipe");
    addRecipeBtn.getStyleClass().add("button-search");

    grid.add(addRecipeBtn, 0, 5, 2, 1); // set the column span to 2
    // set the alignment of the button to the center
    GridPane.setHalignment(addRecipeBtn, javafx.geometry.HPos.CENTER);
    addRecipeBtn.setOnAction(e -> {
      try {
        String name = nameField.getText();
        String shortDesc = shortDescField.getText();
        String ingredients = ingredientsLabel.getText();
        String desc = descArea.getText();
        if (this.logicMenu instanceof AddRecipe) {
          AddRecipe recipe = (AddRecipe) this.logicMenu;
          recipe.createRecipe(name, shortDesc, ingredients, desc, ingredientRows, selectedFilters);
          successLabel.setText("Recipe added successfully");
        } else {
          successLabel.setText("Something went wrong, please try again.");
        }
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });
    outerPane.setCenter(grid);
    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.show();
    
  }
  
}
