package sportsclub.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringExpression;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.person.Member;
import sportsclub.service.Club;

public class DashboardView {

    private final Club club;

    private final IntegerProperty memberCount = new SimpleIntegerProperty();
    private final IntegerProperty coachCount = new SimpleIntegerProperty();
    private final IntegerProperty activityCount = new SimpleIntegerProperty();
    private final DoubleProperty expectedIncome = new SimpleDoubleProperty();
    private final DoubleProperty salaries = new SimpleDoubleProperty();
    private final DoubleProperty collected = new SimpleDoubleProperty();

    private final ObservableList<PieChart.Data> memberTypes = FXCollections.observableArrayList();
    private final XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();

    private final VBox root = new VBox(16);

    public DashboardView(Club club) {
        this.club = club;
        build();
        refresh();
    }

    public Node getView() {
        return root;
    }

    private void build() {
        Label title = new Label("Dashboard");
        title.getStyleClass().add("screen-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());
        HBox header = new HBox(10, title, spacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        DoubleProperty net = new SimpleDoubleProperty();
        net.bind(expectedIncome.subtract(salaries));

        TilePane cards = new TilePane(12, 12);
        cards.setPrefColumns(3);
        cards.getChildren().addAll(
                card("Members", Bindings.format("%d", memberCount), null),
                card("Coaches", Bindings.format("%d", coachCount), null),
                card("Activities", Bindings.format("%d", activityCount), null),
                card("Expected monthly income", Bindings.format("%,.2f EGP", expectedIncome), null),
                card("Coach salaries", Bindings.format("%,.2f EGP", salaries), null),
                card("Net monthly income", Bindings.format("%,.2f EGP", net), net),
                card("Collected payments", Bindings.format("%,.2f EGP", collected), null));

        PieChart pie = new PieChart(memberTypes);
        pie.setTitle("Members by type");
        pie.setLegendVisible(true);
        pie.setLabelsVisible(false);
        pie.setPrefSize(380, 280);

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        y.setLabel("EGP / month");
        BarChart<String, Number> bar = new BarChart<>(x, y);
        bar.setTitle("Monthly income per activity");
        bar.setLegendVisible(false);
        bar.setAnimated(false);
        bar.getData().add(incomeSeries);
        bar.setPrefSize(480, 280);

        HBox charts = new HBox(16, pie, bar);
        HBox.setHgrow(bar, Priority.ALWAYS);

        root.setPadding(new Insets(16));
        root.getStyleClass().add("screen");
        root.getChildren().addAll(header, cards, charts);
    }

    private VBox card(String caption, StringExpression value, DoubleProperty signed) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("card-caption");
        Label valueLabel = new Label();
        valueLabel.textProperty().bind(value);
        valueLabel.getStyleClass().add("card-value");
        if (signed != null) {
            valueLabel.styleProperty().bind(Bindings.when(signed.lessThan(0))
                    .then("-fx-text-fill: #c0392b;")
                    .otherwise("-fx-text-fill: #1e8449;"));
        }
        VBox box = new VBox(6, captionLabel, valueLabel);
        box.getStyleClass().add("card");
        box.setPrefWidth(250);
        return box;
    }

    public void refresh() {
        memberCount.set(club.getMembers().size());
        coachCount.set(club.getCoaches().size());
        activityCount.set(club.getActivities().size());
        expectedIncome.set(club.getTotalExpectedIncome());
        salaries.set(club.getTotalSalaries());
        collected.set(club.getTotalCollected());

        Map<String, Integer> byType = new LinkedHashMap<>();
        for (Member member : club.getMembers()) {
            byType.merge(member.getRole(), 1, Integer::sum);
        }
        memberTypes.clear();
        for (Map.Entry<String, Integer> e : byType.entrySet()) {
            memberTypes.add(new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()));
        }

        incomeSeries.getData().clear();
        for (SportActivity activity : club.getActivities()) {
            double income = 0;
            for (Member member : activity.getEnrolled()) {
                income += activity.getFeeFor(member);
            }
            incomeSeries.getData().add(new XYChart.Data<>(activity.getName(), income));
        }
    }
}
