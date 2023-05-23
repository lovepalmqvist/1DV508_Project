package cookbook;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;


/**
 * This class is only accessed by admins and lets them make changes to existing users.
 */
public class UserManager extends OuterBoarder {

  private Connection conn;
  private int currentUser;

  UserManager(int loginUser, Stage currenStage, boolean admin, Scene sceneToUse) {
    super(loginUser, currenStage, sceneToUse, admin);
    currentUser = loginUser;
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      conn = database.getConnection();
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }


  /**
   * Lists the users for the admin to choose from. 
  */
  public void listUsers(GridPane pane) {
    pane.getChildren().clear();
    String labelStyle = "-fx-font-family: Arial; -fx-font-size: 20px;";
    try {      
      Button createNewUser = new Button("Create new user");
      createNewUser.getStyleClass().add("button-search");
      pane.addRow(0, createNewUser);
      createNewUser.setOnAction(e -> {
        CreateNewUser newUser = new CreateNewUser(stage, user, isAdmin, scene);
        try {
          newUser.createNewUserStart(stage);
        } catch (SQLException | IOException i) {
          i.printStackTrace();
        }
      });
      Button modifyButtonUser = new Button("Modify user");
      String colorGreen = "-fx-background-color: #76B947;"
                      + "-fx-text-fill: white;"
                      + "-fx-font-weight: bold;" 
                      + "-fx-padding: 5px 10px;";
      modifyButtonUser.setStyle(colorGreen);
      Label yourUser = new Label("You:");
      yourUser.setStyle(labelStyle);

      pane.addRow(1, yourUser, modifyButtonUser);
      modifyButtonUser.setOnAction(e -> {
        try {
          modifyUser(this.currentUser, pane);
        } catch (Exception erro) {
          erro.printStackTrace();
        }
      });
      GridPane innerPane = new GridPane();
      innerPane.setVgap(10);
      for (int i = 0; i < 3; i++) {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(100.0 / 3);
        innerPane.getColumnConstraints().add(column);
      }
      ScrollPane scrollPane = new ScrollPane();
      scrollPane.setFitToWidth(true);
      scrollPane.setFitToHeight(true);
      scrollPane.setContent(innerPane);
      pane.add(scrollPane, 0, 2, 3, 1);
      PreparedStatement pstm = conn.prepareStatement("SELECT userID, userName, isAdmin FROM Users");
      ResultSet rs = pstm.executeQuery();
      int i = 0;
      while (rs.next()) {
        if (!rs.getBoolean("isAdmin")) {
          Button modifyButton = new Button("Modify user");
          modifyButton.setStyle(colorGreen);
          Button deleteButton = new Button("Delete user");
          String color = "-fx-background-color: #e60000;"
                         + "-fx-text-fill: white;"
                         + "-fx-font-weight: bold;" 
                         + "-fx-padding: 5px 10px;";
          modifyButton.getStyleClass().add("button-search");
          deleteButton.getStyleClass().add("button-search");

          deleteButton.setStyle(color);
          Label users = new Label(rs.getString("userName"));
          users.setStyle(labelStyle);
          innerPane.addRow(i, users, modifyButton, deleteButton);
          i++;
          int userId = rs.getInt("userID");
          modifyButton.setOnAction(e -> {
            try {
              modifyUser(userId, pane);
            } catch (Exception erro) {
              erro.printStackTrace();
            }
          });
          deleteButton.setOnAction(e -> {
            try {
              deleteUser(userId, pane);
              listUsers(pane);
            } catch (SQLException r) {
              r.printStackTrace();
            }
          });
        }
      }
    } catch (SQLException er) {
      System.out.println("Connection failed");
      er.printStackTrace();
    }
  }

  /**
   * Deletes the desired user from the database.
   */
  public void deleteUser(int userId, GridPane pane) throws SQLException {
    PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Users WHERE userID = ?");
    pstmt.setInt(1, userId);
    int rowsDeleted = pstmt.executeUpdate();
    if (rowsDeleted > 0) {
      System.out.println("User with ID " + userId + " has been deleted successfully.");
    } else {
      System.out.println("No user found with ID " + userId);
    }
  }

  /**
   * Modifies users.
   */
  public void modifyUser(int userId, GridPane pane) throws SQLException {
    pane.getChildren().clear();
    PreparedStatement pstmt =
         conn.prepareStatement("SELECT userName, name FROM Users WHERE userID = ?");
    pstmt.setInt(1, userId);
    ResultSet rs = pstmt.executeQuery();
    if (rs.next()) {
      TextField usNameField = new TextField(rs.getString("userName"));
      usNameField.getStyleClass().add("custom-search-bar");
      TextField nameField = new TextField(rs.getString("name"));
      nameField.getStyleClass().add("custom-search-bar");
      TextField pwField = new PasswordField();
      pwField.setPromptText("New password");
      pwField.getStyleClass().add("custom-search-bar");

      Button saveButton = new Button("Save");
      String colorGreen = "-fx-background-color: #76B947;"
                      + "-fx-text-fill: white;"
                      + "-fx-font-weight: bold;" 
                      + "-fx-padding: 5px 10px;";
      saveButton.setStyle(colorGreen);
      saveButton.setOnAction(e -> {
        try {
          updateUserData(
              userId, usNameField.getText(), nameField.getText(), hashEncode(pwField.getText()));
          listUsers(pane);
        } catch (SQLException ex) {
          ex.printStackTrace();
        }
      });
      pane.addRow(1, new Label("Username:"), usNameField);
      pane.addRow(2, new Label("Name:"), nameField);
      pane.addRow(3, new Label("Password:"), pwField);
      pane.addRow(4, saveButton);
    }
  }

  /**
   * Updates the database with the updated user credentials.
   */
  public void updateUserData(int usId, String usName, String name, String pw) throws SQLException {
    String updateQuery = "UPDATE Users SET userName = ?, name = ?, Password = ? WHERE userID = ?";
    PreparedStatement pstmt = conn.prepareStatement(updateQuery);
    pstmt.setString(1, usName);
    pstmt.setString(2, name);
    pstmt.setString(3, pw);
    pstmt.setInt(4, usId);
    pstmt.executeUpdate();
  }
}
