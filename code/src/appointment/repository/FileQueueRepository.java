package appointment.repository;

import appointment.model.QueueEntry;
import appointment.model.QueueEntry.Priority;
import appointment.model.QueueEntry.Status;
import hospital.DataFiles;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores the queue in data/queue.txt, one line per entry:
 * token|appointmentId|patientId|doctorId|PRIORITY|checkInTime|STATUS
 */
public class FileQueueRepository implements QueueRepository {

    private final Path file = DataFiles.file("queue.txt");

    public FileQueueRepository() {
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the queue file", e);
        }
    }

    @Override
    public synchronized List<QueueEntry> loadAll() {
        List<QueueEntry> out = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] x = line.split("\\|", -1);
                if (x.length != 7) continue;               // skip broken lines
                try {
                    QueueEntry e = new QueueEntry(x[0], x[1], x[2], x[3], Priority.valueOf(x[4]), LocalTime.parse(x[5]));
                    e.setStatus(Status.valueOf(x[6]));
                    out.add(e);
                } catch (RuntimeException ignored) {
                    // corrupted line: skip it, keep the rest
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the queue file", e);
        }
        return out;
    }

    @Override
    public synchronized void saveAll(List<QueueEntry> entries) {
        List<String> lines = new ArrayList<>();
        for (QueueEntry e : entries) {
            lines.add(String.join("|", e.getToken(), e.getAppointmentId(), e.getPatientId(), e.getDoctorId(),
                    e.getPriority().name(), e.getCheckInTime().toString(), e.getStatus().name()));
        }
        try {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(tmp, lines);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save the queue file", e);
        }
    }
}
