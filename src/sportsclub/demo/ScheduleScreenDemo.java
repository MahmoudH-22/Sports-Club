package sportsclub.demo;

import java.time.DayOfWeek;
import java.time.LocalTime;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import sportsclub.model.activity.TimeSlot;
import sportsclub.service.Club;
import sportsclub.ui.ScheduleView;

/** Opens only the Schedule screen with sample data (optional, for testing alone). */
public class ScheduleScreenDemo extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Club club = ScheduleDemo.sampleClub();
        club.addTimeSlot(club.getActivities().get(0),
                new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 30), "Court 1"));
        club.addTimeSlot(club.getActivities().get(2),
                new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 0), "Pool"));

        stage.setTitle("Club schedule");
        stage.setScene(new Scene(new ScheduleView(club), 1150, 720));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
