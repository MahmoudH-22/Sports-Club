package sportsclub.ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;


public class NavigationHandler implements EventHandler<ActionEvent> {

    private final MainView mainView;

   
    public NavigationHandler(MainView mainView) {
        this.mainView = mainView;
    }

    @Override
    public void handle(ActionEvent event) {
        Button clicked = (Button) event.getSource();
        mainView.showScreen((String) clicked.getUserData());
    }
}
