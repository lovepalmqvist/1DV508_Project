package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.stage.Stage;


/**
 * Comments class.
 */
public class Comments extends OuterBoarder {
    private Connection connection;
    private Integer userId;
    private String username;

  /**
   * Comments constructor.
   */
  public Comments(int loginUser, Stage currentStage, Scene theScene, boolean admin) {
    super(loginUser, currentStage, theScene, admin);
    try {
      DatabaseManager database = DatabaseManager.getInstance();
      connection = database.getConnection();
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  public void saveComment(int userId, int recipeId, String comment) {
    try {
      // Prepare the SQL statement
      String sql = "INSERT INTO Ratings_comments (UserID, RecID, Comment) VALUES (?, ?, ?)";
      PreparedStatement statement = connection.prepareStatement(sql);

      // Set the parameter values
      statement.setInt(1, userId);
      statement.setInt(2, recipeId);
      statement.setString(3, comment);
      // Set the parameter values
      statement.setInt(1, userId);
      statement.setInt(2, recipeId);
      statement.setString(3, comment);

      // Execute the query
      statement.executeUpdate();
      // Execute the query
      statement.executeUpdate();

    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * .
   */


  /**
   * Gets the comments with the usernames.
   */
  public List<String> getCommentsWithUserNames(Integer Recid) {
    List<String> commentsWithUserNames = new ArrayList<>();

    try {
      DatabaseManager database = DatabaseManager.getInstance();
      connection = database.getConnection();

      // Prepare the SQL statement to retrieve comments with user names
      String sql = "SELECT Comment, UserID FROM Ratings_comments WHERE RecID = ?";
      PreparedStatement statement = connection.prepareStatement(sql);
      statement.setInt(1, Recid);

      // Execute the query
      ResultSet resultSet = statement.executeQuery();

      // Iterate over the result set
      while (resultSet.next()) {
        String comment = resultSet.getString("Comment");
        String username = resultSet.getString("UserID");

        // Append the username to the comment
        String commentWithUsername = username + ": " + comment;

        commentsWithUserNames.add(commentWithUsername);
      }
    
    } catch (SQLException e) {
      e.printStackTrace();
      // Handle any database errors
    }

    return commentsWithUserNames;
  }
    

}
