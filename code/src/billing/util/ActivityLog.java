package billing.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;//3shan adef w a7zef bsohola mn awel w a5er el list
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
//Observer Pattern y3ny fe t8yarat bt7sal fe class w 3ndy class tany lazem y3raf beha awel b awel
//Singleton Pattern y3ny 3ayzen nos5a wa7da mn el class kolo w el bernameg kolo yst5dem nfs el nos5a
public class ActivityLog {
//Observer Pattern ->//ay class 3ayez ykon listener LL ta8yerat elle bt7sal lazem ykon 3ando fn dataChanged
    public interface DataChangeListener { // interface 3shan ay class lazem y3raf bl t8yarat yst5demha mn 8er ma arbotoh b class mo3yan
        void dataChanged();
    }

    public static final String PATIENT = "PATIENT";
    public static final String APPOINTMENT = "APPOINTMENT";
    public static final String CHECKIN = "CHECKIN";
    public static final String PHARMACY = "PHARMACY";
    public static final String BILLING = "BILLING";
    public static final String PAYMENT = "PAYMENT";

    
    public static class Activity { // kol activity bt7sal lazem n5zanha
        public final LocalDateTime time; // final y3ny m3rafsh a8yar el reference
        public final String type;
        public final String message;

        public Activity(LocalDateTime time, String type, String message) {
            this.time = time;
            this.type = type;
            this.message = message;
        }
    }
        //3melna object wa7ed mn ActivityLod w n5zenoh fe var Instance //single tone
    private static final ActivityLog INSTANCE = new ActivityLog();
    private static final int MAX_KEPT = 100;

    private final LinkedList<Activity> items = new LinkedList<>();
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    private ActivityLog() { } // constractor fady 3shan mfesh ay class 8er ActivityLog y3mel new object meno fa a5lehom yst5demo instance bs

    public static ActivityLog getInstance() {
        return INSTANCE;
    }
        
    public void addListener(DataChangeListener l) { //bndef wa7ed aw goz2 mn el pernameg
        listeners.add(l);
    }

    public void add(String type, String message) { // bnstaqbel activity gdeda
        synchronized (this) { //3shan m5lesh aktar mn thread y7salo fe nafs el wa2t
            items.addFirst(new Activity(LocalDateTime.now(), type, message));
            while (items.size() > MAX_KEPT) items.removeLast();
        }
        // bnlef 3la kol listener w kol wa7ed nnady addChanged bta3to
        for (DataChangeListener l : listeners) l.dataChanged();
    }

    public synchronized List<Activity> recent(int max) {
        return new ArrayList<>(items.subList(0, Math.min(max, items.size())));
    }
}
