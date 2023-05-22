package cookbook;


import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;



/**
 * The class responsible for the ShoppingList view.
 */

public class ShoppingListWindow extends OuterBoarder {
  private VBox ingredientBox;
  private String startDate;
  private String endDate;
  private ArrayList<String> shoppingList;
  private Map<String, Integer> ingredientIdMap;
  private static final String DB_URL =
          "jdbc:mysql://fortan1.crjea4mkfqeu.eu-north-1.rds.amazonaws.com:3306/cookbook";

  private static final String USER = "admin";
  private static final String PASS = "hej123456";

  /**
   * ShoppingListWindow decides the fields' values.
   */

  public ShoppingListWindow(Stage currentStage, 
      int currentUser, boolean admin, Scene sen) throws SQLException {
    super(currentUser, currentStage, sen, admin);
    this.shoppingList = new ArrayList<>();
    this.startDate = LocalDate.now().toString();
    LocalDate endLocalDate = LocalDate.now().plusDays(7);
    this.endDate = endLocalDate.toString();
    ingredientBox = new VBox();
    try {
      shoppingList(shoppingList, startDate, endDate, this.user);
    } catch (HeadlessException | IOException e) {
      e.printStackTrace();
    }
  }


  /**
   * Retrieves data from the database and creates the shoppingList.

   */
  public void shoppingList(ArrayList<String> shoppingList, String startDate,
      String endDate, int userId) throws SQLException, HeadlessException, IOException {
    ingredientIdMap = new HashMap<>();
    String recipesSql = "SELECT * FROM Week WHERE currentDate >= ? AND currentDate <= ?";
    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
         PreparedStatement stmt = conn.prepareStatement(recipesSql)) {
      stmt.setString(1, startDate);
      stmt.setString(2, endDate);
      ResultSet rs = stmt.executeQuery();

      // Use a Map of Maps to group ingredients by name
      Map<String, Map<String, Integer>> ingredientMap = new HashMap<>();

      while (rs.next()) {

        // Query the measures for the current recipe
        String recipeSql = "SELECT RecipeMeasures.Amount, RecipeMeasures.Unit, Ingredients.name "
                + "FROM Week "
                + "JOIN Recipies ON Week.RecID = Recipies.RecID "
                + "JOIN RecipeMeasures ON Recipies.RecID = RecipeMeasures.RecID "
                + "JOIN Ingredients ON RecipeMeasures.IngID = Ingredients.IngID "
                + "WHERE Week.currentDate >= ? AND Week.currentDate <= ? "
                + "AND NOT EXISTS ( "
                + "SELECT * "
                + "FROM DeletedIngredientsShoppingList "
                + "WHERE DeletedIngredientsShoppingList.IngID = Ingredients.IngID "
                + "AND DeletedIngredientsShoppingList.Amount = RecipeMeasures.Amount)";

        PreparedStatement recipeStmt = conn.prepareStatement(recipeSql);
        recipeStmt.setString(1, startDate);
        recipeStmt.setString(2, endDate);
        ResultSet recipeRs = recipeStmt.executeQuery();

        // Combine the amounts and units for each unique ingredient name
        while (recipeRs.next()) {
          int amount = recipeRs.getInt("Amount");
          String unit = recipeRs.getString("Unit");
          String ingName = recipeRs.getString("name");

          int ingId = ingredientIdMap.getOrDefault(ingName, -1);
          if (ingId == -1) {
            //The ingredient has not been encountered before, so query the database to get its IngID
            try (PreparedStatement ingIdStmt = conn.prepareStatement("SELECT IngID FROM "
                    + "Ingredients WHERE LOWER(name) = LOWER(?)")) {
              ingIdStmt.setString(1, ingName);
              ResultSet ingIdRs = ingIdStmt.executeQuery();
              if (ingIdRs.next()) {
                ingId = ingIdRs.getInt("IngID");
                ingredientIdMap.put(ingName, ingId);
              }
              ingIdRs.close();
            }
          }
          if (ingId != -1) {
            // Update the ingredientMap using the IngID instead of the ingredient name
            Map<String, Integer> unitMap =
                    ingredientMap.getOrDefault(String.valueOf(ingId), new HashMap<>());
            int combinedAmount = unitMap.getOrDefault(unit, 0) + amount;
            unitMap.put(unit, combinedAmount);
            ingredientMap.put(String.valueOf(ingId), unitMap);
          } else {
            Map<String, Integer> unitMap = ingredientMap.getOrDefault(ingName, new HashMap<>());
            int combinedAmount = unitMap.getOrDefault(unit, 0) + amount;
            unitMap.put(unit, combinedAmount);
            ingredientMap.put(ingName, unitMap);
          }

        }
        recipeRs.close();
        recipeStmt.close();
      }
      rs.close();



      // Print out the shopping list with combined amounts and units for each unique ingredient
      for (String ingId : ingredientMap.keySet()) {
        String name1 = "";

        try (PreparedStatement ingNameStmt = conn.prepareStatement("SELECT name FROM "
                + "Ingredients WHERE IngID = ?")) {
          int ingredientId;
          try {
            ingredientId = Integer.parseInt(ingId);
          } catch (NumberFormatException e) {
            System.out.println("Invalid IngID value: " + ingId + ", Ingredient Name: ");

            continue; // Skip processing for this ingredient
          }
          ingNameStmt.setInt(1, ingredientId);
          ResultSet ingNameRs = ingNameStmt.executeQuery();
          if (ingNameRs.next()) {
            name1 = ingNameRs.getString("name");
          }
          ingNameRs.close();
        } catch (SQLException ex) {
          ex.printStackTrace();
        }


        StringBuilder sb = new StringBuilder(name1);
        sb.append(" ");
        boolean isFirst = true;
        for (String unit : ingredientMap.get(ingId).keySet()) {
          if (!isFirst) {
            sb.append(" and ");
          }
          isFirst = false;
          sb.append("(").append(unit).append(") ").append(ingredientMap.get(ingId).get(unit));
        }
        String ingredientString = sb.toString();
        shoppingList.add(ingredientString);

        // Create a button for removing the ingredient
        Button removeButton = new Button("Remove");
        removeButton.getStyleClass().add("button-search");

        HBox ingredientHbox = new HBox(new Label(ingredientString), removeButton);
        removeButton.setOnAction(e -> {

          // Get the ingredient name from the label
          String ingredientName = ((Label) ingredientHbox.getChildren().get(0)).getText();
          // Split the ingredient name based on the '(' character
          String[] nameParts = ingredientName.split("\\(");
          String ingredientWithoutAmount = nameParts[0].trim();
          // Remove any integers from the ingredient name
          String ingredientWithoutAmountOrNumbers = ingredientWithoutAmount.replaceAll("\\d", "");


          int testingId = -1;
          try (Connection conn2 = DriverManager.getConnection(DB_URL, USER, PASS);
               PreparedStatement stmt2 = conn2.prepareStatement(
                  "SELECT IngID FROM Ingredients WHERE LOWER(name) = LOWER(?)")) {
            stmt2.setString(1, ingredientWithoutAmountOrNumbers.toLowerCase());

            ResultSet rs2 = stmt2.executeQuery();
            if (rs2.next()) {
              testingId = rs2.getInt("IngID");
            }
          } catch (SQLException ex) {
            ex.printStackTrace();
          }

          if (testingId == -1) {
            System.out.println("Could not retrieve IngID for ingredient: "
                    + ingredientWithoutAmountOrNumbers);
            return;
          }

          String ingredientNameDigitsOnly = ingredientName.replaceAll("\\D", "");
          int amount = Integer.parseInt(ingredientNameDigitsOnly);
          System.out.println("'" + ingredientWithoutAmountOrNumbers + "'");

          // Remove the ingredient from the shopping list
          shoppingList.remove(ingredientString);

          // Remove the ingredient from the UI
          ingredientBox.getChildren().remove(ingredientHbox);

          // Add the ingredient to the DeletedIngredientsShoppingList table
          try (Connection conn1 = DriverManager.getConnection(DB_URL, USER, PASS);
               PreparedStatement stmt1 = conn1.prepareStatement(
                  "INSERT INTO DeletedIngredientsShoppingList "
                  + "(UserID, IngID, Amount) VALUES (?, ?, ?)")) {
            stmt1.setInt(1, userId);
            stmt1.setInt(2, testingId);
            stmt1.setInt(3, amount);
            stmt1.executeUpdate();
          } catch (SQLException ex) {
            ex.printStackTrace();
          }

          try {
            ShoppingListWindow newInstance = new ShoppingListWindow(this.stage, this.user,
                this.isAdmin, this.scene);
          } catch (SQLException e1) {
            e1.printStackTrace();
          }
        });


        // Display the ingredient with the remove button
        //HBox ingredientHBox = new HBox(new Label(ingredientString), removeButton);
        ingredientHbox.setAlignment(Pos.CENTER_LEFT);
        ingredientHbox.setSpacing(10);
        // Add the ingredientHBox to the ingredientBox
        ingredientBox.getChildren().add(ingredientHbox);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    ShoppingListWindowUi ui = new ShoppingListWindowUi(this);
    ui.start(this.stage, this.scene);
  }

  public ArrayList<String> getShoppingList() {
    return this.shoppingList;
  }

  public VBox getIngredientBox() {
    return this.ingredientBox;
  }
}

