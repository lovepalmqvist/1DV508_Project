package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;



/**
 * An attempt of a class to hold all the recipes.
 */
public class RecipeUi extends OuterBoardUi {
  Integer multiplicative = 1;

  RecipeUi(Recipe rec) {
    super(rec);
  }

  /**
   * Function that displays the current recipe.
   */
  public void displayState(Stage stage, Scene scene, BorderPane outerPane)
      throws HeadlessException, SQLException, IOException {

    if (this.logicMenu instanceof Recipe) {
      Recipe recipe = (Recipe) this.logicMenu;
      Label titleLabel = new Label(recipe.getTitle());
      titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 30));
      titleLabel.setAlignment(Pos.CENTER);
      Label whoTo = new Label("To who do you want to send it?");
      whoTo.setVisible(false);
      Button finalSend = new Button("Skicka buff");
      finalSend.setVisible(false);
      TextField message = new TextField(null);
      message.setVisible(false);
      message.setMaxWidth(300);

      ChoiceBox<String> choiceBox = new ChoiceBox<>();
      ArrayList<String> users = recipe.getAllUsernames();
      choiceBox.getItems().addAll(users);
      choiceBox.setVisible(false);

      Label whatMessage = new Label("What message do you want to send with it?");
      whatMessage.setVisible(false);

      Button notify = new Button("Buffa");
      notify.setOnAction(e -> {
        if (choiceBox.isVisible()) {
          choiceBox.setVisible(false);
          whoTo.setVisible(false);
          finalSend.setVisible(false);
          whatMessage.setVisible(false);
          message.setVisible(false);
          message.setText(null);
          message.setText("");
        } else {
          choiceBox.setVisible(true);
          whoTo.setVisible(true);
          finalSend.setVisible(true);
          message.setVisible(true);
          whatMessage.setVisible(true);
        }
        choiceBox.getSelectionModel().clearSelection();
      });

      ChoiceBox<String> amount = new ChoiceBox<>();
      amount.getItems().add("2 Pers");
      amount.getItems().add("4 Pers");
      amount.getItems().add("6 Pers");
      amount.getItems().add("8 Pers");
      if (multiplicative == 1) {
        amount.setValue("2 Pers");
      } else if (multiplicative == 2) {
        amount.setValue("4 Pers");
      } else if (multiplicative == 3) {
        amount.setValue("6 Pers");
      } else {
        amount.setValue("8 Pers");
      }

