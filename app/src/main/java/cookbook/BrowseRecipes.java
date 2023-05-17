package cookbook;


// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.ResultSet;
// import java.sql.SQLException;
// import java.sql.Statement;
// import java.util.HashMap;
// import java.util.Map;
// import javafx.application.Application;
// import javafx.geometry.Insets;
// import javafx.scene.Scene;
// import javafx.scene.control.Label;
// import javafx.scene.input.MouseEvent;
// import javafx.scene.layout.VBox;
// import javafx.stage.Stage;

// /**
//  * .
//  */

// public class Cookbook extends Application {

//   private Connection conn;

//   @Override
//   public void start(Stage primaryStage) throws Exception {
//     VBox root = new VBox();
//     root.setPadding(new Insets(5));
//     Label title = new Label("Recipes from Database:");
//     VBox recipeList = new VBox();
//     recipeList.setSpacing(5);

//     try {
//       conn = DriverManager.getConnection(
//           "jdbc:mysql://localhost:3306/cookbook?user=root&password=hejsan123&useSSL=false");

//       Statement stmt = conn.createStatement();
//       ResultSet rs = stmt.executeQuery("SELECT * FROM Recipies");
//       Map<String, String> recipeDetails = new HashMap<>();
//       while (rs.next()) {
//         int id = rs.getInt("RecID");
//         String name = rs.getString("name");
//         String description = rs.getString("description");
//         recipeDetails.put(name, description);
//         Label recipeLabel = new Label(name);
//         recipeLabel.setStyle("-fx-cursor: hand; -fx-font-weight: bold;");
//         recipeLabel.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
//           VBox recipeDetailsBox = new VBox();
//           recipeDetailsBox.setSpacing(5);
//           try {
//             Statement detailsStmt = conn.createStatement();
//             String detailsQuery = "SELECT Ingredients.name, Ingredients.Unit, RecipeMeasures.Amount "
//                 + "FROM RecipeMeasures "
//                 + "JOIN Ingredients ON RecipeMeasures.IngID = Ingredients.IngID "
//                 + "WHERE RecipeMeasures.RecID = " + id;

//             ResultSet detailsRs = detailsStmt.executeQuery(detailsQuery);
//             String ingredients = "";
//             while (detailsRs.next()) {
//               String ingredientName = detailsRs.getString("name");
//               String unit = detailsRs.getString("Unit");
//               int amount = detailsRs.getInt("Amount");
//               ingredients += amount + " " + unit + " " + ingredientName + "\n";
//             }
//             String directions = recipeDetails.get(name);
//             recipeDetailsBox.getChildren().addAll(new Label("Ingredients:"), new Label(ingredients),
//                 new Label("Directions:"), new Label(directions));
//             detailsRs.close();
//             detailsStmt.close();
//           } catch (SQLException ex) {
//             Label error = new Label("An error has occurred: " + ex.getMessage());
//             recipeDetailsBox.getChildren().add(error);
//           }
//           Stage recipeStage = new Stage();
//           recipeStage.setScene(new Scene(recipeDetailsBox, 400, 400));
//           recipeStage.setTitle(name);
//           recipeStage.show();
//         });
//         recipeList.getChildren().add(recipeLabel);
//       }
//       rs.close();
//       stmt.close();
//     } catch (SQLException e) {
//       Label mysql = new Label("An error has occurred: " + e.getMessage());
//       recipeList.getChildren().add(mysql);
//     }

//     root.getChildren().addAll(title, recipeList);
//     primaryStage.setScene(new Scene(root, 600, 400));
//     primaryStage.setTitle("Cookbook");
//     primaryStage.show();
//   }

//   public static void main(String[] args) {
//     Application.launch(args);
//   }
// }

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * .
 */

public class BrowseRecipes {
 
  private ArrayList<Map<String, String>> recipes;

  /**
   * .
   */
  public BrowseRecipes() {
    recipes = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery("SELECT * FROM Recipies");
      while (rs.next()) {
        int id = rs.getInt("RecID");
        String name = rs.getString("name");
        String description = rs.getString("description");
        Map<String, String> recipeDetails = new HashMap<>();
        recipeDetails.put("name", name);
        recipeDetails.put("description", description);
        String ingredients = "";
        Statement detailsStmt = conn.createStatement();
        String detailsQuery = "SELECT Ingredients.name, Ingredients.Unit, RecipeMeasures.Amount "
             + "FROM RecipeMeasures "
             + "JOIN Ingredients ON RecipeMeasures.IngID = Ingredients.IngID "
             + "WHERE RecipeMeasures.RecID = " + id;
        ResultSet detailsRs = detailsStmt.executeQuery(detailsQuery);
        while (detailsRs.next()) {
          String ingredientName = detailsRs.getString("name");
          String unit = detailsRs.getString("Unit");
          int amount = detailsRs.getInt("Amount");
          ingredients += amount + " " + unit + " " + ingredientName + "\n";
        }
        recipeDetails.put("ingredients", ingredients);
        recipeDetails.put("directions", description);
        recipes.add(recipeDetails);
      }
    } catch (SQLException e) {
      System.out.println("An error has occurred: " + e.getMessage());
    }
  }
 
  public ArrayList<Map<String, String>> getRecipes() {
    return recipes;
  }
 
  /**
   * .
   */
  public static void main(String[] args) {
    BrowseRecipes cookbook = new BrowseRecipes();
    ArrayList<Map<String, String>> recipes = cookbook.getRecipes();
    for (Map<String, String> recipe : recipes) {
      System.out.println("Name: " + recipe.get("name"));
      System.out.println("Description: " + recipe.get("description"));
      System.out.println("Ingredients: " + recipe.get("ingredients"));
      System.out.println("Directions: " + recipe.get("directions"));
      System.out.println();
    }
  }
}

