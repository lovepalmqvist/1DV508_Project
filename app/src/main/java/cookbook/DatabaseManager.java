package cookbook;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Use this class everytime you need a connection to the database.
 */
public class DatabaseManager {

  private static DatabaseManager instance;
  private Connection conn;
  private static String url = 
      "jdbc:mysql://fortan1.crjea4mkfqeu.eu-north-1.rds.amazonaws.com:3306/cookbook";
  private static String user = "admin";
  private static String password = "hej123456"; //Ditt lösenord


  private DatabaseManager() throws SQLException {
    conn = DriverManager.getConnection(url, user, password);
  }

  /**
   * Singleton pattern B).
   */
  public static DatabaseManager getInstance() throws SQLException {
    if (instance == null) {
      instance = new DatabaseManager();
    }
    return instance;
  }

  /**
   * Executes updates to the database.
   */
  public void executeUpdate(String query) throws SQLException {
    try (PreparedStatement stmt = conn.prepareStatement(query)) {
      stmt.executeUpdate();
    }
  }

  /**
   * Executes queries and returns the result.
   */
  public ResultSet executeQuery(String query) throws SQLException {
    PreparedStatement stmt = conn.prepareStatement(query);
    ResultSet rs = null;
    try {
      rs = stmt.executeQuery();
    } finally {
      if (stmt != null) {
        stmt.close();
      }
    }
    return rs;
  }

  public Connection getConnection() {
    return conn;
  }

  public void close() throws SQLException {
    conn.close();
  }
  
}
