package cookbook;

import java.awt.HeadlessException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.imageio.ImageIO;

/**
 * Class that sets and gets images.
 */
public class ImageManager {
  /**
   * File for setting images.
   */
  public void setImage() throws HeadlessException, SQLException, IOException {
    Connection conn = null;
    try {
      // Establish database connection

      conn = DriverManager.getConnection(
          "jdbc:mysql://localhost:3306/cookbook?user=root&password=&useSSL=false");

      // Read image file data into byte array
      File imageFile = new File(
          "C:/2023Projekt/leifmannerstromskokbok/app/projectImages/potatis.png");
      byte[] imageData = Files.readAllBytes(imageFile.toPath());

      // Insert image data into database
      PreparedStatement pstmt = conn.prepareStatement("INSERT INTO recipies (RecID, description, "
          + "category, name, shortdescription, images) VALUES"
          + " (1234, 'Hejho', 'mat', 'namni', 'desci', ?)");

      pstmt.setBytes(1, imageData);
      pstmt.executeUpdate();

      // Close resources
      pstmt.close();
    } catch (SQLException e) {
      e.printStackTrace();
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      // Close database connection
      try {
        if (conn != null) {
          conn.close();
        }
      } catch (SQLException e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * Function that from a recipie ID gets the corresponding image in the database.
   */
  public BufferedImage getImage(Integer recId) throws HeadlessException, SQLException, IOException {
    // Establish database connection
    Connection conn = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/cookbook?user=root&password=&useSSL=false");

    Statement stmt = conn.createStatement();

    ResultSet rs = stmt.executeQuery(
        "SELECT images FROM recipies WHERE RecID=" + Integer.toString(recId));
    System.out.println("recId"); 
    System.out.println(recId); 
    BufferedImage image = null;
    if (rs.next()) { // move cursor to first row
      byte[] imageData = rs.getBytes("images");
      System.out.println("imageData");
      System.out.println(imageData);
      if (imageData != null) {
        ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
        System.out.println(bis);
        image = ImageIO.read(bis);
      }
    }

    rs.close();
    conn.close();
    stmt.close();

    return image;
  }

}

