package sportsclub.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sportsclub.exception.ActivityFullException;
import sportsclub.exception.ActivityLimitReachedException;
import sportsclub.exception.AlreadyEnrolledException;
import sportsclub.exception.EnrollmentException;
import sportsclub.model.activity.FitnessClass;
import sportsclub.model.activity.IndividualSport;
import sportsclub.model.activity.Intensity;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TeamSport;
import sportsclub.model.person.Coach;
import sportsclub.model.person.Member;
import sportsclub.service.Club;
import sportsclub.util.ActivityComparators;


public class ActivitiesView extends BorderPane {

    private static final String TEAM = "Team sport";
    private static final String INDIVIDUAL = "Individual sport";
    private static final String FITNESS = "Fitness class";

    private final Club club;

    private final TableView<SportActivity> table = new TableView<>();
    private final ComboBox<String> sortBox = new ComboBox<>();
    private final Map<String, java.util.Comparator<SportActivity>> sortOptions = new LinkedHashMap<>();

    private final ComboBox<String> typeBox = new ComboBox<>(
            FXCollections.observableArrayList(TEAM, INDIVIDUAL, FITNESS));
    private final TextField nameField = new TextField();
    private final TextField capacityField = new TextField();
    private final TextField baseFeeField = new TextField();
    private final ComboBox<Coach> coachBox = new ComboBox<>();
    private final TextField teamSizeField = new TextField();
    private final TextField rentalFeeField = new TextField();
    private final TextField equipmentFeeField = new TextField();
    private final ComboBox<Intensity> intensityBox = new ComboBox<>(
            FXCollections.observableArrayList(Intensity.values()));

    private final ComboBox<Member> memberBox = new ComboBox<>();
    private final ListView<Member> enrolledList = new ListView<>();
    private final Label enrolledTitle = new Label("Select an activity to see who is enrolled");

    public ActivitiesView(Club club) {
        this.club = club;
        sortOptions.put("Price", null);
        sortOptions.put("Name", ActivityComparators.BY_NAME);
        sortOptions.put("Available places", ActivityComparators.BY_AVAILABLE_PLACES);
        sortOptions.put("Category", ActivityComparators.BY_CATEGORY);
        sortOptions.put("Coach", ActivityComparators.BY_COACH_NAME);

        buildTable();
        setPadding(new Insets(10));
        setTop(buildSortBar());
        setCenter(table);
        setRight(buildSidePanel());
        BorderPane.setMargin(table, new Insets(8, 10, 0, 0));
        refreshTable();
    }

    public Node getView() {
        return this;
    }


