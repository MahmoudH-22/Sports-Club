package sportsclub.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import javafx.scene.layout.VBox;
import sportsclub.service.Club;
import sportsclub.model.person.Member;
import sportsclub.model.person.PremiumMember;
import sportsclub.model.person.StandardMember;
import sportsclub.model.person.StudentMember;

import java.time.LocalDate;

public class MembersView extends BorderPane {
    private static final String STANDARD = "Standard";
    private static final String STUDENT = "Student";
    private static final String PREMIUM = "Premium";

    private final Club club;
    private final ObservableList<Member> members = FXCollections.observableArrayList();
    private final TableView<Member> table = new TableView<>();

    private final TextField searchField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final DatePicker birthPicker = new DatePicker();
    private final ComboBox<String> typeBox = new ComboBox<>(
            FXCollections.observableArrayList(STANDARD, STUDENT, PREMIUM));
    private final TextField universityIdField = new TextField();
    private final TextField walletField = new TextField();
    private final Button saveButton = new Button("Add member");
    private final Label modeLabel = new Label("Adding a new member");

    private Member editingMember;

    public MembersView(Club club) {
        this.club = club;
        members.addAll(club.getMembers());
        buildTable();
        setPadding(new Insets(10));
        setCenter(buildLeftSide());
        setRight(buildForm());
    }

    // ------------------------------------------------------------------ table
    private VBox buildLeftSide() {
        searchField.setPromptText("Search by name or type...");

        FilteredList<Member> filtered = new FilteredList<>(members, m -> true);
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            String q = newText.trim().toLowerCase();
            filtered.setPredicate(m -> q.isEmpty()
                    || m.getName().toLowerCase().contains(q)
                    || m.getRole().toLowerCase().contains(q));
        });
        SortedList<Member> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        VBox box = new VBox(8, searchField, table);
        box.setPadding(new Insets(0, 10, 0, 0));
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        return box;
    }

    private void buildTable() {
        TableColumn<Member, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Member, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Member, Integer> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAge()));

        TableColumn<Member, Double> walletCol = new TableColumn<>("Wallet");
        walletCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getWalletBalance()));

        TableColumn<Member, Double> dueCol = new TableColumn<>("Amount due");
        dueCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAmountDue()));

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(ageCol);
        table.getColumns().add(walletCol);
        table.getColumns().add(dueCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                leaveEditMode();
                fillForm(newSel);
                modeLabel.setText("Viewing #" + newSel.getId() + " (double-click the row to edit)");
            }
        });

        table.setRowFactory(tv -> {
            TableRow<Member> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    startEditing(row.getItem());
                }
            });
            return row;
        });

        // Delete key: remove the selected member.
        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                deleteSelected();
            }
        });
    }

    // ------------------------------------------------------------------- form
    private GridPane buildForm() {
        typeBox.setValue(STANDARD);
        birthPicker.setPromptText("Birth date");
        walletField.setPromptText("0.00");

        universityIdField.disableProperty().bind(typeBox.valueProperty().isNotEqualTo(STUDENT));
        saveButton.disableProperty().bind(nameField.textProperty().isEmpty());

        saveButton.setOnAction(new SaveMemberHandler());

        Button topUpButton = new Button("Top up wallet");
        topUpButton.setOnAction(e -> topUpSelected());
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
        grid.addRow(row++, new Label("Type"), typeBox);
        grid.addRow(row++, new Label("University ID"), universityIdField);
        grid.addRow(row++, new Label("Wallet (amount)"), walletField);
        grid.add(new HBox(8, saveButton, clearButton), 1, row++);
        grid.add(new HBox(8, topUpButton, deleteButton), 1, row);
        return grid;
    }

    private class SaveMemberHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            try {
                if (editingMember == null) {
                    addNewMember();
                } else {
                    updateMember(editingMember);
                }
            } catch (NumberFormatException e) {
                AlertHelper.error("Invalid number", "The wallet amount must be a number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                AlertHelper.error("Invalid input", e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------- actions
    private void addNewMember() {
        double balance = parseAmount(walletField.getText());
        String type = typeBox.getValue();
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        LocalDate birth = birthPicker.getValue();

        Member member;
        if (STUDENT.equals(type)) {
            member = new StudentMember(name, email, phone, birth, universityIdField.getText(), balance);
        } else if (PREMIUM.equals(type)) {
            member = new PremiumMember(name, email, phone, birth, balance);
        } else {
            member = new StandardMember(name, email, phone, birth, balance);
        }
        club.addMember(member);
        members.add(member);
        resetForm();
    }

    private void updateMember(Member m) {
        String oldName = m.getName();
        String oldEmail = m.getEmail();
        String oldPhone = m.getPhone();
        LocalDate oldBirth = m.getBirthDate();
        String oldUniId = (m instanceof StudentMember) ? ((StudentMember) m).getUniversityId() : null;
        try {
            m.setName(nameField.getText());
            m.setEmail(emailField.getText());
            m.setPhone(phoneField.getText());
            m.setBirthDate(birthPicker.getValue());
            if (m instanceof StudentMember) {
                ((StudentMember) m).setUniversityId(universityIdField.getText());
            }
        } catch (RuntimeException e) {
            m.setName(oldName);
            m.setEmail(oldEmail);
            m.setPhone(oldPhone);
            m.setBirthDate(oldBirth);
            if (m instanceof StudentMember) {
                ((StudentMember) m).setUniversityId(oldUniId);
            }
            throw e;
        }
        table.refresh();
        resetForm();
    }

    private void topUpSelected() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.info("Select a member in the table first.");
            return;
        }
        try {
            selected.deposit(parseAmount(walletField.getText()));
            walletField.clear();
            table.refresh();
        } catch (NumberFormatException e) {
            AlertHelper.error("Invalid number", "The amount must be a number.");
        } catch (IllegalArgumentException e) {
            AlertHelper.error("Invalid amount", e.getMessage());
        }
    }

    private void deleteSelected() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        club.removeMember(selected);
        members.remove(selected);
        resetForm();
    }

    // ---------------------------------------------------------------- helpers
    private double parseAmount(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(text.trim());
    }

    private void fillForm(Member m) {
        nameField.setText(m.getName());
        emailField.setText(m.getEmail());
        phoneField.setText(m.getPhone());
        birthPicker.setValue(m.getBirthDate());
        walletField.clear();
        if (m instanceof StudentMember) {
            typeBox.setValue(STUDENT);
            universityIdField.setText(((StudentMember) m).getUniversityId());
        } else if (m instanceof PremiumMember) {
            typeBox.setValue(PREMIUM);
            universityIdField.clear();
        } else {
            typeBox.setValue(STANDARD);
            universityIdField.clear();
        }
    }

    private void startEditing(Member m) {
        editingMember = m;
        fillForm(m);
        typeBox.setDisable(true);          // a member's class cannot change
        saveButton.setText("Update member");
        modeLabel.setText("Editing #" + m.getId());
    }

    private void leaveEditMode() {
        editingMember = null;
        typeBox.setDisable(false);
        saveButton.setText("Add member");
    }

    private void resetForm() {
        leaveEditMode();
        table.getSelectionModel().clearSelection();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        birthPicker.setValue(null);
        universityIdField.clear();
        walletField.clear();
        typeBox.setValue(STANDARD);
        modeLabel.setText("Adding a new member");
    }

    public Node getView() {
        return this;
    }
}
