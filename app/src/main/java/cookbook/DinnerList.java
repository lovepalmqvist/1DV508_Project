package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * The logic used to find the dinner lists.
 */
public class DinnerList extends OuterBoarder {

  DinnerList(int loginUser, Stage currenStage, Scene scenetoUse, boolean admin) {
    super(loginUser, currenStage, scenetoUse, admin);
  }

  /**
   * Class for dinnerlists.
   */
  public List<Map<String, List<String>>> getDinnerLists() throws SQLException {

    List<Map<String, List<String>>> weeks = new ArrayList<>();

    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();   
    
      String query = "SELECT Week.currentDate, Recipies.name, Week.ListID "
            + "FROM Week "
            + "INNER JOIN Recipies ON Week.RecID = Recipies.RecID "
            + "WHERE Week.UserID = ? "
            + "ORDER BY YEAR(Week.currentDate) ASC, "
            + "         MONTH(Week.currentDate) ASC, "
            + "         DAY(Week.currentDate) ASC, "
            + "         Week.ListID";
      PreparedStatement stmt = conn.prepareStatement(query);
      stmt.setInt(1, this.getUser());  
      ResultSet rs = stmt.executeQuery();

      int currentListId = -1;
      Map<String, List<String>> dataMap = new HashMap<>();
      
      while (rs.next()) {
        String currentDate = rs.getDate("currentDate").toString();
        String recipeName = rs.getString("name");
        int listId = rs.getInt("ListID");
        
        if (listId != currentListId) {
          // New list, create new dataMap
          dataMap = new HashMap<>();
          weeks.add(dataMap);
          currentListId = listId;
        }
        
        List<String> recipeNames = dataMap.get(currentDate);
        if (recipeNames == null) {
          // First recipe for this date
          recipeNames = new ArrayList<>();
          dataMap.put(currentDate, recipeNames);
        }
        
        recipeNames.add(recipeName);
      }
      return weeks;
    } catch (SQLException e) {
      System.out.println("getDinnerLists() in DinnerList has failed. SQLException, to be precise.");
      e.printStackTrace();
    }
    return null;
  }

  /**
   * Getting the recipe details.
   */

  public ArrayList<String[]> recipeDetails(String recName) {
    ArrayList<String[]> results = new ArrayList<String[]>();

    try {
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();
      String sql = "SELECT * FROM Recipies WHERE name = ?";
      PreparedStatement pstmt = conn.prepareStatement(sql);
      pstmt.setString(1, recName);
      ResultSet rs = pstmt.executeQuery();
      
      ResultSetMetaData rsmd = rs.getMetaData();
      int numColumns = rsmd.getColumnCount();
      
      while (rs.next()) {
        String[] row = new String[numColumns];
        for (int i = 1; i <= numColumns; i++) {
          row[i - 1] = rs.getString(i);
        }
        results.add(row);
      }
        
    } catch (SQLException e) {
      e.printStackTrace();
    }
    
    return results;
  }

  private Integer weekExtend = 4;

  private Boolean thisYear = true;

  private HBox buttonBox;

  private List<Map<String, List<String>>> list;

  /**
   * Sends the recipe to the DinnerListUi. The "pair" is empty, but required due to constructor.
   * Questionably, but technically workable, workaround. 
   */

  public void sendingRecipeUi(Recipe recipe) throws HeadlessException, SQLException, IOException {
    DinnerListUi userInterface = new DinnerListUi(this, weekExtend, buttonBox);
    userInterface.setRecipe(recipe);
    userInterface.start(stage, scene);
  }


  /**
   * Making the VBox and Gridpane that'll be put into the scene.
   */

  public Pair<VBox, GridPane> settingTheScene() {

    try {
      list = getDinnerLists();
    } catch (SQLException e) {
      System.out.println("Failed the 'list = getDinnerLists()' line.");
      e.printStackTrace();
    }

    // Create a VBox to hold the week labels
    VBox weekBox = new VBox();
    weekBox.setSpacing(10);
    weekBox.setPadding(new Insets(10, 10, 10, 10));
    
    // Create a GridPane to hold the recipe information
    GridPane recipeGrid = new GridPane();
    recipeGrid.setHgap(10);
    recipeGrid.setVgap(10);
    recipeGrid.setPadding(new Insets(10, 10, 10, 10));
  
    
    List<Label> weekLabels = new ArrayList<>();
    
    // Keep track of the week numbers that have already been displayed
    Set<Integer> displayedWeeks = new HashSet<>();

    // Get the current week number
    int currentWeek = LocalDate.now().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
      
  
    // Loop through each week in the list and create labels for the week and the days in the week
    for (Map<String, List<String>> week : list) {
      for (Map.Entry<String, List<String>> entry : week.entrySet()) {
        LocalDate date = LocalDate.parse(entry.getKey());
        int weekNumber = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

        if (weekNumber >= 53) {
          this.thisYear = false;
        }

        // Only add a label for the week number if it hasn't already been displayed
        if (!displayedWeeks.contains(weekNumber) 
            && (weekNumber >= currentWeek && weekNumber <= currentWeek + weekExtend)) {
          Label weekLabel = new Label("Week " + weekNumber);
          String labelStyle = "-fx-font-family: Arial; -fx-font-size: 20px;";
          weekLabel.setStyle(labelStyle);

          weekLabel.setPadding(new Insets(0, 10, 0, 10));
          weekBox.getChildren().add(weekLabel);
          weekLabels.add(weekLabel);
            
          // When click, clear the recipe grid and add the recipes for the selected week
          weekLabel.setOnMouseClicked(event -> {
            recipeGrid.getChildren().clear();
            int dayRow = 0;
            for (int i = 1; i <= 7; i++) {
              LocalDate day = date.with(DayOfWeek.of(i));
              Label dayLabel = new Label(day.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
              dayLabel.setStyle(labelStyle);
              recipeGrid.add(dayLabel, 0, dayRow);
              
              // Find the recipe for the selected day and add it to the recipe grid
              List<String> recipes = week.get(day.toString());
              if (recipes != null) {
                for (String recipe : recipes) {
                  Label recipeLabel = new Label(recipe);
                  recipeLabel.setStyle(labelStyle);
                  ArrayList<String[]> result = recipeDetails(recipe);
                  String recidString = result.get(0)[0];
                  int recid = Integer.parseInt(recidString);

                  String description = result.get(0)[1];

                  String shortDescrip = result.get(0)[3];

                  int creator = Integer.parseInt(recidString);

                  System.out.println(recidString);
                  System.out.println(description);
                  System.out.println(shortDescrip); 
                  Recipe recLogic;
                  try {
                    recLogic = new Recipe(
                              recid, 
                              description, 
                              recipe, 
                              shortDescrip, 
                              user, 
                              creator,
                              stage, 
                              isAdmin,
                               scene
                          );
                    Tooltip tooltip = new Tooltip(recLogic.getShortDescription());
                    String tooltipStyle = "-fx-background-color: yellow; -fx-text-fill: black;";
                    tooltip.setStyle(tooltipStyle);
                    Tooltip.install(recipeLabel, tooltip);
                      
                    recipeLabel.setOnMouseClicked(event2 -> {
                      try {
                        sendingRecipeUi(recLogic);
                      } catch (HeadlessException | SQLException | IOException e) {
                        e.printStackTrace();
                      }
                    });
                  } catch (SQLException e) {
                    e.printStackTrace();
                  }
                  recipeGrid.add(recipeLabel, 1, dayRow++);
                }
                
              }
              dayRow++;
            }
            try {
              // System.out.println("Dog_Testing_now");
              // activate();
            } catch (HeadlessException e) {
              e.printStackTrace();
            }
          });
          displayedWeeks.add(weekNumber);
        }
      }
    }

    for (int i = currentWeek; i <= currentWeek + weekExtend; i++) {
      if (!displayedWeeks.contains(i)) {
        final int weekNumber = i;
        if (weekNumber >= 53) {
          thisYear = false;
        } else {
          Label weekLabel = new Label("Week " + weekNumber);
          String labelStyle = "-fx-font-family: Arial; -fx-font-size: 20px;";
          weekLabel.setStyle(labelStyle);
          weekLabel.setPadding(new Insets(0, 10, 0, 10));
          weekBox.getChildren().add(weekLabel);
          weekLabels.add(weekLabel);
          LocalDate now = LocalDate.now();
          TemporalAdjuster adjuster = TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY);
          LocalDate firstDayOfWeek = now.with(adjuster).plusWeeks(i - currentWeek);
          weekLabel.setOnMouseClicked(e -> {
            recipeGrid.getChildren().clear();
            int dayRow = 0;
            for (int j = 1; j <= 7; j++) {
              LocalDate currentDay = firstDayOfWeek.plusDays(j - 1);
              Label labD = new Label(currentDay.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
              labD.setStyle(labelStyle);
              recipeGrid.add(labD, 0, dayRow);
              dayRow++;
            }
          });
        }
      }
    }

  
    weekLabels.sort((o1, o2) -> {
      int num1 = Integer.parseInt(o1.getText().substring(5));
      int num2 = Integer.parseInt(o2.getText().substring(5));
      return Integer.compare(num1, num2);
    });

    VBox coolbox = new VBox();
    coolbox.getChildren().addAll(weekLabels);
    coolbox.setSpacing(10);
    coolbox.setPadding(new Insets(10, 10, 10, 10));


    return new Pair<>(coolbox, recipeGrid);

  } 
  

  /**
   * Activates the DinnerList if there is not Recipe clicked on.
   * "Increase" button being clicked, be prevented? Whenever 
   * "activate()" is used, it'll refresh everything. You'd have to go through displayState().
   */

  public void activate() throws HeadlessException, SQLException, IOException {
    HBox buttonBox = new HBox();
    Button button = new Button("Increase");
    button.getStyleClass().add("button-search");


    buttonBox.getChildren().add(button);

    this.buttonBox = buttonBox;

    button.setOnAction(e -> {
      if (thisYear) {
        weekExtend += 4;
        try {
          activate();
        } catch (HeadlessException | SQLException | IOException e1) {
          System.out.println("Something with the button in the DinnerList class has failed");
          e1.printStackTrace();
        }
      }
    });

    Pair<VBox, GridPane> pair = settingTheScene();
    DinnerListUi userInterface = new DinnerListUi(this, weekExtend, pair, buttonBox);
    userInterface.start(stage, scene);
  }
}


