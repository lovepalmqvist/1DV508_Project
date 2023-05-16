package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * The interface that rules how all the Menus have to look.
 */
public interface MenuUiInterface {
  public void displayState(Stage stage, Scene scene, BorderPane outerPane) 
      throws HeadlessException, SQLException, IOException;
}
  