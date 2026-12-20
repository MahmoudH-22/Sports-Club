package sportsclub.ui;

import java.io.InputStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sportsclub.service.Club;

public class MainView {

    public static final String DASHBOARD = "Dashboard";
    public static final String MEMBERS = "Members";
    public static final String COACHES = "Coaches";
    public static final String ACTIVITIES = "Activities";
    public static final String SCHEDULE = "Schedule";
    public static final String PAYMENTS = "Payments";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Club club;
    private final BorderPane root = new BorderPane();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Label statusLabel = new Label();
    private final Label saveLabel = new Label("Not saved yet");
    private String currentScreen;
    private String lastSaveText = "not saved yet";

    public MainView(Club club) {
        if (club == null) {
            throw new IllegalArgumentException("Club cannot be null");
        }
        this.club = club;
        root.getStyleClass().add("app-root");
        root.setTop(buildTop());
        root.setLeft(buildNavigation());
        root.setBottom(buildStatusBar());
        showScreen(DASHBOARD);
    }

    private HBox buildTop() {
        Label title = new Label("Sports Club Manager");
        title.getStyleClass().add("app-title");
        HBox top = new HBox(12);
        Node logo = buildLogo();
        if (logo != null) {
            top.getChildren().add(logo);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        saveLabel.getStyleClass().add("save-label");
        top.getChildren().addAll(title, spacer, saveLabel);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10, 16, 10, 16));
        top.getStyleClass().add("top-bar");
        return top;
    }

    private Node buildLogo() {
        InputStream stream = MainView.class.getResourceAsStream("logo.png");
        if (stream == null) {
            return null;
        }
        ImageView logo = new ImageView(new Image(stream));
        logo.setFitHeight(40);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        return logo;
    }

    private VBox buildNavigation() {
        NavigationHandler handler = new NavigationHandler(this);
        VBox nav = new VBox(2);
        nav.setPadding(new Insets(10, 0, 10, 0));
        nav.setPrefWidth(170);
        nav.getStyleClass().add("nav-bar");

        for (String name : new String[] {DASHBOARD, MEMBERS, COACHES, ACTIVITIES, SCHEDULE, PAYMENTS}) {
            Button button = new Button(name);
            button.setUserData(name);
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().setAll("nav-button");
            button.setOnAction(handler);
            button.setOnMouseEntered(e -> {
                if (!name.equals(currentScreen)) {
                    button.getStyleClass().add("nav-hover");
                }
            });
            button.setOnMouseExited(e -> button.getStyleClass().remove("nav-hover"));
            navButtons.put(name, button);
            nav.getChildren().add(button);
        }
        return nav;
    }

    private HBox buildStatusBar() {
        HBox bar = new HBox(statusLabel);
        bar.setPadding(new Insets(6, 12, 6, 12));
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    public void showScreen(String name) {
        Node screen;
        switch (name) {
            case DASHBOARD:
                screen = new DashboardView(club).getView();
                break;
            case MEMBERS:
                screen = new MembersView(club).getView();
                break;
            case COACHES:
                screen = new CoachesView(club).getView();
                break;
            case ACTIVITIES:
                screen = new ActivitiesView(club).getView();
                break;
            case SCHEDULE:
                screen = new ScheduleView(club).getView();
                break;
            case PAYMENTS:
                screen = new PaymentsView(club).getView();
                break;
            default:
                throw new IllegalArgumentException("Unknown screen: " + name);
        }
        currentScreen = name;
        for (Map.Entry<String, Button> e : navButtons.entrySet()) {
            Button button = e.getValue();
            button.getStyleClass().removeAll("nav-active", "nav-hover");
            if (e.getKey().equals(name)) {
                button.getStyleClass().add("nav-active");
            }
        }
        showScreen(screen);
        updateStatus();
    }

    public void showScreen(Node screen) {
        root.setCenter(screen);
    }

    public String getCurrentScreen() {
        return currentScreen;
    }

    public void updateStatus() {
        statusLabel.setText(club.getMembers().size() + " members · "
                + club.getCoaches().size() + " coaches · "
                + club.getActivities().size() + " activities · "
                + "Last save " + lastSaveText);
    }

    public void setLastSave(LocalTime time, boolean automatic) {
        lastSaveText = time.format(TIME);
        saveLabel.setText((automatic ? "Auto-saved " : "Saved ") + lastSaveText);
        saveLabel.getStyleClass().remove("save-error");
        updateStatus();
    }

    public void setSaveError(String message) {
        saveLabel.setText("Save failed");
        if (!saveLabel.getStyleClass().contains("save-error")) {
            saveLabel.getStyleClass().add("save-error");
        }
        statusLabel.setText(message);
    }

    public Club getClub() {
        return club;
    }

    public Node getView() {
        return root;
    }
}
