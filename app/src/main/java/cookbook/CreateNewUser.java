package cookbook;

import java.awt.HeadlessException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * JavaDoc :).
 */
public class CreateNewUser extends OuterBoarder {

  private CreateNewUserUi ui = null;


  CreateNewUser(Stage stageToSet, int user, boolean admin, Scene sceno) {
    super(user, stageToSet, sceno, admin);
  }

  private void addUserToDatabase() {
    try {
      // establish a connection to the database
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = conn.prepareStatement(
          "INSERT INTO Users (userName, name, Password, isAdmin) VALUES (?, ?, ?, ?)");
      pstmt.setString(1, ui.inputUserName());
      pstmt.setString(2, ui.inputName());
      pstmt.setString(3, hashEncode(ui.inputPassword()));
      pstmt.setBoolean(4, ui.isAdmin());
      int n = pstmt.executeUpdate();
      System.out.println(n);
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
  }

  /**
   * Event handler for create new user button.
   */
  public Button createNewUserButton() {
    Button createNewUserButton = new Button("Create new user");
    String colorGreen = "-fx-background-color: #76B947;"
                      + "-fx-text-fill: white;"
                      + "-fx-font-weight: bold;" 
                      + "-fx-padding: 5px 10px;";
    createNewUserButton.setStyle(colorGreen);
    createNewUserButton.setOnAction(e -> {
      if (alreadyExistingUserName()) {
        ui.wrongInput();
      } else {
        addUserToDatabase();
        UserManager userManager = new UserManager(this.user, this.stage, this.isAdmin, this.scene);
        UserManagerUi userUi = new UserManagerUi(userManager);
        try {
          userUi.start(stage, scene);
        } catch (IOException | HeadlessException | SQLException y) {
          y.printStackTrace();
        }
      }
    });
    return createNewUserButton;
  }

  /**
   * Checks if username already exists.
   */
  public boolean alreadyExistingUserName() {
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement pstmt = 
              conn.prepareStatement("SELECT * FROM Users WHERE userName=?");
      pstmt.setString(1, ui.inputUserName());
      ResultSet rs = pstmt.executeQuery();
      if (rs.next()) {
        return true;
      } else {
        return false;
      }
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }


  /**
   * Function for initiating the creation of new user.
   */
  public void createNewUserStart(Stage stage) throws HeadlessException, SQLException, IOException {
    CreateNewUserUi newUserUi = new CreateNewUserUi(this);
    this.ui = newUserUi;
    newUserUi.setNewUserLogicReference(this);
    try {
      newUserUi.start(this.stage, this.scene);
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    }
  }
}



