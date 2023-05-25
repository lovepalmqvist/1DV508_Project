package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import javafx.scene.Scene;
import javafx.stage.Stage;


/**
 * Searches among recipes.
 */
public class SearchByRecipe extends OuterBoarder {
  
  
  SearchByRecipe(int loginUser, Stage currenStage, Scene theScene, boolean admin) {
    super(loginUser, currenStage, theScene, admin);
  }

  private ArrayList<Recipe> finalSearch;

  /**
   * Searches in general, by splitting up the different parts into other methods.
   * Returns the resultList, aka the final result, to the UI.
   */

  public List<Recipe> search(ArrayList<String> queries, List<String> tags) {

    queries.removeAll(Collections.singleton(""));
    HashSet<Recipe> settingGoals = new HashSet<>();

    ArrayList<Recipe> searchingTags = new ArrayList<>();

    ArrayList<Recipe> bonusTags = new ArrayList<>();

    ArrayList<Recipe> finalList = new ArrayList<>(settingGoals);

    if (queries.isEmpty()) {
      queries.add("");
    }
    List<Recipe> resultList = new ArrayList<>();
    List<Recipe> recipes = new ArrayList<>();
    
    for (String query : queries) {
      String sql =
          "SELECT DISTINCT r. RecID, r.name, r.description, r.shortdescription, r.creatorId "
          + "FROM Recipies r  WHERE r.name LIKE ? ORDER BY r.name ASC";
            
      try {
        DatabaseManager database = DatabaseManager.getInstance();
        Connection conn = database.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, "%" + query + "%");
        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
          int recId = rs.getInt("RecID");
          String name = rs.getString("name");
          Integer creator = rs.getInt("creatorId");
          String description = rs.getString("description");
          String shortDescription = rs.getString("shortdescription");

        
          Recipe recipe = new Recipe(recId, description, name, shortDescription,
              this.user, creator, this.stage, this.isAdmin, this.scene);
          recipes.add(recipe);
          
        }  
      } catch (SQLException e) {
        System.out.println(e.getMessage());
      }
      List<Recipe> filteredRecipes = tagFilter(tags, recipes);
      List<Recipe> tagSearch = getTagMatches(query);
      searchingTags.addAll(getTagMatches(query));
      List<Recipe> ingredientSearch = getIngridientMatches(query);
      
      bonusTags.addAll(getTagMatches(query));
  
      List<Recipe> mergedList = new ArrayList<>();
      mergedList.addAll(filteredRecipes);
      mergedList.addAll(ingredientSearch);
      mergedList.addAll(tagSearch);
      settingGoals.addAll(mergedList);

      HashSet<Recipe> set = new HashSet<>();
      finalSearch = new ArrayList<>(set);
  
      if (ingredientSearch.size() < 1 && tagSearch.size() < 1) {
        return tagFilter(tags, recipes);
      }

      HashSet<Integer> addedRecipeIds = new HashSet<>();
  
