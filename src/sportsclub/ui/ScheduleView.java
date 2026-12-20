package sportsclub.ui;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import sportsclub.exception.ScheduleConflictException;
import sportsclub.model.activity.ScheduledSession;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TimeSlot;
import sportsclub.service.Club;

public class ScheduleView extends BorderPane {

    private static final DayOfWeek[] DAYS = {
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    };
    private static final int FIRST_HOUR = 7;
    private static final int LAST_HOUR = 22;   // last row is 22:00-23:00 (club closes at 23:00)
    private static final String[] PALETTE = {
        "#2f6fd6", "#2e9d6b", "#d9822b", "#7c5cc4", "#c94a4a", "#1c9aa6"
    };

    private final Club club;
    private final GridPane grid = new GridPane();
    private final Map<String, String> categoryColors = new HashMap<>();
    private final ObjectProperty<ScheduledSession> selected = new SimpleObjectProperty<>();

    private final ComboBox<SportActivity> activityBox = new ComboBox<>();
    private final ComboBox<DayOfWeek> dayBox = new ComboBox<>();
    private final TextField startField = new TextField();
    private final TextField endField = new TextField();
    private final TextField locationField = new TextField();
    private final Button addButton = new Button("Add");
    private final Button removeButton = new Button("Remove selected");
    private final Label message = new Label();

    public ScheduleView(Club club) {
        this.club = club;
        grid.setHgap(2);
        grid.setVgap(2);
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        setCenter(scroll);
        setBottom(buildForm());
        setPadding(new Insets(10));
        refresh();
    }

    // ---------- form ----------

    private VBox buildForm() {
        activityBox.setPromptText("Activity");
        activityBox.setConverter(new StringConverter<SportActivity>() {
            @Override public String toString(SportActivity a) { return a == null ? "" : a.getName(); }
            @Override public SportActivity fromString(String s) { return null; }
        });

        dayBox.setPromptText("Day");
        dayBox.setItems(FXCollections.observableArrayList(DAYS));
        dayBox.setConverter(new StringConverter<DayOfWeek>() {
            @Override public String toString(DayOfWeek d) {
                return d == null ? "" : d.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            }
            @Override public DayOfWeek fromString(String s) { return null; }
        });

        startField.setPromptText("Start HH:mm");
        endField.setPromptText("End HH:mm");
        locationField.setPromptText("Location");
        startField.setPrefColumnCount(7);
        endField.setPrefColumnCount(7);
        locationField.setPrefColumnCount(9);

        // Add stays disabled until every field is filled (binding)
        addButton.disableProperty().bind(Bindings.createBooleanBinding(
            () -> activityBox.getValue() == null
                || dayBox.getValue() == null
                || startField.getText().isBlank()
                || endField.getText().isBlank()
                || locationField.getText().isBlank(),
            activityBox.valueProperty(), dayBox.valueProperty(),
            startField.textProperty(), endField.textProperty(), locationField.textProperty()));

        removeButton.disableProperty().bind(selected.isNull());

        addButton.setOnAction(e -> onAdd());
        removeButton.setOnAction(e -> onRemove());

        HBox row = new HBox(8, activityBox, dayBox, startField, endField, locationField, addButton, removeButton);
        row.setAlignment(Pos.CENTER_LEFT);
        message.setWrapText(true);

        VBox box = new VBox(8, row, message);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }

    private void onAdd() {
        try {
            LocalTime start = LocalTime.parse(startField.getText().trim());
            LocalTime end = LocalTime.parse(endField.getText().trim());
            TimeSlot slot = new TimeSlot(dayBox.getValue(), start, end, locationField.getText());
            SportActivity activity = activityBox.getValue();
            club.addTimeSlot(activity, slot);
            showMessage("Added " + activity.getName() + ": " + slot, false);
            startField.clear();
            endField.clear();
            locationField.clear();
            refresh();
        } catch (DateTimeParseException ex) {
            showMessage("Invalid time. Use the 24-hour format HH:mm, for example 18:30", true);
        } catch (ScheduleConflictException ex) {
            showMessage(ex.getMessage(), true);          // room or coach conflict
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showMessage(ex.getMessage(), true);          // TimeSlot validation or other rule
        }
    }

