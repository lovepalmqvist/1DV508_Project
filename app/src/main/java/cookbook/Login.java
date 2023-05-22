package cookbook;

import java.awt.HeadlessException;
import java.io.FileNotFoundException;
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
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.util.Duration;


/**
 * This class will handle logins to the cookbook.
 */
public class Login {

  private LoginUi ui = null;
  private Stage stage;
  private Scene scene;

  /**
   * Constructor.
   */
  public Login(Stage stageToGet, Scene scene) {
    LoginUi newUi = new LoginUi();
    this.ui = newUi;
    this.scene = scene;
    this.stage = stageToGet;
  }

  /**
   * Handles the validation of the login.
   */
  private int validateCredentials() {
    try {      
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = 
            conn.prepareStatement("SELECT * FROM Users WHERE userName=? AND Password=?");
      pstmt.setString(1, ui.inputUserName());
      pstmt.setString(2, hashEncode(ui.inputPassword()));
      System.out.println(hashEncode(ui.inputPassword()));
      ResultSet rs = pstmt.executeQuery();
      if (rs.next()) {
        CurrentUser currentUser = new CurrentUser(
            rs.getInt("UserID"), rs.getString("userName"), rs.getString("name"));
        System.out.println(currentUser);
        return rs.getInt("UserID");
      } else {
        return -1;
      }
    } catch (SQLException e) {
      e.printStackTrace();
      return -1;
    }
  }

  /**
   * Event handler for the loginr button.
   */
  public Button loginButton() {
    // create login button
    String cssFile = getClass().getResource("style.css").toExternalForm();
    scene.getStylesheets().add(cssFile);
    Button loginButton = new Button("Login");
    loginButton.getStyleClass().add("button-search");

    loginButton.setOnAction(e -> {
      int user = validateCredentials();
      if (user != - 1) {
        System.out.println(user);
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
          boolean adminstatus = getAdminStatus(user);
          SearchByRecipe search = new SearchByRecipe(user, stage, scene, adminstatus);
          List<String> selectedFilters = new ArrayList<>();
          List<Recipe> searchResults = search.search(new ArrayList<String>(), selectedFilters);
          SearchResultsUi ui = new SearchResultsUi(search, searchResults);
          try {
            ui.start(stage, scene);
          } catch (HeadlessException | SQLException | IOException e1) {
            e1.printStackTrace();
          }
        }));
        timeline.play();

        
        ui.correctInput();
        //MainMenu mainMenu = new MainMenu();
      } else {
        //display wrong input
        ui.wrongInput();
      }
    });
    return loginButton;
  }

  /**
   * Event handler for the Create new user button.
   */
  public Button createNewUserButton() {
    Button createNewUserButton = new Button("Create new user");
    createNewUserButton.setOnAction(e -> {  
      // add code to handle the create new user button
      CreateNewUser newUser = new CreateNewUser(stage, 0, true, scene);
      try {
        newUser.createNewUserStart(this.stage);
      } catch (HeadlessException | SQLException | IOException e1) {
        e1.printStackTrace();
      }
    });
    return createNewUserButton;
  }


  /**
   * Function for initiating the login.
   */
  public void logInSequence() throws HeadlessException, SQLException, IOException {
    ui.setLogin(this);
    try {
      ui.start(stage, scene);
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    }
  }

  private boolean getAdminStatus(int user) {
    try {      
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = 
            conn.prepareStatement("SELECT isadmin FROM Users WHERE userid=?");
      pstmt.setInt(1, user);
      ResultSet rs = pstmt.executeQuery();
      while (rs.next()) {
        Boolean row = rs.getBoolean("isadmin");
        System.out.println("boolean");
        System.out.println(row);
        return row;
      }
      return false;
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
      return false;
    }

  }

  /**
   * Password encoding taken from chatgpt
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


