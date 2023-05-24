package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Logic for adding recipe.
 */

public class AddRecipe extends OuterBoarder {
  private String initialName = "";
  private String initialDesc = "";
  private Integer intialRecId = -1;
  private Recipe recToChange;
  private String initialShortDesc = "";
  private List<String> tags;
  private List<String> ingridients;



  AddRecipe(int currentUser, Stage currentstage, Scene importantScene, boolean admin) {
    super(currentUser, currentstage, importantScene, admin);
  }

  public void initiateUi() throws HeadlessException, SQLException, IOException {
    AddRecipeUi ui = new AddRecipeUi(this);
    ui.start(this.stage, this.scene);
  }


  /**
   * Function that creates recipe.
   */
  public void createRecipe(String name, String shortDesc, String ingredients,
      String desc, List<HBox> ingredientRows, Set<String> selectedFilters) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    if (initialName.equals("")) {
      
      // Create the SQL insert statement for the recipe
      String recipeSql = "INSERT INTO Recipies ("
          + "name, shortdescription, description, creatorID) VALUES (?, ?, ?, ?)";

      // Create a prepared statement with the SQL insert statement
      PreparedStatement recipeStmt = 
          conn.prepareStatement(recipeSql, Statement.RETURN_GENERATED_KEYS);
      recipeStmt.setString(1, name);
      recipeStmt.setString(2, shortDesc);
      recipeStmt.setString(3, desc);
      recipeStmt.setInt(4, this.user);



      // Execute the prepared statement
      int affectedRows = recipeStmt.executeUpdate();

      if (affectedRows == 0) {
        throw new SQLException("Creating recipe failed, no rows affected.");
      }

      // Get the recipe ID of the newly inserted recipe
      int recipeId = 0;
      try (ResultSet generatedKeys = recipeStmt.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          recipeId = generatedKeys.getInt(1);

          // Insert each ingredient and quantity into the database
          for (HBox ingredientRow : ingredientRows) {
            TextField ingredientNameField = (TextField) ingredientRow.getChildren().get(1);
            TextField ingredientQuantityField = (TextField) ingredientRow.getChildren().get(2);
            ChoiceBox<String> unitChoiceBox =
                (ChoiceBox<String>) ingredientRow.getChildren().get(3);

            String ingredientName = ingredientNameField.getText();
            String ingredientQuantity = ingredientQuantityField.getText();
            String unit = unitChoiceBox.getValue();

            // Create the SQL insert statement for the ingredient
            String ingredientSql = "INSERT INTO Ingredients (name) VALUES (?)";


            // Create a prepared statement with the SQL insert statement for the ingredient
            PreparedStatement ingredientStmt = 
                conn.prepareStatement(ingredientSql, Statement.RETURN_GENERATED_KEYS);
            // Makes the ingredient name lowercase.
            ingredientStmt.setString(1, ingredientName.toLowerCase());

            // Execute the prepared statement for the ingredient
            int ingredientAffectedRows = ingredientStmt.executeUpdate();

            if (ingredientAffectedRows == 0) {
              throw new SQLException("Creating ingredient failed, no rows affected.");
            }

            // Get the ingredient ID of the newly inserted ingredient
            try (ResultSet generatedKeys2 = ingredientStmt.getGeneratedKeys()) {
              if (generatedKeys2.next()) {
                int ingredientId = generatedKeys2.getInt(1);

                // Create the SQL insert statement for the recipe ingredient
                String recipeIngredientSql = "INSERT INTO RecipeMeasures "
                    + "(RecID, IngID, Amount, Unit) VALUES (?, ?, ?, ?)";

                // Create a prepared statement with the SQL insert
                // statement for the recipe ingredient
                PreparedStatement recipeIngredientStmt = conn.prepareStatement(recipeIngredientSql);
                recipeIngredientStmt.setInt(1, recipeId);
                recipeIngredientStmt.setInt(2, ingredientId);
                recipeIngredientStmt.setString(3, ingredientQuantity);
                recipeIngredientStmt.setString(4, unit);


                // Execute the prepared statement for the recipe ingredient
                recipeIngredientStmt.execute();
                recipeIngredientStmt.closeOnCompletion();
              } else {
                throw new SQLException("Creating ingredient failed, no ID obtained.");
              }
            }
          }

        }

      }
      String recipeTagSql = "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)";
      PreparedStatement recipeTagStmt = conn.prepareStatement(recipeTagSql);
      recipeTagStmt.setInt(1, recipeId);

