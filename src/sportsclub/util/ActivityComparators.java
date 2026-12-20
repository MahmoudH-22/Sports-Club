package sportsclub.util;

import java.util.Comparator;
import sportsclub.model.activity.SportActivity;


public final class ActivityComparators {

    private ActivityComparators() {
    }

    /** A to Z by name. */
    public static final Comparator<SportActivity> BY_NAME =
            (a, b) -> a.getName().compareToIgnoreCase(b.getName());

    /** Most free places first. */
    public static final Comparator<SportActivity> BY_AVAILABLE_PLACES =
            (a, b) -> Integer.compare(b.getAvailablePlaces(), a.getAvailablePlaces());

    /** By category (Fitness, Individual, Team), then cheapest first inside each category. */
    public static final Comparator<SportActivity> BY_CATEGORY =
            (a, b) -> {
                int byCategory = a.getCategory().compareTo(b.getCategory());
                return byCategory != 0 ? byCategory : a.compareTo(b);
            };

    /** A to Z by the coach's name, then by activity name. */
    public static final Comparator<SportActivity> BY_COACH_NAME =
            (a, b) -> {
                int byCoach = a.getCoach().getName().compareToIgnoreCase(b.getCoach().getName());
                return byCoach != 0 ? byCoach : BY_NAME.compare(a, b);
            };
}
