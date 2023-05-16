package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SearchByRecipe {
    

  
  public List<Recipeforsearch> search(String query) {
    List<Recipeforsearch> recipes = new ArrayList<>();
    String sql = "SELECT r. RecID, r.name, r.description, r.shortdescription, i.name as ingredient, rm.amount, rm.unit " 
                  + "FROM Recipies r " 
                  + "INNER JOIN RecipeMeasures rm ON r.RecID = rm.RecID " 
                  + "INNER JOIN Ingredients i ON rm.IngID = i.IngID " 
                  + "WHERE r.name LIKE ?";
          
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
        int amount = rs.getInt("amount");
        String unit = rs.getString("unit");
        
        // Check if the recipe is already in the list
        Recipeforsearch recipe = null;
        for (Recipeforsearch r : recipes) {
          if (rs.getCursorName().equals(name)) {
            recipe = r;
            break;
          }
        }
            
        // If the recipe isn't in the list yet, create a new Recipe object and add it to the list
        if (recipe == null) {
          recipe = new Recipeforsearch(recId, name, description, shortDescription);
          recipes.add(recipe);
        }
      }  
    } catch (SQLException e) {
      System.out.println(e.getMessage());
    }

    return recipes;
  }
}

