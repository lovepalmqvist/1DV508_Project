package cookbook;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Plays an intro potato animation.
 */
public class IntroAnimation {

  /**
   * Plays the potato animation.
   */
  public Scene potatoAnimation(Stage stage) throws FileNotFoundException, InterruptedException {
    

    /*
     * Loads image.
     */
    String userDir = System.getProperty("user.dir") + "/projectImages/potatis.png";
    Image image = new Image(new FileInputStream(userDir));


    // Sets the view
    ImageView imageView = new ImageView(image);
    imageView.setFitWidth(200);
    imageView.setFitHeight(200);
    imageView.setY(stage.getHeight() / 2 - imageView.getFitHeight() / 2 + 70); // center vertically
    imageView.setX(imageView.getFitWidth() - 550);
    



    // Creates transition.
    TranslateTransition tt = new TranslateTransition(Duration.seconds(3), imageView);
    tt.setFromX(imageView.getFitWidth() - 50);
    tt.setToX(stage.getWidth() + 6000);
    tt.setCycleCount(1);


    // Rotates the potato
    RotateTransition rotate = new RotateTransition(Duration.seconds(1), imageView);
    rotate.setByAngle(360);
    rotate.setCycleCount(RotateTransition.INDEFINITE);


    

    // Fixes text that fades in and out.
    Text text = new Text("Välkommen till Leif Mannerströms Kokbok");
    text.setFill(Color.BLACK);
    text.setFont(Font.font("Arial", FontWeight.BOLD, 48));
    text.setX((stage.getWidth() - text.getBoundsInLocal().getWidth()) / 2);
    text.setY(stage.getHeight() / 2 + imageView.getFitHeight() / 2); // below the image
    text.setOpacity(0);

    FadeTransition fade = new FadeTransition(Duration.seconds(2), text);
    fade.setFromValue(0);
    fade.setToValue(1);
    fade.setDelay(Duration.seconds(3)); // delay the start of the fade-in animation by 3 seconds

    FadeTransition defade = new FadeTransition(Duration.seconds(2), text);
    defade.setFromValue(1);
    defade.setToValue(0);
    defade.setDelay(Duration.seconds(5));


    // Groups and sets scene
    Group root = new Group(imageView, text); 
    Scene scene = new Scene(root);

    // Sets scene, fullscreen, and shows everything.
    stage.setScene(scene);
    stage.setFullScreen(true);
    stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

    stage.show();
    text.setX(stage.getWidth() / 2 - text.getBoundsInLocal().getWidth() / 2); // center horizontally
    rotate.play();
    fade.play();
    tt.play();
    defade.play();
    return scene;
  }
}

   
