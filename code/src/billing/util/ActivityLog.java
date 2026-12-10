package billing.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


public class ActivityLog {
    public interface DataChangeListener {
        void dataChanged();
    }

    public static final String PATIENT = "PATIENT";
    public static final String APPOINTMENT = "APPOINTMENT";
    public static final String CHECKIN = "CHECKIN";
    public static final String PHARMACY = "PHARMACY";
    public static final String BILLING = "BILLING";
    public static final String PAYMENT = "PAYMENT";

    
    public static class Activity {
        public final LocalDateTime time;
        public final String type;
        public final String message;

        public Activity(LocalDateTime time, String type, String message) {
            this.time = time;
            this.type = type;
            this.message = message;
        }
    }

    private static final ActivityLog INSTANCE = new ActivityLog();
    private static final int MAX_KEPT = 100;

    private final LinkedList<Activity> items = new LinkedList<>();
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    private ActivityLog() { }

    public static ActivityLog getInstance() {
        return INSTANCE;
    }

    public void addListener(DataChangeListener l) {
        listeners.add(l);
    }

    public void add(String type, String message) {
        synchronized (this) {
            items.addFirst(new Activity(LocalDateTime.now(), type, message));
            while (items.size() > MAX_KEPT) items.removeLast();
        }
        for (DataChangeListener l : listeners) l.dataChanged();
    }

    /** Newest first. */
    public synchronized List<Activity> recent(int max) {
        return new ArrayList<>(items.subList(0, Math.min(max, items.size())));
    }
}
