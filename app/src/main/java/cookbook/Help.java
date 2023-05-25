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
 * Class that manages the help window.
 */
public class Help extends OuterBoarder {
  
  /**
   * Creation.
   */
  public Help(Stage currentStage, int currentUser, boolean admin, Scene sen) {
    super(currentUser, currentStage, sen, admin);
  }

  public void displayHelp() throws HeadlessException, SQLException, IOException {
    HelpUi ui = new HelpUi(this);
    ui.start(stage, scene);
  }

  /**
   * Gets all resuöts as an arraylist.
   */
  public ArrayList<String> fetchHelp(String subString) throws SQLException {
    ArrayList<String> list = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement("select * from help where Help LIKE ?");
      stmt.setString(1, "%" + subString + "%");
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          // Retrieve all columns, not just the first one
          list.add(rs.getString("Help"));
        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return list;
  }

  /**
   * Gets ALL results as an arraylist.
   */

  public ArrayList<String> fetchHelpAll() throws SQLException {
    ArrayList<String> list1 = new ArrayList<>();
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      PreparedStatement stmt = conn.prepareStatement("select * from help");
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          // Retrieve all columns, not just the first one
          list1.add(rs.getString("Help"));
        }
      }
    } catch (SQLException e) {
      System.out.println("Connection failed");
      e.printStackTrace();
    }
    return list1;
  }
}
