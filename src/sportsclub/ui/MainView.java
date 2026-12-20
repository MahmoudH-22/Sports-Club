package sportsclub.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import sportsclub.service.Club;

/**
 * The main window (the "shell"): a {@code BorderPane} with the title at the top,
 * navigation buttons on the left, the current screen in the center and a status
 * bar at the bottom (DESIGN.md section 6.1).
 * <p>
 * DAY-1 STUB: only the center area works so far. Top, left and bottom are TODO.
 */
public class MainView {

    private final Club club;
    private final BorderPane root = new BorderPane();

    /**
     * Creates the main window for the given club.
     *
     * @param club the club whose data all screens show
     */
    public MainView(Club club) {
        this.club = club;
        // TODO Member 5: logo + title (top), navigation VBox (left), status bar (bottom)
        root.setCenter(new Label("Sports Club Manager: screens coming soon"));
    }

    /**
     * Replaces the screen shown in the center. {@code NavigationHandler} calls this.
     *
     * @param screen the screen's {@code getView()} result
     */
    public void showScreen(Node screen) {
        root.setCenter(screen);
    }

    /** @return the club this window shows */
    public Club getClub() {
        return club;
    }

    /** @return the whole window layout, to put in the {@code Scene} */
    public Node getView() {
        return root;
    }
}
