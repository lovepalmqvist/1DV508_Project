package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Class that together with outerboardUi creates the outer boarder of the screen.
 */
public abstract class OuterBoarder {
  protected Stage stage;
  protected int user;
  protected boolean isAdmin;
  protected Scene scene;

  OuterBoarder(int loginUser, Stage currenStage, Scene theScene, boolean admin) {
    this.stage = currenStage;
    this.user = loginUser;
    this.isAdmin = admin;
    this.scene = theScene; 
  }
  
  /**
   * Function that goes to the Favorite tab.
   */
  public void goToFavorite() throws HeadlessException, SQLException, IOException {
    FavoriteMenu favoMenu = new FavoriteMenu(this.user, this.stage, this.isAdmin, this.scene);
    favoMenu.displayFavorites();
  }

  /**
   * Function that goes to the dinnerlist.
   */
  public void goToDinnerlist() throws HeadlessException, SQLException, IOException {
    DinnerList dinnerLogic = new DinnerList(this.user, this.stage, this.scene, this.isAdmin);
    dinnerLogic.activate();
  }


  public void goToAddRecipe() throws Exception {
    AddRecipe addRecipe = new AddRecipe(this.user, this.stage, this.scene, this.isAdmin);
    addRecipe.initiateUi();
  }


  /**
   * Function that handles user management.
   */
  public void gotToUserManagement() throws HeadlessException, SQLException, IOException {
    UserManager userManager = new UserManager(this.user, this.stage, this.isAdmin, this.scene);
    UserManagerUi ui = new UserManagerUi(userManager);
    ui.start(this.stage, this.scene);


  }

  /**
   * Goes to the shopping window.
   */
  
  public void goToShopping() throws SQLException, HeadlessException, IOException {
    new ShoppingListWindow(this.stage, this.user, 
          this.isAdmin, this.scene);

  }

  public void goToNotification() throws HeadlessException, SQLException, IOException {
    Notifications notify = new Notifications(this.user, this.stage, this.scene, this.isAdmin);
    notify.startUi();
  }

  /**
   *Gets the amount of notifications.
   */
  public int getNotificationNumber() {
    int rowCount = 0;
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement("select * from Notification where userid = ?");
      stmt.setInt(1, this.user);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          rowCount++;
        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return rowCount;
  }
  
  /**
   * Menu that tries to go to the search menu.
   */

  public void goToSearchMenu() throws HeadlessException, SQLException, IOException {
    Search searchMenu = new Search(this.user, this.stage, this.scene, this.isAdmin);
    searchMenu.showSearch();

  }

  public Stage getStage() {
    return this.stage;
  }

  public int getUser() {
    return this.user;
  }

  /**
   * Goes to the browse window.
   */
  public void goToBrowse() {
    SearchByRecipe search = new SearchByRecipe(user, stage, scene, isAdmin);
    List<String> selectedFilters = new ArrayList<>();
    List<Recipe> searchResults = search.search(new ArrayList<String>(), selectedFilters);
    SearchResultsUi ui = new SearchResultsUi(search, searchResults);
    System.out.println("goToBrowse");
    try {
      ui.start(stage, scene);
    } catch (HeadlessException | SQLException | IOException e1) {
      e1.printStackTrace();
    }

  }
  
  public Scene getScene() {
    return this.scene;
  }

  public void goToHelp() throws HeadlessException, SQLException, IOException {
    Help helping = new Help(this.stage, this.user, this.isAdmin, this.scene);
    helping.displayHelp();
  }

  public boolean getAdminStatus() {
    return isAdmin;
  }

  /**
   * Password encoding taken from chatgpt.
   */
  public static String hashEncode(String input) {
    try {
      // Create an instance of the SHA-256 algorithm
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      // Convert the input string to bytes
      byte[] encodedHash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

      // Convert the byte array to a hexadecimal string representation
      StringBuilder hexString = new StringBuilder();
      for (byte b : encodedHash) {
        String hex = Integer.toHexString(0xff & b);
        if (hex.length() == 1) {
          hexString.append('0');
        }
        hexString.append(hex);
      }
      return hexString.toString();
    } catch (NoSuchAlgorithmException e) {
      // Handle the exception if the specified algorithm is not available
      e.printStackTrace();
      return null;
    }
  }
}