package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * The class that allows you to click on a tag to pull up the 
 * recipies with that/those tag/s.
 */

public class GetFavorites {

  /**
   * Function for getting favorites.
   */
  public ArrayList<Integer> getFavorites(String userId) {
    ArrayList<Integer> favorites = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement(
          "SELECT DISTINCT recid FROM Users JOIN Favorites" 
          + "ON Favorites.UserID = Users.UserID WHERE Users.userid = ?");
      stmt.setString(1, userId);
      ResultSet rs = stmt.executeQuery();
      System.out.println(rs);
      while (rs.next()) {
        Integer value = rs.getInt(1); // assuming there is only one column in the result set
        favorites.add(value);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    System.out.println("favorites");
    System.out.println(favorites);
    return favorites;
  }
}