      for (Recipe element : mergedList) {
        int recId = element.getRecId();
        boolean isDuplicate = false;
        boolean hasAllIngredients = true; // Flag to check if recipe has all ingredients


        for (String ingredient : queries) {
          if (!hasIngredientInRecipe(ingredient, element.getName())) {
            hasAllIngredients = false;
            break;
          }
        }
      
        if (!hasAllIngredients) {
          continue; // Skip recipes that don't have all ingredients
        }
        
        for (Recipe result : resultList) {
          if (result.getRecId() == recId) {
            isDuplicate = true;
            break;
          }
        }

        addedRecipeIds.add(recId); // Add recipe ID to the set
        
        if (!isDuplicate) {
          resultList.add(element);
        }
      }
    }

    List<Recipe> finale = tagFilter(tags, resultList);

    for (Recipe recipe : bonusTags) {
      if (!finale.contains(recipe)) {
        finale.add(recipe);
      }
    }

    return finale;
  }


  /**
   * Checks if the recipes have the tags.
   */

  public List<Recipe> tagFilter(List<String> tags, List<Recipe> comparing) {
    List<Recipe> list = new ArrayList<>();
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String whereClause = "";
      if (!tags.isEmpty()) {
        whereClause = "WHERE Tags.TagName IN ('" + String.join("', '", tags) + "')";
      }
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery(
            "SELECT DISTINCT Recipies.RecID, Recipies.name, Recipies.description, "
            + "Recipies.creatorID, Recipies.shortdescription FROM Recipies "
            + "JOIN RecipeTags ON Recipies.RecID = RecipeTags.RecID "
            + "JOIN Tags ON RecipeTags.TagID = Tags.TagID "
            + whereClause + "GROUP BY Recipies.RecID "
            + "HAVING COUNT(DISTINCT Tags.TagName) = " + tags.size()
            + " ORDER BY Recipies.name ASC");

      if (tags.isEmpty()) {
        rs = stmt.executeQuery("SELECT * FROM Recipies ORDER BY Recipies.name ASC");
      }
      
      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String recipeName = rs.getString("name");
        Integer creator = rs.getInt("creatorID");
        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = Integer.parseInt(rs.getString("recID"));
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, creator, this.stage, this.isAdmin, this.scene);
        list.add(rec);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }

    List<Recipe> commonElements = new ArrayList<>();
    for (Recipe element : list) {
      for (Recipe compareElement : comparing) {
        if (element.getRecId().equals(compareElement.getRecId())) {
          commonElements.add(element);
        }
      }
    }
    
  
    return commonElements;
    
  }

  /**
   * Gets recipes based on ingredients.
   */
  
  public List<Recipe> getIngridientMatches(String input) {
    List<Recipe> list = new ArrayList<>();
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String val = "SELECT * FROM Ingredients LEFT JOIN "
          + "RecipeMeasures ON Ingredients.IngID = RecipeMeasures.IngID "
          + "JOIN Recipies ON Recipies.RecID = RecipeMeasures.RecID WHERE Ingredients.name = ?";
      PreparedStatement pstmt = conn.prepareStatement(val);
      pstmt.setString(1, input);
      ResultSet rs = pstmt.executeQuery();

      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String recipeName = rs.getString("Recipies.name");
        Integer creator = rs.getInt("Recipies.creatorID");


        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = Integer.parseInt(rs.getString("recID"));
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, creator, this.stage, this.isAdmin, this.scene);
        list.add(rec);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  /**
  * Searches for custom tags, such as "Dog food" or something.
  */

  public List<Recipe> getTagMatches(String input) {
    List<Recipe> list = new ArrayList<>();
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String val = 
          "SELECT Recipies.name, Recipies.RecID, Recipies.description, "
          + "Recipies.shortdescription, Recipies.creatorID, "
          + "Tags.TagName FROM Recipies JOIN RecipeTags ON Recipies.RecID = RecipeTags.RecID JOIN"
          + " Tags ON RecipeTags.TagID = Tags.TagID WHERE Tags.TagName = ?";
      PreparedStatement pstmt = conn.prepareStatement(val);
      pstmt.setString(1, input);
      ResultSet rs = pstmt.executeQuery();

      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String recipeName = rs.getString("Recipies.name");
        Integer creator = rs.getInt("creatorID");

        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = rs.getInt("RecID");
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, creator, this.stage, this.isAdmin, this.scene);
        list.add(rec);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;


  }


  /**
   * Checks if an ingredient is in the recipe.
   */

  public boolean hasIngredientInRecipe(String ingredientName, String recipeName) {
    String sql = "SELECT r.RecID, r.name, r.description, r.shortdescription "
            + "FROM Recipies r "
            + "INNER JOIN RecipeMeasures rm ON r.RecID = rm.RecID "
            + "INNER JOIN Ingredients i ON i.IngID = rm.IngID "
            + "WHERE r.name = ? AND i.name = ?";
    
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = conn.prepareStatement(sql);
      pstmt.setString(1, recipeName);
      pstmt.setString(2, ingredientName);
      ResultSet rs = pstmt.executeQuery();
        
      if (rs.next()) {
        // Ingredient is present in the recipe
        return true;
      }
    } catch (SQLException e) {
      System.out.println(e.getMessage());
    }
    
    // Ingredient is not found in the recipe
    return false;
  }
}