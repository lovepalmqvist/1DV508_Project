package cookbook;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * .
 */

public class RecipeManager extends OuterBoarder {
  private List<Recipe> recipes;

  /**
   * Creates recipemanager.
   */
  public RecipeManager(int loginUser, Stage currenStage, Scene currentScene, boolean admin) {
    super(loginUser, currenStage, currentScene, admin);
    recipes = new ArrayList<>();
  }

  public void addRecipe(Integer recId, String desc, String name, String shortDesc,
      Integer user, Stage stage, boolean admin) throws SQLException {
    Recipe recipe = new Recipe(recId, desc, name, shortDesc, user, stage, admin, this.scene);
    recipes.add(recipe);
  }
}

