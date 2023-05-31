package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;



/**
 * Class for the adding of recipe.
 */
public class AddRecipeUi extends OuterBoardUi {

  GridPane grid;
  ScrollPane scroll;


  AddRecipeUi(OuterBoarder outer) {
    super(outer);
    grid = new GridPane();
    scroll = new ScrollPane(grid);
  }

  @Override
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {

    VBox root = new VBox(10);
    root.setPadding(new Insets(5));

    grid.setPadding(new Insets(10, 10, 10, 10));
    grid.setVgap(5);
    grid.setHgap(5);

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
      // Units dropdown box
      ChoiceBox<String> unitChoiceBox = new ChoiceBox<>();
      unitChoiceBox.getStyleClass().add("button-search");
      unitChoiceBox.getItems().addAll("ml", "g", "pinch/s", "piece/s", "st");
      unitChoiceBox.setValue("st");

      Button removeIngredientBtn = new Button("Remove");
      removeIngredientBtn.getStyleClass().add("button-search");
      HBox ingredientRow = new HBox(10);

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

    HBox filterBox = new HBox(10, filter1, filter2, filter3,
        filter4, filter5, filter6, filter7, filter8);
    filterBox.setPadding(new Insets(10));
    grid.add(filterBox, 1, 4);


    // Add recipe button
    Button addRecipeBtn = new Button("Add Recipe");

    addRecipeBtn.getStyleClass().add("button-search");

    grid.add(addRecipeBtn, 0, 5, 2, 1); // set the column span to 2
    // set the alignment of the button to the center
    GridPane.setHalignment(addRecipeBtn, javafx.geometry.HPos.CENTER);
    addRecipeBtn.setOnAction(e -> {
      try {
        
        Set<String> selectedFilters = new HashSet<>();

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
         
        String name = nameField.getText();
        String shortDesc = shortDescField.getText();
        String ingred = ingredientsLabel.getText();
        String desc = descArea.getText();
        if (name.isEmpty() || shortDesc.isEmpty() || ingred.isEmpty() || desc.isEmpty()) {
          emptyValues();
        } else {
          if (this.logicMenu instanceof AddRecipe) {
            AddRecipe recipe = (AddRecipe) this.logicMenu;
            if (name.equals(recipe.getName()) && !name.equals("")) {
              recipe.createRecipe(name, shortDesc, ingred, desc, ingredientRows, selectedFilters);
              grid.getChildren().clear();
              this.displayState(stage, scene, outerPane);
            } else if (recipe.checkName(name)) {
              System.out.println("hai8dh99999");
              System.out.println(recipe.getName());
              System.out.println(name);

              nameExists();
            } else {
              recipe.createRecipe(name, shortDesc, ingred, desc, ingredientRows, selectedFilters);
              grid.getChildren().clear();
              this.displayState(stage, scene, outerPane);
            }
          } else {
            Label notSuccessLabel = new Label("");
            notSuccessLabel.setTextFill(Color.RED);
            grid.add(notSuccessLabel, 2, 6);
            notSuccessLabel.setText("Something went wrong, please try again.");
          }
        }
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });
    if (this.logicMenu instanceof AddRecipe) {
      AddRecipe addRecipe = (AddRecipe) this.logicMenu;
      if (addRecipe.getName() != "") {
        Label warningLabel = new Label("If you edit this recipe all custom tags will be removed.");
        warningLabel.setStyle("-fx-text-fill: red;");

        grid.add(warningLabel, 0, 6, 2, 1); // set the column span to 2
        addRecipeBtn.setText("Edit Recipe");
        nameField.setText(addRecipe.getName());
        shortDescField.setText(addRecipe.getShortDesc());
        descArea.setText(addRecipe.getDesc());
        for (int i = 0; i < addRecipe.getTags().size(); i++) {
          if (addRecipe.getTags().get(i).equals("Vegetarian")) {
            filter1.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Vegan")) {
            filter2.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Lactose free")) {
            filter3.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Gluten free")) {
            filter4.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Starter")) {
            filter5.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Main course")) {
            filter6.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Dessert")) {
            filter7.setSelected(true);
          } else if (addRecipe.getTags().get(i).equals("Sweets")) {
            filter8.setSelected(true);
          }
        }

        List<String> ing = addRecipe.getIngs();
        if (ing != null) {
          int total = ing.size() / 3;

          for (int i = 0; i < total; i++) {
            System.out.println("asdasdsadsadasdsadsadkjjjjjjjjjjoidsnmgiouashodsiufghasdoiufhasd");
            System.out.println("Ingrridients");


            ChoiceBox<String> unitChoiceBox = new ChoiceBox<>();
            unitChoiceBox.getStyleClass().add("button-search");
            unitChoiceBox.getItems().addAll("ml", "g", "pinch/s", "piece/s", "st");
            unitChoiceBox.setValue("st");

            Button removeIngredientBtn = new Button("Remove");
            removeIngredientBtn.getStyleClass().add("button-search");
            HBox ingredientRow = new HBox(10);

            removeIngredientBtn.setOnAction(event -> {
              ingredientsVbox.getChildren().remove(ingredientRow);
              ingredientRows.remove(ingredientRow);
            });

            TextField ingredientNameField = new TextField();
            TextField ingredientQuantityField = new TextField();
            ingredientNameField.getStyleClass().add("ios-field");
            ingredientQuantityField.getStyleClass().add("ios-field");

            ingredientQuantityField.setText(ing.get(i * 3));
            unitChoiceBox.setValue(ing.get(3 * i + 1));
            ingredientNameField.setText(ing.get(3 * i + 2));



            ingredientRow.getChildren().addAll(removeIngredientBtn, ingredientNameField, 
                ingredientQuantityField, unitChoiceBox);

            ingredientRows.add(ingredientRow);
            ingredientsVbox.getChildren().add(ingredientRow);
          }
        }
      }
    }

    outerPane.setCenter(scroll);
    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.show();
  }

  /**
   * Displays an error message if someone is trying to add an empty recipe.
   */
  public void emptyValues() {
    Label notSuccessLabel = new Label("");
    notSuccessLabel.setTextFill(Color.RED);
    grid.add(notSuccessLabel, 2, 6);
    notSuccessLabel.setText("You can not add an empty recipe");
    FadeTransition notSuccessFade = new FadeTransition(Duration.millis(2000), notSuccessLabel);
    notSuccessFade.setFromValue(1.0);
    notSuccessFade.setToValue(0.0);

    // play the animation
    notSuccessFade.play();
  }

  /**
   * .
   */

  public void success() {
    Label successLabel = new Label("");
    successLabel.setTextFill(Color.GREEN);
    grid.add(successLabel, 2, 6);
    successLabel.setText("Recipe added successfully");
    FadeTransition successFade = new FadeTransition(Duration.millis(2000), successLabel);
    successFade.setFromValue(1.0);
    successFade.setToValue(0.0);

    // play the animation
    successFade.play();
  }

  /**
   * Displays an error message if name matches with one in the database.
   */
  public void nameExists() {
    Label notSuccessLabel = new Label("");
    notSuccessLabel.setTextFill(Color.RED);
    grid.add(notSuccessLabel, 2, 6);
    notSuccessLabel.setText("A recipe with this name already exists");
    FadeTransition notSuccessFade = new FadeTransition(Duration.millis(2000), notSuccessLabel);
    notSuccessFade.setFromValue(1.0);
    notSuccessFade.setToValue(0.0);

    // play the animation
    notSuccessFade.play();
  }
}