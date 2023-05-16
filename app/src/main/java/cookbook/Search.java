package cookbook;

import java.awt.HeadlessException;
import java.io.IOException;
import java.sql.SQLException;
import javafx.scene.Scene;
import javafx.stage.Stage;


/**
 * Main menu class.
 */
public class Search extends OuterBoarder {

  Search(int loginUser, Stage currenStage, Scene sce, boolean admin) {
    super(loginUser, currenStage, sce, admin);
  }

  /**
   * Shows the menu.
   */
  public void showSearch() throws HeadlessException, SQLException, IOException {
    SearchUi displayUi = new SearchUi(this);
    displayUi.start(this.stage, this.scene);
  }
  
}
