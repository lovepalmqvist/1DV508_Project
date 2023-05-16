package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;


/**
 * Holds all recipe information.
 */
public class Recipe extends OuterBoarder {
  private Integer recId;
  private String description;
  private String name;
  private boolean favoriteStatus;
  private String shortDesc;

  Recipe(Integer recId, String desc, String name,
      String shortDesc, Integer user, 
      Stage stage, boolean admin, Scene sceneToUse) throws SQLException {
    super(user, stage, sceneToUse, admin);
    this.recId = recId;
    this.description = desc;
    this.name = name;
    this.shortDesc = shortDesc;
    this.favoriteStatus = favoriteQuery();
  }

  /**
   * Creates a grid of a recipie.
   */
  public GridPane createRecipeGrid() {
    GridPane grid = new GridPane();
    grid.setAlignment(Pos.CENTER);
    grid.setHgap(20);
    grid.setVgap(10);
    grid.setPadding(new Insets(25, 25, 25, 25));

    Label nameLabel = new Label(name);
    nameLabel.setStyle("-fx-font-size: 20pt; -fx-font-weight: bold;");
    nameLabel.setOnMouseClicked(event -> {
      RecipeUi ui = new RecipeUi(this);
      try {
        ui.start(this.stage, this.scene);
      } catch (HeadlessException | SQLException | IOException e) {
        e.printStackTrace();
      }
    });
    Tooltip tooltip = new Tooltip(shortDesc);
    String tooltipStyle = "-fx-background-color: yellow; -fx-text-fill: black;";
    tooltip.setStyle(tooltipStyle);
    Tooltip.install(nameLabel, tooltip);
    
    // Add the labels to the grid
    grid.add(nameLabel, 0, 0);
    return grid;
  }

  public boolean getFavoriteStatus() {
    return favoriteStatus;
  }

