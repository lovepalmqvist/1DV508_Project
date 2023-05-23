package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Class that manages the Favoritemenu.
 */
public class FavoriteMenu extends OuterBoarder {
  
  /**
   * Forces you to assign user on creation since it will be necessary to actually use it.
   */
  public FavoriteMenu(Integer user, Stage stageToGet, boolean admin, Scene sceneToUse) {
    super(user, stageToGet, sceneToUse, admin);
  }

  /**
   * The basic display function that displays all relevant data.
   */
  public void displayFavorites() throws HeadlessException, SQLException, IOException {
    ArrayList<Integer> favorites = getFavorites(Integer.toString(this.user));
    ArrayList<Recipe> recipes = new ArrayList<>();

    for (Integer i = 0; i < favorites.size(); i++) {
      recipes.add(getObjectsFromId(favorites.get(i)));
    }
    FavoriteMenuUi ui = new FavoriteMenuUi(this);
    ui.setRecs(recipes);
    ui.start(this.stage, this.scene);


    
  }

  /**
   * Function for getting the favorites from a userID.
   */
  public ArrayList<Integer> getFavorites(String userId) {
    ArrayList<Integer> favorites = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement(
          "SELECT DISTINCT recid FROM Users JOIN Favorites " 
          + "ON Favorites.UserID = Users.UserID WHERE Users.UserID = ?");        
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
    return favorites;
  
  }
  
  /**
   * Gets object from recipe Id.
   */
  public Recipe getObjectsFromId(Integer number) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement statement = conn.prepareStatement(
        "SELECT recId, description, name, creatorID, shortdescription FROM Recipies Where recId =" 
        + Integer.toString(number));
    ResultSet resultSet = statement.executeQuery();
    Recipe recipe = null;
    if (resultSet.next()) {
      // Retrieve data from the current row of the result set
      Integer recId = resultSet.getInt("recId");
      String description = resultSet.getString("description");
      String name = resultSet.getString("name");
      String shortDesc = resultSet.getString("shortdescription");
      Integer creator = resultSet.getInt("creatorID");



      recipe = new Recipe(recId, description, name, shortDesc, 
      this.user, creator, this.stage, this.isAdmin, this.scene);
    }
    return recipe;
  }
}
