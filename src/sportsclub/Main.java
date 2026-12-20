package sportsclub;

import java.net.URL;
import java.time.LocalTime;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import sportsclub.exception.DataStoreException;
import sportsclub.service.AutoSaveTask;
import sportsclub.service.Club;
import sportsclub.service.DataStore;
import sportsclub.service.SampleData;
import sportsclub.ui.AlertHelper;
import sportsclub.ui.MainView;

public class Main extends Application {

    private final DataStore store = new DataStore();
    private Club club;
    private MainView mainView;
    private Thread autoSaveThread;

    @Override
    public void start(Stage stage) {
        club = loadClub();
        mainView = new MainView(club);

        Scene scene = new Scene((Parent) mainView.getView(), 1100, 700);
        URL css = Main.class.getResource("ui/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN), this::saveNow);

        stage.setScene(scene);
        stage.setTitle("Sports Club Manager");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        startAutoSave();
    }

    private Club loadClub() {
        if (!store.exists()) {
            return SampleData.create();
        }
        try {
            return store.load();
        } catch (DataStoreException e) {
            AlertHelper.error("Could not load saved data",
                    e.getMessage() + "\n\nThe app will start with sample data instead.");
            return SampleData.create();
        }
    }

    private void startAutoSave() {
        AutoSaveTask task = new AutoSaveTask(club, store, AutoSaveTask.DEFAULT_INTERVAL_MS,
                time -> Platform.runLater(() -> mainView.setLastSave(time, true)),
                error -> Platform.runLater(() -> mainView.setSaveError(error.getMessage())));
        autoSaveThread = new Thread(task, "auto-save");
        autoSaveThread.setDaemon(true);
        autoSaveThread.start();
    }

    private void saveNow() {
        try {
            store.save(club);
            mainView.setLastSave(LocalTime.now(), false);
        } catch (DataStoreException e) {
            mainView.setSaveError(e.getMessage());
            AlertHelper.error("Save failed", e.getMessage());
        }
    }

    @Override
    public void stop() {
        if (autoSaveThread != null) {
            autoSaveThread.interrupt();
            try {
                autoSaveThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (club != null) {
            try {
                store.save(club);
            } catch (DataStoreException e) {
                System.err.println("Final save failed: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