  /**
   * Gets if the current recipe is a favorite of the user.
   */
  public boolean favoriteQuery() throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
            conn.prepareStatement("SELECT * FROM Favorites WHERE UserID=? AND RecID=?");
    pstmt.setInt(1, this.user);
    pstmt.setInt(2, this.recId);
    ResultSet rs = pstmt.executeQuery();
    if (rs.next()) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Favorites a recipe.
   */
  public void star() throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement("INSERT INTO Favorites (UserID, RecID) VALUES (?, ?);");
    pstmt.setInt(1, this.user);
    pstmt.setInt(2, this.recId);
    pstmt.executeUpdate();
    this.favoriteStatus = true;
  }

  /**
   * Unfavorites a recipe.
   */
  public void unstar() throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement("DELETE FROM Favorites WHERE userID = ? AND recID = ?");
    pstmt.setInt(1, this.user);
    pstmt.setInt(2, this.recId);
    pstmt.executeUpdate();
    this.favoriteStatus = false;
  }

  public String getTitle() {
    return name;
  }

  public String getShortDescription() {
    return shortDesc;
  }

  public String getDescription() {
    return description;
  }

  public void notification() {

  }

  /**
   * Gets ingridient information for the current recipe.
   */
  public ArrayList<String> getIngridientInformation(Integer toMultiply) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    ArrayList<String> rows = new ArrayList<>();
    PreparedStatement pstmt = conn.prepareStatement(
        "SELECT RecipeMeasures.amount, RecipeMeasures.unit, Ingredients.name"  
        + " FROM Recipies "
        + " JOIN RecipeMeasures ON Recipies.recid = RecipeMeasures.recid "
        + " JOIN Ingredients ON Ingredients.Ingid = RecipeMeasures.Ingid "
        + " WHERE Recipies.recid = ?");

    pstmt.setInt(1, this.recId);
    ResultSet rs = pstmt.executeQuery();
    while (rs.next()) {
      String row = Integer.toString(toMultiply * Integer.parseInt(rs.getString("Amount"))) 
          + " " + rs.getString("unit") + " " + rs.getString("name");
      rows.add(row);
      System.out.println(row);
    }
    return rows;

  }



  public Integer getRecId() {
    return recId;
  }


  /**
   * Creates a grid with a message.
   */
  public GridPane createRecipeGridWithMessage(String message, String sentUser, Integer sentUserId) {
    GridPane grid = new GridPane();
    grid.setAlignment(Pos.CENTER);
    grid.setHgap(20);
    grid.setVgap(10);
    grid.setPadding(new Insets(25, 25, 25, 25));

    Label nameLabel = new Label(name);
    nameLabel.setStyle("-fx-font-size: 20pt; -fx-font-weight: bold;");
    nameLabel.setOnMouseClicked(event -> {
      RecipeUi ui = new RecipeUi(this);
      try {
        removeFromNotifications(sentUserId);
        ui.start(this.stage, this.scene);
      } catch (HeadlessException | SQLException | IOException e) {
        e.printStackTrace();
      }
    });
    Label userNotice = new Label("From: " + sentUser);
    userNotice.setStyle("-fx-font-size: 18pt;");

    Label comment = new Label("Message: " +  message);
    comment.setStyle("-fx-font-size: 14pt;");

    Button remove = new Button("X");
    remove.setOnAction(e -> {
      try {
        removeFromNotifications(sentUserId);
        Notifications notify = new Notifications(this.user, this.stage, this.scene, this.isAdmin);
        notify.startUi();
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });


    Tooltip tooltip = new Tooltip(shortDesc);
    String tooltipStyle = "-fx-background-color: yellow; -fx-text-fill: black;";
    tooltip.setStyle(tooltipStyle);
    Tooltip.install(nameLabel, tooltip);
    
    // Add the labels to the grid
    grid.add(nameLabel, 0, 0);
    grid.add(userNotice, 1, 0);    
    grid.add(comment, 2, 0);    
    grid.add(remove, 3, 0);    


    return grid;
  }

  /**
   * Removes an id from the notifications.
   */
  public void removeFromNotifications(Integer sentUserId) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement(
          "DELETE FROM Notification WHERE userID = ? AND recID = ? and sentUserID = ?");
    pstmt.setInt(1, this.user);
    pstmt.setInt(2, this.recId);
    pstmt.setInt(3, sentUserId);

    pstmt.executeUpdate();
    this.favoriteStatus = false;
  }


  /**
   * Gets all the usernames from the users in the database.
   */
  public ArrayList<String> getAllUsernames() throws SQLException {
    ArrayList<String> users = new ArrayList<>();
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement("select * from Users where UserID != ?");
    pstmt.setInt(1, this.user);
    ResultSet rs = pstmt.executeQuery();
    while (rs.next()) {
      String nameToAdd = rs.getString("username");
      users.add(nameToAdd);
    }
    System.out.println(users);
    return users;

  }

  /**
   * Adds notification to a user.
   */
  public void addNotification(String message, String username) throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement(
          "INSERT INTO Notification (recid, userid, message, sentuserid) VALUES (?, ?, ?, ?);");
    pstmt.setInt(1, this.recId);
    Integer id = getUserIdFromName(username);
    pstmt.setInt(2, id);
    pstmt.setString(3, message);
    pstmt.setInt(4, this.user);
    pstmt.executeUpdate();
    this.favoriteStatus = true;

  }

  private Integer getUserIdFromName(String username) throws SQLException {
    Integer userId = 0;
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement("select * from Users where username = ?");
    pstmt.setString(1, username);
    ResultSet rs = pstmt.executeQuery();
    while (rs.next()) {
      userId = rs.getInt("userid");
    }
    return userId;

  }

  /**
   * Checks if the user already has a notification.
   */
  public boolean alreadyNotified(String username) throws SQLException {
    boolean status = true;
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    PreparedStatement pstmt = 
        conn.prepareStatement(
          "select * from Notification where recid = ? and userid = ? and sentuserid = ?");
    pstmt.setInt(1, this.recId);
    Integer id = getUserIdFromName(username);
    pstmt.setInt(2, id);
    pstmt.setInt(3, this.user);
    ResultSet rs = pstmt.executeQuery();
    while (rs.next()) {
      status = false;
    }
    return status;
  }
}
