package appointment.service;

import appointment.model.*;
import appointment.model.QueueEntry.Priority;
import appointment.model.QueueEntry.Status;
import appointment.repository.AppointmentRepository;
import appointment.repository.QueueRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;


// open/close principle
public class QueueService {
    @FunctionalInterface
    public interface QueueListener {
        void queueChanged();
    }

    private final AppointmentRepository appointmentRepo;
    private final QueueRepository queueRepo;
    private final List<QueueEntry> queue = new ArrayList<>();
    private final List<QueueListener> listeners = new CopyOnWriteArrayList<>();
    private Comparator<QueueEntry> strategy; // Strategy Pattern
    private int counter = 1;

    public static final Comparator<QueueEntry> BY_PRIORITY = QueueOrderingStrategy.PRIORITY_FIRST;

    public QueueService(AppointmentRepository appointmentRepo, QueueRepository queueRepo) {
        this.appointmentRepo = appointmentRepo;
        this.queueRepo = queueRepo;
        this.strategy = BY_PRIORITY;
        loadSavedQueue();
    }

    public void setOrderingStrategy(Comparator<QueueEntry> strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
        fireQueueChanged();
    }

    public void addListener(QueueListener listener) { listeners.add(Objects.requireNonNull(listener)); }
    public void removeListener(QueueListener listener) { listeners.remove(listener); }

    private void fireQueueChanged() {
        for (QueueListener listener : listeners) listener.queueChanged();
    }

    public String checkIn(String appointmentId, Priority priority) {
        Optional<Appointment> opt = appointmentRepo.findById(appointmentId);
        if (opt.isEmpty()) return "Appointment not found.";

        Appointment a = opt.get();
        if (!a.getSlot().date().equals(LocalDate.now())) {
            return "Check-in is only allowed on the appointment date.";
        }
        if (!a.changeStatus(AppointmentStatus.CHECKED_IN)) {
            return "Cannot check-in from status: " + a.getStatus();
        }
        try {
            appointmentRepo.save(a);
        } catch (IllegalStateException ex) {
            return "Could not save data: " + ex.getMessage();
        }

        String token = String.format(java.util.Locale.ROOT, "A-%03d", counter++);
        queue.add(new QueueEntry(token, a.getId(), a.getPatientId(), a.getDoctorId(), priority, LocalTime.now()));
        persist();
        billing.util.ActivityLog.getInstance().add(billing.util.ActivityLog.CHECKIN, "Patient " + a.getPatientId() + " checked in (token " + token + ")");
        return "OK";
    }

    public Optional<QueueEntry> callNext(String doctorId) {
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (e.getDoctorId().equals(doctorId) && e.getStatus() == Status.WAITING && isActive(e)) waiting.add(e);
        }
        if (waiting.isEmpty()) return Optional.empty();

        waiting.sort(strategy);
        QueueEntry next = waiting.get(0);
        next.setStatus(Status.CALLED);
        persist();
        return Optional.of(next);
    }

    public String startConsultation(String token) {
        QueueEntry e = findByToken(token);
        if (e == null) return "Token not found.";
        if (e.getStatus() != Status.CALLED) return "Patient must be CALLED first.";

        Optional<Appointment> opt = appointmentRepo.findById(e.getAppointmentId());
        if (opt.isPresent()) {
            Appointment a = opt.get();
            a.changeStatus(AppointmentStatus.IN_PROGRESS);
            try {
                appointmentRepo.save(a);
            } catch (IllegalStateException ex) {
                return "Could not save data: " + ex.getMessage();
            }
        }
        e.setStatus(Status.IN_CONSULTATION);
        persist();
        return "OK";
    }

    public String markNoResponse(String token) {
        QueueEntry e = findByToken(token);
        if (e == null) return "Token not found.";
        if (e.getStatus() != Status.CALLED) return "Patient must be CALLED first.";
        e.setStatus(Status.REMOVED);
        persist();
        return "OK";
    }

    /** Entries still in the queue: not removed, and their appointment is still CHECKED_IN or IN_PROGRESS. */
    public List<QueueEntry> getActiveQueue() {
        List<QueueEntry> active = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (isActive(e)) active.add(e);
        }
        active.sort(strategy);
        return active;
    }

    private QueueEntry findByToken(String token) {
        for (QueueEntry e : queue) {
            if (e.getToken().equals(token)) return e;
        }
        return null;
    }

    private boolean isActive(QueueEntry e) {
        if (e.getStatus() == Status.REMOVED) return false;
        Optional<Appointment> a = appointmentRepo.findById(e.getAppointmentId());
        if (a.isEmpty()) return false;
        AppointmentStatus s = a.get().getStatus();
        return s == AppointmentStatus.CHECKED_IN || s == AppointmentStatus.IN_PROGRESS;
    }

    /** Loads the saved queue at startup and continues the token numbers after the highest saved one. */
    private void loadSavedQueue() {
        try {
            for (QueueEntry e : queueRepo.loadAll()) {
                if (!isActive(e)) continue;
                queue.add(e);
                counter = Math.max(counter, tokenNumber(e.getToken()) + 1);
            }
        } catch (IllegalStateException ex) {
            System.getLogger(QueueService.class.getName())
                    .log(System.Logger.Level.ERROR, "Could not load the saved queue, starting empty", ex);
        }
    }

    private int tokenNumber(String token) {   // "A-007" -> 7
        return token.matches("A-\\d+") ? Integer.parseInt(token.substring(2)) : 0;
    }

    /** Saves only the entries that are still active. A failure is logged; the appointment data is saved separately. */
    private void persist() {
        List<QueueEntry> toSave = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (isActive(e)) toSave.add(e);
        }
        try {
            queueRepo.saveAll(toSave);
        } catch (IllegalStateException ex) {
            System.getLogger(QueueService.class.getName())
                    .log(System.Logger.Level.ERROR, "Could not save the queue", ex);
        }
        fireQueueChanged();
    }
}
