package cookbook;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The logic used to find the dinner lists.
 */
public class DinnerList extends OuterBoarder {

  DinnerList(int loginUser, Stage currenStage, Scene currentScene, boolean admin) {
    super(loginUser, currenStage, currentScene, admin);
  }

  /**
   * Class for dinnerlists.
   */
  public List<Map<String, List<String>>> getDinnerLists() throws SQLException {

    List<Map<String, List<String>>> weeks = new ArrayList<>();

    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();   
    
      String query = "SELECT Week.currentDate, Recipies.name, Week.ListID "
          + "FROM Week "
          + "INNER JOIN Recipies ON Week.RecID = Recipies.RecID "
          + "ORDER BY YEAR(Week.currentDate) ASC, MONTH(Week.currentDate) "
          + "ASC, DAY(Week.currentDate) ASC, Week.ListID";
      Statement stmt = conn.createStatement();
      ResultSet rs = stmt.executeQuery(query);

      int currentListId = -1;
      Map<String, List<String>> dataMap = null;
      
      while (rs.next()) {
        String currentDate = rs.getDate("currentDate").toString();
        String recipeName = rs.getString("name");
        int listId = rs.getInt("ListID");
        
        if (listId != currentListId) {
          // New list, create new dataMap
          dataMap = new HashMap<>();
          weeks.add(dataMap);
          currentListId = listId;
        }
        
        List<String> recipeNames = dataMap.get(currentDate);
        if (recipeNames == null) {
          // First recipe for this date
          recipeNames = new ArrayList<>();
          dataMap.put(currentDate, recipeNames);
        }
        
        recipeNames.add(recipeName);
      }

      System.out.println(weeks);
      return weeks;
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return null;
  }
}
