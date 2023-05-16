package cookbook;

import java.awt.HeadlessException;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.SQLException;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;


/**
 * Specific class for handling the outer boarders ui while logged out.
 */
public abstract class LoggedOutBoarderUi implements MenuUiInterface {

  /**
   * Creates the boarder and sens it to the class that then creates the rest of the ui.
   */
  public void start(Stage primaryStage, Scene scene) 
      throws HeadlessException, SQLException, IOException {
    String userDir = System.getProperty("user.dir") + "/projectImages/potatisExit.png";
    Image image = new Image(new FileInputStream(userDir));
    ImageView closeButton1 = new ImageView(image);
    closeButton1.setFitWidth(50);
    closeButton1.setFitHeight(50);
    closeButton1.setOnMouseClicked(event -> primaryStage.close());

    BorderPane root = new BorderPane();
    HBox buttonBox = new HBox(closeButton1);

    root.setRight(buttonBox);
    scene.setRoot(root);
    displayState(primaryStage, scene, root);
  }
}
