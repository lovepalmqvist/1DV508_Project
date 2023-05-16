package cookbook;

import java.awt.HeadlessException;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;


/**
 * Class that all other uis are meant to inherit to be able to exit the Application, get help
 * and such. Overall functionality is to get framework for all menus.
 */
public abstract class OuterBoardUi implements MenuUiInterface {
  private double xoffset = 0;
  private double yoffset = 0;
  protected OuterBoarder logicMenu;

  OuterBoardUi(OuterBoarder outer) {
    this.logicMenu = outer;
  }

  /**
   * Function that makes it happen when it starts.
   */
  public void start(Stage primaryStage, Scene importantScene) 
      throws HeadlessException, SQLException, IOException {
    // create the buttons and BorderPane
    String userDir = System.getProperty("user.dir") + "/projectImages/potatisExit.png";
    String userDir2 = System.getProperty("user.dir") + "/projectImages/potatisQuestion.png";

    Image image = new Image(new FileInputStream(userDir));
    Image image2 = new Image(new FileInputStream(userDir2));

    ImageView closeButton1 = new ImageView(image);
    closeButton1.setFitWidth(50);
    closeButton1.setFitHeight(50);
    closeButton1.setOnMouseClicked(event -> primaryStage.close());

    ImageView questionButton = new ImageView(image2);
    questionButton.setFitWidth(50);
    questionButton.setFitHeight(50);
    questionButton.setOnMouseClicked(event -> {
      try {
        logicMenu.goToHelp();
      } catch (HeadlessException | SQLException | IOException e) {
        e.printStackTrace();
      }
    });

    HBox buttonBox = new HBox(questionButton, closeButton1);
    buttonBox.setSpacing(10);

    BorderPane root = new BorderPane();
    root.setRight(buttonBox);
    root.setOnMousePressed(event -> {
      xoffset = event.getSceneX();
      yoffset = event.getSceneY();
    });
    root.setOnMouseDragged(event -> {
      primaryStage.setX(event.getScreenX() - xoffset);
      primaryStage.setY(event.getScreenY() - yoffset);
    });

    // create the Scene with the BorderPane


    String userDir3 = System.getProperty("user.dir") + "/projectImages/potatisHome.png";
    Image image3 = new Image(new FileInputStream(userDir3));
    ImageView homeButton = new ImageView(image3);
    homeButton.setFitWidth(50);
    homeButton.setFitHeight(50);
    homeButton.setOnMouseClicked(event -> {
      Login loginMenu = new Login(primaryStage, importantScene);
      try {
        loginMenu.logInSequence();
      } catch (HeadlessException | SQLException | IOException e) {
        e.printStackTrace();
      }
    });
    ((Pane) root.getRight()).getChildren().add(homeButton);


    
    
    // Creating the main menu options
    Button option1 = new Button("Favoriter");
    option1.setOnAction(e -> {
      try {
        logicMenu.goToFavorite();
      } catch (HeadlessException e1) {
        e1.printStackTrace();
      } catch (SQLException e1) {
        e1.printStackTrace();
      } catch (IOException e1) {
        e1.printStackTrace();
      }
      try {
        logicMenu.goToFavorite();
      } catch (HeadlessException | SQLException | IOException e1) {
        e1.printStackTrace();
      }
    });
      


    Button option3 = new Button("Lägg till recept");
    option3.setOnAction(e -> {
      try {
        logicMenu.goToAddRecipe();
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });

    Button option4 = new Button("Mat listor ");

    option4.setOnAction(e -> {
      try {
        logicMenu.goToDinnerlist();
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });

    Integer notificationNumber = logicMenu.getNotificationNumber();


    Button option6 = new Button("Buffar");

    if (notificationNumber != 0) {
      option6.setText("Buffar \n (" + Integer.toString(notificationNumber) + ")");
    }
    option6.setOnAction(e -> {
      try {
        System.out.println("Whats happening my guys hahaha.");
        logicMenu.goToNotification();
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });

    Button option7 = new Button("Sök");
    option7.setOnAction(e -> {
      try {
        logicMenu.goToSearchMenu();
      } catch (Exception e1) {
        e1.printStackTrace();
      }
    });

    Button option5 = new Button("Shopping lista");
  
    option5.setOnAction(e -> {
      System.out.println("Hej");
      try {
        logicMenu.goToShopping();
      } catch (SQLException | HeadlessException | IOException e1) {
        e1.printStackTrace();
      }
    });
      
    VBox menuOptions = new VBox(10, option1, option3, option4, option5, option6, option7);



    if (logicMenu.getAdminStatus()) {
      Button option2 = new Button("Hantera användare");
      option2.setMinHeight(100);
      option2.setMinWidth(140);
      menuOptions.getChildren().add(option2);
      option2.setOnAction(e -> {
        try {
          logicMenu.gotToUserManagement();
        } catch (Exception e1) {
          e1.printStackTrace();
        }
      });
      
    }
    


    
    
    Screen screen = Screen.getPrimary();
    double screenWidth = screen.getBounds().getWidth();
    System.out.println(screenWidth);
    
    menuOptions.setPadding(new Insets(10));
    menuOptions.setAlignment(Pos.CENTER_LEFT);
    menuOptions.setFillWidth(true); // Set the VBox to expand to fill the available space
    option1.setMinHeight(100);
    option3.setMinHeight(100);
    option4.setMinHeight(100);
    option5.setMinHeight(100);
    option6.setMinHeight(100);
    option7.setMinHeight(100);



    option1.setMinWidth(140);
    option3.setMinWidth(140);
    option4.setMinWidth(140);
    option5.setMinWidth(140);
    option6.setMinWidth(140);
    option7.setMinWidth(140);

    root.setLeft(menuOptions);

    importantScene.setRoot(root);

    // pass the Scene and BorderPane to the LoginUi
    displayState(primaryStage, importantScene, root);

  }
}
