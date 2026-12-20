package sportsclub.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.service.Club;
import sportsclub.model.person.Coach;
import sportsclub.model.person.HeadCoach;

import java.time.LocalDate;

public class CoachesView extends BorderPane {
    private final Club club;
    private final ObservableList<Coach> coaches = FXCollections.observableArrayList();
    private final TableView<Coach> table = new TableView<>();

    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final DatePicker birthPicker = new DatePicker();
    private final TextField rateField = new TextField();
    private final CheckBox headCoachBox = new CheckBox("Head coach");
    private final TextField departmentField = new TextField();
    private final TextField bonusField = new TextField();
    private final Button saveButton = new Button("Add coach");
    private final Label modeLabel = new Label("Adding a new coach");
    private final Label salaryLabel = new Label("Select a coach to see the salary");

    private Coach editingCoach;

    public CoachesView(Club club) {
        this.club = club;
        coaches.addAll(club.getCoaches());
        buildTable();
        setPadding(new Insets(10));
        VBox left = new VBox(8, table, salaryLabel);
        left.setPadding(new Insets(0, 10, 0, 0));
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(left);
        setRight(buildForm());
    }

    // ------------------------------------------------------------------ table
    private void buildTable() {
        TableColumn<Coach, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));

        TableColumn<Coach, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Coach, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));

        TableColumn<Coach, Double> rateCol = new TableColumn<>("Rate / hour");
        rateCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getHourlyRate()));

        TableColumn<Coach, Double> hoursCol = new TableColumn<>("Weekly hours");
        hoursCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getWeeklyHours()));

        TableColumn<Coach, Double> salaryCol = new TableColumn<>("Monthly salary");
        salaryCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calculateSalary()));

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(roleCol);
        table.getColumns().add(rateCol);
        table.getColumns().add(hoursCol);
        table.getColumns().add(salaryCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(coaches);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                leaveEditMode();
                fillForm(newSel);
                modeLabel.setText("Viewing #" + newSel.getId() + " (double-click the row to edit)");
                salaryLabel.setText(String.format("%s: %.1f hours/week, salary %.2f per month",
                        newSel.getName(), newSel.getWeeklyHours(), newSel.calculateSalary()));
            }
        });

        table.setRowFactory(tv -> {
            TableRow<Coach> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    startEditing(row.getItem());
                }
            });
            return row;
        });

        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                deleteSelected();
            }
        });
    }

    // ------------------------------------------------------------------- form
    private GridPane buildForm() {
        birthPicker.setPromptText("Birth date");

        departmentField.disableProperty().bind(headCoachBox.selectedProperty().not());
        bonusField.disableProperty().bind(headCoachBox.selectedProperty().not());
        saveButton.disableProperty().bind(nameField.textProperty().isEmpty());

        saveButton.setOnAction(new SaveCoachHandler());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> resetForm());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> deleteSelected());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(0, 0, 0, 10));
        modeLabel.setStyle("-fx-font-weight: bold;");

        int row = 0;
        grid.add(modeLabel, 0, row++, 2, 1);
        grid.addRow(row++, new Label("Name"), nameField);
        grid.addRow(row++, new Label("Email"), emailField);
        grid.addRow(row++, new Label("Phone"), phoneField);
        grid.addRow(row++, new Label("Birth date"), birthPicker);
        grid.addRow(row++, new Label("Hourly rate"), rateField);
        grid.add(headCoachBox, 1, row++);
        grid.addRow(row++, new Label("Department"), departmentField);
        grid.addRow(row++, new Label("Bonus"), bonusField);
        grid.add(new HBox(8, saveButton, clearButton, deleteButton), 1, row);
        return grid;
    }

    private class SaveCoachHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            try {
                if (editingCoach == null) {
                    addNewCoach();
                } else {
                    updateCoach(editingCoach);
                }
            } catch (NumberFormatException e) {
                AlertHelper.error("Invalid number", "Hourly rate and bonus must be numbers.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                AlertHelper.error("Invalid input", e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------- actions
    private void addNewCoach() {
        double rate = Double.parseDouble(rateField.getText().trim());
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        LocalDate birth = birthPicker.getValue();

        Coach coach;
        if (headCoachBox.isSelected()) {
            coach = new HeadCoach(name, email, phone, birth, rate,
                    departmentField.getText(), parseBonus());
        } else {
            coach = new Coach(name, email, phone, birth, rate);
        }
        club.addCoach(coach);
        coaches.add(coach);
        resetForm();
    }

    private void updateCoach(Coach c) {
        String oldName = c.getName();
        String oldEmail = c.getEmail();
        String oldPhone = c.getPhone();
        LocalDate oldBirth = c.getBirthDate();
        double oldRate = c.getHourlyRate();
        String oldDept = (c instanceof HeadCoach) ? ((HeadCoach) c).getDepartment() : null;
        double oldBonus = (c instanceof HeadCoach) ? ((HeadCoach) c).getBonus() : 0;
        try {
            c.setName(nameField.getText());
            c.setEmail(emailField.getText());
            c.setPhone(phoneField.getText());
            c.setBirthDate(birthPicker.getValue());
            c.setHourlyRate(Double.parseDouble(rateField.getText().trim()));
            if (c instanceof HeadCoach) {
                HeadCoach head = (HeadCoach) c;
                head.setDepartment(departmentField.getText());
                head.setBonus(parseBonus());
            }
        } catch (RuntimeException e) {
            c.setName(oldName);
            c.setEmail(oldEmail);
            c.setPhone(oldPhone);
            c.setBirthDate(oldBirth);
            c.setHourlyRate(oldRate);
            if (c instanceof HeadCoach) {
                ((HeadCoach) c).setDepartment(oldDept);
                ((HeadCoach) c).setBonus(oldBonus);
            }
            throw e;
        }
        table.refresh();
        resetForm();
    }

    private void deleteSelected() {
        Coach selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            club.removeCoach(selected);
        } catch (IllegalStateException e) {
            AlertHelper.error("Cannot delete coach", e.getMessage());
            return;
        }
        coaches.remove(selected);
        resetForm();
    }

    // ---------------------------------------------------------------- helpers
    /** Empty bonus means 0. */
    private double parseBonus() {
        String text = bonusField.getText();
        return (text == null || text.trim().isEmpty()) ? 0.0 : Double.parseDouble(text.trim());
    }

    private void fillForm(Coach c) {
        nameField.setText(c.getName());
        emailField.setText(c.getEmail());
        phoneField.setText(c.getPhone());
        birthPicker.setValue(c.getBirthDate());
        rateField.setText(String.valueOf(c.getHourlyRate()));
        if (c instanceof HeadCoach) {
            HeadCoach head = (HeadCoach) c;
            headCoachBox.setSelected(true);
            departmentField.setText(head.getDepartment());
            bonusField.setText(String.valueOf(head.getBonus()));
        } else {
            headCoachBox.setSelected(false);
            departmentField.clear();
            bonusField.clear();
        }
    }

    private void startEditing(Coach c) {
        editingCoach = c;
        fillForm(c);
        headCoachBox.setDisable(true);    
        saveButton.setText("Update coach");
        modeLabel.setText("Editing #" + c.getId());
    }

    private void leaveEditMode() {
        editingCoach = null;
        headCoachBox.setDisable(false);
        saveButton.setText("Add coach");
    }

    private void resetForm() {
        leaveEditMode();
        table.getSelectionModel().clearSelection();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        birthPicker.setValue(null);
        rateField.clear();
        headCoachBox.setSelected(false);
        departmentField.clear();
        bonusField.clear();
        modeLabel.setText("Adding a new coach");
        salaryLabel.setText("Select a coach to see the salary");
    }

    public Node getView() {
        return this;
    }
}
