package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;




/**
 * An attempt of a class to hold all the recipes.
 */
public class RecipeUi extends OuterBoardUi {
  Integer multiplicative = 1;
  String selectedYear;
  String selectedMonth;
  String selectedDay;
  String selectedRatingText;
  String commentText;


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
      Button finalSend = new Button("Send buff");
      finalSend.getStyleClass().add("button-search");
      finalSend.setVisible(false);
      TextField message = new TextField(null);
      message.setVisible(false);
      message.setMaxWidth(300);



      ChoiceBox<String> choiceBox = new ChoiceBox<>();
      ArrayList<String> users = recipe.getAllUsernames();
      choiceBox.getItems().addAll(users);
      choiceBox.getStyleClass().add("button-search");

      choiceBox.setVisible(false);

      Label whatMessage = new Label("What message do you want to send with it?");
      whatMessage.setVisible(false);

      Button notify = new Button("Buff");
      notify.getStyleClass().add("button-search");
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
      amount.getItems().add("10 Pers");
      amount.getItems().add("12 Pers");
      if (multiplicative == 1) {
        amount.setValue("2 Pers");
      } else if (multiplicative == 2) {
        amount.setValue("4 Pers");
      } else if (multiplicative == 3) {
        amount.setValue("6 Pers");
      } else if (multiplicative == 4) {
        amount.setValue("8 Pers");
      } else if (multiplicative == 5) {
        amount.setValue("10 Pers");
      } else {
        amount.setValue("12 Pers");
      }
      amount.getStyleClass().add("button-search");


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
          } else if (selectedOption.equals("8 Pers")) {
            try {
              newUi.setMultiplicative(4);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          } else if (selectedOption.equals("10 Pers")) {
            try {
              newUi.setMultiplicative(5);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          } else {
            try {
              newUi.setMultiplicative(6);
              newUi.start(stage, scene);
            } catch (HeadlessException | SQLException | IOException e1) {
              e1.printStackTrace();
            }
          }
          amount.getStyleClass().add("button-search");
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
              successFailure.setText("You buffed " + userToSend + "!");
              successFailure.setTextFill(Color.GREEN);
            } catch (SQLException e1) {
              e1.printStackTrace();
            }
          } else {
            successFailure.setText("Couldn't add buff since " 
                + userToSend + " has an unseen buff with the same recipe.");
            successFailure.setTextFill(Color.RED);
          }
        } catch (SQLException e1) {
          e1.printStackTrace();
        }

      });

      // START OF MAKING 'Add to dinner list' BUTTONS

      // Create a VBox to hold the radio buttons
      VBox yearBox = new VBox();
      VBox monthBox = new VBox();
      VBox dayBox = new VBox();
      HBox radioBox = new HBox(yearBox, monthBox, dayBox);
      radioBox.setSpacing(10);
      radioBox.setPadding(new Insets(10));
      radioBox.setAlignment(Pos.TOP_CENTER);

      // Create a toggle group to ensure that only one radio button can be selected at a time
      ToggleGroup toggleGroupMonths  = new ToggleGroup();
      ToggleGroup toggleGroupYears = new ToggleGroup();
      ToggleGroup toggleGroupDays = new ToggleGroup();


      // Create a radio button for each month
      for (int i = 1; i <= 12; i++) {
        String monthNum = String.format("%02d", i);
        RadioButton radioButton = new RadioButton(monthNum);
        radioButton.setToggleGroup(toggleGroupMonths);
        monthBox.getChildren().add(radioButton);
      }

      // Create radio buttons for each year from the current year until 5 years in the future
      for (int i = LocalDate.now().getYear(); i <= LocalDate.now().plusYears(5).getYear(); i++) {
        RadioButton radioButton = new RadioButton(Integer.toString(i));
        radioButton.setToggleGroup(toggleGroupYears);
        yearBox.getChildren().add(radioButton);
      }

      // REMEMBER: Fix so that you get a nice error if you put the wrong day
      // to the wrong month. E.g 30th of Feburary
      for (int i = 1; i <= 31; i++) {
        String dayString = String.format("%02d", i);
        RadioButton radioButton = new RadioButton(dayString);
        radioButton.setToggleGroup(toggleGroupDays);
        dayBox.getChildren().add(radioButton);
      }

      // This scrollpane contains all of the buttons for adding recipes
      // to dinner lists. It ends up in "stacky".
      ScrollPane scrollPane = new ScrollPane(radioBox);
      scrollPane.setMaxHeight(200);
      scrollPane.setPadding(new Insets(20, 20, 40, 20));

      // Set the action to be taken when a radio button is selected
      toggleGroupMonths.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
        RadioButton selectedRadioButton = (RadioButton) newValue;
        this.selectedMonth = selectedRadioButton.getText();
        System.out.println("Selected month: " + selectedMonth);
      });

      toggleGroupYears.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
        RadioButton selectedRadioButton = (RadioButton) newValue;
        this.selectedYear = selectedRadioButton.getText();
        System.out.println("Selected year: " + selectedYear);
      });

      // Set the action to be taken when a radio button is selected
      toggleGroupDays.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
        RadioButton selectedRadioButton = (RadioButton) newValue;
        this.selectedDay = selectedRadioButton.getText();
        System.out.println("Selected day: " + selectedDay);
      });

      // create a new VBox to hold the message label
      VBox messageBox = new VBox();
      messageBox.setPrefSize(350, 50); // set preferred width and height


      // set max width and height to preferred size
      messageBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); 

      scrollPane.setMinWidth(400);

      VBox messageAndScroll = new VBox(messageBox, scrollPane);
      messageAndScroll.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); 
      //messageAndScroll.setMaxHeight(200);
      messageAndScroll.setPadding(new Insets(20, 20, 80, 20));


      // Create a button
      Button addingToDinner = new Button("Add Dinner List");
      addingToDinner.getStyleClass().add("button-search");


      // Set the action to be taken when the button is clicked
      addingToDinner.setOnAction(event -> {
        Label messageLabel = addToDinnerList();   
        messageBox.getChildren().addAll(messageLabel); 
        // create the fade transition
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(3), messageLabel);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished((fading) -> {
          // remove the label from the parent after the fade out is finished
          ((Pane) messageLabel.getParent()).getChildren().remove(messageLabel);
        });
        fadeOut.play();
      });

      radioBox.getChildren().add(addingToDinner);
      

      // END OF MAKING 'Add to dinner list' BUTTONS


            
      Button editRecipeButton = new Button("Edit");
      editRecipeButton.getStyleClass().add("button-search");
      Button delete = new Button("Delete");
      delete.getStyleClass().add("button-search");
      editRecipeButton.setOnAction(ev -> {
        AddRecipe recp = new AddRecipe(logicMenu.getUser(), logicMenu.getStage(), logicMenu.getScene(), logicMenu.getAdminStatus());
        recp.setValues(recipe.getName(), recipe.getDesc(), recipe.getShortDescription(), recipe.getRecId(), recipe);
        try {
          recp.initiateUi();
        } catch (HeadlessException | SQLException | IOException e1) {
          e1.printStackTrace();
        }
      });
      delete.setOnAction(ev -> {
        try {
          recipe.deleteSelf();
        } catch (SQLException e1) {
          e1.printStackTrace();
        }
        logicMenu.goToBrowse();
      });

      Button starButton = setButtonInfo(recipe);
      HBox hbox = new HBox(starButton, notify, amount);
      if (recipe.isCreator()) {
        hbox.getChildren().add(editRecipeButton);
        hbox.getChildren().add(delete);
      }


      VBox notificationWindow = new VBox(hbox, successFailure, whoTo, choiceBox, 
          whatMessage, message, finalSend);
      notificationWindow.setAlignment(Pos.CENTER_RIGHT);
      notificationWindow.setTranslateY(-110);
      hbox.setAlignment(Pos.TOP_RIGHT);


      VBox vbox = new VBox();
      vbox.setAlignment(Pos.CENTER_LEFT);

    
      ListView<String> ingredientsListView = new ListView<String>();
      ArrayList<String> ingredients = recipe.getIngridientInformation(multiplicative);
      ingredientsListView.getItems().addAll(ingredients);
      ingredientsListView.setStyle(
          "-fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 10px;");
      ingredientsListView.setMaxWidth(375);
      ingredientsListView.setMaxHeight(300);
      vbox.getChildren().add(ingredientsListView);


      // TO ADD A TAG STARTING
      DatabaseManager database = DatabaseManager.getInstance();
      Connection conn = database.getConnection();

      final int id = recipe.getRecId();
      VBox hej = new VBox();
      Button addTagButton = new Button("Add Tag");
      addTagButton.getStyleClass().add("button-search");
      ComboBox<String> tagComboBox = new ComboBox<>();
      tagComboBox.getStyleClass().add("button-search");
      tagComboBox.getItems().add("Create a new Tag");
      hej.getChildren().addAll(addTagButton, tagComboBox);
        
      // Populate the ChoiceBox with pre-existing tags from the Tags table
      try {
        PreparedStatement getTagsStmt = conn.prepareStatement("SELECT * FROM Tags");
        ResultSet tagsRes = getTagsStmt.executeQuery();
        while (tagsRes.next()) {
          String tagName = tagsRes.getString("TagName");
          tagComboBox.getItems().add(tagName);
        }
        tagsRes.close();
        getTagsStmt.close();
      } catch (SQLException ex) {
        Label error = new Label("An error has occurred: " + ex.getMessage());
        hej.getChildren().add(error);
      }

      TextField newTagField = new TextField();
      newTagField.setPromptText("Enter a new tag");
      newTagField.setMaxWidth(300);
      newTagField.setVisible(false);
      Button confirmButton = new Button("Confirm");
      confirmButton.setVisible(false);
      confirmButton.getStyleClass().add("button-search");
      Button cancelButton = new Button("Cancel");
      cancelButton.setVisible(false);
      cancelButton.getStyleClass().add("button-search");


      HBox buttonContainer = new HBox(confirmButton, cancelButton);
      buttonContainer.setSpacing(10);

      VBox tager = new VBox(newTagField, buttonContainer);
      tager.setAlignment(Pos.TOP_LEFT);
      tager.setTranslateY(-50);

        
      addTagButton.setOnAction(event -> {
        // Prompt the user to enter a new tag or select an existing one
        if (tagComboBox.getValue().equals("Create a new Tag")) {
          if (newTagField.isVisible()) {
            newTagField.setVisible(false);
            confirmButton.setVisible(false);
            cancelButton.setVisible(false);
          } else {
            newTagField.setVisible(true);
            confirmButton.setVisible(true);
            cancelButton.setVisible(true);
          }


          cancelButton.setOnAction(ev -> {
            newTagField.setVisible(false);
            confirmButton.setVisible(false);
            cancelButton.setVisible(false);
          });

          confirmButton.setOnAction(confirmEvent -> {
            String newTag = newTagField.getText().trim();
            if (newTag.isEmpty()) {
              return;
            }
            // Check if the tag already exists
            try {
              tagComboBox.getItems().contains(newTag);
              PreparedStatement checkTagStmt = conn.prepareStatement(
                      "SELECT COUNT(*) AS count FROM Tags WHERE TagName = ?");
              checkTagStmt.setString(1, newTag);
              ResultSet tagCountRes = checkTagStmt.executeQuery();
              if (tagCountRes.next() && tagCountRes.getInt("count") > 0) {
                // Tag already exists, show an error message
                Label error = new Label("Tag already exists.");
                hej.getChildren().add(error);
                return;
              }
              tagCountRes.close();
              checkTagStmt.close();
            } catch (SQLException ex) {
              Label error = new Label("An error has occurred: " + ex.getMessage());
              hej.getChildren().add(error);
              return;
            }
            newTagField.setVisible(false);
            confirmButton.setVisible(false);
            cancelButton.setVisible(false);
      
            // Add the new tag to the Tags table and the recipe
            try {
              PreparedStatement addTagStmt = conn.prepareStatement(
                      "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
              addTagStmt.setInt(1, id);
      
              PreparedStatement insertTagStmt = conn.prepareStatement(
                      "INSERT INTO Tags (TagName) VALUES (?)",
                      Statement.RETURN_GENERATED_KEYS);
              insertTagStmt.setString(1, newTag);
              insertTagStmt.executeUpdate();
              ResultSet generatedKeys = insertTagStmt.getGeneratedKeys();
              if (generatedKeys.next()) {
                int tagid = generatedKeys.getInt(1);
                addTagStmt.setInt(2, tagid);
              }
              generatedKeys.close();
              insertTagStmt.close();
      
              addTagStmt.executeUpdate();
              addTagStmt.close();
      
              tagComboBox.getItems().add(newTag);
              tagComboBox.setValue(newTag);
              RecipeUi ui = new RecipeUi(recipe);
              try {
                ui.start(stage, scene);
              } catch (HeadlessException | IOException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
              }

              newTagField.setVisible(false);
              confirmButton.setVisible(false);
              cancelButton.setVisible(false);
      
            } catch (SQLException ex) {
              Label error = new Label("An error has occurred: " + ex.getMessage());
              hej.getChildren().add(error);
            }
          });
        } else {
          String selectedTag = tagComboBox.getValue();
          newTagField.setVisible(false);
          confirmButton.setVisible(false);
          cancelButton.setVisible(false);
          
          // Check if the tag already exists for this recipe
          try {
            PreparedStatement checkTagStmt = conn.prepareStatement(
                "SELECT COUNT(*) AS count FROM RecipeTags rt "
                + "JOIN Tags t ON rt.TagID = t.TagID WHERE rt.RecID = ? AND t.TagName = ?");
            checkTagStmt.setInt(1, id);
            checkTagStmt.setString(2, selectedTag);
            ResultSet tagCountRes = checkTagStmt.executeQuery();

            if (tagCountRes.next() && tagCountRes.getInt("count") > 0) {
              // Tag already exists for this recipe, show an error message
              // Label error = new Label("Tag already exists for this recipe.");
              return;
            }
            tagCountRes.close();
            checkTagStmt.close();
          } catch (SQLException ex) {
            Label error = new Label("An error has occurred: " + ex.getMessage());
            hej.getChildren().add(error);
            return;
          }

          // Add the selected tag to the recipe
          try {
            PreparedStatement addTagStmt = conn.prepareStatement(
                    "INSERT INTO RecipeTags (RecID, TagID) VALUES (?, ?)");
            addTagStmt.setInt(1, id);

            // Get the ID of the selected tag
            PreparedStatement getTagIdStmt = conn.prepareStatement(
                    "SELECT TagID FROM Tags WHERE TagName = ?");
            getTagIdStmt.setString(1, selectedTag);
            ResultSet tagIdRes = getTagIdStmt.executeQuery();
            if (tagIdRes.next()) {
              int tagid = tagIdRes.getInt("TagID");
              addTagStmt.setInt(2, tagid);
            }
            tagIdRes.close();
            getTagIdStmt.close();

            addTagStmt.executeUpdate();
            addTagStmt.close();
            
            RecipeUi ui = new RecipeUi(recipe);
            try {
              ui.start(stage, scene);
            } catch (HeadlessException | IOException e1) {
              // TODO Auto-generated catch block
              e1.printStackTrace();
            }
  
          } catch (SQLException ex) {
            Label error = new Label("An error has occurred: " + ex.getMessage());
            hej.getChildren().add(error);
          }
        }
      });

      // TO ADD A TAG ENDING

      Label title = new Label("Comments");
      title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10px;");
      title.setAlignment(Pos.CENTER_RIGHT);

      
      TextArea commentTextArea = new TextArea();
      commentTextArea.setMaxWidth(300);
      commentTextArea.setMaxHeight(200);
      commentTextArea.setWrapText(true);
      ListView<String> commentListView = new ListView<>();
      commentListView.setPrefSize(300, 250);
      commentListView.setMinHeight(100);
      commentListView.setMaxHeight(250);

      Integer userId = logicMenu.getUser();
      Stage currentStage = logicMenu.getStage();
      Scene currentScene = logicMenu.getScene();
      Integer recId = recipe.getRecId(); 
      Boolean adminStatus = logicMenu.getAdminStatus();


      Comments comments = new Comments(userId, currentStage, currentScene, adminStatus);
      List<String> updatedComments = comments.getCommentsWithUserNames(recId);
      commentListView.getItems().addAll(updatedComments);

      Button removeButton = new Button("Remove comment");
      Button modifyButton = new Button("Modify comment");
      removeButton.setVisible(false);
      modifyButton.setVisible(false);
      PreparedStatement pstmt = 
            conn.prepareStatement("select name from Users where UserID = ?");
      pstmt.setInt(1, userId);
      ResultSet rs = pstmt.executeQuery();
      while (rs.next()) {
        String userName = rs.getString("name");
      

        commentListView.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
            // Extract the username and commenttext from the selected comment
            int commentStartIndex = newValue.indexOf(":") + 2;
            int ratingStartIndex = newValue.lastIndexOf(":") + 2;
            commentText = newValue.substring(commentStartIndex, ratingStartIndex - 2);
            String username = newValue.substring(0, newValue.indexOf(":"));
            System.out.println(commentText);
            if (username.equals(userName)) {
              modifyButton.setVisible(true);
              removeButton.setVisible(true);
            } else {
              modifyButton.setVisible(false);
              removeButton.setVisible(false);
            }
          });
      }

      modifyButton.setOnAction(event -> {
        String comment = commentTextArea.getText();
        try {
          comments.modifyComment(userId, recId, commentText, comment, selectedRatingText);
          commentTextArea.clear(); 
          RecipeUi ui = new RecipeUi(recipe);
          try {
            ui.start(recipe.getStage(), recipe.getScene());
          } catch (HeadlessException | SQLException | IOException j) {
            j.printStackTrace();
          }
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      });

      removeButton.setOnAction(event -> {
        try {
          comments.removeComment(userId, recId, commentText);
          RecipeUi ui = new RecipeUi(recipe);
          try {
            ui.start(recipe.getStage(), recipe.getScene());
          } catch (HeadlessException | SQLException | IOException j) {
            j.printStackTrace();
          }
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      });

      
      Button send = new Button("Send");
      send.getStyleClass().add("button-search");

      
      send.setOnAction(e -> {
        String comment = commentTextArea.getText();
        // Create an instance of the Comments class
        try {
          comments.saveComment(userId, recId, comment, selectedRatingText);
          commentTextArea.clear();
          RecipeUi ui = new RecipeUi(recipe);
          try {
            ui.start(recipe.getStage(), recipe.getScene());
          } catch (HeadlessException | SQLException | IOException j) {
            j.printStackTrace();
          }
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      });

      ToggleGroup ratingGroup = new ToggleGroup();
      RadioButton rating1 = new RadioButton("1");
      rating1.setToggleGroup(ratingGroup);
      RadioButton rating2 = new RadioButton("2");
      rating2.setToggleGroup(ratingGroup);
      RadioButton rating3 = new RadioButton("3");
      rating3.setToggleGroup(ratingGroup);
      RadioButton rating4 = new RadioButton("4");
      rating4.setToggleGroup(ratingGroup);
      RadioButton rating5 = new RadioButton("5");
      rating5.setToggleGroup(ratingGroup);
      Label ratinginstruction = new Label("Enter a rating!");
      HBox ratings = new HBox(ratinginstruction, rating1, rating2, rating3, rating4, rating5);

      ratingGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
        if (newValue != null) {
          RadioButton selectedRating = (RadioButton) newValue;
          this.selectedRatingText = selectedRating.getText();
          System.out.println(selectedRatingText);
        }
      });
    
      VBox commentBox =
          new VBox(title, commentTextArea, ratings, send, commentListView, modifyButton,
            removeButton);
      commentBox.setAlignment(Pos.BOTTOM_RIGHT);
      commentBox.setTranslateY(-170);

      title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-padding: 10;");
      title.setAlignment(Pos.CENTER);
      HBox commentSection = new HBox(commentBox);
      commentListView.setMaxWidth(300);
      commentSection.setAlignment(Pos.CENTER_RIGHT);
      

      ListView<String> descListView = new ListView<String>();
      descListView.getItems().addAll(recipe.getDescription());
      descListView.setMaxWidth(450);
      descListView.setMaxHeight(300);
      descListView.setTranslateY(0);
      descListView.setTranslateX(30);


      Label tags = recipe.GetTagsAsLabel();
      Label recipeLabel = new Label(recipe.getShortDescription());
      recipeLabel.setFont(Font.font("Arial", FontPosture.ITALIC, 15));
      recipeLabel.setTranslateY(100);
      VBox text = new VBox(titleLabel, tags, recipeLabel);
      VBox rightSide = new VBox(hej, tager, notificationWindow, commentSection);
      rightSide.setSpacing(60);
      text.setAlignment(Pos.CENTER);
      StackPane stacky = new StackPane();
      stacky.setPadding(new Insets(30, 10, 10, 10));
      stacky.getChildren().addAll(text, vbox, rightSide, messageAndScroll, descListView);
      StackPane.setAlignment(text, Pos.TOP_CENTER);
      StackPane.setAlignment(hbox, Pos.TOP_RIGHT);
      text.setTranslateY(-400);
      StackPane.setAlignment(commentSection, Pos.CENTER_RIGHT);
      StackPane.setAlignment(messageAndScroll, Pos.BOTTOM_LEFT);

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
    starButton.getStyleClass().add("button-search");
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

  /**
   * Adds the chosen recipe to the chosen date via a function in the Recipe (logic) class.
   */

  public Label addToDinnerList() {
    Recipe recipe = (Recipe) this.logicMenu;
    Label messageLabel = new Label(recipe.addingToDinner(selectedYear, selectedMonth, selectedDay, multiplicative));
    return messageLabel;
  }
}