    private void onRemove() {
        ScheduledSession s = selected.get();
        if (s == null) {
            return;
        }
        club.removeTimeSlot(s.getActivity(), s.getSlot());
        showMessage("Removed " + s.getActivity().getName() + ": " + s.getSlot(), false);
        selected.set(null);
        refresh();
    }

    private void showMessage(String text, boolean error) {
        message.setText(text);
        message.setStyle("-fx-text-fill: " + (error ? "#c0392b" : "#1e8449") + ";");
    }

    // ---------- timetable ----------

    public void refresh() {
        SportActivity previous = activityBox.getValue();
        activityBox.setItems(FXCollections.observableArrayList(club.getActivities()));
        activityBox.setValue(previous);

        grid.getChildren().clear();

        for (int c = 0; c < DAYS.length; c++) {
            Label h = new Label(DAYS[c].getDisplayName(TextStyle.FULL, Locale.ENGLISH));
            h.setMaxWidth(Double.MAX_VALUE);
            h.setAlignment(Pos.CENTER);
            h.setStyle("-fx-font-weight: bold;");
            GridPane.setHgrow(h, Priority.ALWAYS);
            grid.add(h, c + 1, 0);
        }

        int rows = LAST_HOUR - FIRST_HOUR + 1;
        HBox[][] cells = new HBox[DAYS.length][rows];
        for (int r = 0; r < rows; r++) {
            grid.add(new Label(String.format("%02d:00", FIRST_HOUR + r)), 0, r + 1);
            for (int c = 0; c < DAYS.length; c++) {
                HBox cell = new HBox(2);
                cell.setMinHeight(34);
                cell.setPrefWidth(130);
                cell.setStyle("-fx-border-color: #cccccc; -fx-border-width: 0.5;");
                GridPane.setHgrow(cell, Priority.ALWAYS);
                cells[c][r] = cell;
                grid.add(cell, c + 1, r + 1);
            }
        }

        Map<DayOfWeek, List<ScheduledSession>> week = club.getWeeklySchedule();
        for (int c = 0; c < DAYS.length; c++) {
            for (ScheduledSession session : week.get(DAYS[c])) {
                TimeSlot s = session.getSlot();
                int firstRow = s.getStart().getHour() - FIRST_HOUR;
                int endHour = s.getEnd().getMinute() > 0 ? s.getEnd().getHour() : s.getEnd().getHour() - 1;
                int lastRow = Math.min(endHour - FIRST_HOUR, rows - 1);
                for (int r = firstRow; r <= lastRow; r++) {
                    cells[c][r].getChildren().add(createLabel(session, r == firstRow));
                }
            }
        }
    }

    private Label createLabel(ScheduledSession session, boolean firstHour) {
        SportActivity a = session.getActivity();
        TimeSlot s = session.getSlot();

        Label label = new Label(firstHour ? a.getName() + " " + s.getStart() : "");
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(label, Priority.ALWAYS);

        String style = "-fx-background-color: " + colorFor(a)
                + "; -fx-text-fill: white; -fx-padding: 3 6; -fx-font-size: 11px;";
        if (isSelected(session)) {
            style += " -fx-border-color: black; -fx-border-width: 2;";
        }
        label.setStyle(style);

        // Mouse event 1: hovering shows the details
        Tooltip.install(label, new Tooltip(a.getName() + "\n" + s.getTimeText()
                + "\nCoach: " + a.getCoach().getName()
                + "\nLocation: " + s.getLocation()
                + "\nPlaces left: " + a.getAvailablePlaces()));

        // Mouse event 2: clicking selects this session and its activity
        label.setOnMouseClicked(e -> {
            selected.set(session);
            activityBox.setValue(a);
            refresh();
        });
        return label;
    }

    private boolean isSelected(ScheduledSession session) {
        ScheduledSession sel = selected.get();
        return sel != null
                && sel.getActivity().equals(session.getActivity())
                && sel.getSlot().equals(session.getSlot());
    }

    // One colour per category
    private String colorFor(SportActivity a) {
        String category = String.valueOf(a.getCategory());
        String color = categoryColors.get(category);
        if (color == null) {
            color = PALETTE[categoryColors.size() % PALETTE.length];
            categoryColors.put(category, color);
        }
        return color;
    }

    public Node getView() {
        return this;
    }
}
