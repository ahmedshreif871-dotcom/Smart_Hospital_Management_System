package appointment.repository;

import appointment.model.QueueEntry;

import java.util.List;

/** Saves and loads the patient queue (the QueueService depends on this interface, not on files). */
public interface QueueRepository {
    List<QueueEntry> loadAll();
    void saveAll(List<QueueEntry> entries);
}
