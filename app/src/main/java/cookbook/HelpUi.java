package cookbook;

import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


/**
 * The ui for the help menu.
 */
public class HelpUi extends OuterBoardUi {
  private TextField searchfield;

  HelpUi(Help help) {
    super(help);
  }

  /**
   * Displays the ui.
   */
  public void displayState(
      Stage stage, Scene scene, BorderPane outerPane) throws FileNotFoundException {

    searchfield = new TextField();
    searchfield.setPromptText("What do you need help with?");

    TextArea textArea = new TextArea();
    
    textArea.setEditable(false);
    textArea.setPrefWidth(800);
    textArea.setPrefHeight(450);
    ScrollPane scrollPane = new ScrollPane(textArea);
    scrollPane.setFitToWidth(true);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    try {
      if (this.logicMenu instanceof Help) {
        Help helpLogic = (Help) this.logicMenu;
        ArrayList<String> helpLo = helpLogic.fetchHelpAll();
        textArea.setText(String.join("\n", helpLo));
      }
    } catch (SQLException e1) {
      e1.printStackTrace();
    }



    // create search button
    Button searchButton = new Button("Search");
    searchButton.getStyleClass().add("button-search");
    searchButton.setOnAction(e -> {
      String currentSearch = searchfield.getText();
      try {
        if (this.logicMenu instanceof Help) {
          Help helpLogic = (Help) this.logicMenu;
          ArrayList<String> helpLo = helpLogic.fetchHelp(currentSearch);
          textArea.setText(String.join("\n", helpLo));
        }
        
      } catch (SQLException e1) {
        e1.printStackTrace();
      }

    });

    GridPane loginPane = new GridPane();
    loginPane.setAlignment(Pos.CENTER);
    loginPane.setHgap(10);
    loginPane.setVgap(10);
    loginPane.setPadding(new Insets(10));
    loginPane.addRow(0, new Label("What do you need help with?:"), searchfield);
    loginPane.add(searchButton, 1, 2);
    loginPane.add(scrollPane, 0, 3, 2, 1);



    StackPane stackPane = new StackPane();
    stackPane.setAlignment(Pos.CENTER);
    stackPane.getChildren().add(loginPane);
  
    // add the StackPane to the center of the BorderPane from OuterBoardUi
    outerPane.setCenter(stackPane);


    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
    stage.show();
    System.out.println("Help");
  }
}
