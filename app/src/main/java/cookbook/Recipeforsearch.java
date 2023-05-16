package cookbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;


public class Recipeforsearch {
  private String name;
  private String description;
  private String shortDescription;
  private int recId;

  public Recipeforsearch(int recId, String name, String description, String shortDescription) {
    this.recId = recId;
    this.name = name;
    this.description = description;
    this.shortDescription = shortDescription;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getShortDescription() {
    return shortDescription;
  }

  public void setShortDescription(String shortDescription) {
    this.shortDescription = shortDescription;
  }

 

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
}
