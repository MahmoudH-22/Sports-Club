package sportsclub.ui;

import javafx.scene.control.Alert;

/**
 * Shows error and information dialogs. Every screen uses this to show the
 * exceptions it catches, so all messages look the same.
 * <p>
 * Static-only utility class (like {@code Math}), so it cannot be instantiated.
 */
public final class AlertHelper {

    private AlertHelper() {
    }

    /**
     * Shows an error dialog and waits until the user closes it.
     *
     * @param title   short title, for example "Activity full"
     * @param message the details, usually {@code exception.getMessage()}
     */
    public static void error(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an information dialog and waits until the user closes it.
     *
     * @param message the message, for example "Enrolled Ali in Football"
     */
    public static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
