package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;


/**
 * Class that handles notification matters.
 */
public class Notifications extends OuterBoarder {

  Notifications(int loginUser, Stage currenStage, Scene currentScene, boolean admin) 
      throws HeadlessException, SQLException, IOException {
    super(loginUser, currenStage, currentScene, admin);

  }

  /**
   * Starts the ui.
   */
  public void startUi() throws HeadlessException, SQLException, IOException {
    NotificationsUi ui = new NotificationsUi(this);
    ui.start(this.stage, scene);

  }

  private ArrayList<GridPane> getRecipies() throws SQLException {
    ArrayList<GridPane> gridToAdd = new ArrayList<>();
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement stmt = conn.prepareStatement(
        "SELECT DISTINCT Recipies.RecID, Recipies.description, Recipies.name, "
        + "Recipies.shortdescription, Users.userName, Notification.message, Notification.sentuserid"
        + " FROM Notification JOIN Recipies "
        + "ON Recipies.RecID = Notification.RecID JOIN Users ON Users.UserID = "
        + "Notification.sentUserID WHERE Notification.UserID = " + Integer.toString(this.user));
    ResultSet rs = stmt.executeQuery();
    while (rs.next()) {
      String description = rs.getString("description");
      String name = rs.getString("name");
      String shortdescription = rs.getString("shortdescription");
      Integer recId = rs.getInt("Recipies.RecID");
      String sentUser =  rs.getString("Users.userName");
      Integer sentUserId =  rs.getInt("Notification.sentuserid");
      String message =  rs.getString("Notification.message");
      Recipe reciPeToAdd = new Recipe(
          recId, description, name, shortdescription, 
          this.user, this.stage, this.isAdmin, this.scene);

      GridPane grids = reciPeToAdd.createRecipeGridWithMessage(message, sentUser, sentUserId);
      gridToAdd.add(grids);
    }
    return gridToAdd;

  }


  /**
   * Gets the notifications that are current.
   */
  public ArrayList<GridPane> getNotificationNodes() throws SQLException {
    ArrayList<GridPane> recs = getRecipies();
    return recs;
  }

  /**
   * Gets recipe ids from current user.
   */
  public ArrayList<Integer> getRecIdsFromUser() {
    ArrayList<Integer> recipeIds = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement(
          "select distinct RecID from Notification where UserID = ?");
      stmt.setInt(1, this.user);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          int recipeId = rs.getInt("RecID");
          recipeIds.add(recipeId);

        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return recipeIds;
  }


  /**
   * Gets the sent users id.
   */
  public Integer getSentUserId(Integer recid) {
    Integer id = 0;
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement(
          "select sentUserID from Notification where UserID = ? and RecID = ?");
      stmt.setInt(1, this.user);
      stmt.setInt(2, recid);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          Integer idToChange = rs.getInt("sentUserID");
          id = idToChange;


        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return id;
  }


  /**
   * Method for getting username that sent the recipe.
   */
  public String getSentUserName(Integer recid) {
    String name = "";
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement(
          "select Users.name from Notification join Users on"
          + " Users.UserID = Notification.sentUserID where"
          + " Notification.UserID = ? and Notification.RecID = ?");
      stmt.setInt(1, this.user);
      stmt.setInt(2, recid);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          String nameToChange = rs.getString("Users.name");
          name = nameToChange;
        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return name;

  }

  /**
   * Gets recipes from ids.
   */
  public ArrayList<Recipe> getRecipesFromId(ArrayList<Integer> ids) {
    ArrayList<Recipe> recipes = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement("select * from Recipies where RecID = ?");
      for (int i = 0; i < ids.size(); i++) {
        stmt.setInt(1, ids.get(i));
        try (ResultSet rs = stmt.executeQuery()) {
          while (rs.next()) {
            int recipeId = ids.get(i);
            String description = rs.getString("description");
            String name = rs.getString("name");
            String shortdescription = rs.getString("shortdescription");
            Recipe reciPeToAdd = new Recipe(
                recipeId, description, name, shortdescription, 
                this.user, this.stage, this.isAdmin, this.scene);
            recipes.add(reciPeToAdd);
          }
        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return recipes;
  } 
}
