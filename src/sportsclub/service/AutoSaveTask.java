package sportsclub.service;

import java.time.LocalTime;
import java.util.function.Consumer;
import sportsclub.exception.DataStoreException;

public class AutoSaveTask implements Runnable {

    public static final long DEFAULT_INTERVAL_MS = 60_000;

    private final Club club;
    private final DataStore store;
    private final long intervalMs;
    private final Consumer<LocalTime> onSaved;
    private final Consumer<DataStoreException> onError;

    public AutoSaveTask(Club club, DataStore store, long intervalMs,
                        Consumer<LocalTime> onSaved, Consumer<DataStoreException> onError) {
        if (club == null || store == null) {
            throw new IllegalArgumentException("Club and data store are required");
        }
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("Interval must be positive");
        }
        this.club = club;
        this.store = store;
        this.intervalMs = intervalMs;
        this.onSaved = onSaved;
        this.onError = onError;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                store.save(club);
                if (onSaved != null) {
                    onSaved.accept(LocalTime.now());
                }
            } catch (DataStoreException e) {
                if (onError != null) {
                    onError.accept(e);
                }
            }
        }
    }
}
