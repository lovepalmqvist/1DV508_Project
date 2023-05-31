package cookbook;



import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
  private static final String DB_URL =
          "jdbc:mysql://fortan1.crjea4mkfqeu.eu-north-1.rds.amazonaws.com:3306/cookbook";

  private static final String USER = "admin";
  private static final String PASS = "hej123456";

  /**
   * ShoppingListWindow decides the fields' values.
   */

  public ShoppingListWindow(
      Stage currenStage, int currentUser, boolean admin, Scene sen) throws SQLException {
    super(currentUser, currenStage, sen, admin);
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

    // Check if today is Monday and perform your desired operation
    if (LocalDate.now().getDayOfWeek() == DayOfWeek.MONDAY) {
      clearDeletedIngredientsTable();
    }
  }


  /**
   * Retrieves data from the database and creates the shoppingList.
   */
  public void shoppingList(ArrayList<String> shoppingList, String startDate, String endDate,
      int userId) throws SQLException, HeadlessException, IOException {
    Map<Integer, Map<Integer, Integer>> deletedIngredientsMap = new HashMap<>();

    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
         PreparedStatement stmt = conn.prepareStatement(
            "SELECT DeletedID, IngID, Amount FROM DeletedIngredientsShoppingList");
         ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        int deletedId = rs.getInt("DeletedID");
        int ingId = rs.getInt("IngID");
        int amount = rs.getInt("Amount");

        Map<Integer, Integer> ingredientEntry = deletedIngredientsMap.get(deletedId);
        if (ingredientEntry == null) {
          ingredientEntry = new HashMap<>();
          deletedIngredientsMap.put(deletedId, ingredientEntry);
        }

        ingredientEntry.put(ingId, amount);
      }
    } catch (SQLException ex) {
      ex.printStackTrace();
    }

    Map<Integer, List<Map<String, Object>>> weekIngredientsMap = new HashMap<>();
    String recipesSql = 
            "SELECT RecipeMeasures.Amount, RecipeMeasures.Unit, Ingredients.name, Ingredients.IngID"
            + ", Week.multiplier FROM Week "
            + "JOIN Recipies ON Week.RecID = Recipies.RecID "
            + "JOIN RecipeMeasures ON Recipies.RecID = RecipeMeasures.RecID "
            + "JOIN Ingredients ON RecipeMeasures.IngID = Ingredients.IngID "
            + "WHERE Week.currentDate >= ? AND Week.currentDate <= ? AND Week.UserID = ?";


    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
         PreparedStatement stmt2 = conn.prepareStatement(recipesSql)) {
      stmt2.setString(1, startDate);
      stmt2.setString(2, endDate);
      stmt2.setInt(3, user);
      ResultSet rs2 = stmt2.executeQuery();
      while (rs2.next()) {
        Map<String, Object> ingredientEntry = new HashMap<>();
        String name = rs2.getString("name");
        ingredientEntry.put("Name", name);
        int ingId = rs2.getInt("IngID");
        ingredientEntry.put("IngID", ingId);
        int amount = rs2.getInt("amount");
        String unit = rs2.getString("unit");
        ingredientEntry.put("Unit", unit);
        int multiplier = rs2.getInt("multiplier");
        amount = amount * multiplier;
        ingredientEntry.put("Amount", amount);


        if (weekIngredientsMap.containsKey(ingId)) {
          // If the ingredient ID exists in the map, retrieve the list and add the new entry to it
          List<Map<String, Object>> ingredientList = 
              (List<Map<String, Object>>) weekIngredientsMap.get(ingId);
          ingredientList.add(ingredientEntry);
        } else {
          List<Map<String, Object>> ingredientList = new ArrayList<>();
          ingredientList.add(ingredientEntry);
          weekIngredientsMap.put(ingId, ingredientList);
        }
      }
    } catch (SQLException ex) {
      ex.printStackTrace();
    }


    Map<Integer, Map<String, Object>> ingredientMap = new HashMap<>();

    for (Map.Entry<Integer, List<Map<String, Object>>> weekEntry : weekIngredientsMap.entrySet()) {
      Integer ingId = weekEntry.getKey();
      List<Map<String, Object>> weekIngredientList = weekEntry.getValue();

      for (Map<String, Object> weekIngredientEntry : weekIngredientList) {
        // Check if the ingredient already exists in ingredientMap
        boolean ingredientExists = false;
        for (Map.Entry<Integer, Map<String, Object>> ingredientEntry : ingredientMap.entrySet()) {
          Map<String, Object> ingredient = ingredientEntry.getValue();
          if (ingredient.get("IngID") instanceof Integer) {
            int ingredientId = (int) ingredient.get("IngID");
            if (ingredientId == ingId) {
              // Add the amount to the existing ingredient entry
              int weekAmount = (int) ingredient.get("Amount");
              int amount = (int) weekIngredientEntry.get("Amount");
              ingredient.put("Amount", weekAmount + amount);
              ingredientExists = true;
              break;
            }
          }
        }

        if (!ingredientExists) {
          // Create a new ingredient entry in ingredientMap
          Map<String, Object> ingredientEntry = new HashMap<>(weekIngredientEntry);
          ingredientMap.put(ingId, ingredientEntry);
        }
      }
    }


    // Iterate over the entries in deletedIngredientsMap
    for (Map.Entry<Integer, Map<Integer, Integer>> deletedEntry : 
        deletedIngredientsMap.entrySet()) {
      Map<Integer, Integer> deletedIngredientEntry = deletedEntry.getValue();

      for (Map.Entry<Integer, Integer> entry : deletedIngredientEntry.entrySet()) {
        int deletedIngId = entry.getKey();
        int deletedAmount = entry.getValue();

        // Check if ingredientMap contains the same IngID
        if (ingredientMap.containsKey(deletedIngId)) {
          Map<String, Object> ingredientEntry = ingredientMap.get(deletedIngId);
          int weekAmount = (int) ingredientEntry.get("Amount");

          // Subtract the amount from ingredientMap only if it's greater than or equal to 0
          if (weekAmount > deletedAmount) {
            ingredientEntry.put("Amount", weekAmount - deletedAmount);
          } else {
            // Remove the ingredient from ingredientMap
            ingredientMap.remove(deletedIngId);
          }
        } else {
          // Create a new ingredient entry in ingredientMap
          String deletedName = "Unknown"; // Set a default name
          int amount = -deletedAmount; // Use negative amount for deleted ingredients
          String unit = "Unknown"; // Set a default unit

          Map<String, Object> ingredientEntry = new HashMap<>();
          ingredientEntry.put("Name", deletedName);
          ingredientEntry.put("IngID", deletedIngId);
          ingredientEntry.put("Amount", amount);
          ingredientEntry.put("Unit", unit);

          ingredientMap.put(deletedIngId, ingredientEntry);
        }
      }
    }
    // Print out the shopping list with combined amounts and units for each unique ingredient
    try (Connection conn1 = DriverManager.getConnection(DB_URL, USER, PASS)) {
      // Print out the shopping list with combined amounts and units for each unique ingredient
      for (Integer ingId : ingredientMap.keySet()) {
        String name1 = "";
        try (PreparedStatement ingNameStmt = conn1.prepareStatement(
            "SELECT name FROM Ingredients WHERE IngID = ?")) {
          ingNameStmt.setInt(1, ingId);
          ResultSet ingNameRs = ingNameStmt.executeQuery();
          if (ingNameRs.next()) {
            name1 = ingNameRs.getString("name");
          }
          ingNameRs.close();
        } catch (SQLException ex) {
          ex.printStackTrace();
        }

        StringBuilder sb = new StringBuilder(name1);
        sb.append(" - ");
        boolean isFirst = true;

        HashMap<String, Object> ingredientDetails =
            (HashMap<String, Object>) ingredientMap.get(ingId);

        for (String unit : ingredientDetails.keySet()) {
          if (unit.equals("Name") || unit.equals("IngID")) {
            continue; // Skip processing for "Name" and "IngID" keys
          }

          Object value = ingredientDetails.get(unit);

          if (!isFirst) {
            sb.append(" ");
          }
          isFirst = false;

          sb.append(value);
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
          String[] nameParts = ingredientName.split("-");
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
            System.out.println(
                "Could not retrieve IngID for ingredient: " + ingredientWithoutAmountOrNumbers);
            return;
          }

          String ingredientNameDigitsOnly = ingredientName.replaceAll("\\D", "");
          int amount = Integer.parseInt(ingredientNameDigitsOnly);

          // Remove the ingredient from the shopping list
          shoppingList.remove(ingredientString);

          // Remove the ingredient from the UI
          ingredientBox.getChildren().remove(ingredientHbox);

          // Add the ingredient to the DeletedIngredientsShoppingList table
          try (Connection conn2 = DriverManager.getConnection(DB_URL, USER, PASS);
               PreparedStatement stmt1 = conn2.prepareStatement(
                  "INSERT INTO DeletedIngredientsShoppingList"
                  + " (UserID, IngID, Amount) VALUES (?, ?, ?)")) {
            stmt1.setInt(1, userId);
            stmt1.setInt(2, testingId);
            stmt1.setInt(3, amount);
            stmt1.executeUpdate();
          } catch (SQLException ex) {
            ex.printStackTrace();
          }

          try {
            new ShoppingListWindow(this.stage, this.user,
                this.isAdmin, this.scene);
          } catch (SQLException e1) {
            e1.printStackTrace();
          }
        });

        // Display the ingredient with the remove button
        ingredientHbox.setAlignment(Pos.CENTER_LEFT);
        ingredientHbox.setSpacing(10);
        // Add the ingredientHbox to the ingredientBox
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

  private void clearDeletedIngredientsTable() throws SQLException {
    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
         Statement stmt = conn.createStatement()) {
      String sql = "DELETE FROM DeletedIngredientsShoppingList";
      stmt.executeUpdate(sql);
    } catch (SQLException ex) {
      ex.printStackTrace();
    }
  }
}