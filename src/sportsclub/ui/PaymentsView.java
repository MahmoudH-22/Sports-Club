package sportsclub.ui;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sportsclub.exception.ClubException;
import sportsclub.exception.InsufficientBalanceException;
import sportsclub.exception.PaymentDeclinedException;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.payment.CardPayment;
import sportsclub.model.payment.CashPayment;
import sportsclub.model.payment.InstapayPayment;
import sportsclub.model.payment.Payment;
import sportsclub.model.payment.Receipt;
import sportsclub.model.payment.WalletPayment;
import sportsclub.model.person.Member;
import sportsclub.service.Club;

/**
 * Payments screen (Member 4).
 * Choose a member, see what they owe, pick Cash / Card / Wallet / Instapay, pay, see the history, refund.
 * Every payment is processed on a background thread so a slow card never freezes the window.
 */
public class PaymentsView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Club club;

    // form controls
    private final ComboBox<Member> memberBox = new ComboBox<>();
    private final Label breakdownLabel = new Label("Select a member to see what they owe.");
    private final TextField amountField = new TextField();
    private final RadioButton cashRadio = new RadioButton("Cash");
    private final RadioButton cardRadio = new RadioButton("Card");
    private final RadioButton walletRadio = new RadioButton("Wallet");
    private final RadioButton instapayRadio = new RadioButton("Instapay");
    private final ToggleGroup methodGroup = new ToggleGroup();
    private final TextField cardField = new TextField();
    private final TextField instapayField = new TextField();
    private final Label walletLabel = new Label();
    private final Button payButton = new Button("Pay");
    private final ProgressIndicator progress = new ProgressIndicator();

    // history
    private final ObservableList<Payment> history = FXCollections.observableArrayList();
    private final TableView<Payment> table = new TableView<>(history);
    private final Button refundButton = new Button("Refund selected");

    /** true while a payment is being processed on the background thread. */
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    private final VBox root = new VBox(12);

    public PaymentsView(Club club) {
        this.club = club;
        buildForm();
        buildHistory();
        refreshAll();
    }

    /** Shared contract: every screen returns its root node. */
    public Node getView() {
        return root;
    }

    // ------------------------------------------------------------------ layout

    private void buildForm() {
        Label title = new Label("Payments");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // member selection: show the name instead of toString()
        memberBox.setPromptText("Choose a member");
        memberBox.setConverter(new StringConverter<Member>() {
            @Override public String toString(Member m) { return m == null ? "" : m.getName(); }
            @Override public Member fromString(String s) { return null; }
        });
        memberBox.valueProperty().addListener((obs, oldMember, newMember) -> onMemberChanged(newMember));

        // payment method: ToggleGroup of RadioButtons
        cashRadio.setToggleGroup(methodGroup);
        cardRadio.setToggleGroup(methodGroup);
        walletRadio.setToggleGroup(methodGroup);
        instapayRadio.setToggleGroup(methodGroup);
        cashRadio.setSelected(true);

        // property binding (Lab 9): the card field only works when Card is selected,
        // the wallet balance is only visible when Wallet is selected
        cardField.setPromptText("Last 4 digits");
        cardField.setPrefColumnCount(8);
        cardField.disableProperty().bind(cardRadio.selectedProperty().not());
        instapayField.setPromptText("name@instapay");
        instapayField.setPrefColumnCount(12);
        instapayField.disableProperty().bind(instapayRadio.selectedProperty().not());
        walletLabel.visibleProperty().bind(walletRadio.selectedProperty());
        walletLabel.managedProperty().bind(walletRadio.selectedProperty());

        amountField.setPromptText("Amount");
        amountField.setPrefColumnCount(8);
        amountField.textProperty().addListener((obs, o, n) -> amountField.setStyle(""));

        progress.setPrefSize(24, 24);
        progress.visibleProperty().bind(busy);

        // Pay is disabled while nothing is chosen or while a payment is running
        payButton.disableProperty().bind(
                memberBox.valueProperty().isNull().or(busy));
        payButton.setDefaultButton(true);
        payButton.setOnAction(e -> onPay());          // lambda handler (Lab 10)

        HBox methodRow = new HBox(12, cashRadio, cardRadio, cardField, walletRadio, walletLabel);
        methodRow.setAlignment(Pos.CENTER_LEFT);
        HBox instapayRow = new HBox(12, instapayRadio, instapayField);
        instapayRow.setAlignment(Pos.CENTER_LEFT);

        HBox payRow = new HBox(12, new Label("Amount (EGP):"), amountField, payButton, progress);
        payRow.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(10,
                new HBox(10, new Label("Member:"), memberBox),
                breakdownLabel,
                new Label("Payment method:"),
                methodRow,
                instapayRow,
                payRow);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-border-color: lightgray; -fx-border-radius: 4;");

        root.setPadding(new Insets(15));
        root.getChildren().addAll(title, form);
    }

    private void buildHistory() {
        table.getColumns().add(column("ID", 50, p -> String.valueOf(p.getId())));
        table.getColumns().add(column("Member", 140, p -> p.getMember().getName()));
        table.getColumns().add(column("Method", 80, Payment::getMethodName));
        table.getColumns().add(column("Amount", 90, p -> money(p.getAmount())));
        table.getColumns().add(column("Fee", 70, p -> money(p.getProcessingFee())));
        table.getColumns().add(column("Status", 90, p -> p.getStatus().toString()));
        table.getColumns().add(column("Date", 140, p -> p.getDate().format(DATE_FORMAT)));
        table.setPlaceholder(new Label("No payments yet"));
        table.setPrefHeight(260);

        refundButton.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull().or(busy));
        refundButton.setOnAction(e -> onRefund());     // lambda handler

        Label historyTitle = new Label("Payment history");
        historyTitle.setStyle("-fx-font-weight: bold;");
        root.getChildren().addAll(historyTitle, table, new HBox(10, refundButton));
    }

    /** Small helper so every column is built the same way. */
    private TableColumn<Payment, String> column(String title, double width,
                                                java.util.function.Function<Payment, String> text) {
        TableColumn<Payment, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new SimpleStringProperty(text.apply(cell.getValue())));
        return col;
    }

    // ------------------------------------------------------------------ actions

    private void onMemberChanged(Member m) {
        if (m == null) {
            breakdownLabel.setText("Select a member to see what they owe.");
            amountField.clear();
            walletLabel.setText("");
            return;
        }
        // amount due with a breakdown: monthly fee + each activity's fee (polymorphism)
        StringBuilder sb = new StringBuilder();
        sb.append("Monthly membership: ").append(money(m.getMonthlyFee())).append(" EGP");
        for (SportActivity a : m.getActivities()) {
            sb.append("\n + ").append(a.getName()).append(": ")
              .append(money(a.getFeeFor(m))).append(" EGP");
        }
        sb.append("\nAmount due: ").append(money(m.getAmountDue())).append(" EGP");
        breakdownLabel.setText(sb.toString());
        amountField.setText(money(m.getAmountDue()));
        updateWalletLabel();
    }

    private void updateWalletLabel() {
        Member m = memberBox.getValue();
        walletLabel.setText(m == null ? "" : "Balance: " + money(m.getWalletBalance()) + " EGP");
    }

    private void onPay() {
        Member member = memberBox.getValue();

        // 1) read and validate the input on the UI thread (retry on bad input, Lab 8 Q3)
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            amountField.setStyle("-fx-border-color: red;");
            AlertHelper.error("Invalid amount", "Please type the amount as a number, for example 750.50");
            return;
        }

        // 2) create the right subclass; the rest of the code only sees "Payment"
        final Payment payment;
        try {
            if (cardRadio.isSelected()) {
                payment = new CardPayment(member, amount, cardField.getText().trim());
            } else if (instapayRadio.isSelected()) {
                payment = new InstapayPayment(member, amount, instapayField.getText().trim());
            } else if (walletRadio.isSelected()) {
                payment = new WalletPayment(member, amount);
            } else {
                payment = new CashPayment(member, amount);
            }
        } catch (IllegalArgumentException ex) {
            AlertHelper.error("Invalid payment", ex.getMessage());
            return;
        }

        // 3) process on a background thread so the window never freezes
        busy.set(true);
        Thread worker = new Thread(() -> {
            try {
                Receipt receipt = club.pay(payment);          // slow for cards (about 1.5 s)
                Platform.runLater(() -> AlertHelper.info(receipt.toString()));
            } catch (PaymentDeclinedException ex) {
                Platform.runLater(() -> AlertHelper.error("Card declined", ex.getMessage()));
            } catch (InsufficientBalanceException ex) {
                Platform.runLater(() -> AlertHelper.error("Insufficient balance", ex.getMessage()));
            } catch (ClubException ex) {
                Platform.runLater(() -> AlertHelper.error("Payment failed", ex.getMessage()));
            } catch (IllegalStateException ex) {
                Platform.runLater(() -> AlertHelper.error("Payment not allowed", ex.getMessage()));
            } finally {
                // runs whether the payment succeeded or failed (Lab 8 finally)
                Platform.runLater(() -> {
                    busy.set(false);
                    refreshAll();
                });
            }
        }, "payment-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void onRefund() {
        Payment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            selected.refund();
            AlertHelper.info("Payment #" + selected.getId() + " was refunded ("
                    + money(selected.getTotal()) + " EGP).");
        } catch (IllegalStateException ex) {            // second refund, or never paid
            AlertHelper.error("Cannot refund", ex.getMessage());
        } finally {
            refreshAll();
        }
    }

    // ------------------------------------------------------------------ refresh

    /** Reloads the members list, the history and the wallet balance. Call it on the UI thread. */
    public void refreshAll() {
        Member selected = memberBox.getValue();
        memberBox.setItems(FXCollections.observableArrayList(club.getMembers()));
        if (selected != null && memberBox.getItems().contains(selected)) {
            memberBox.setValue(selected);
            updateWalletLabel();
        }
        history.setAll(club.getPayments());
        table.refresh();
    }

    private static String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
