package appointment.service;

import appointment.model.QueueEntry;
import java.util.Comparator;

// strategy behavioral 
// from patient queue you choose pariority then QueueService use the choice to determine who is call next

public enum QueueOrderingStrategy implements Comparator<QueueEntry> {
    PRIORITY_FIRST("Priority first", Comparator
            .comparing(QueueEntry::getPriority).reversed()
            .thenComparing(QueueEntry::getCheckInTime)),
    FIRST_CHECKED_IN("First checked in", Comparator.comparing(QueueEntry::getCheckInTime)
            .thenComparing(QueueEntry::getToken));

    private final String label;
    private final Comparator<QueueEntry> comparator;

    QueueOrderingStrategy(String label, Comparator<QueueEntry> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    @Override public int compare(QueueEntry left, QueueEntry right) {
        return comparator.compare(left, right);
    }

    @Override public String toString() { return label; }
}
