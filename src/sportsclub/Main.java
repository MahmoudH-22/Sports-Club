package sportsclub;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sportsclub.service.Club;
import sportsclub.ui.MainView;

/**
 * Starts the Sports Club app.
 * <p>
 * TODO Member 5: load the club with DataStore (or SampleData if there is no file),
 * start AutoSaveTask, and save again in stop().
 */
public class Main extends Application {

    private Club club;

    @Override
    public void start(Stage stage) {
        club = new Club();
        MainView mainView = new MainView(club);

        stage.setScene(new Scene((Parent) mainView.getView(), 1000, 650));
        stage.setTitle("Sports Club Manager");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
