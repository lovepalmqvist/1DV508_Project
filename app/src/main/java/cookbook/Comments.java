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

  /**
   * .
   */

  public void saveComment(int userId, int recipeId, String comment, String rating) {
    try {
      // Prepare the SQL statement
      String sql =
          "INSERT INTO Ratings_comments (UserID, RecID, Comment, Rating) VALUES (?, ?, ?, ?)";
      PreparedStatement statement = connection.prepareStatement(sql);

      // Set the parameter values
      statement.setInt(1, userId);
      statement.setInt(2, recipeId);
      statement.setString(3, comment);
      int ratingNumber = Integer.parseInt(rating);
      statement.setInt(4, ratingNumber);

      // Execute the query
      statement.executeUpdate();

    } catch (SQLException e) {
      e.printStackTrace();
    }
  }


  /**
   * Gets the comments with the usernames.
   */
  public List<String> getCommentsWithUserNames(Integer recId) {
    List<String> commentsWithUserNames = new ArrayList<>();

    try {
      DatabaseManager database = DatabaseManager.getInstance();
      connection = database.getConnection();

      // Prepare the SQL statement to retrieve comments with user names
      String sql = "SELECT Ratings_comments.Comment, Users.name, Ratings_comments.Rating "
           + "FROM Ratings_comments "
           + "JOIN Users ON Ratings_comments.UserID = Users.UserID "
           + "WHERE Ratings_comments.RecID = ?";
      PreparedStatement statement = connection.prepareStatement(sql);
      statement.setInt(1, recId);

      // Execute the query
      ResultSet resultSet = statement.executeQuery();

      // Iterate over the result set
      while (resultSet.next()) {
        String comment = resultSet.getString("Comment");
        String username = resultSet.getString("name");
        int commentRating = resultSet.getInt("Rating");

        // Append the username to the comment
        String commentWithUsernameAndRating = username + ": " + comment + ": " + commentRating 
              + "/5";

        commentsWithUserNames.add(commentWithUsernameAndRating);
      }
    
    } catch (SQLException e) {
      e.printStackTrace();
      // Handle any database errors
    }

    return commentsWithUserNames;
  }

  /**
   * .
   */

  public void removeComment(int userId, int recId, String commentText) {
    try {
      String sql = "DELETE FROM Ratings_comments WHERE RecID = ? AND UserID = ? AND Comment = ?";
      PreparedStatement statement = connection.prepareStatement(sql);
      statement.setInt(1, recId);
      statement.setInt(2, userId);
      statement.setString(3, commentText);

      statement.executeUpdate();
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * .
   */

  public void modifyComment(int userId, int recId, String commentText,
      String comment, String rating) {
    try {
      String sql = "UPDATE Ratings_comments SET Comment = ?, Rating = ? WHERE"
          + " RecID = ? AND UserID = ? AND Comment = ?";
      PreparedStatement statement = connection.prepareStatement(sql);
      statement.setString(1, comment);
      int ratingNumber = Integer.parseInt(rating);
      statement.setInt(2, ratingNumber);
      statement.setInt(3, recId);
      statement.setInt(4, userId);
      statement.setString(5, commentText);

      statement.executeUpdate();
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
}