      amount.setOnAction(event -> {
        if (this.logicMenu instanceof Recipe) {   
          String selectedOption = amount.getValue();
          Recipe recToUse = (Recipe) this.logicMenu;
          RecipeUi newUi = new RecipeUi(recToUse);
          if (selectedOption.equals("2 Pers")) {
            try {
              newUi.setMultiplicative(1);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          } else if (selectedOption.equals("4 Pers")) {
            try {
              newUi.setMultiplicative(2);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          } else if (selectedOption.equals("6 Pers")) {
            try {
              newUi.setMultiplicative(3);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          } else {
            try {
              newUi.setMultiplicative(4);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          }
        }
      });




      Label successFailure = new Label("");
      finalSend.setOnAction(e -> {
        /*
        recipe.addNotification();
        */
        String text = message.getText();
        String userToSend = choiceBox.getValue();    
        message.setText("");
        choiceBox.getSelectionModel().clearSelection();
        choiceBox.setVisible(false);
        whoTo.setVisible(false);
        finalSend.setVisible(false);
        message.setVisible(false);
        whatMessage.setVisible(false);
    
        try {
          if (recipe.alreadyNotified(userToSend)) {
            try {
              recipe.addNotification(text, userToSend);
              successFailure.setText("Du lyckades buffa " + userToSend + "!");
              successFailure.setTextFill(Color.GREEN);
            } catch (SQLException e1) {
              // TODO Auto-generated catch block
              e1.printStackTrace();
            }
          } else {
            successFailure.setText("Kunde inte lägga till buff då " 
                + userToSend + " har en oläst buff från dig med samma recept");
            successFailure.setTextFill(Color.RED);
          }
        } catch (SQLException e1) {
          // TODO Auto-generated catch block
          e1.printStackTrace();
        }

      });


      Button starButton = setButtonInfo(recipe);
      HBox hbox = new HBox(starButton, notify, amount);


      VBox notificationWindow = new VBox(hbox, successFailure, whoTo, choiceBox, 
          whatMessage, message, finalSend);
      notificationWindow.setAlignment(Pos.CENTER_RIGHT);
      hbox.setAlignment(Pos.TOP_RIGHT);

      VBox vbox = new VBox();
      vbox.setAlignment(Pos.CENTER_LEFT);

    
      ListView<String> ingredientsListView = new ListView<String>();
      ArrayList<String> ingredients = recipe.getIngridientInformation(multiplicative);
      ingredientsListView.getItems().addAll(ingredients);
      ingredientsListView.setStyle(
          "-fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 10px;");
      ingredientsListView.setMaxWidth(500);
      ingredientsListView.setMaxHeight(300);
      vbox.getChildren().add(ingredientsListView);

      // ArrayList<String> ingredients =  recipe.getIngridientInformation(multiplicative);
      // for (int i = 0; i < ingredients.size(); i++) {
      //   Label ingridientRow = new Label(ingredients.get(i));
      //   ingridientRow.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10px;");
      //   vbox.getChildren().add(ingridientRow);
      // }

      Label title = new Label("Comments");
      title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10px;");
      title.setAlignment(Pos.CENTER_RIGHT);

      TextArea commentTextArea = new TextArea();
      commentTextArea.setMaxWidth(300);
      commentTextArea.setMaxHeight(200);

      commentTextArea.setWrapText(true);
      Button send = new Button("send");
      VBox commentBox = new VBox(title, commentTextArea, send);
      commentBox.setAlignment(Pos.BOTTOM_RIGHT);

      title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-padding: 10;");
      title.setAlignment(Pos.CENTER);
      HBox commentSection = new HBox(commentBox);
      commentSection.setAlignment(Pos.CENTER_RIGHT);
      

      Label desc = new Label(recipe.getDescription());
      desc.setTranslateY(200);


      Label recipeLabel = new Label(recipe.getShortDescription());
      recipeLabel.setFont(Font.font("Arial", FontPosture.ITALIC, 15));
      recipeLabel.setTranslateY(100);
      VBox text = new VBox(titleLabel, recipeLabel);
      VBox rightSide = new VBox(notificationWindow, commentSection);
      rightSide.setSpacing(60);
      text.setAlignment(Pos.CENTER);
      StackPane stacky = new StackPane();
      stacky.setPadding(new Insets(30, 10, 10, 10));
      stacky.getChildren().addAll(text, vbox, rightSide, desc);
      StackPane.setAlignment(text, Pos.TOP_CENTER);
      StackPane.setAlignment(hbox, Pos.TOP_RIGHT);
      text.setTranslateY(-400);
      StackPane.setAlignment(vbox, Pos.CENTER_LEFT);
      StackPane.setAlignment(commentSection, Pos.CENTER_RIGHT);
      






      // Add the star button to an HBox
      outerPane.setCenter(stacky);

    }
     
    // Add the title and recipe labels to a border pane

    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.show();
  }

  private Button setButtonInfo(Recipe recipe) {
    Button starButton = new Button("");
    boolean favoriteStatus = recipe.getFavoriteStatus();
    if (favoriteStatus) {
      starButton.setText("Unstar");
    } else {
      starButton.setText("Star");
    }
    starButton.setOnAction(e -> {
      boolean status = recipe.getFavoriteStatus();
      System.out.println("favoriteStatus");
      if (status) {
        System.out.println("unfavorites");
        starButton.setText("Star");
        try {
          recipe.unstar();
        } catch (SQLException e1) {
          e1.printStackTrace();
        }
      } else {
        System.out.println("favorites");
        starButton.setText("Unstar");
        try {
          recipe.star();
        } catch (SQLException e1) {
          e1.printStackTrace();
        }
      }
    });
    return starButton;
  }

  public void setMultiplicative(Integer multiplicative) {
    this.multiplicative = multiplicative;
  }

}