    private void buildTable() {
        TableColumn<SportActivity, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));

        TableColumn<SportActivity, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<SportActivity, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        TableColumn<SportActivity, String> coachCol = new TableColumn<>("Coach");
        coachCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCoach().getName()));

        TableColumn<SportActivity, String> placesCol = new TableColumn<>("Places");
        placesCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEnrolled().size() + " / " + c.getValue().getCapacity()));

        TableColumn<SportActivity, String> costCol = new TableColumn<>("Monthly cost");
        costCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().calculateMonthlyCost())));

        TableColumn<SportActivity, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(c -> new SimpleStringProperty(details(c.getValue())));

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(categoryCol);
        table.getColumns().add(coachCol);
        table.getColumns().add(placesCol);
        table.getColumns().add(costCol);
        table.getColumns().add(detailsCol);
        for (TableColumn<SportActivity, ?> col : table.getColumns()) {
            col.setSortable(false);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No activities yet. Add one with the form on the right."));

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> showEnrolled(newSel));

        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                deleteSelected();
            }
        });
    }

    private static String details(SportActivity a) {
        if (a instanceof TeamSport) {
            TeamSport t = (TeamSport) a;
            return "team of " + t.getTeamSize() + ", rental " + t.getFieldRentalFee();
        } else if (a instanceof IndividualSport) {
            return "equipment " + ((IndividualSport) a).getEquipmentFee();
        } else if (a instanceof FitnessClass) {
            return ((FitnessClass) a).getIntensity() + " intensity";
        }
        return "";
    }

    private HBox buildSortBar() {
        sortBox.setItems(FXCollections.observableArrayList(sortOptions.keySet()));
        sortBox.setValue("Price");

        Button sortButton = new Button("Sort");
        sortButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                refreshTable();
            }
        });

        Label title = new Label("Activities");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(8, title, spacer, new Label("Sort by"), sortBox, sortButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void refreshTable() {
        SportActivity selected = table.getSelectionModel().getSelectedItem();
        SportActivity[] sorted = club.getActivitiesSorted(sortOptions.get(sortBox.getValue()));
        table.setItems(FXCollections.observableArrayList(sorted));
        table.refresh();
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected);
        }
        showEnrolled(table.getSelectionModel().getSelectedItem());
    }


    private VBox buildSidePanel() {
        VBox panel = new VBox(14, buildAddForm(), buildEnrollPanel());
        panel.setPrefWidth(330);
        panel.setPadding(new Insets(8, 0, 0, 0));
        return panel;
    }

    private GridPane buildAddForm() {
        typeBox.setValue(TEAM);
        intensityBox.setValue(Intensity.MEDIUM);
        nameField.setPromptText("e.g. Football");
        capacityField.setPromptText("e.g. 20");
        baseFeeField.setPromptText("EGP / month");
        teamSizeField.setPromptText("e.g. 11");
        rentalFeeField.setPromptText("EGP / month");
        equipmentFeeField.setPromptText("EGP / month");

        coachBox.setItems(FXCollections.observableArrayList(club.getCoaches()));
        coachBox.setPromptText(club.getCoaches().isEmpty() ? "Add a coach first" : "Choose a coach");
        coachBox.setConverter(new StringConverter<Coach>() {
            @Override public String toString(Coach c) { return c == null ? "" : c.getName() + " (" + c.getRole() + ")"; }
            @Override public Coach fromString(String s) { return null; }
        });

        Label teamSizeLabel = new Label("Team size");
        Label rentalLabel = new Label("Field rental fee");
        Label equipmentLabel = new Label("Equipment fee");
        Label intensityLabel = new Label("Intensity");

        BooleanBinding isTeam = typeBox.valueProperty().isEqualTo(TEAM);
        BooleanBinding isIndividual = typeBox.valueProperty().isEqualTo(INDIVIDUAL);
        BooleanBinding isFitness = typeBox.valueProperty().isEqualTo(FITNESS);
        showWhen(isTeam, teamSizeLabel, teamSizeField, rentalLabel, rentalFeeField);
        showWhen(isIndividual, equipmentLabel, equipmentFeeField);
        showWhen(isFitness, intensityLabel, intensityBox);

        Button addButton = new Button("Add activity");
        addButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> nameField.getText().trim().isEmpty()
                        || capacityField.getText().trim().isEmpty()
                        || baseFeeField.getText().trim().isEmpty()
                        || coachBox.getValue() == null,
                nameField.textProperty(), capacityField.textProperty(),
                baseFeeField.textProperty(), coachBox.valueProperty()));
        addButton.setOnAction(e -> addActivity());

        Button deleteButton = new Button("Delete selected");
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.setOnAction(e -> deleteSelected());

        Label formTitle = new Label("Add an activity");
        formTitle.setStyle("-fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);
        int row = 0;
        grid.add(formTitle, 0, row++, 2, 1);
        grid.addRow(row++, new Label("Type"), typeBox);
        grid.addRow(row++, new Label("Name"), nameField);
        grid.addRow(row++, new Label("Capacity"), capacityField);
        grid.addRow(row++, new Label("Base fee"), baseFeeField);
        grid.addRow(row++, new Label("Coach"), coachBox);
        grid.addRow(row++, teamSizeLabel, teamSizeField);
        grid.addRow(row++, rentalLabel, rentalFeeField);
        grid.addRow(row++, equipmentLabel, equipmentFeeField);
        grid.addRow(row++, intensityLabel, intensityBox);
        grid.add(new HBox(8, addButton, deleteButton), 1, row);
        return grid;
    }

    private static void showWhen(BooleanBinding condition, Node... nodes) {
        for (Node n : nodes) {
            n.visibleProperty().bind(condition);
            n.managedProperty().bind(condition);  
        }
    }

    private VBox buildEnrollPanel() {
        memberBox.setItems(FXCollections.observableArrayList(club.getMembers()));
        memberBox.setPromptText(club.getMembers().isEmpty() ? "Add a member first" : "Choose a member");
        memberBox.setMaxWidth(Double.MAX_VALUE);
        memberBox.setConverter(new StringConverter<Member>() {
            @Override public String toString(Member m) { return m == null ? "" : m.getName() + " (" + m.getRole() + ")"; }
            @Override public Member fromString(String s) { return null; }
        });

        Button enrollButton = new Button("Enroll");
        enrollButton.disableProperty().bind(memberBox.valueProperty().isNull()
                .or(table.getSelectionModel().selectedItemProperty().isNull()));
        enrollButton.setOnAction(e -> enrollSelected());

        Button unenrollButton = new Button("Remove from activity");
        unenrollButton.disableProperty().bind(enrolledList.getSelectionModel().selectedItemProperty().isNull());
        unenrollButton.setOnAction(e -> unenrollSelected());

        enrolledList.setPrefHeight(150);
        enrolledList.setPlaceholder(new Label("Nobody enrolled"));

        Label title = new Label("Enroll a member in the selected activity");
        title.setStyle("-fx-font-weight: bold;");
        HBox.setHgrow(memberBox, Priority.ALWAYS);
        return new VBox(6, title, new HBox(8, memberBox, enrollButton), enrolledTitle, enrolledList, unenrollButton);
    }

    // ---------------------------------------------------------------- actions

    private void addActivity() {
        try {
            String name = nameField.getText();
            int capacity = Integer.parseInt(capacityField.getText().trim());
            double baseFee = Double.parseDouble(baseFeeField.getText().trim());
            Coach coach = coachBox.getValue();

            SportActivity activity;
            switch (typeBox.getValue()) {
                case TEAM:
                    activity = new TeamSport(name, capacity, baseFee, coach,
                            Integer.parseInt(teamSizeField.getText().trim()),
                            parseOptional(rentalFeeField));
                    break;
                case INDIVIDUAL:
                    activity = new IndividualSport(name, capacity, baseFee, coach, parseOptional(equipmentFeeField));
                    break;
                default:
                    activity = new FitnessClass(name, capacity, baseFee, coach, intensityBox.getValue());
                    break;
            }
            club.addActivity(activity);
            clearForm();
            refreshTable();
            table.getSelectionModel().select(activity);
        } catch (NumberFormatException ex) {
            AlertHelper.error("Invalid number",
                    "Capacity and team size must be whole numbers, and fees must be numbers.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            AlertHelper.error("Invalid activity", ex.getMessage());
        }
    }

    private static double parseOptional(TextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? 0 : Double.parseDouble(text);
    }

    private void deleteSelected() {
        SportActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        club.removeActivity(selected);
        refreshTable();
    }

    private void enrollSelected() {
        SportActivity activity = table.getSelectionModel().getSelectedItem();
        Member member = memberBox.getValue();
        try {
            club.enroll(member, activity);
            AlertHelper.info("Enrolled " + member.getName() + " in " + activity.getName()
                    + String.format(". Their fee: %.2f EGP/month", activity.getFeeFor(member)));
        } catch (ActivityFullException ex) {
            AlertHelper.error("Activity full", ex.getMessage());
        } catch (AlreadyEnrolledException ex) {
            AlertHelper.error("Already enrolled", ex.getMessage());
        } catch (ActivityLimitReachedException ex) {
            AlertHelper.error("Activity limit reached", ex.getMessage());
        } catch (EnrollmentException ex) {             
            AlertHelper.error("Cannot enroll", ex.getMessage());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            AlertHelper.error("Cannot enroll", ex.getMessage());
        } finally {
            refreshTable();                           
        }
    }

    private void unenrollSelected() {
        SportActivity activity = table.getSelectionModel().getSelectedItem();
        Member member = enrolledList.getSelectionModel().getSelectedItem();
        if (activity == null || member == null) {
            return;
        }
        club.unenroll(member, activity);
        refreshTable();
    }

    private void showEnrolled(SportActivity activity) {
        if (activity == null) {
            enrolledTitle.setText("Select an activity to see who is enrolled");
            enrolledList.getItems().clear();
            return;
        }
        enrolledTitle.setText("Enrolled in " + activity.getName() + " ("
                + activity.getAvailablePlaces() + " places left)");
        enrolledList.setItems(FXCollections.observableArrayList(activity.getEnrolled()));
    }

    private void clearForm() {
        nameField.clear();
        capacityField.clear();
        baseFeeField.clear();
        teamSizeField.clear();
        rentalFeeField.clear();
        equipmentFeeField.clear();
        intensityBox.setValue(Intensity.MEDIUM);
    }
}
