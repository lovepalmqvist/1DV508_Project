package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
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

  Recipe(int recId2, String desc, String name,
      String shortDesc, Integer user, 
      Stage stage, boolean admin, Scene sceneToUse) throws SQLException {
    super(user, stage, sceneToUse, admin);
    this.recId = recId2;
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
    nameLabel.getStyleClass().add("recipe-title");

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

  public String getName() {
    return this.name;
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

  /**
   * Checks if the asked for date in "addingToDinner" is a valid date.
   * E.g, 2023-05-15 = true, 2023-02-31 = false.
   */
  public boolean isValidDate(String dateString) {
    SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
    parser.setLenient(false);
    try {
      parser.parse(dateString);
      return true;
    } catch (ParseException e) {
      return false;
    }
  }

  /**
   * .
   */

  public ArrayList<String> getIngridientInformation() throws SQLException {
    DatabaseManager database = DatabaseManager.getInstance();
    Connection conn = database.getConnection();
    ArrayList<String> rows = new ArrayList<>();
    PreparedStatement pstmt = 
        conn.prepareStatement("select RecipeMeasures.amount,RecipeMeasures.unit, Ingredients.name"  
        + " from Recipies "
        + "join RecipeMeasures on Recipies.recid = RecipeMeasures.recid "
        + "join Ingredients on Ingredients.Ingid = RecipeMeasures.Ingid "
        + "where Recipies.recid = ?");
    pstmt.setInt(1, this.recId);
    ResultSet rs = pstmt.executeQuery();
    while (rs.next()) {
      String row = rs.getString("amount") + " " + rs.getString("unit") + " " + rs.getString("name");
      rows.add(row);
      System.out.println(row);
    }
    return rows;
  }

  /**
   * .
   */
  
  public Label getNameLabelWithHyperlink() {
    Label newLabel = new Label(this.name);
    newLabel.setStyle("-fx-font-size: 20pt; -fx-font-weight: bold;");
    newLabel.setOnMouseClicked(event -> {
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
    Tooltip.install(newLabel, tooltip);
    return newLabel;
  }



  /**
   * Adds the recipe to the chosen date.
   */
  public String addingToDinner(String chosenYear, String chosenMonth, String chosenDay) {
    // iterate through the currentDate. If match:, insert into that date
    // If no match:
    // Create new List, create new Week, add to that new Week.

    // What if new date, but same week?
    // Program can check if it's the same week. 
    // If the same week, then add to same List. Otherwise, make new list.
    try {
      Boolean dayIsInWeek = false;
      Boolean hasBeenAdded = false;
      // weekHasListID - The current week belongs to a listID
      Integer listIdd = -1;
      

      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();

      // This for loop goes through the days of the week that the chosen date is in, and checks
      // if there is any recipe for that week and therefore if there is a listID
      // for that week. If yes, it adds the recipe to said listID.
      // If no, it'll move to the if statement that comes afterwards.

      String formattedDate = chosenYear + "-" + chosenMonth + "-" + chosenDay;
      Boolean isValidDate = isValidDate(formattedDate);
      if (isValidDate) {
        LocalDate date = LocalDate.of(
            Integer.parseInt(chosenYear),
            Integer.parseInt(chosenMonth),
            Integer.parseInt(chosenDay)
        );
        LocalDate startOfWeek = date.with(DayOfWeek.MONDAY);
        for (int i = 0; i < 7; i++) {
          LocalDate currentDate = startOfWeek.plusDays(i);
          String dateString = currentDate.toString();
          String sqlWeekRealMaybe = "SELECT currentDate FROM Week WHERE currentDate = ?";
          PreparedStatement stmtLast = conn.prepareStatement(sqlWeekRealMaybe);
          stmtLast.setString(1, dateString);
          System.out.println(stmtLast);
          ResultSet rsLast = stmtLast.executeQuery();
          if (rsLast.next()) {
            dayIsInWeek = true;
            String sqlGetListId = "SELECT ListID, RecID FROM Week"
                + " WHERE currentDate = ? AND UserID = ?";
            PreparedStatement stmtGetListId = conn.prepareStatement(sqlGetListId);
            stmtGetListId.setString(1, dateString);
            stmtGetListId.setInt(2, getUser());
            System.out.println(stmtGetListId);
            System.out.println(date);
            ResultSet rsGetListId = stmtGetListId.executeQuery();
            if (rsGetListId.next() && (hasBeenAdded == false)) {
              listIdd = rsGetListId.getInt("ListID");
              dayIsInWeek = true;
              Integer recidInteger = rsGetListId.getInt("RecID");
              if (recidInteger.equals(getRecId()) && date.equals(currentDate)) {
                System.out.println("I'm a giraffe");
                return "Recipe has already been added to this day";
              } else if (date.equals(currentDate) && !recidInteger.equals(getRecId())) {
                String insertSqlIntoWeek = "INSERT INTO Week "
                      + "(currentDate, ListID, RecID, UserID) "
                      + "VALUES (?, ?, ?, ?)";
                PreparedStatement stmtInsertIntoWeek = conn.prepareStatement(insertSqlIntoWeek);
                stmtInsertIntoWeek.setString(1, chosenYear + "-" + chosenMonth + "-" + chosenDay);
                stmtInsertIntoWeek.setInt(2, listIdd);
                stmtInsertIntoWeek.setInt(3, getRecId());
                stmtInsertIntoWeek.setInt(4, getUser());
                stmtInsertIntoWeek.executeUpdate();
                System.out.println("The INSERT STATEMENT SHOULD WORK");
                hasBeenAdded = true;
                return "Recipe added succesfully!";
              }
            }
          }
        }
        
        // This if statement creates a new listID, meaning it's used in case the week doesn't have
        // any days with recipes already.
        if (dayIsInWeek == true) {
          // iterate over the results and print each currentDate value
          // Date or String datatype? Which is best?


          System.out.printf("THIS IS THE LISTID WE'RE USING: ", listIdd);
          System.out.println("No new ListID has been made");
          String insertSql = "INSERT INTO Week (currentDate, ListID, RecID, UserID)"
              + "VALUES (?, ?, ?, ?)";
          PreparedStatement stmtInsert = conn.prepareStatement(insertSql);
          //String currentDateChosen = chosenYear + "-" + chosenMonth + "-" + chosenDay;
          stmtInsert.setString(1, chosenYear + "-" + chosenMonth + "-" + chosenDay);
          stmtInsert.setInt(2, listIdd);
          stmtInsert.setInt(3, getRecId());
          stmtInsert.setInt(4, getUser());
          System.out.println(stmtInsert);
          stmtInsert.executeUpdate();
          return "Recipe added succesfully!";
        
        } else if (dayIsInWeek == false) {
          // create the SQL statement to insert into Lists table
          String insertSql = "INSERT INTO Lists (UserID, Date) VALUES (?, ?)";
          PreparedStatement stmtInsert = conn.prepareStatement(insertSql);
          System.out.println("New ListID has been made YAY");
          
          // set the values for the prepared statement
          stmtInsert.setInt(1, getUser());
          stmtInsert.setString(2, chosenYear + "-" + chosenMonth + "-" + chosenDay);
          
          // execute the insert statement
          stmtInsert.executeUpdate();
  
          String selectSql = "SELECT MAX(ListID) as ListID FROM Lists WHERE UserID = ?;";
          PreparedStatement stmtSelect = conn.prepareStatement(selectSql);
          stmtSelect.setInt(1, getUser());
          ResultSet rsLastId = stmtSelect.executeQuery();
          if (rsLastId.next()) {
            Integer listId = rsLastId.getInt("ListID");
            String insertSqlIntoWeek = "INSERT INTO Week "
                + "(currentDate, ListID, RecID, UserID) "
                + "VALUES (?, ?, ?, ?)";
            PreparedStatement stmtInsertIntoWeek = conn.prepareStatement(insertSqlIntoWeek);
            stmtInsertIntoWeek.setString(1, chosenYear + "-" + chosenMonth + "-" + chosenDay);
            stmtInsertIntoWeek.setInt(2, listId);
            stmtInsertIntoWeek.setInt(3, getRecId());
            stmtInsertIntoWeek.setInt(4, getUser());
            stmtInsertIntoWeek.executeUpdate();
            return "Recipe added succesfully!";
          }
        }
        return "Recipe added succesfully!";
      } else {
        return "Invalid date";
      }
    } catch (SQLException e) {
      System.out.println("Failure in Recipe: 'Adding recipe to Weekly Dinner List'");
      e.printStackTrace();
    }
    return "Recipe seems to not have been added successfully.";
  }
}
