package sportsclub.model.activity;

public final class ScheduledSession {

    private final SportActivity activity;
    private final TimeSlot slot;

    public ScheduledSession(SportActivity activity, TimeSlot slot) {
        this.activity = activity;
        this.slot = slot;
    }

    public SportActivity getActivity() { return activity; }
    public TimeSlot getSlot() { return slot; }
}
