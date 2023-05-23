package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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

  /**
   * .
   */

  public List<Recipe> search(String query, List<String> tags) {
    List<Recipe> recipes = new ArrayList<>();
    String sql = "SELECT DISTINCT r. RecID, r.name, r.description, r.shortdescription "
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
        String description = rs.getString("description");
        String shortDescription = rs.getString("shortdescription");

      
        Recipe recipe = new Recipe(recId, description, name, shortDescription,
            this.user, this.stage, this.isAdmin, this.scene);
        recipes.add(recipe);
        
      }  
    } catch (SQLException e) {
      System.out.println(e.getMessage());
    }

    List<Recipe> filteredRecipes = tagFilter(tags, recipes);
    List<Recipe> tagSearch = getTagMatches(query);
    List<Recipe> ingredientSearch = getIngridientMatches(query);
    

    List<Recipe> mergedList = new ArrayList<>();
    mergedList.addAll(filteredRecipes);
    mergedList.addAll(ingredientSearch);
    mergedList.addAll(tagSearch);

    if (ingredientSearch.size() < 1 && tagSearch.size() < 1) {
      return filteredRecipes;
    }

    List<Recipe> resultList = new ArrayList<>();
    for (Recipe element : mergedList) {
      int recId = element.getRecId();
      boolean isDuplicate = false;
      
      for (Recipe result : resultList) {
        if (result.getRecId() == recId) {
          isDuplicate = true;
          break;
        }
      }
      
      if (!isDuplicate) {
        resultList.add(element);
      }
    }
    return resultList;
  }

  /**
   * .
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
            "SELECT DISTINCT Recipies.RecID, Recipies.name, Recipies.description,"
            + " Recipies.shortdescription FROM Recipies "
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
        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = Integer.parseInt(rs.getString("recID"));
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, this.stage, this.isAdmin, this.scene);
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
   * .
   */
  
  public List<Recipe> getIngridientMatches(String input) {
    List<Recipe> list = new ArrayList<>();
    Integer ka = 0;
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
        System.out.println(recipeName);
        System.out.println(ka);
        ka++;

        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = Integer.parseInt(rs.getString("recID"));
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, this.stage, this.isAdmin, this.scene);
        list.add(rec);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  /**
   * .
   */

  public List<Recipe> getTagMatches(String input) {
    List<Recipe> list = new ArrayList<>();
    Integer ka = 0;
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String val = 
          "SELECT Recipies.name, Recipies.RecID, Recipies.description, Recipies.shortdescription, "
          + "Tags.TagName FROM Recipies JOIN RecipeTags ON Recipies.RecID = RecipeTags.RecID JOIN"
          + " Tags ON RecipeTags.TagID = Tags.TagID WHERE Tags.TagName = ?";
      PreparedStatement pstmt = conn.prepareStatement(val);
      pstmt.setString(1, input);
      ResultSet rs = pstmt.executeQuery();

      // iterate over the results and create recipe boxes for each one
      while (rs.next()) {
        String recipeName = rs.getString("Recipies.name");
        System.out.println(recipeName);
        System.out.println(ka);
        ka++;

        String recipeInstructions = rs.getString("description");
        String shortDesc = rs.getString("shortdescription");
        int recId = rs.getInt("RecID");
        Recipe rec = new Recipe(recId, recipeInstructions, recipeName, shortDesc,
            this.user, this.stage, this.isAdmin, this.scene);
        list.add(rec);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;


  }


}

