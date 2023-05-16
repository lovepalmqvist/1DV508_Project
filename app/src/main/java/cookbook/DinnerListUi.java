package cookbook;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;



/**
 * The class that views dinner lists.
 */
public class DinnerListUi extends OuterBoardUi {
  private DinnerList logic;

  DinnerListUi(DinnerList logicList) {
    super(logicList);
    this.logic = logicList;
  }


  private List<Map<String, List<String>>> list;

  public List<Map<String, List<String>>> receivingDinnerList() throws SQLException {
    return this.logic.getDinnerLists();
  }
  

  /**
   * The function that'll add the UI for the dinner list.
   */

  public void displayState(Stage primaryStage, Scene scene, BorderPane borderpane) {
    // Create a VBox to hold the week labels
    VBox weekBox = new VBox();
    weekBox.setSpacing(10);
    weekBox.setPadding(new Insets(10, 10, 10, 10));
    
    // Create a GridPane to hold the recipe information
    GridPane recipeGrid = new GridPane();
    recipeGrid.setHgap(10);
    recipeGrid.setVgap(10);
    recipeGrid.setPadding(new Insets(10, 10, 10, 10));
  
    try {
      list = receivingDinnerList();
    } catch (SQLException e) {
      System.out.println("MysQL error");
      e.printStackTrace();
    }
  
    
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

        // Only add a label for the week number if it hasn't already been displayed
        if (!displayedWeeks.contains(weekNumber) 
            && (weekNumber >= currentWeek && weekNumber <= currentWeek + 4)) {

          // Create a label for the week number and add it to the week VBox
          System.out.println("Written down weeknumber is " + weekNumber);

          Label weekLabel = new Label("Week " + weekNumber);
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
              recipeGrid.add(dayLabel, 0, dayRow);
              
              // Find the recipe for the selected day and add it to the recipe grid
              List<String> recipes = week.get(day.toString());
              if (recipes != null) {
                Label recipeLabel = new Label(String.join(", ", recipes));
                recipeGrid.add(recipeLabel, 1, dayRow);
              }       
              dayRow++;
            }
          });
          displayedWeeks.add(weekNumber);
        }
      }
    }

    for (int i = currentWeek + 1; i <= currentWeek + 4; i++) {
      if (!displayedWeeks.contains(i)) {
        final int weekNumber = i;
        Label weekLabel = new Label("Week " + weekNumber);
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
            Label labelD = new Label(currentDay.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
            recipeGrid.add(labelD, 0, dayRow);
            dayRow++;
          }
        });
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

    // Create a SplitPane to hold the week VBox and the recipe grid
    SplitPane splitPane = new SplitPane();
    splitPane.setOrientation(Orientation.HORIZONTAL);
    splitPane.getItems().addAll(coolbox, recipeGrid);


    StackPane stacky = new StackPane();
    stacky.getChildren().add(splitPane);
    borderpane.setCenter(stacky);

    primaryStage.setScene(scene);
    primaryStage.setFullScreen(true);
    primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
    primaryStage.setTitle("Dinner List");
    primaryStage.show();
  }  
}