      for (String filter : selectedFilters) {
        // Get the TagID for the selected filter
        // Can be removed if TagID is retrived instead of name in AddRecipeUi thing.
        String getTagIdSql = "SELECT TagID FROM Tags WHERE TagName = ?";
        PreparedStatement getTagIdStmt = conn.prepareStatement(getTagIdSql);
        getTagIdStmt.setString(1, filter);
        ResultSet tagIdRes = getTagIdStmt.executeQuery();

        if (tagIdRes.next()) {
          int tagId = tagIdRes.getInt("TagID");
          recipeTagStmt.setInt(2, tagId);
          recipeTagStmt.executeUpdate();
        }
      }

    } else {
      updateRecipe(name, desc, shortDesc, intialRecId);
      this.recToChange.deleteTags();
      this.recToChange.deleteIngredients(); 

      
      // Insert each ingredient and quantity into the database
      for (HBox ingredientRow : ingredientRows) {
        TextField ingredientNameField = (TextField) ingredientRow.getChildren().get(1);
        TextField ingredientQuantityField = (TextField) ingredientRow.getChildren().get(2);
        ChoiceBox<String> unitChoiceBox = (ChoiceBox<String>) ingredientRow.getChildren().get(3);

        String ingredientName = ingredientNameField.getText();
        String ingredientQuantity = ingredientQuantityField.getText();
        String unit = unitChoiceBox.getValue();

        // Create the SQL insert statement for the ingredient
        String ingredientSql = "INSERT INTO Ingredients (name) VALUES (?)";


        // Create a prepared statement with the SQL insert statement for the ingredient
        PreparedStatement ingredientStmt = 
            conn.prepareStatement(ingredientSql, Statement.RETURN_GENERATED_KEYS);
        // Makes the ingredient name lowercase.
        ingredientStmt.setString(1, ingredientName.toLowerCase());

        // Execute the prepared statement for the ingredient
        int ingredientAffectedRows = ingredientStmt.executeUpdate();

        if (ingredientAffectedRows == 0) {
          throw new SQLException("Creating ingredient failed, no rows affected.");
        }

        // Get the ingredient ID of the newly inserted ingredient
        try (ResultSet generatedKeys2 = ingredientStmt.getGeneratedKeys()) {
          if (generatedKeys2.next()) {
            int ingredientId = generatedKeys2.getInt(1);

            // Create the SQL insert statement for the recipe ingredient
            String recipeIngredientSql = "INSERT INTO RecipeMeasures "
                + "(RecID, IngID, Amount, Unit) VALUES (?, ?, ?, ?)";

            // Create a prepared statement with the SQL insert statement for the recipe ingredient
            PreparedStatement recipeIngredientStmt = conn.prepareStatement(recipeIngredientSql);
            recipeIngredientStmt.setInt(1, intialRecId);
            recipeIngredientStmt.setInt(2, ingredientId);
            recipeIngredientStmt.setString(3, ingredientQuantity);
            recipeIngredientStmt.setString(4, unit);


            // Execute the prepared statement for the recipe ingredient
            recipeIngredientStmt.execute();
            recipeIngredientStmt.closeOnCompletion();
          } else {
            throw new SQLException("Creating ingredient failed, no ID obtained.");
          }

        }
      }
          
      String recipeTagSql = "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)";
      PreparedStatement recipeTagStmt = conn.prepareStatement(recipeTagSql);
      recipeTagStmt.setInt(1, this.intialRecId);

      for (String filter : selectedFilters) {
        // Get the TagID for the selected filter
        // Can be removed if TagID is retrived instead of name in AddRecipeUi thing.
        String getTagIdSql = "SELECT TagID FROM Tags WHERE TagName = ?";
        PreparedStatement getTagIdStmt = conn.prepareStatement(getTagIdSql);
        getTagIdStmt.setString(1, filter);
        ResultSet tagIdRes = getTagIdStmt.executeQuery();

        if (tagIdRes.next()) {
          int tagId = tagIdRes.getInt("TagID");
          recipeTagStmt.setInt(2, tagId);
          recipeTagStmt.executeUpdate();
        }
      }
      RecipeUi uiToUse = new RecipeUi(recToChange);
      try {
        uiToUse.start(stage, scene);
      } catch (HeadlessException | IOException e) {
        e.printStackTrace();
      }
    }

    

  }


  /**
   * Sets the add recipe ui values.
   */
  public void setValues(String name, String strings, String shortDesc, Integer recId, Recipe rec) {
    this.initialName = name;
    this.initialDesc = strings;
    this.initialShortDesc = shortDesc;
    this.intialRecId = recId;
    this.recToChange = rec;
    List<String> tags = fetchTags(recId);
    this.tags = tags;
    try {
      this.ingridients = fetchIngridients(recId);
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  private List<String> fetchTags(Integer recId) {
    List<String> list = new ArrayList<>();
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String val = "select Tags.TagName from Recipies join RecipeTags on RecipeTags.RecID ="
          + " Recipies.RecID join Tags on Tags.TagID = RecipeTags.TagID where Recipies.recid = ?";
      PreparedStatement pstmt = conn.prepareStatement(val);
      pstmt.setInt(1, recId);
      ResultSet rs = pstmt.executeQuery();

      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String tag = rs.getString("Tags.TagName");
        list.add(tag);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  private List<String> fetchIngridients(Integer recId) throws SQLException {
    System.out.println("recid");
    System.out.println(recId);

    ArrayList<String> list = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = conn.prepareStatement(
          "SELECT RecipeMeasures.amount, RecipeMeasures.unit, Ingredients.name"  
          + " FROM Recipies "
          + " JOIN RecipeMeasures ON Recipies.recid = RecipeMeasures.recid "
          + " JOIN Ingredients ON Ingredients.Ingid = RecipeMeasures.Ingid "
          + " WHERE Recipies.recid = ?");

      pstmt.setInt(1, recId);
      ResultSet rs = pstmt.executeQuery();
      while (rs.next()) {
        Integer amount = rs.getInt("Amount");
        String unit = rs.getString("unit");
        String name = rs.getString("name");
        list.add(Integer.toString(amount));
        list.add(unit);
        list.add(name);
        System.out.println(name);
        System.out.println(unit);
        System.out.println(amount);
      } 
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;

  }



  public String getName() {
    return this.initialName;
  }  

  public String getDesc() {
    return this.initialDesc;
  }  

  public String getShortDesc() {
    return this.initialShortDesc;
  }  

  public List<String> getTags() {
    return this.tags;
  }

  public List<String> getIngs() {
    return this.ingridients;
  }


  /**
   * Updates the recipe.
   */
  public void updateRecipe(String name, String description, 
      String shortdescription, Integer recId) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    String updateQuery = "UPDATE Recipies SET name = ?"
        + ", description = ?, shortdescription = ? where recid = ?";
    PreparedStatement pstmt = conn.prepareStatement(updateQuery);
    pstmt.setString(1, name);
    pstmt.setString(2, description);
    pstmt.setString(3, shortdescription);
    pstmt.setInt(4, recId);
    pstmt.executeUpdate();

    recToChange.setName(name);
    recToChange.setDesc(description);
    recToChange.setShortDesc(shortdescription);
  }

  public Boolean checkName(String name) {
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement nameChecker = 
              conn.prepareStatement("SELECT name FROM Recipies WHERE name=?");
      nameChecker.setString(1, name);
      ResultSet rs = nameChecker.executeQuery();
      if (rs.next()) {
        return true;
      } else {
        return false;
      }
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }




}

